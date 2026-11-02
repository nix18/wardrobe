package io.github.nix18.wardrobe.data.tryon

import android.util.Log
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.domain.FaceRepair
import io.github.nix18.wardrobe.core.domain.FaceTone
import io.github.nix18.wardrobe.core.domain.FaceTransplant
import io.github.nix18.wardrobe.core.domain.ReferenceCleaner
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.pose.PoseDetector
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 在生成的图片中处理脸部（贴回见 [FaceTransplant]，几何与混合见 [FaceRepair]，肤色匀化见 [FaceTone]）：
 * - [process]：图像模型每次编辑都整图重画，多轮生成的伪影与色块集中在脸上。正面、侧面图保存后，用本机姿态检测（ML Kit，离线）找到头部：
 *   1. 有模特同一视角的形象时，把形象里的脸按像素贴回（不调用模型），脸永远是模特形象本身，不随生成轮数累积伪影；
 *   2. 贴不上（转了头、换了表情、套用动作后低头探头使脸的轮廓与脖子对不上、戴帽子或配饰、没有该视角的形象）时，开启脸部修复则让图像模型照着模特最初的形象只重画脸，
 *      对齐、匀色后贴回；再匀化脸部肤色（本机计算）。
 *   处理结果另存为新图片；
 * - [belowHead]：正面试穿结果只作为衣物细节参考时裁掉头部，脸不再从上一轮的生成结果传下去。
 * 背面、没有检测到脸时不处理，原图保持不变；重画失败或模型改了构图时不贴回重画的脸，只匀化肤色。
 */
@Singleton
class FaceRepairer @Inject constructor(
    private val ai: AiService,
    private val imageStore: ImageStore,
    private val poses: PoseDetector,
    private val settings: SettingsRepository,
) {
    /** 头部位置缓存（文件名 → 头部，没有检测到时为 [NONE]）：模特形象会被反复用作参考 */
    private val heads = ConcurrentHashMap<String, FaceRepair.Head>()

    /** 设置中是否开启了脸部修复 */
    suspend fun enabled(): Boolean = settings.current().faceRepair

    /**
     * 处理 [file]（已保存的 AI 生成图片，视角为 [view]）中的脸：
     * 1. [portrait]（模特同一视角的形象）不为空时，把形象里的脸贴回（见 [FaceTransplant]），成功即返回，不再做后面两步；
     * 2. [repair] 为 true 时让图像模型照着 [reference]（模特最初的正面形象）只重画脸，对齐、匀色后贴回；
     * 3. 匀化脸部肤色（见 [FaceTone]）：下半张脸偏黄发灰、偏暗的色块（嘴角外侧、下颌、下巴边缘）调回两颊的肤色与亮度。
     * 返回处理后的新图片；背面、没有检测到脸或没有任何改动时返回 null（调用方保留原图）。
     * 重画失败只记录日志，仍然匀化肤色；其他失败也只记录日志，不影响生成结果。
     */
    suspend fun process(file: String, view: TryOnView, reference: String?, repair: Boolean, portrait: String? = null): String? {
        if (view == TryOnView.BACK) return null
        return try {
            processOrNull(file, view, reference?.takeIf { repair && imageStore.exists(it) }, portrait?.takeIf { imageStore.exists(it) })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // 包括内存不足：脸部处理只是锦上添花，失败时保留原图
            Log.w(TAG, "脸部处理失败，保留原图：$file", e)
            null
        }
    }

    private suspend fun processOrNull(file: String, view: TryOnView, reference: String?, portrait: String?): String? {
        val image = imageStore.loadPixels(file)
        val head = locate(file, image)
        if (head == null) {
            Log.i(TAG, "没有检测到脸，跳过脸部处理：$file")
            return null
        }
        if (portrait != null) {
            transplanted(image, head, portrait)?.let {
                Log.i(TAG, "已用模特形象的脸替换：$file")
                return imageStore.saveGenerated(it)
            }
            Log.i(TAG, "模特形象的脸与生成结果对不上（转头、表情或构图变了），改为重画或匀色：$file")
        }
        val repaired = reference?.let {
            try {
                repaired(image, head, view, it).also { r -> if (r == null) Log.i(TAG, "重画的脸与原图对不上（构图或角度变了），只匀化肤色：$file") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "脸部重画失败，只匀化肤色：$file", e)
                null
            }
        } ?: image
        val result = withContext(Dispatchers.Default) { FaceTone.even(repaired, head, frontal = view == TryOnView.FRONT) }
        if (result.pixels.contentEquals(image.pixels)) return null
        return imageStore.saveGenerated(result)
    }

    /** 把 [portrait]（模特形象）里的脸贴到 [image] 的 [head] 处；形象里找不到脸或对不上时返回 null */
    private suspend fun transplanted(image: ReferenceCleaner.Image, head: FaceRepair.Head, portrait: String): ReferenceCleaner.Image? {
        val source = imageStore.loadPixels(portrait)
        val sourceHead = locate(portrait, source) ?: return null
        return withContext(Dispatchers.Default) { FaceTransplant.transplant(image, head, source, sourceHead) }
    }

    /** 让图像模型照着 [reference] 重画 [image] 中的脸并贴回；对不上时返回 null */
    private suspend fun repaired(image: ReferenceCleaner.Image, head: FaceRepair.Head, view: TryOnView, reference: String): ReferenceCleaner.Image? {
        val box = FaceRepair.repairBox(head, image.width, image.height)
        val closeUp = withContext(Dispatchers.Default) { ReferenceCleaner.resize(FaceRepair.crop(image, box), CLOSE_UP, CLOSE_UP) }
        val generated = ai.tryOnService().repairFace(
            config = ai.providerFor(AiTask.FACE_FIX),
            head = imageStore.payloadForAi(closeUp),
            reference = referenceCloseUp(reference),
            view = view,
        )
        val patch = imageStore.decodeGenerated(generated.bytes, CLOSE_UP)
        return withContext(Dispatchers.Default) { FaceRepair.blend(image, patch, box, FaceRepair.faceEllipse(head)) }
    }

    /**
     * [file] 中去掉头部后的区域（归一化坐标）；没有检测到头部时返回 null（发送整张图）。
     */
    suspend fun belowHead(file: String): NormalizedRect? = try {
        val image = imageStore.loadPixels(file, DETECT_SIDE)
        locate(file, image)?.let { FaceRepair.belowHead(it, image.height) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Log.w(TAG, "定位头部失败：$file", e)
        null
    }

    /** 模特最初形象的头部特写；检测不到脸时发送整张图（仍能确认长相） */
    private suspend fun referenceCloseUp(reference: String): ImagePayload {
        val image = imageStore.loadPixels(reference)
        val head = locate(reference, image)
        val crop = head?.let { FaceRepair.crop(image, FaceRepair.repairBox(it, image.width, image.height)) } ?: image
        return imageStore.payloadForAi(withContext(Dispatchers.Default) { ReferenceCleaner.resize(crop, CLOSE_UP) })
    }

    /** 在 [image]（[file] 的像素）中定位头部，坐标对应 [image]；检测用缩小到 [DETECT_SIDE] 的副本 */
    private suspend fun locate(file: String, image: ReferenceCleaner.Image): FaceRepair.Head? {
        val cached = heads[file]
        val head = if (cached != null) {
            cached
        } else {
            val small = withContext(Dispatchers.Default) { ReferenceCleaner.resize(image, DETECT_SIDE) }
            val bitmap = imageStore.bitmapOf(small)
            val landmarks = try {
                poses.landmarks(bitmap)
            } finally {
                bitmap.recycle()
            }
            // 缓存的坐标以图片宽度为 1 计量，与解码尺寸无关
            val found = FaceRepair.locate(landmarks)?.scaled(1f / small.width) ?: NONE
            // 图片保存后不再修改（编辑结果另存为新文件），按文件名缓存即可；只留最近用到的一些
            if (heads.size >= MAX_CACHED) heads.clear()
            heads[file] = found
            found
        }
        return head.takeIf { it !== NONE }?.scaled(image.width.toFloat())
    }

    private companion object {
        const val TAG = "FaceRepairer"

        /** 检测头部用的尺寸：足够准确，又不会太慢 */
        const val DETECT_SIDE = 1280

        /** 发给模型的头部特写边长，也是模型结果清理后的尺寸 */
        const val CLOSE_UP = 1024

        /** 缓存中“没有检测到脸”的占位 */
        val NONE = FaceRepair.Head(0f, 0f, 0f, 0f)

        const val MAX_CACHED = 32
    }
}
