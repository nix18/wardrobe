package io.github.nix18.wardrobe.data.tryon

import android.util.Log
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.image.GeneratedImage
import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.domain.PoseViews
import io.github.nix18.wardrobe.core.domain.TryOnResolver
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.pose.PoseRenderer
import io.github.nix18.wardrobe.data.pose.PoseRepository
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.OutfitRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.tasks.ImageTaskRunner
import io.github.nix18.wardrobe.di.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/** 一次 AI 试穿的进度；[outfitId] 在第一张图生成后出现 */
data class TryOnJob(
    val id: String,
    val modelId: String,
    val garmentIds: List<String>,
    override val views: Map<TryOnView, StepState>,
    val note: String = "",
    val outfitId: String? = null,
    override val error: String? = null,
    /** 选择的动作（内置动作或用户模板 id）；null 为默认姿势 */
    val poseId: String? = null,
    /** 列表中显示的名称（所选衣物） */
    val title: String = "",
    /** 还在排队、没有开始 */
    val queued: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
) : ViewsProgress

/**
 * AI 试穿：把模特底图与衣物照片交给图像模型，生成正面、侧面、背面三张试穿图并保存为搭配。
 *
 * 生成顺序：先生成正面；侧面与背面并行生成，并把正面结果作为额外参考图，让三张图中的衣物细节保持一致。
 * 侧面的图1 是生成结果或由正面生成的模特侧面形象时，参考图放得下就附带模特最初的正面形象，脸以它为准。
 * 模特缺少某个视角的底图时，用正面底图并在提示词中要求模型转身。
 * 参考图数量超过模型上限时，把多出来的衣物拼成一张图。
 * 任务通过 [ImageTaskRunner] 与模特形象生成共用一个队列，依次执行；可以随时提交新任务、取消排队中的任务。
 * 选择了动作时，正面把动作骨骼图作为第 2 张参考图；侧面与背面以正面结果为图1（人物、衣物、动作都以它为准）只转换视角，
 * 并附带由带深度的骨骼推算出的该视角骨骼——不能在模特的侧面/背面站姿底图上换装，否则编辑模型会沿用底图的站姿。
 * 没有动作时正面结果裁掉头部、只作为衣物细节参考；正面、侧面保存后匀化脸部肤色，开启脸部修复时先以模特形象为准重画脸部（见 [FaceRepairer]）。
 */
@Singleton
class TryOnGenerator @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val ai: AiService,
    private val imageStore: ImageStore,
    private val bodies: BodyProfileRepository,
    private val outfits: OutfitRepository,
    private val garments: GarmentRepository,
    private val taxonomy: TaxonomyRepository,
    private val poses: PoseRepository,
    private val runner: ImageTaskRunner,
    private val faces: FaceRepairer,
) {
    /** 排队中、进行中与失败的任务（按提交顺序）；全部成功的任务完成后移出列表 */
    private val _jobs = MutableStateFlow<List<TryOnJob>>(emptyList())
    val jobs: StateFlow<List<TryOnJob>> = _jobs.asStateFlow()

    /** 最近一次全部成功的任务，供试穿页显示“查看结果”，关闭后清除 */
    private val _lastSucceeded = MutableStateFlow<TryOnJob?>(null)
    val lastSucceeded: StateFlow<TryOnJob?> = _lastSucceeded.asStateFlow()

    private val running = ConcurrentHashMap<String, Job>()
    private val outfitLock = Mutex()

    fun isActive(jobId: String): Boolean = running[jobId]?.isActive == true

    /** 提交试穿任务（排队执行）；返回任务 id，参数无效时返回 null */
    fun start(
        modelId: String,
        garmentIds: List<String>,
        views: Set<TryOnView>,
        note: String,
        poseId: String? = null,
        title: String = "",
    ): String? {
        if (garmentIds.isEmpty() || views.isEmpty()) return null
        val job = TryOnJob(
            id = Ids.newId(),
            modelId = modelId,
            garmentIds = garmentIds,
            views = views.sorted().associateWith { StepState.Pending },
            note = note.trim(),
            poseId = poseId,
            title = title,
        )
        _jobs.update { it + job }
        launch(job, views)
        return job.id
    }

    /** 重新排队任务中失败的视角，结果写入同一条试穿记录；没有可重试的视角或任务未结束时返回 false */
    fun retryFailed(jobId: String): Boolean {
        val job = _jobs.value.firstOrNull { it.id == jobId } ?: return false
        if (isActive(jobId)) return false
        val views = job.retryableViews
        if (views.isEmpty()) return false
        val retry = job.copy(error = null, views = job.views + views.associateWith { StepState.Pending }, queued = true)
        replace(retry)
        launch(retry, views)
        return true
    }

    private fun launch(job: TryOnJob, views: Set<TryOnView>) {
        running[job.id] = scope.launch {
            try {
                runner.run(job.id, onStart = { update(job.id) { it.copy(queued = false) } }) {
                    run(job.id, job.modelId, job.garmentIds, views, job.note, job.outfitId, job.poseId)
                }
                // 全部成功：移出任务列表（成功的任务不保留），留给试穿页显示结果
                val finished = _jobs.value.firstOrNull { it.id == job.id }
                if (finished != null && finished.failedCount == 0 && finished.error == null) {
                    _jobs.update { list -> list.filterNot { it.id == job.id } }
                    _lastSucceeded.value = finished
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.w(TAG, "try-on failed", e)
                update(job.id) { it.copy(error = e.toUserMessage(), queued = false) }
            } finally {
                running.remove(job.id)
            }
        }
    }

    /** 取消排队中或进行中的任务（已生成的视角保留在试穿记录里） */
    fun cancel(jobId: String) {
        running.remove(jobId)?.cancel()
        _jobs.update { list -> list.filterNot { it.id == jobId } }
    }

    /** 移除已结束（失败）的任务，或关闭试穿页上的“完成”卡片 */
    fun dismiss(jobId: String) {
        if (isActive(jobId)) return
        _jobs.update { list -> list.filterNot { it.id == jobId } }
        _lastSucceeded.update { if (it?.id == jobId) null else it }
    }

    private fun replace(job: TryOnJob) = _jobs.update { list -> list.map { if (it.id == job.id) job else it } }

    private fun update(jobId: String, transform: (TryOnJob) -> TryOnJob) =
        _jobs.update { list -> list.map { if (it.id == jobId) transform(it) else it } }

    /** @param existingOutfitId 重试时写入的已有试穿记录 */
    private suspend fun run(
        jobId: String,
        modelId: String,
        garmentIds: List<String>,
        views: Set<TryOnView>,
        note: String,
        existingOutfitId: String?,
        poseId: String?,
    ) {
        val provider = ai.providerFor(AiTask.TRY_ON)
        val service = ai.tryOnService()
        val model = bodies.get(modelId) ?: throw IllegalStateException("模特不存在")
        val frontBase = model.frontImage?.takeIf { imageStore.exists(it) }
            ?: throw IllegalStateException("“${model.name}”还没有形象图，请先在模特页生成")

        val snapshot = taxonomy.current()
        // garmentIds 已按由内到外的顺序排列；同一位置叠穿多件时标上层次
        val items = numberLayers(garments.getMany(garmentIds).mapNotNull { it.toTryOnItem(snapshot) })
        if (items.isEmpty()) throw IllegalStateException("所选衣物没有照片，无法试穿")

        val limit = TryOnAiService.maxInputImages(provider)
        if (limit < 2) throw IllegalStateException("“${provider.model}”只支持一张参考图，无法用于试穿，请换用支持多图参考的模型")
        // 衣物参考图：只附带底图时可用 limit-1 张；再附带一张（正面结果或动作骨骼）时可用 limit-2 张
        val oneExtra = limit - 2 >= 1
        val refsAlone = references(items, limit - 1)
        val refsWithExtra = if (oneExtra) references(items, limit - 2) else refsAlone
        // 动作：各视角的骨骼图（侧面、背面需要骨骼带深度才能推算）；参考图放不下时只发送文字说明
        val pose = poses.guide(poseId)
        val skeletons: Map<TryOnView, ImagePayload> = if (pose != null && oneExtra) {
            withContext(Dispatchers.Default) {
                // 三个视角都准备好：只重试侧面/背面且骨骼没有深度时，要退回正面骨骼
                TryOnView.entries.mapNotNull { view ->
                    PoseViews.project(pose.skeleton, view)?.let { view to PoseRenderer.renderForAi(it, PoseViews.farJoints(view)) }
                }.toMap()
            }
        } else {
            emptyMap()
        }
        fun poseInput(skeleton: ImagePayload?, skeletonView: TryOnView) =
            pose?.let { TryOnAiService.PoseInput(skeleton, it.description, it.descriptionEn, skeletonView) }

        val generatedBy = "${provider.name} · ${provider.model}"
        val outfitName = items.joinToString(" + ") { it.name }.take(40)
        val saver = OutfitSaver(jobId, modelId, garmentIds, outfitName, note, generatedBy, existingOutfitId, pose?.id)
        val repairFaces = faces.enabled()
        // 试穿帽子、配饰时头部本身要变（帽檐、眼镜），不能把模特形象的脸原样贴回
        val keepHead = items.any { it.info.slot == TryOnSlot.HAT || it.info.slot == TryOnSlot.ACCESSORY }

        /**
         * 保存一个视角并写入试穿记录；再处理脸部（换成模特同一视角形象里的脸，对不上时按设置重画并匀化肤色）后替换
         * （被替换的原图由 [OutfitRepository] 删除），返回最终的图片
         */
        suspend fun save(view: TryOnView, image: GeneratedImage): String {
            val file = imageStore.saveGenerated(image.bytes)
            saver.attach(view, file)
            val portrait = model.image(view).takeUnless { keepHead }
            val fixed = faces.process(file, view, reference = frontBase, repair = repairFaces, portrait = portrait) ?: return file
            saver.attach(view, fixed)
            return fixed
        }

        // 只重试侧面/背面时，用已生成的正面作为参考
        var frontFile: String? = existingOutfitId
            ?.takeIf { TryOnView.FRONT !in views }
            ?.let { outfits.get(it)?.frontImage }
            ?.takeIf { imageStore.exists(it) }
        if (TryOnView.FRONT in views) {
            val ok = step(jobId, TryOnView.FRONT) {
                val base = imageStore.readForAi(frontBase, BASE_SIDE)
                val skeleton = skeletons[TryOnView.FRONT]
                val image = service.tryOn(
                    config = provider,
                    view = TryOnView.FRONT,
                    base = base,
                    baseView = TryOnView.FRONT,
                    garments = if (skeleton != null) refsWithExtra else refsAlone,
                    note = note,
                    pose = poseInput(skeleton, TryOnView.FRONT),
                )
                frontFile = save(TryOnView.FRONT, image)
            }
            if (!ok) {
                skipRemaining(jobId, "正面生成失败，已跳过")
                return
            }
        }
        val others = views - TryOnView.FRONT
        if (others.isEmpty()) return

        // 尽量缩短“生成结果再拿去生成”的链路，减少多轮编辑累积的伪影：
        // - 有动作：正面结果整张作为图1（人物、衣物、动作都以它为准；它的脸已换回模特形象的脸，不是多轮生成的脸）；
        // - 没有动作：正面结果只作为衣物细节参考，裁掉头部，脸只从模特形象来（试穿帽子、配饰时保留头部）；
        // - 侧面的图1 是生成结果或由正面生成的模特侧面形象时，参考图放得下就附带模特最初的正面形象，脸、发型、肤色以它为准。
        val front = frontFile
        val frontResult = if (pose != null && front != null) imageStore.readForAi(front, BASE_SIDE) else null
        val headCrop = if (pose == null && front != null && oneExtra && !keepHead) faces.belowHead(front) else null
        val detailReference = if (pose == null && front != null && oneExtra) imageStore.readForAi(front, BASE_SIDE, headCrop) else null
        val identity = if (TryOnView.SIDE in others) imageStore.readForAi(frontBase, BASE_SIDE) else null

        coroutineScope {
            others.sorted().map { view ->
                async {
                    step(jobId, view) {
                        val image = if (frontResult != null) {
                            // 有动作：以穿好衣物、摆好动作的正面结果为图1只转换视角，附带该视角的骨骼
                            val skeleton = skeletons[view]
                            val garments = if (skeleton != null) refsWithExtra else refsAlone
                            val used = 1 + (if (skeleton != null) 1 else 0) + garments.size
                            service.tryOn(
                                config = provider,
                                view = view,
                                base = frontResult,
                                baseView = TryOnView.FRONT,
                                garments = garments,
                                note = note,
                                pose = poseInput(skeleton, view),
                                baseIsResult = true,
                                identity = identity?.takeIf { view == TryOnView.SIDE && used < limit },
                            )
                        } else {
                            val own = model.image(view)?.takeIf { imageStore.exists(it) }
                            val base = imageStore.readForAi(own ?: frontBase, BASE_SIDE)
                            // 有动作但没有正面结果（只生成侧面/背面）：附带该视角的骨骼，没有深度时退回正面骨骼
                            val skeletonView = if (skeletons.containsKey(view)) view else TryOnView.FRONT
                            val skeleton = if (pose != null) skeletons[skeletonView] else null
                            val reference = detailReference.takeIf { skeleton == null }
                            val garments = if (reference != null || skeleton != null) refsWithExtra else refsAlone
                            val used = 1 + (if (skeleton != null) 1 else 0) + (if (reference != null) 1 else 0) + garments.size
                            service.tryOn(
                                config = provider,
                                view = view,
                                base = base,
                                baseView = if (own != null) view else TryOnView.FRONT,
                                garments = garments,
                                reference = reference,
                                note = note,
                                pose = poseInput(skeleton, skeletonView),
                                referenceHeadless = headCrop != null,
                                // 底图就是模特最初的正面形象时不重复附带
                                identity = identity?.takeIf { view == TryOnView.SIDE && own != null && used < limit },
                            )
                        }
                        save(view, image)
                    }
                }
            }.awaitAll()
        }
    }

    /** 参与试穿的一件衣物：封面照片、AI 识别的衣物位置、提示词中的描述 */
    private class Item(val name: String, val file: String, val bbox: NormalizedRect?, val info: ImagePrompts.GarmentInfo)

    /** 同一位置有多件时，按出现顺序标上由内到外的层次（第 1 层最贴身） */
    private fun numberLayers(items: List<Item>): List<Item> {
        val counts = items.groupingBy { it.info.slot }.eachCount()
        val seen = mutableMapOf<TryOnSlot, Int>()
        return items.map { item ->
            val slot = item.info.slot
            val layer = (seen[slot] ?: 0) + 1
            seen[slot] = layer
            Item(item.name, item.file, item.bbox, ImagePrompts.GarmentInfo(slot, item.info.description, layer, counts.getValue(slot)))
        }
    }

    private fun Garment.toTryOnItem(snapshot: TaxonomySnapshot): Item? {
        val cover = coverImage ?: return null
        val slot = TryOnResolver.resolveType(tryOn, snapshot.garmentTypeOf(categoryIds), tags).slot
        val details = snapshot.names(categoryIds) +
            listOf(TagDimension.COLOR, TagDimension.PATTERN, TagDimension.MATERIAL, TagDimension.CATEGORY).flatMap { tags[it] }
        val description = (listOf(displayName) + details).distinct().joinToString("，") +
            tags.description.trim().takeIf { it.isNotEmpty() }?.let { "。" + it.take(80) }.orEmpty()
        return Item(displayName, cover.fileName, tryOn.bbox, ImagePrompts.GarmentInfo(slot, description))
    }

    private suspend fun references(items: List<Item>, budget: Int): List<TryOnAiService.GarmentReference> =
        TryOnAiService.groupGarments(items.size, budget).map { group ->
            val members = group.map { items[it] }
            val image = if (members.size == 1) {
                imageStore.readGarmentForAi(members[0].file, members[0].bbox, GARMENT_SIDE)
            } else {
                imageStore.garmentCollageForAi(members.map { it.file to it.bbox }, BASE_SIDE)
            }
            TryOnAiService.GarmentReference(image, members.map { it.info })
        }

    /** 第一张图生成时创建搭配记录，之后把各视角的图写入同一条记录 */
    private inner class OutfitSaver(
        private val jobId: String,
        private val modelId: String,
        private val garmentIds: List<String>,
        private val name: String,
        private val note: String,
        private val generatedBy: String,
        existingId: String?,
        private val poseId: String?,
    ) {
        private var outfitId: String? = existingId

        suspend fun attach(view: TryOnView, file: String) {
            outfitLock.withLock { attachLocked(view, file) }
        }

        private suspend fun attachLocked(view: TryOnView, file: String) {
            // 已有记录被删除时重新创建
            val id = outfitId?.takeIf { outfits.get(it) != null }
            if (id == null) {
                val saved = outfits.save(
                    Outfit(
                        id = "",
                        name = name,
                        bodyProfileId = modelId,
                        garmentIds = garmentIds,
                        note = note,
                        generatedBy = generatedBy,
                        poseId = poseId,
                        createdAt = 0,
                        updatedAt = 0,
                    ).withImage(view, file),
                )
                outfitId = saved.id
                update(jobId) { it.copy(outfitId = saved.id) }
            } else {
                outfits.update(id) { it.withImage(view, file) }
            }
        }
    }

    private suspend fun step(jobId: String, view: TryOnView, block: suspend () -> Unit): Boolean {
        setState(jobId, view, StepState.Running)
        return try {
            block()
            setState(jobId, view, StepState.Done)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "try-on $view failed", e)
            setState(jobId, view, StepState.Failed(e.toUserMessage()))
            false
        }
    }

    private fun setState(jobId: String, view: TryOnView, state: StepState) = update(jobId) { it.copy(views = it.views + (view to state)) }

    private fun skipRemaining(jobId: String, reason: String) = update(jobId) { job ->
        job.copy(views = job.views.mapValues { (_, s) -> if (s.finished) s else StepState.Failed(reason) })
    }

    private companion object {
        const val TAG = "TryOnGenerator"
        const val BASE_SIDE = 1536
        const val GARMENT_SIDE = 1024
    }
}
