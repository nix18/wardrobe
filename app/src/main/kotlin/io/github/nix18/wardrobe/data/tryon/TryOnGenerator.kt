package io.github.nix18.wardrobe.data.tryon

import android.util.Log
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.domain.TryOnResolver
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.TagDimension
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
import javax.inject.Inject
import javax.inject.Singleton

/** 一次 AI 试穿的进度；[outfitId] 在第一张图生成后出现 */
data class TryOnJob(
    val modelId: String,
    val garmentIds: List<String>,
    override val views: Map<TryOnView, StepState>,
    val note: String = "",
    val outfitId: String? = null,
    override val error: String? = null,
    /** 选择的动作（内置动作或用户模板 id）；null 为默认姿势 */
    val poseId: String? = null,
) : ViewsProgress

/**
 * AI 试穿：把模特底图与衣物照片交给图像模型，生成正面、侧面、背面三张试穿图并保存为搭配。
 *
 * 生成顺序：先生成正面；侧面与背面并行生成，并把正面结果作为额外参考图，让三张图中的衣物细节保持一致。
 * 模特缺少某个视角的底图时，用正面底图并在提示词中要求模型转身。
 * 参考图数量超过模型上限时，把多出来的衣物拼成一张图。
 * 选择了动作时，正面把动作骨骼图作为第 2 张参考图；侧面与背面跟随正面结果的动作（没有正面结果时同样附带骨骼图）。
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
) {
    private val _job = MutableStateFlow<TryOnJob?>(null)
    val job: StateFlow<TryOnJob?> = _job.asStateFlow()
    private var running: Job? = null
    private val outfitLock = Mutex()

    val isRunning: Boolean get() = running?.isActive == true

    /** 开始生成；已有任务在运行时返回 false */
    fun start(modelId: String, garmentIds: List<String>, views: Set<TryOnView>, note: String, poseId: String? = null): Boolean {
        if (isRunning || garmentIds.isEmpty() || views.isEmpty()) return false
        val job = TryOnJob(modelId, garmentIds, views.sorted().associateWith { StepState.Pending }, note.trim(), poseId = poseId)
        launch(job, views)
        return true
    }

    /** 重试上一次任务中失败的视角，结果写入同一条试穿记录；没有可重试的视角或任务仍在运行时返回 false */
    fun retryFailed(): Boolean {
        val job = _job.value ?: return false
        if (isRunning) return false
        val views = job.retryableViews
        if (views.isEmpty()) return false
        launch(job.copy(error = null, views = job.views + views.associateWith { StepState.Pending }), views)
        return true
    }

    private fun launch(job: TryOnJob, views: Set<TryOnView>) {
        _job.value = job
        running = scope.launch {
            try {
                run(job.modelId, job.garmentIds, views, job.note, job.outfitId, job.poseId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.w(TAG, "try-on failed", e)
                _job.update { it?.copy(error = e.toUserMessage()) }
            }
        }
    }

    fun cancel() {
        running?.cancel()
        running = null
        _job.value = null
    }

    /** 关闭已结束任务的进度卡片 */
    fun dismiss() {
        if (!isRunning) _job.value = null
    }

    /** @param existingOutfitId 重试时写入的已有试穿记录 */
    private suspend fun run(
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
        val items = garments.getMany(garmentIds).mapNotNull { it.toTryOnItem(snapshot) }
        if (items.isEmpty()) throw IllegalStateException("所选衣物没有照片，无法试穿")

        val limit = TryOnAiService.maxInputImages(provider)
        if (limit < 2) throw IllegalStateException("“${provider.model}”只支持一张参考图，无法用于试穿，请换用支持多图参考的模型")
        // 动作骨骼图占一张参考图（至少还要给衣物留一张）；放不下时只发送动作的文字说明
        val pose = poses.guide(poseId)
        val skeleton = if (pose != null && limit >= 3) withContext(Dispatchers.Default) { PoseRenderer.renderForAi(pose.skeleton) } else null
        val frontRefs = references(items, limit - 1 - (if (skeleton != null) 1 else 0))
        // 侧面/背面还要附带正面结果，衣物可用的图片数少一张；不够时就不带正面结果
        val withReference = limit - 2 >= 1
        val otherRefs = if (withReference) references(items, limit - 2) else frontRefs
        // 有正面结果可参考时，侧面/背面直接跟随它的动作，不再发送骨骼图
        fun poseFor(reference: ImagePayload?) =
            pose?.let { TryOnAiService.PoseInput(if (reference == null) skeleton else null, it.description, it.descriptionEn) }

        val generatedBy = "${provider.name} · ${provider.model}"
        val outfitName = items.joinToString(" + ") { it.name }.take(40)
        val saver = OutfitSaver(modelId, garmentIds, outfitName, note, generatedBy, existingOutfitId, pose?.id)

        // 只重试侧面/背面时，用已生成的正面作为参考
        var frontResult: ImagePayload? = existingOutfitId
            ?.takeIf { TryOnView.FRONT !in views }
            ?.let { outfits.get(it)?.frontImage }
            ?.takeIf { imageStore.exists(it) }
            ?.let { imageStore.readForAi(it, BASE_SIDE) }
        if (TryOnView.FRONT in views) {
            val ok = step(TryOnView.FRONT) {
                val base = imageStore.readForAi(frontBase, BASE_SIDE)
                val image = service.tryOn(provider, TryOnView.FRONT, base, TryOnView.FRONT, frontRefs, null, note, poseFor(null))
                val file = imageStore.saveGenerated(image.bytes)
                saver.attach(TryOnView.FRONT, file)
                frontResult = imageStore.readForAi(file, BASE_SIDE)
            }
            if (!ok) {
                skipRemaining("正面生成失败，已跳过")
                return
            }
        }

        coroutineScope {
            (views - TryOnView.FRONT).sorted().map { view ->
                async {
                    step(view) {
                        val own = model.image(view)?.takeIf { imageStore.exists(it) }
                        val base = imageStore.readForAi(own ?: frontBase, BASE_SIDE)
                        val reference = frontResult.takeIf { withReference }
                        val image = service.tryOn(
                            config = provider,
                            view = view,
                            base = base,
                            baseView = if (own != null) view else TryOnView.FRONT,
                            garments = if (reference != null) otherRefs else frontRefs,
                            reference = reference,
                            note = note,
                            pose = poseFor(reference),
                        )
                        saver.attach(view, imageStore.saveGenerated(image.bytes))
                    }
                }
            }.awaitAll()
        }
    }

    /** 参与试穿的一件衣物：封面照片、AI 识别的衣物位置、提示词中的描述 */
    private class Item(val name: String, val file: String, val bbox: NormalizedRect?, val info: ImagePrompts.GarmentInfo)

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
                _job.update { it?.copy(outfitId = saved.id) }
            } else {
                outfits.update(id) { it.withImage(view, file) }
            }
        }
    }

    private suspend fun step(view: TryOnView, block: suspend () -> Unit): Boolean {
        setState(view, StepState.Running)
        return try {
            block()
            setState(view, StepState.Done)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "try-on $view failed", e)
            setState(view, StepState.Failed(e.toUserMessage()))
            false
        }
    }

    private fun setState(view: TryOnView, state: StepState) = _job.update { it?.copy(views = it.views + (view to state)) }

    private fun skipRemaining(reason: String) = _job.update { job ->
        job?.copy(views = job.views.mapValues { (_, s) -> if (s.finished) s else StepState.Failed(reason) })
    }

    private companion object {
        const val TAG = "TryOnGenerator"
        const val BASE_SIDE = 1536
        const val GARMENT_SIDE = 1024
    }
}
