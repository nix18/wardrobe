package io.github.nix18.wardrobe.data.tryon

import android.net.Uri
import android.util.Log
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.tasks.ImageTaskRunner
import io.github.nix18.wardrobe.di.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/** 一个模特的形象生成进度 */
data class ModelJob(
    val id: String,
    val modelId: String,
    override val views: Map<TryOnView, StepState>,
    override val error: String? = null,
    /** 还在排队、没有开始 */
    val queued: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
) : ViewsProgress

/**
 * 生成模特的三视图底图：
 * - 正面：有用户照片时按“照片预处理”任务把照片处理成干净的全身照，否则按身材与外貌描述文生图；
 * - 侧面、背面：以正面为参考图生成，保证是同一个人、同一套基础衣着；开启脸部修复时侧面再以正面为准修复脸部。
 *
 * 任务在应用级协程中运行，离开页面不会中断（生图按次计费，中途取消会浪费已发出的请求）；
 * 与试穿共用 [ImageTaskRunner] 的队列依次执行。全部成功的任务结束后移出列表，失败的保留以便重试。
 */
@Singleton
class ModelImageGenerator @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val ai: AiService,
    private val bodies: BodyProfileRepository,
    private val imageStore: ImageStore,
    private val runner: ImageTaskRunner,
    private val faces: FaceRepairer,
) {
    private val _jobs = MutableStateFlow<Map<String, ModelJob>>(emptyMap())
    val jobs: StateFlow<Map<String, ModelJob>> = _jobs.asStateFlow()
    private val running = ConcurrentHashMap<String, Job>()

    fun isRunning(modelId: String): Boolean = running[modelId]?.isActive == true

    /** 生成指定视角（默认全部）。包含正面时会先生成正面，侧面与背面基于新的正面生成 */
    fun generate(modelId: String, views: Set<TryOnView> = TryOnView.entries.toSet(), note: String = ""): Boolean =
        launch(modelId, views) { run(modelId, views, note) }

    /**
     * 用照片创建形象：照片保存为原始照片；[cleanup] 为 true 时由 AI 预处理成干净的正面全身照，
     * 否则直接作为正面底图。随后生成侧面与背面。
     */
    fun generateFromPhoto(modelId: String, photo: Uri, cleanup: Boolean, note: String = ""): Boolean {
        val views = if (cleanup) TryOnView.entries.toSet() else setOf(TryOnView.SIDE, TryOnView.BACK)
        return launch(
            modelId,
            views,
            // 排队前先保存照片：相册授予的读取权限可能在排队期间失效
            prepare = {
                val stored = imageStore.import(photo)
                bodies.update(modelId) { p ->
                    if (cleanup) p.copy(sourceImage = stored.fileName) else p.copy(sourceImage = stored.fileName, frontImage = stored.fileName)
                } ?: throw IllegalStateException("模特不存在")
            },
        ) { run(modelId, views, note) }
    }

    /** 重试上一次生成中失败的视角；没有可重试的视角或仍在生成时返回 false */
    fun retryFailed(modelId: String, note: String = ""): Boolean {
        val views = _jobs.value[modelId]?.retryableViews.orEmpty()
        return views.isNotEmpty() && generate(modelId, views, note)
    }

    /** 直接用照片作为某个视角的底图（不经过 AI） */
    suspend fun setViewPhoto(modelId: String, view: TryOnView, photo: Uri) {
        val stored = imageStore.import(photo)
        bodies.update(modelId) { it.withImage(view, stored.fileName) }
    }

    suspend fun clearView(modelId: String, view: TryOnView) {
        bodies.update(modelId) { it.withImage(view, null) }
    }

    fun cancel(modelId: String) {
        running.remove(modelId)?.cancel()
        _jobs.update { it - modelId }
    }

    /** 关闭已结束任务的进度提示 */
    fun dismiss(modelId: String) {
        if (!isRunning(modelId)) _jobs.update { it - modelId }
    }

    private fun launch(
        modelId: String,
        views: Set<TryOnView>,
        prepare: suspend () -> Unit = {},
        block: suspend () -> Unit,
    ): Boolean {
        if (isRunning(modelId)) return false
        val job = ModelJob(Ids.newId(), modelId, views.sorted().associateWith { StepState.Pending })
        _jobs.update { it + (modelId to job) }
        running[modelId] = scope.launch {
            try {
                prepare()
                runner.run(job.id, onStart = { update(modelId) { it.copy(queued = false) } }) { block() }
                // 全部成功的任务不保留
                val finished = _jobs.value[modelId]
                if (finished?.id == job.id && finished.failedCount == 0 && finished.error == null) _jobs.update { it - modelId }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.w(TAG, "model generation failed", e)
                update(modelId) { it.copy(error = e.toUserMessage(), queued = false) }
            } finally {
                running.remove(modelId)
            }
        }
        return true
    }

    private fun update(modelId: String, transform: (ModelJob) -> ModelJob) = _jobs.update { jobs ->
        jobs[modelId]?.let { jobs + (modelId to transform(it)) } ?: jobs
    }

    private suspend fun run(modelId: String, views: Set<TryOnView>, note: String) {
        if (TryOnView.FRONT in views) {
            val ok = step(modelId, TryOnView.FRONT) {
                val profile = bodies.get(modelId) ?: throw IllegalStateException("模特不存在")
                val service = ai.tryOnService()
                val source = profile.sourceImage
                val image = if (source != null && imageStore.exists(source)) {
                    service.cleanupPhoto(ai.providerFor(AiTask.MODEL_CLEANUP), imageStore.readForAi(source, BASE_SIDE), profile, note)
                } else {
                    service.createModel(ai.providerFor(AiTask.MODEL_CREATE), profile, note)
                }
                val file = imageStore.saveGenerated(image.bytes)
                bodies.update(modelId) { it.copy(frontImage = file) }
                // 正面形象是之后所有生成的长相参考：先匀化肤色（没有更早的形象可照着重画），被替换的原图随之删除
                val even = faces.process(file, TryOnView.FRONT, reference = null, repair = false)
                if (even != null) bodies.update(modelId) { it.copy(frontImage = even) }
            }
            if (!ok) {
                skipRemaining(modelId, "正面生成失败，已跳过")
                return
            }
        }
        val others = views - TryOnView.FRONT
        if (others.isEmpty()) return
        val front = bodies.get(modelId)?.frontImage
        if (front == null) {
            skipRemaining(modelId, "缺少正面形象，请先生成正面")
            return
        }
        val provider = ai.providerFor(AiTask.MODEL_VIEWS)
        val service = ai.tryOnService()
        val frontPayload = imageStore.readForAi(front, BASE_SIDE)
        val repairFaces = faces.enabled()
        coroutineScope {
            others.sorted().map { view ->
                async {
                    step(modelId, view) {
                        val image = service.modelView(provider, frontPayload, view, note)
                        val file = imageStore.saveGenerated(image.bytes)
                        bodies.update(modelId) { it.withImage(view, file) }
                        // 侧面看得到脸：开启脸部修复时以正面形象为准重画，再匀化肤色，被替换的原图随之删除
                        val fixed = faces.process(file, view, reference = front, repair = repairFaces)
                        if (fixed != null) bodies.update(modelId) { it.withImage(view, fixed) }
                    }
                }
            }.awaitAll()
        }
    }

    /** 执行一个视角；失败只记录在该视角上，返回是否成功 */
    private suspend fun step(modelId: String, view: TryOnView, block: suspend () -> Unit): Boolean {
        setState(modelId, view, StepState.Running)
        return try {
            block()
            setState(modelId, view, StepState.Done)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "generate $view failed", e)
            setState(modelId, view, StepState.Failed(e.toUserMessage()))
            false
        }
    }

    private fun setState(modelId: String, view: TryOnView, state: StepState) = _jobs.update { jobs ->
        val job = jobs[modelId] ?: return@update jobs
        jobs + (modelId to job.copy(views = job.views + (view to state)))
    }

    private fun skipRemaining(modelId: String, reason: String) = _jobs.update { jobs ->
        val job = jobs[modelId] ?: return@update jobs
        jobs + (modelId to job.copy(views = job.views.mapValues { (_, s) -> if (s.finished) s else StepState.Failed(reason) }))
    }

    private companion object {
        const val TAG = "ModelImageGenerator"

        /** 发送给模型的底图最长边 */
        const val BASE_SIDE = 1536
    }
}
