package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.ImageSignature
import kotlin.math.min

/**
 * 轻量图像指纹（纯 Kotlin，输入为 ARGB 像素数组，便于在 JVM 上测试）。
 * 应用层负责把图片解码并缩放到较小尺寸（如 64×64）后传入。
 */
object ImageSignatures {

    const val HISTOGRAM_BINS = 64

    fun compute(pixels: IntArray, width: Int, height: Int): ImageSignature {
        require(pixels.size >= width * height && width > 0 && height > 0)
        return ImageSignature(
            dHash = dHash(pixels, width, height),
            colorHistogram = centerHistogram(pixels, width, height).toList(),
        )
    }

    /** 差值哈希：缩到 9×8 灰度，比较水平相邻像素 */
    fun dHash(pixels: IntArray, width: Int, height: Int): Long {
        val gw = 9
        val gh = 8
        val gray = FloatArray(gw * gh)
        for (gy in 0 until gh) {
            for (gx in 0 until gw) {
                // 区域平均降采样
                val x0 = gx * width / gw
                val x1 = maxOf(x0 + 1, (gx + 1) * width / gw)
                val y0 = gy * height / gh
                val y1 = maxOf(y0 + 1, (gy + 1) * height / gh)
                var sum = 0f
                var n = 0
                for (y in y0 until min(y1, height)) {
                    for (x in x0 until min(x1, width)) {
                        sum += luminance(pixels[y * width + x])
                        n++
                    }
                }
                gray[gy * gw + gx] = if (n == 0) 0f else sum / n
            }
        }
        var hash = 0L
        var bit = 0
        for (gy in 0 until gh) {
            for (gx in 0 until gw - 1) {
                if (gray[gy * gw + gx] > gray[gy * gw + gx + 1]) hash = hash or (1L shl bit)
                bit++
            }
        }
        return hash
    }

    /**
     * 中心 60% 区域的 4×4×4 RGB 直方图（衣物通常位于画面中央，减少背景干扰），归一化为和 1。
     */
    fun centerHistogram(pixels: IntArray, width: Int, height: Int): FloatArray {
        val hist = FloatArray(HISTOGRAM_BINS)
        val x0 = (width * 0.2f).toInt()
        val x1 = maxOf(x0 + 1, (width * 0.8f).toInt())
        val y0 = (height * 0.2f).toInt()
        val y1 = maxOf(y0 + 1, (height * 0.8f).toInt())
        var total = 0
        for (y in y0 until min(y1, height)) {
            for (x in x0 until min(x1, width)) {
                val p = pixels[y * width + x]
                val r = (p shr 16 and 0xff) shr 6
                val g = (p shr 8 and 0xff) shr 6
                val b = (p and 0xff) shr 6
                hist[(r shl 4) or (g shl 2) or b] += 1f
                total++
            }
        }
        if (total > 0) for (i in hist.indices) hist[i] /= total
        return hist
    }

    fun hashSimilarity(a: Long, b: Long): Float = 1f - java.lang.Long.bitCount(a xor b) / 64f

    /** 直方图交集（两者均已归一化） */
    fun histogramSimilarity(a: List<Float>, b: List<Float>): Float {
        if (a.size != b.size || a.isEmpty()) return 0f
        var s = 0f
        for (i in a.indices) s += min(a[i], b[i])
        return s.coerceIn(0f, 1f)
    }

    /** 综合相似度：颜色分布占主导，dHash 用于识别“几乎同一张照片” */
    fun similarity(a: ImageSignature, b: ImageSignature): Float {
        val hash = hashSimilarity(a.dHash, b.dHash)
        val hist = histogramSimilarity(a.colorHistogram, b.colorHistogram)
        // dHash 极高时几乎可以确定是同一张照片
        return if (hash >= 0.95f) maxOf(hash, hist) else 0.35f * hash + 0.65f * hist
    }

    private fun luminance(argb: Int): Float {
        val r = argb shr 16 and 0xff
        val g = argb shr 8 and 0xff
        val b = argb and 0xff
        return 0.299f * r + 0.587f * g + 0.114f * b
    }
}
