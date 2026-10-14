package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 脸部肤色匀化（纯 Kotlin，便于在 JVM 上测试）。
 *
 * 多轮生成后，下半张脸（嘴角外侧、下颌、下巴边缘）常出现偏黄发灰、偏暗的色块，与红润明亮的上半张脸像两种肤色，
 * 看起来像阴影或色沉。这里只做两件事，五官、嘴唇、腮红和整体的立体明暗保持不变：
 * 1. 颜色：皮肤的低频色相比两颊参考肤色更偏黄时转回去（单向：比参考更红润的地方不动），只转色相、不改彩度与亮度；
 *    脸部全额校正，延伸到脖子上缘时减半，保留脖子比脸略黄的自然差别；
 * 2. 亮度：鼻尖以下、脸部轮廓以内，比“期望亮度”暗的部分提亮。期望亮度取以下几项中最亮的：
 *    脸部轮廓内皮肤的大尺度均值（不含脖子，否则下巴边缘会被更暗的脖子拉低，暗块就“不显得暗”）、
 *    正脸时左右镜像处的亮度（正面柔光下左右应当接近；对侧越靠近轮廓越不可信，逐渐不用）、两颊参考亮度减去允许的自然衰减
 *    （嘴的高度 4，往下到轮廓边缘最多 12 个 L* 单位）。脖子与下颌线外不提亮，保留脸和脖子的自然分界。
 *    脸部轮廓的下缘按 [FaceRepair.Head.faceBottom]（看得到嘴时由眼睛到嘴的距离推算）：头宽常估大，按头宽推算会把脖子当成脸。
 * 只改头部附近区域内的皮肤像素，其余像素保持原值。颜色在 CIELAB（D65）中处理。
 */
object FaceTone {

    /**
     * @param head 头部位置（与 [image] 同一坐标系），见 [FaceRepair.locate]
     * @param frontal 是否为正脸：正脸才用左右镜像作为亮度参考（以 [FaceRepair.Head.faceX] 为轴）
     * @return 匀化后的新图；找不到可靠的参考肤色（脸被遮住、黑白图等）时返回原图
     */
    fun even(image: Image, head: FaceRepair.Head, frontal: Boolean): Image {
        val s = head.size
        val cx = head.faceX
        val eyeY = head.centerY
        // 脸部轮廓（椭圆）：横向按头宽，纵向从鼻翼高度到下巴底部，轮廓权重在下巴底部附近降到 0
        val faceCy = eyeY + 0.22f * s
        val faceRx = 0.50f * s
        val faceRy = ((head.faceBottom - faceCy) / 0.93f).coerceAtLeast(0.2f * s)
        // 允许的自然衰减从嘴的高度开始，到下巴底部为止
        val mouthLine = eyeY + (head.faceBottom - eyeY) * 0.58f
        val x0 = floor(cx - 0.85f * s).toInt().coerceIn(0, image.width)
        val x1 = ceil(cx + 0.85f * s).toInt().coerceIn(0, image.width)
        val y0 = floor(eyeY - 0.35f * s).toInt().coerceIn(0, image.height)
        val y1 = ceil(eyeY + 1.35f * s).toInt().coerceIn(0, image.height)
        val w = x1 - x0
        val h = y1 - y0
        if (w < MIN_REGION || h < MIN_REGION) return image
        val n = w * h

        val lab = Array(3) { FloatArray(n) }
        val px = FloatArray(3)
        for (y in 0 until h) {
            for (x in 0 until w) {
                labOf(image.pixels[(y0 + y) * image.width + x0 + x], px)
                val i = y * w + x
                lab[0][i] = px[0]
                lab[1][i] = px[1]
                lab[2][i] = px[2]
            }
        }
        val (l, a, b) = lab

        // 参考肤色：两颊（眼下到鼻尖高度、鼻子两侧）的中位色
        val ref = run {
            val ls = ArrayList<Float>()
            val avs = ArrayList<Float>()
            val bvs = ArrayList<Float>()
            for (y in 0 until h) {
                val gy = y0 + y + 0.5f
                if (gy <= eyeY + 0.12f * s || gy >= eyeY + 0.32f * s) continue
                for (x in 0 until w) {
                    val dx = kotlin.math.abs(x0 + x + 0.5f - cx)
                    if (dx <= 0.10f * s || dx >= 0.34f * s) continue
                    val i = y * w + x
                    if (hypot(a[i], b[i]) <= 4f) continue
                    ls += l[i]
                    avs += a[i]
                    bvs += b[i]
                }
            }
            if (ls.size < MIN_REFERENCE_PIXELS) return image
            SkinRef(median(ls), median(avs), median(bvs))
        }
        if (ref.chroma < 3f) return image

        // 皮肤：颜色接近参考肤色、亮度在合理范围；嘴唇明显更红，排除。
        // 低频统计只用确定是皮肤的像素（[isSkin]），否则唇线、鼻孔边缘会被当成暗块提亮；羽化后的 [skin] 只用于施加强度
        val isSkin = FloatArray(n) { i -> if (ref.matches(l[i], a[i], b[i])) 1f else 0f }
        val skin = blur(isSkin, w, h, 1, passes = 2)

        val face = FloatArray(n)
        val faceR = FloatArray(n)
        val colorWeight = FloatArray(n)
        val lower = FloatArray(n)
        for (y in 0 until h) {
            val gy = y0 + y + 0.5f
            val lowerY = smoothstep(eyeY + 0.22f * s, eyeY + 0.36f * s, gy)
            for (x in 0 until w) {
                val gx = x0 + x + 0.5f
                val i = y * w + x
                val fr = hypot((gx - cx) / faceRx, (gy - faceCy) / faceRy)
                faceR[i] = fr
                face[i] = 1f - smoothstep(0.85f, 1.0f, fr)
                val rr = hypot((gx - cx) / (0.62f * s), (gy - (eyeY + 0.45f * s)) / (0.88f * s))
                val reach = 1f - smoothstep(0.9f, 1.25f, rr)
                colorWeight[i] = skin[i] * max(face[i], NECK_HUE * reach)
                lower[i] = lowerY
            }
        }

        // 1. 颜色：低频色相比参考更偏黄时转回去
        val r = max(2, (0.06f * s).toInt())
        val aLow = maskedBlur(a, isSkin, w, h, r)
        val bLow = maskedBlur(b, isSkin, w, h, r)
        val turn = FloatArray(n) { i ->
            val excess = (Math.toDegrees(atan2(bLow[i], aLow[i]).toDouble()).toFloat() - ref.hue).coerceIn(0f, MAX_HUE_TURN)
            -Math.toRadians((excess * K_HUE * colorWeight[i]).toDouble()).toFloat()
        }

        // 2. 亮度：鼻尖以下、脸部轮廓内比期望亮度暗的部分提亮
        val faceSkin = FloatArray(n) { skin[it] * face[it] }
        val lLow = maskedBlur(l, isSkin, w, h, max(1, (0.04f * s).toInt()))
        val target = maskedBlur(l, FloatArray(n) { isSkin[it] * face[it] }, w, h, max(2, (0.16f * s).toInt()))
        val lift = FloatArray(n)
        for (y in 0 until h) {
            val gy = y0 + y + 0.5f
            val falloffY = 4f + 4f * smoothstep(mouthLine, head.faceBottom, gy)
            for (x in 0 until w) {
                val i = y * w + x
                val weight = skin[i] * face[i] * lower[i]
                if (weight <= 0f) continue
                var expected = target[i]
                if (frontal) {
                    val mx = (2 * cx - (x0 + x + 0.5f) - x0).toInt()
                    if (mx in 0 until w) {
                        // 对侧越靠近轮廓（脸部皮肤权重越低）越不可信；连续过渡，避免提亮在轮廓附近突然截断
                        val trust = smoothstep(0.3f, 0.8f, faceSkin[y * w + mx])
                        expected = max(expected, expected + (lLow[y * w + mx] - expected) * trust)
                    }
                }
                expected = max(expected, ref.l - (falloffY + 4f * smoothstep(0.6f, 1.0f, faceR[i])))
                lift[i] = (expected - lLow[i]).coerceIn(0f, MAX_LIFT) * K_LIFT * weight
            }
        }

        val out = image.pixels.copyOf()
        for (y in 0 until h) {
            for (x in 0 until w) {
                val i = y * w + x
                if (turn[i] > -1e-4f && lift[i] < 0.05f) continue
                val c = cos(turn[i])
                val sn = sin(turn[i])
                val k = (y0 + y) * image.width + x0 + x
                out[k] = rgbOf(l[i] + lift[i], a[i] * c - b[i] * sn, a[i] * sn + b[i] * c, image.pixels[k] ushr 24)
            }
        }
        return Image(out, image.width, image.height)
    }

    // ---------------------------------------------------------------- 参考肤色

    /** 参考肤色（CIELAB）：[matches] 判断一个像素是不是同一片皮肤 */
    internal class SkinRef(val l: Float, val a: Float, val b: Float) {
        val chroma: Float = hypot(a, b)
        val hue: Float = Math.toDegrees(atan2(b, a).toDouble()).toFloat()

        /** 色度与参考接近（允许肤色的自然变化）、亮度不至于是头发或高光，且不比参考红得多（嘴唇） */
        fun matches(pl: Float, pa: Float, pb: Float): Boolean =
            hypot(pa - a, pb - b) < 0.9f * chroma + 6f && pl > l - 35f && pl < l + 15f && pa < a + 6f && hypot(pa, pb) > 0.35f * chroma

        companion object {
            /** 从若干像素的 Lab 值（[values] 每 3 个一组）取中位色；有颜色的像素太少时返回 null */
            fun of(values: List<FloatArray>): SkinRef? {
                val colored = values.filter { hypot(it[1], it[2]) > 4f }
                if (colored.size < MIN_REFERENCE_PIXELS) return null
                return SkinRef(median(colored.map { it[0] }), median(colored.map { it[1] }), median(colored.map { it[2] }))
            }
        }
    }

    private fun median(values: List<Float>): Float {
        val sorted = values.sorted()
        val m = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[m] else (sorted[m - 1] + sorted[m]) / 2
    }

    // ---------------------------------------------------------------- CIELAB（sRGB，D65）

    private val LINEAR = FloatArray(256) { v ->
        val c = v / 255.0
        (if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)).toFloat()
    }

    private const val XN = 0.95047f
    private const val ZN = 1.08883f
    private const val DELTA = 6f / 29f

    private fun f(t: Float): Float = if (t > DELTA * DELTA * DELTA) cbrt(t) else t / (3 * DELTA * DELTA) + 4f / 29f

    private fun fInv(t: Float): Float = if (t > DELTA) t * t * t else 3 * DELTA * DELTA * (t - 4f / 29f)

    /** ARGB → L*、a*、b*，写入 [out] */
    internal fun labOf(c: Int, out: FloatArray) {
        val r = LINEAR[(c shr 16) and 0xFF]
        val g = LINEAR[(c shr 8) and 0xFF]
        val bl = LINEAR[c and 0xFF]
        val x = (0.4124564f * r + 0.3575761f * g + 0.1804375f * bl) / XN
        val y = 0.2126729f * r + 0.7151522f * g + 0.0721750f * bl
        val z = (0.0193339f * r + 0.1191920f * g + 0.9503041f * bl) / ZN
        val fx = f(x)
        val fy = f(y)
        val fz = f(z)
        out[0] = 116f * fy - 16f
        out[1] = 500f * (fx - fy)
        out[2] = 200f * (fy - fz)
    }

    /** L*、a*、b* → ARGB（超出色域时截断），[alpha] 为 0～255 */
    internal fun rgbOf(l: Float, a: Float, b: Float, alpha: Int): Int {
        val fy = (l + 16f) / 116f
        val x = fInv(fy + a / 500f) * XN
        val y = fInv(fy)
        val z = fInv(fy - b / 200f) * ZN
        val r = 3.2404542f * x - 1.5371385f * y - 0.4985314f * z
        val g = -0.9692660f * x + 1.8760108f * y + 0.0415560f * z
        val bl = 0.0556434f * x - 0.2040259f * y + 1.0572252f * z
        return (alpha shl 24) or (gamma(r) shl 16) or (gamma(g) shl 8) or gamma(bl)
    }

    private fun gamma(v: Float): Int {
        val c = v.coerceIn(0f, 1f).toDouble()
        val s = if (c <= 0.0031308) 12.92 * c else 1.055 * c.pow(1 / 2.4) - 0.055
        return (s * 255).roundToInt().coerceIn(0, 255)
    }

    // ---------------------------------------------------------------- 模糊

    /** 只在 [mask] 内求加权平均的低通（[mask] 为 0 的像素不参与，结果在掩码外为周围掩码内的均值） */
    private fun maskedBlur(values: FloatArray, mask: FloatArray, w: Int, h: Int, r: Int): FloatArray {
        val num = blur(FloatArray(values.size) { values[it] * mask[it] }, w, h, r)
        val den = blur(mask, w, h, r)
        return FloatArray(values.size) { if (den[it] > 1e-4f) num[it] / den[it] else 0f }
    }

    /** 盒式模糊重复 [passes] 次（近似高斯），边缘处窗口缩小 */
    private fun blur(src: FloatArray, w: Int, h: Int, r: Int, passes: Int = 3): FloatArray {
        var cur = src
        repeat(passes) { cur = boxPass(cur, w, h, r) }
        return cur
    }

    private fun boxPass(src: FloatArray, w: Int, h: Int, r: Int): FloatArray {
        val tmp = FloatArray(w * h)
        val out = FloatArray(w * h)
        val prefix = DoubleArray(max(w, h) + 1)
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) prefix[x + 1] = prefix[x] + src[row + x]
            for (x in 0 until w) {
                val lo = max(0, x - r)
                val hi = min(w - 1, x + r)
                tmp[row + x] = ((prefix[hi + 1] - prefix[lo]) / (hi - lo + 1)).toFloat()
            }
        }
        for (x in 0 until w) {
            for (y in 0 until h) prefix[y + 1] = prefix[y] + tmp[y * w + x]
            for (y in 0 until h) {
                val lo = max(0, y - r)
                val hi = min(h - 1, y + r)
                out[y * w + x] = ((prefix[hi + 1] - prefix[lo]) / (hi - lo + 1)).toFloat()
            }
        }
        return out
    }

    /** [e0] 处为 0、[e1] 处为 1 的平滑过渡 */
    private fun smoothstep(e0: Float, e1: Float, x: Float): Float {
        val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
        return t * t * (3 - 2 * t)
    }

    /** 色相校正强度、单处最多转回的角度（度） */
    private const val K_HUE = 0.85f
    private const val MAX_HUE_TURN = 25f

    /** 脖子上缘的色相校正比例：保留脖子比脸略黄的自然差别 */
    private const val NECK_HUE = 0.5f

    /** 提亮强度与单处最多提亮的 L* */
    private const val K_LIFT = 0.9f
    private const val MAX_LIFT = 12f

    private const val MIN_REGION = 16
    internal const val MIN_REFERENCE_PIXELS = 30
}
