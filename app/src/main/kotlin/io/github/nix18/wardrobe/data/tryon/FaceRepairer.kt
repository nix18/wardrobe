package io.github.nix18.wardrobe.data.tryon

import android.util.Log
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.domain.FaceRepair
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
 * 在生成的图片中处理脸部（几何与混合见 [FaceRepair]）：
 * - [repair]：多轮编辑的伪影集中在脸上。正面、侧面图保存后，用本机姿态检测（ML Kit，离线）找到头部，
 *   把头部特写与模特最初形象的头部特写交给图像模型只重画脸，对齐、匀色后只把脸部贴回原图，另存为新图片；
 * - [belowHead]：正面试穿结果只作为衣物细节参考时裁掉头部，脸不再从上一轮的生成结果传下去。
 * 背面、没有检测到脸、模型改了构图或调用失败时都不处理，原图保持不变。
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
     * 修复 [file]（已保存的 AI 生成图片，视角为 [view]）中的脸，脸以 [reference]（模特最初的正面形象）为准。
     * 返回修复后的新图片；背面、没有检测到脸、对齐失败或调用失败时返回 null（只记录日志，不影响生成结果）。
     */
    suspend fun repair(file: String, view: TryOnView, reference: String): String? {
        if (view == TryOnView.BACK || !imageStore.exists(reference)) return null
        return try {
            repairOrNull(file, view, reference)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // 包括内存不足：修复只是锦上添花，失败时保留原图
            Log.w(TAG, "脸部修复失败，保留原图：$file", e)
            null
        }
    }

    private suspend fun repairOrNull(file: String, view: TryOnView, reference: String): String? {
        val image = imageStore.loadPixels(file)
        val head = locate(file, image)
        if (head == null) {
            Log.i(TAG, "没有检测到脸，跳过修复：$file")
            return null
        }
        val box = FaceRepair.repairBox(head, image.width, image.height)
        val closeUp = withContext(Dispatchers.Default) { ReferenceCleaner.resize(FaceRepair.crop(image, box), CLOSE_UP, CLOSE_UP) }
        val generated = ai.tryOnService().repairFace(
            config = ai.providerFor(AiTask.FACE_FIX),
            head = imageStore.payloadForAi(closeUp),
            reference = referenceCloseUp(reference),
            view = view,
        )
        val patch = imageStore.decodeGenerated(generated.bytes, CLOSE_UP)
        val blended = withContext(Dispatchers.Default) { FaceRepair.blend(image, patch, box, FaceRepair.faceEllipse(head)) }
        if (blended == null) {
            Log.i(TAG, "修复结果与原图对不上（构图或角度变了），保留原图：$file")
            return null
        }
        return imageStore.saveGenerated(blended)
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
