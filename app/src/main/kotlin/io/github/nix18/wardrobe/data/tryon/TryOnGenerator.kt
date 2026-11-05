package io.github.nix18.wardrobe.data.tryon

import android.util.Log
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.data.background.BackgroundRepository
import io.github.nix18.wardrobe.data.background.BackgroundRenderer
import io.github.nix18.wardrobe.core.ai.image.ReferenceBudget
import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.domain.ModelSheet
import io.github.nix18.wardrobe.core.domain.PoseViews
import io.github.nix18.wardrobe.core.domain.TryOnResolver
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.LookOverride
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.PoseGuide
import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.core.model.WornGarment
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
    /** 穿上的衣物，按由内到外的顺序；照片里有几类衣物时可能只穿其中一类 */
    val worn: List<WornGarment>,
    override val views: Map<TryOnView, StepState>,
    val note: String = "",
    val outfitId: String? = null,
    override val error: String? = null,
    /** 选择的动作（内置动作或用户模板 id）；null 为默认姿势 */
    val poseId: String? = null,
    val backgroundId: String? = null,
    /** 列表中显示的名称（所选衣物） */
    val title: String = "",
    /** 这次试穿对模特外观（妆容、表情等）的临时调整；重试时沿用 */
    val look: LookOverride = LookOverride(),
    /** 几个视角并排画在一张图里一起生成（支持组图的服务总是一起生成，不看这一项）；重试时沿用 */
    val together: Boolean = false,
    /** 还在排队、没有开始 */
    val queued: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
) : ViewsProgress {
    /** 用到的衣物（去重） */
    val garmentIds: List<String> get() = worn.map { it.garmentId }.distinct()
}

/**
 * AI 试穿：把模特底图与衣物照片交给图像模型，生成正面、侧面、背面三张试穿图并保存为搭配。
 *
 * 各视角都从模特形象出发、互不依赖，每张试穿图只比模特形象多一代生成（不由正面结果转出侧面、背面，也不在生成后重画脸）。
 * 选了不止一个视角时，按服务的能力选择生成方式：
 * - 支持组图的服务（Seedream 4.0 / 4.5 / 5.0-lite）：一次请求返回一组图，各视角共享参考与约束，有利于保持一致，每张都是完整分辨率；
 * - 用户打开了“一张图同时生成”：各视角的底图并排拼成一张交给模型，画出同样排版的多视角试穿图后在本机切开，
 *   只调用一次，但画布按视角平分，每个视角的清晰度降低；切不开时这几个视角记为失败；
 * - 其他情况每个视角调用一次、并行生成。参考图没交代的穿法（内搭、外套敞开还是扣上、上衣下摆）在每个视角的提示词里写成一样的。
 * 一起生成要求每个视角都有自己的模特图，且试穿提示词带有 {{output}}（用户自定义的旧模板没有时分别生成）。
 * 分别生成时图1 是模特该视角的形象（缺少该视角时用正面，并在提示词中要求转身），之后依次是动作原图或骨骼、可选的空场景图、
 * 衣物，最后是模特的头肩特写（长相参考，背面看不到脸不附带）。
 * 参考图名额由 ReferenceBudget 统一计算，保留动作与场景；衣物放不下就本地拼图，最少输入仍超限则提示更换模型或取消选项，
 * 特写只在还有空位时附带（衣物不会为了它而拼图）。
 * 任务通过 [ImageTaskRunner] 与模特形象生成共用一个队列，依次执行；可以随时提交新任务、取消排队中的任务。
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
    private val backgrounds: BackgroundRepository,
    private val runner: ImageTaskRunner,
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
        worn: List<WornGarment>,
        views: Set<TryOnView>,
        note: String,
        poseId: String? = null,
        title: String = "",
        look: LookOverride = LookOverride(),
        together: Boolean = false,
        backgroundId: String? = null,
    ): String? {
        if (worn.isEmpty() || views.isEmpty()) return null
        val job = TryOnJob(
            id = Ids.newId(),
            modelId = modelId,
            worn = worn,
            views = views.sorted().associateWith { StepState.Pending },
            note = note.trim(),
            poseId = poseId,
            backgroundId = backgroundId,
            title = title,
            look = look,
            together = together,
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
                    run(job, views)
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

    /** [job] 的 outfitId 不为空时（重试）写入已有的试穿记录 */
    private suspend fun run(job: TryOnJob, views: Set<TryOnView>) {
        val provider = ai.providerFor(AiTask.TRY_ON)
        val service = ai.tryOnService()
        val model = bodies.get(job.modelId) ?: throw IllegalStateException("模特不存在")
        val frontBase = model.frontImage?.takeIf { imageStore.exists(it) }
            ?: throw IllegalStateException("“${model.name}”还没有形象图，请先在模特页生成")

        val snapshot = taxonomy.current()
        // 按由内到外的顺序；同一位置叠穿多件时标上层次。照片里有几类衣物时只取选中的那一类
        val byId = garments.getMany(job.garmentIds).associateBy { it.id }
        val selected = job.worn.flatMap { w ->
            val garment = byId[w.garmentId] ?: error("所选衣物已删除，请重新选择")
            val parts = TryOnResolver.resolveParts(garment.tryOn, snapshot.garmentTypesOf(garment.categoryIds), garment.tags)
            TryOnResolver.selectedParts(parts, w).map { part -> Triple(garment, part, WornGarment(garment.id, part.type, part.id)) }
        }.distinctBy { it.third.key }
        val items = numberLayers(selected.map { (garment, part, _) -> garment.toTryOnItem(snapshot, part) })
        if (items.isEmpty()) throw IllegalStateException("所选衣物没有照片，无法试穿")

        val limit = TryOnAiService.maxInputImages(provider)
        if (limit < 2) throw IllegalStateException("“${provider.model}”只支持一张参考图，无法用于试穿，请换用支持多图参考的模型")
        // 照片动作使用原图；内置/旧动作使用投影骨骼。输入名额不足时明确失败，不丢弃用户选择。
        val background = job.backgroundId?.let { id ->
            val template = backgrounds.get(id) ?: error("所选背景已删除，请重新选择背景")
            val image = if (template.isPreset) BackgroundRenderer.forAi(template) else {
                check(imageStore.exists(template.image)) { "背景图尚未下载或已丢失，请完成同步或重新导入" }
                imageStore.readForAi(template.image, 1280)
            }
            TryOnAiService.BackgroundInput(image, template.description)
        }
        val pose = poses.guide(job.poseId)
        check(job.poseId == null || pose != null) { "所选动作已删除，请重新选择动作" }
        val posePhoto = pose?.sourceImage?.let { source ->
            check(imageStore.exists(source)) { "动作原图尚未下载或已丢失，请完成同步或从原照片重新创建动作" }
            withContext(Dispatchers.Default) {
                PoseRenderer.photoGuideForAi(imageStore.readPoseForAi(source, pose.sourceMirrored), pose.skeleton)
            }
        }
        val projections: Map<TryOnView, Pair<PoseSkeleton, Set<PoseJoint>>> = if (pose != null && posePhoto == null) {
            withContext(Dispatchers.Default) {
                TryOnView.entries.mapNotNull { view -> PoseViews.project(pose.skeleton, view)?.let { view to (it to PoseViews.farJoints(view)) } }.toMap()
            }
        } else {
            emptyMap()
        }
        val look = model.look.with(job.look)
        val lookInput = TryOnAiService.LookInput(look, model.gender, changed = look != model.look)
        // 长相参考：设定图切出的头肩特写；旧模特没有特写时，底图不是正面形象的视角附带正面形象
        val head = model.headImage?.takeIf { imageStore.exists(it) }
        val headPayload = head?.let { imageStore.readForAi(it, HEAD_SIDE) }

        val generatedBy = "${provider.name} · ${provider.model}"
        val outfitName = items.joinToString(" + ") { it.name }.take(40)
        val parts = job.worn.filter { it.type != null }.groupBy({ it.garmentId }, { it.type!! })
        val saver = OutfitSaver(job.id, job.modelId, job.garmentIds, parts, outfitName, job.note, generatedBy, job.outfitId, pose?.id, job.backgroundId, selected.map { it.third })

        // 几个视角一起生成：每个视角都要有自己的模特图，提示词要支持（见类说明）
        val ordered = views.sorted()
        val own = ordered.associateWith { view -> model.image(view)?.takeIf { imageStore.exists(it) } }
        val together = when {
            ordered.size < 2 || own.values.any { it == null } || !service.supportsTogether(provider) -> null
            TryOnAiService.supportsImageSets(provider) -> ImagePrompts.Together.SET
            job.together -> ImagePrompts.Together.GRID
            else -> null
        }
        if (together != null) {
            val done = generateTogether(
                job, together, ordered, own.mapValues { it.value!! }, provider, service, items, pose, posePhoto, background, projections, lookInput, headPayload, saver,
            )
            if (done) return
        }

        val plan = ReferenceBudget.plan(limit, 1, posePhoto != null || projections.isNotEmpty(), background != null, items.distinctBy { it.file }.size, true)
            ?: error("当前模型无法同时参考模特、衣物、动作和背景。请取消动作或背景，或更换支持更多参考图的服务")
        val refs = references(items, plan.garmentImages)
        val skeletons = projections.mapValues { (_, p) -> PoseRenderer.renderForAi(p.first, p.second) }
        val frontPayload = if (head == null && views.any { it != TryOnView.FRONT }) imageStore.readForAi(frontBase, BASE_SIDE) else null
        coroutineScope {
            ordered.map { view ->
                async {
                    step(job.id, view) {
                        val ownImage = own[view]
                        val baseView = if (ownImage != null) view else TryOnView.FRONT
                        val base = if (ownImage == null && frontPayload != null) frontPayload else imageStore.readForAi(ownImage ?: frontBase, BASE_SIDE)
                        val skeletonView = if (skeletons.containsKey(view)) view else TryOnView.FRONT
                        val skeleton = skeletons[skeletonView]
                        val identity = when {
                            view == TryOnView.BACK || !plan.identity -> null
                            headPayload != null -> TryOnAiService.IdentityInput(headPayload, ImagePrompts.Identity.HEAD)
                            // 底图就是正面形象时不重复附带
                            frontPayload != null && ownImage != null && view != TryOnView.FRONT ->
                                TryOnAiService.IdentityInput(frontPayload, ImagePrompts.Identity.FRONT)
                            else -> null
                        }
                        val image = service.tryOn(
                            config = provider,
                            view = view,
                            base = base,
                            baseView = baseView,
                            garments = refs,
                            note = job.note,
                            pose = pose?.let { TryOnAiService.PoseInput(skeleton, it.promptText, it.promptTextEn, skeletonView, photo = posePhoto, backGuide = posePhoto != null) },
                            look = lookInput,
                            identity = identity,
                            background = background,
                        )
                        saver.attach(view, imageStore.saveGenerated(image.bytes))
                    }
                }
            }.awaitAll()
        }
    }

    /**
     * 几个视角一次生成，结果写入试穿记录。保留动作与场景，衣物按预算拼图，特写有空位时附带；最低输入数放不下时返回 false，
     * 由调用方改为分别生成。接口少返回了几张、拼图切不开时，对应的视角记为失败（可以重试）
     */
    private suspend fun generateTogether(
        job: TryOnJob,
        together: ImagePrompts.Together,
        views: List<TryOnView>,
        own: Map<TryOnView, String>,
        provider: AiProviderConfig,
        service: TryOnAiService,
        items: List<Item>,
        pose: PoseGuide?,
        posePhoto: ImagePayload?,
        background: TryOnAiService.BackgroundInput?,
        projections: Map<TryOnView, Pair<PoseSkeleton, Set<PoseJoint>>>,
        look: TryOnAiService.LookInput,
        headPayload: ImagePayload?,
        saver: OutfitSaver,
    ): Boolean {
        val limit = TryOnAiService.maxTogetherInputs(provider, together, views.size)
        val bases = if (together == ImagePrompts.Together.GRID) 1 else views.size
        // 组图需要动作原图或完整的各视角骨骼；旧二维模板退回独立生成以保留正面骨骼。
        val withSkeleton = pose != null && (posePhoto != null || views.all { it in projections })
        if (pose != null && !withSkeleton) return false
        val plan = ReferenceBudget.plan(limit, bases, withSkeleton, background != null, items.distinctBy { it.file }.size, headPayload != null) ?: return false
        views.forEach { setState(job.id, it, StepState.Running) }
        try {
            val baseImages = when (together) {
                ImagePrompts.Together.GRID -> listOf(imageStore.viewSheetForAi(views.map { own.getValue(it) }, BASE_SIDE))
                ImagePrompts.Together.SET -> views.map { imageStore.readForAi(own.getValue(it), BASE_SIDE) }
            }
            val refs = references(items, plan.garmentImages)
            val skeleton = if (withSkeleton && posePhoto == null) {
                withContext(Dispatchers.Default) { PoseRenderer.renderSheetForAi(views.map { projections.getValue(it) }) }
            } else {
                null
            }
            val identity = headPayload?.takeIf { views.any { it != TryOnView.BACK } && plan.identity }
                ?.let { TryOnAiService.IdentityInput(it, ImagePrompts.Identity.HEAD) }
            val images = service.tryOnTogether(
                config = provider,
                together = together,
                views = views,
                bases = baseImages,
                garments = refs,
                note = job.note,
                pose = pose?.let { TryOnAiService.PoseInput(skeleton, it.promptText, it.promptTextEn, photo = posePhoto, backGuide = posePhoto != null) },
                look = look,
                identity = identity,
                background = background,
            )
            when (together) {
                ImagePrompts.Together.GRID -> {
                    val panels = ModelSheet.splitViews(imageStore.decodeSheet(images.first().bytes), views.size, preserveScene = background != null)
                        ?: throw IllegalStateException("多视角试穿图里的人物挨得太近，切不开，请重试或关闭“一张图同时生成”")
                    views.zip(panels).forEach { (view, panel) ->
                        saver.attach(view, imageStore.saveGenerated(panel))
                        setState(job.id, view, StepState.Done)
                    }
                }
                ImagePrompts.Together.SET -> views.forEachIndexed { i, view ->
                    val image = images.getOrNull(i)
                    if (image != null) {
                        saver.attach(view, imageStore.saveGenerated(image.bytes))
                        setState(job.id, view, StepState.Done)
                    } else {
                        setState(job.id, view, StepState.Failed("这一组只返回了 ${images.size} 张图，请重试"))
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "try-on $views together failed", e)
            views.forEach { setState(job.id, it, StepState.Failed(e.toUserMessage())) }
        }
        return true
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
            Item(item.name, item.file, item.bbox, ImagePrompts.GarmentInfo(slot, item.info.description, layer, if (slot == TryOnSlot.ACCESSORY) 1 else counts.getValue(slot), item.info.sourceBox))
        }
    }

    /** 具体单品使用自己的来源照片、范围和细节；旧记录没有逐件信息时兼容主体标签。 */
    private fun Garment.toTryOnItem(snapshot: TaxonomySnapshot, part: TryOnPart): Item {
        val source = imageFor(part) ?: error("“${part.name.ifBlank { displayName }}”的来源照片已移除，请重新选择取图范围")
        val name = part.name.ifBlank { displayName }
        val details = if (tryOn.detected.isEmpty()) {
            (snapshot.names(categoryIds) + listOf(TagDimension.COLOR, TagDimension.PATTERN, TagDimension.MATERIAL)
                .flatMap { tags[it] } + tags.description).filter { it.isNotBlank() }.distinct().joinToString("，")
        } else part.description.ifBlank { if (tryOn.detected.size == 1) tags.description else "" }
        val description = listOf(name, details).filter { it.isNotBlank() }.joinToString("；") +
            "（只取标注的这一件；裁剪中的其他衣物由各自的清单条目决定）"
        return Item(name, source.fileName, part.bbox, ImagePrompts.GarmentInfo(part.type.slot, description, sourceBox = part.bbox))
    }

    private suspend fun references(items: List<Item>, budget: Int): List<TryOnAiService.GarmentReference> {
        val sources = items.groupBy { it.file }.values.toList()
        // 同源叠穿保留完整照片与相互遮挡关系。只选一件才裁剪，不让重叠裁剪被误读为备选服装。
        if (sources.size <= budget) return sources.map { members ->
            val shared = members.size > 1
            val image = imageStore.readGarmentForAi(members.first().file, if (shared) null else members.first().bbox, GARMENT_SIDE)
            TryOnAiService.GarmentReference(image, members.map { it.info }, sharedPhoto = shared)
        }
        return TryOnAiService.groupGarments(items.size, budget).map { group ->
            val members = group.map { items[it] }
            val image = if (members.size == 1) imageStore.readGarmentForAi(members[0].file, members[0].bbox, GARMENT_SIDE)
            else imageStore.garmentCollageForAi(members.map { it.file to it.bbox }, BASE_SIDE)
            TryOnAiService.GarmentReference(image, members.map { it.info })
        }
    }

    private inner class OutfitSaver(
        private val jobId: String,
        private val modelId: String,
        private val garmentIds: List<String>,
        private val garmentParts: Map<String, List<GarmentType>>,
        private val name: String,
        private val note: String,
        private val generatedBy: String,
        existingId: String?,
        private val poseId: String?,
        private val backgroundId: String?,
        private val garmentSelection: List<WornGarment>,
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
                        garmentParts = garmentParts,
                        garmentSelection = garmentSelection,
                        note = note,
                        generatedBy = generatedBy,
                        poseId = poseId,
                        backgroundId = backgroundId,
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

        /** 头肩特写的最长边：脸占画面大部分，1024 足够看清五官 */
        const val HEAD_SIDE = 1024
    }
}
