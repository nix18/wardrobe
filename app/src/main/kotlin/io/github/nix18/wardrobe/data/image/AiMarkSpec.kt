package io.github.nix18.wardrobe.data.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * “AI生成”显式标识的版式，应用内显示（ui/components/AiMark.kt）与导出的图片（[ImageStore]）共用。
 * 标识是贴在图片右下角的胶囊，长度都按图片短边或字号的比例计算，因此在小图、大图、全屏中看起来一致。
 * GB 45438-2025 要求文字高度不低于画面最短边的 5%：字号取短边的 6%，汉字字面高度约为字号的 0.88，约为 5.3%。
 */
object AiMarkSpec {
    /** 字号 / 图片短边 */
    const val TEXT = 0.06f

    /** 胶囊与图片右、下边缘的距离 / 图片短边 */
    const val MARGIN = 0.025f

    /** 胶囊左右、上下内边距 / 字号 */
    const val PAD_H = 0.5f
    const val PAD_V = 0.16f

    /** 文字行高 / 字号 */
    const val LINE_HEIGHT = 1.1f

    /** 右下角平均亮度（0～1，按 sRGB 编码值计）高于此值时用浅色玻璃与深色文字，否则用深色玻璃与白色文字 */
    const val LIGHT_THRESHOLD = 0.55f

    /** 估计亮度的区域：右下角宽、高各为短边的这些比例，正好覆盖标识 */
    internal const val REGION_WIDTH = 0.3f
    internal const val REGION_HEIGHT = 0.12f
}

/** 图片的宽高比（宽 / 高），与右下角标识处是否偏亮 */
data class AiImageInfo(val aspect: Float, val lightCorner: Boolean)

/** 读取图片尺寸，并用缩小的图估计右下角亮度；文件不存在或无法解码时返回 null。属于磁盘操作，不要在主线程调用 */
fun readAiImageInfo(file: File): AiImageInfo? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    val width = bounds.outWidth
    val height = bounds.outHeight
    if (width <= 0 || height <= 0) return null
    val sample = Integer.highestOneBit((min(width, height) / 96).coerceAtLeast(1))
    val small = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    val light = small?.let { bitmap ->
        try {
            cornerLuminance(bitmap) > AiMarkSpec.LIGHT_THRESHOLD
        } finally {
            bitmap.recycle()
        }
    } ?: false
    return AiImageInfo(width.toFloat() / height, light)
}

/** 位图右下角标识区域的平均亮度（0～1） */
fun cornerLuminance(bitmap: Bitmap): Float {
    val short = min(bitmap.width, bitmap.height)
    val regionWidth = (short * AiMarkSpec.REGION_WIDTH).roundToInt().coerceIn(1, bitmap.width)
    val regionHeight = (short * AiMarkSpec.REGION_HEIGHT).roundToInt().coerceIn(1, bitmap.height)
    val pixels = IntArray(regionWidth * regionHeight)
    bitmap.getPixels(pixels, 0, regionWidth, bitmap.width - regionWidth, bitmap.height - regionHeight, regionWidth, regionHeight)
    var sum = 0.0
    for (pixel in pixels) {
        val r = pixel shr 16 and 0xFF
        val g = pixel shr 8 and 0xFF
        val b = pixel and 0xFF
        sum += 0.2126 * r + 0.7152 * g + 0.0722 * b
    }
    return (sum / pixels.size / 255.0).toFloat()
}
