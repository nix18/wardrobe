package io.github.nix18.wardrobe.data.tryon

import android.net.Uri
import android.util.Log
import io.github.nix18.wardrobe.core.domain.ModelSheet
import io.github.nix18.wardrobe.core.domain.ReferenceCleaner
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.pose.PoseDetector
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.tasks.ImageTaskRunner
import io.github.nix18.wardrobe.di.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
 * 生成模特形象：调用一次图像模型画出设定图（头肩特写 + 正面、侧面、背面全身，见 [ModelSheet]），本机切成四张保存。
 * 四张图出自同一次生成，天然是同一个人、同一身衣服，每张都只经过一代生成；头肩特写之后作为试穿的长相参考。
 * - 有用户照片时按“照片生成模特”任务从照片画设定图，否则按身材、外貌与外观选项文生图；
 * - 用照片作为正面（不经 AI 处理）时，设定图只取侧面与背面，正面保留照片，也不保存特写（长相以照片为准）；
 * - 模型没有按四列画（例如只能输出与输入同比例的图像编辑模型）时，竖版结果当作正面保存，侧面、背面留空，试穿时由模型自行转身。
 *
 * 任务在应用级协程中运行，离开页面不会中断（生图按次计费，中途取消会浪费已发出的请求）；
 * 与试穿共用 [ImageTaskRunner] 的队列依次执行。成功的任务结束后移出列表，失败的保留以便重试（重试即整体重新生成）。
 */
@Singleton
class ModelImageGenerator @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val ai: AiService,
    private val bodies: BodyProfileRepository,
    private val imageStore: ImageStore,
    private val runner: ImageTaskRunner,
    private val poses: PoseDetector,
) {
    private val _jobs = MutableStateFlow<Map<String, ModelJob>>(emptyMap())
    val jobs: StateFlow<Map<String, ModelJob>> = _jobs.asStateFlow()
    private val running = ConcurrentHashMap<String, Job>()

    fun isRunning(modelId: String): Boolean = running[modelId]?.isActive == true

    /** 生成全部视角；用照片作为正面的模特只重新生成侧面与背面 */
    fun generate(modelId: String, note: String = ""): Boolean = launch(modelId) { run(modelId, note) }

    /**
     * 用照片创建形象：照片保存为原始照片；[cleanup] 为 true 时由 AI 从照片画出整套形象，
     * 否则照片直接作为正面，AI 只画侧面与背面。
     */
    fun generateFromPhoto(modelId: String, photo: Uri, cleanup: Boolean, note: String = ""): Boolean = launch(
        modelId,
        // 排队前先保存照片：相册授予的读取权限可能在排队期间失效
        prepare = {
            val stored = imageStore.import(photo)
            bodies.update(modelId) { p ->
                if (cleanup) {
                    p.copy(sourceImage = stored.fileName)
                } else {
                    p.copy(sourceImage = stored.fileName, frontImage = stored.fileName, headImage = null)
                }
            } ?: throw IllegalStateException("模特不存在")
        },
    ) { run(modelId, note) }

    /** 重新生成上一次失败的形象；没有失败的任务或仍在生成时返回 false */
    fun retryFailed(modelId: String, note: String = ""): Boolean {
        if (_jobs.value[modelId]?.retryableViews.isNullOrEmpty()) return false
        return generate(modelId, note)
    }

    /** 直接用照片作为某个视角的底图（不经过 AI）；换了正面时特写不再是同一个人，一并清除 */
    suspend fun setViewPhoto(modelId: String, view: TryOnView, photo: Uri) {
        val stored = imageStore.import(photo)
        bodies.update(modelId) { it.withImage(view, stored.fileName).withoutHeadIf(view) }
    }

    suspend fun clearView(modelId: String, view: TryOnView) {
        bodies.update(modelId) { it.withImage(view, null).withoutHeadIf(view) }
    }

    private fun BodyProfile.withoutHeadIf(view: TryOnView) =
        if (view == TryOnView.FRONT) copy(headImage = null) else this

    fun cancel(modelId: String) {
        running.remove(modelId)?.cancel()
        _jobs.update { it - modelId }
    }

    /** 关闭已结束任务的进度提示 */
    fun dismiss(modelId: String) {
        if (!isRunning(modelId)) _jobs.update { it - modelId }
    }

    private fun launch(modelId: String, prepare: suspend () -> Unit = {}, block: suspend () -> Unit): Boolean {
        if (isRunning(modelId)) return false
        val job = ModelJob(Ids.newId(), modelId, TryOnView.entries.associateWith { StepState.Pending })
        _jobs.update { it + (modelId to job) }
        running[modelId] = scope.launch {
            try {
                prepare()
                runner.run(job.id, onStart = { update(modelId) { it.copy(queued = false) } }) { block() }
                // 成功的任务不保留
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

    /** 一次调用生成全部视角：四个视角同时开始、同时结束 */
    private suspend fun run(modelId: String, note: String) {
        setAll(modelId, StepState.Running)
        try {
            val profile = bodies.get(modelId) ?: throw IllegalStateException("模特不存在")
            val service = ai.tryOnService()
            val source = profile.sourceImage?.takeIf { imageStore.exists(it) }
            // 照片直接作为正面：设定图只取侧面与背面
            val keepFront = source != null && profile.frontImage == source
            val sheet = if (source != null) {
                service.cleanupSheet(ai.providerFor(AiTask.MODEL_CLEANUP), imageStore.readForAi(source, PHOTO_SIDE), profile, note)
            } else {
                service.createSheet(ai.providerFor(AiTask.MODEL_CREATE), profile, note)
            }
            val image = imageStore.decodeSheet(sheet.bytes)
            val split = withContext(Dispatchers.Default) { ModelSheet.split(image) }
            if (split == null) {
                saveSingle(modelId, image, keepFront)
                return
            }
            if (split.evenly) Log.i(TAG, "设定图没有明显的空隙，按四等分切开")
            val side = imageStore.saveGenerated(facingLeft(split.side))
            val back = imageStore.saveGenerated(split.back)
            if (keepFront) {
                bodies.update(modelId) { it.copy(sideImage = side, backImage = back, headImage = null) }
            } else {
                val head = imageStore.saveGenerated(split.head)
                val front = imageStore.saveGenerated(split.front)
                bodies.update(modelId) { it.copy(headImage = head, frontImage = front, sideImage = side, backImage = back) }
            }
            setAll(modelId, StepState.Done)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "generate model sheet failed", e)
            setAll(modelId, StepState.Failed(e.toUserMessage()))
        }
    }

    /**
     * 结果不是四列设定图：竖版的当作正面保存（侧面、背面留空，试穿时由模型自行转身），横版的说明切分失败。
     * 用照片作为正面时没有可用的结果。
     */
    private suspend fun saveSingle(modelId: String, image: ReferenceCleaner.Image, keepFront: Boolean) {
        if (keepFront || image.width > image.height) {
            Log.w(TAG, "设定图无法切分：${image.width}x${image.height}")
            setAll(modelId, StepState.Failed(SPLIT_FAILED))
            return
        }
        Log.i(TAG, "模型返回了单张竖版图，作为正面形象保存")
        val file = imageStore.saveGenerated(image)
        bodies.update(modelId) { it.copy(frontImage = file, sideImage = null, backImage = null, headImage = null) }
        setState(modelId, TryOnView.FRONT, StepState.Done)
        setState(modelId, TryOnView.SIDE, StepState.Failed(SINGLE_VIEW))
        setState(modelId, TryOnView.BACK, StepState.Failed(SINGLE_VIEW))
    }

    /** 侧面约定面朝画面左侧；模型画反时翻转（检测不出朝向时保持原样） */
    private suspend fun facingLeft(side: ReferenceCleaner.Image): ReferenceCleaner.Image {
        val bitmap = imageStore.bitmapOf(side)
        val facesRight = try {
            ModelSheet.facesRight(poses.landmarks(bitmap))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "侧面朝向检测失败，保持原样", e)
            null
        } finally {
            bitmap.recycle()
        }
        if (facesRight != true) return side
        Log.i(TAG, "侧面画成了面朝右，翻转")
        return withContext(Dispatchers.Default) { ModelSheet.mirror(side) }
    }

    private fun setAll(modelId: String, state: StepState) = _jobs.update { jobs ->
        val job = jobs[modelId] ?: return@update jobs
        jobs + (modelId to job.copy(views = job.views.mapValues { state }))
    }

    private fun setState(modelId: String, view: TryOnView, state: StepState) = _jobs.update { jobs ->
        val job = jobs[modelId] ?: return@update jobs
        jobs + (modelId to job.copy(views = job.views + (view to state)))
    }

    private companion object {
        const val TAG = "ModelImageGenerator"

        /** 发送给模型的照片最长边 */
        const val PHOTO_SIDE = 1536

        const val SPLIT_FAILED = "模型没有按四个视角并排生成，无法切分，请重试或换用其他图像模型"
        const val SINGLE_VIEW = "当前图像模型只生成了正面，可上传照片作为该视角"
    }
}
