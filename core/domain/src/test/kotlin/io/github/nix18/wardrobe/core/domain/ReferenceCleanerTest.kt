package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class ReferenceCleanerTest {

    // ---------------------------------------------------------------- 示例图

    /** 平滑的明暗变化（类似皮肤、背景），灰度 60～200 */
    private fun smooth(w: Int, h: Int): FloatArray = FloatArray(w * h) { k ->
        val x = k % w
        val y = k / w
        (128 + 40 * sin(x / 90.0) + 30 * cos(y / 120.0)).toFloat()
    }

    /** 2px 棋盘格（VAE 末级上采样留下的典型格纹），峰峰值 [ptp] */
    private fun checker(w: Int, h: Int, ptp: Float) = FloatArray(w * h) { k -> if ((k % w + k / w) % 2 == 0) ptp / 2 else -ptp / 2 }

    /** 8px 周期的块状格纹（固定的随机形状），峰峰值约 [ptp] */
    private fun blocks8(w: Int, h: Int, ptp: Float): FloatArray {
        val random = Random(7)
        val raw = FloatArray(64) { random.nextFloat() - 0.5f }
        val scale = ptp / (raw.max() - raw.min())
        return FloatArray(w * h) { k -> raw[(k / w % 8) * 8 + k % w % 8] * scale }
    }

    private fun noise(w: Int, h: Int, std: Float, seed: Int) = Random(seed).let { r ->
        FloatArray(w * h) { (r.nextGaussianLike() * std).toFloat() }
    }

    /** 近似正态分布（12 个均匀分布之和） */
    private fun Random.nextGaussianLike(): Double = (0 until 12).sumOf { nextDouble() } - 6.0

    private fun gray(values: FloatArray, w: Int, h: Int) = Image(
        IntArray(w * h) { k ->
            val v = values[k].roundToInt().coerceIn(0, 255)
            (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        },
        w,
        h,
    )

    private fun plus(vararg layers: FloatArray) = FloatArray(layers[0].size) { k -> layers.sumOf { it[k].toDouble() }.toFloat() }

    private fun Image.grayAt(k: Int): Int = (pixels[k] shr 8) and 0xFF

    /** 两张同尺寸灰度图逐像素之差的标准差 */
    private fun diffStd(a: Image, b: Image, inset: Int = 0): Double {
        var sum = 0.0
        var sq = 0.0
        var n = 0
        for (y in inset until a.height - inset) for (x in inset until a.width - inset) {
            val d = (a.grayAt(y * a.width + x) - b.grayAt(y * b.width + x)).toDouble()
            sum += d
            sq += d * d
            n++
        }
        val mean = sum / n
        return sqrt(sq / n - mean * mean)
    }

    private fun maxDiff(a: Image, b: Image): Int = a.pixels.indices.maxOf { abs(a.grayAt(it) - b.grayAt(it)) }

    /** 不做抗锯齿的双线性缩放（与 Android 的 createScaledBitmap / Canvas 缩放相同的取样方式），用于对比 */
    private fun naiveBilinear(image: Image, dw: Int, dh: Int): Image {
        val sx = image.width / dw.toDouble()
        val sy = image.height / dh.toDouble()
        fun at(x: Int, y: Int) = image.grayAt(y.coerceIn(0, image.height - 1) * image.width + x.coerceIn(0, image.width - 1))
        val out = FloatArray(dw * dh) { k ->
            val fx = (k % dw + 0.5) * sx - 0.5
            val fy = (k / dw + 0.5) * sy - 0.5
            val x0 = floor(fx).toInt()
            val y0 = floor(fy).toInt()
            val tx = fx - x0
            val ty = fy - y0
            val top = at(x0, y0) * (1 - tx) + at(x0 + 1, y0) * tx
            val bottom = at(x0, y0 + 1) * (1 - tx) + at(x0 + 1, y0 + 1) * tx
            (top * (1 - ty) + bottom * ty).toFloat()
        }
        return gray(out, dw, dh)
    }

    // ---------------------------------------------------------------- 周期格纹

    @Test
    fun removesTwoPixelChecker() {
        val w = 384
        val h = 384
        val clean = gray(smooth(w, h), w, h)
        val dirty = gray(plus(smooth(w, h), checker(w, h, 4f)), w, h)
        assertTrue(ReferenceCleaner.measureLattice(dirty, 2) > 3.5f)

        val found = mutableListOf<ReferenceCleaner.Lattice>()
        val cleaned = ReferenceCleaner.removeLattice(dirty, found)
        assertEquals(2, found.first().period)
        assertTrue(ReferenceCleaner.measureLattice(cleaned, 2) < 0.6f, "残余 ${ReferenceCleaner.measureLattice(cleaned, 2)}")
        // 去掉的只是格纹：与没有格纹的原图几乎一致（取整误差 ±1）
        assertTrue(diffStd(cleaned, clean) < 0.6, "与原图的差 ${diffStd(cleaned, clean)}")
    }

    @Test
    fun removesEightPixelBlockLattice() {
        val w = 512
        val h = 512
        val clean = gray(smooth(w, h), w, h)
        val dirty = gray(plus(smooth(w, h), blocks8(w, h, 4f), noise(w, h, 1f, 3)), w, h)
        assertTrue(ReferenceCleaner.measureLattice(dirty, 8) > 3f)

        val found = mutableListOf<ReferenceCleaner.Lattice>()
        val cleaned = ReferenceCleaner.removeLattice(dirty, found)
        assertTrue(found.any { it.period == 8 }, "检测结果 $found")
        assertTrue(ReferenceCleaner.measureLattice(cleaned, 8) < 1f, "残余 ${ReferenceCleaner.measureLattice(cleaned, 8)}")
        assertTrue(diffStd(cleaned, clean) < 1.3, "与原图的差 ${diffStd(cleaned, clean)}")
    }

    /** 没有格纹的图（平滑变化 + 随机噪声）原样返回，不会把噪声当成格纹 */
    @Test
    fun leavesImagesWithoutLatticeUntouched() {
        for ((w, h) in listOf(512 to 512, 300 to 420)) {
            val image = gray(plus(smooth(w, h), noise(w, h, 3f, 11)), w, h)
            val found = mutableListOf<ReferenceCleaner.Lattice>()
            val cleaned = ReferenceCleaner.removeLattice(image, found)
            assertTrue(found.isEmpty(), "误检 $found")
            assertContentEquals(image.pixels, cleaned.pixels)
        }
    }

    /** 衣物上的真实条纹（8px 周期、对比强烈）不是伪影，不能被去掉 */
    @Test
    fun keepsRealStripes() {
        val w = 512
        val h = 512
        val stripes = FloatArray(w * h) { k -> if (k % w % 8 < 4) 40f else -40f }
        val image = gray(plus(smooth(w, h), stripes), w, h)
        val cleaned = ReferenceCleaner.removeLattice(image)
        assertTrue(maxDiff(image, cleaned) <= 1, "条纹被改动 ${maxDiff(image, cleaned)}")
    }

    /** 一条强边缘（衣物轮廓）只出现在个别块里，不会被当成格纹 */
    @Test
    fun strongEdgeIsNotMistakenForLattice() {
        val w = 512
        val h = 512
        val edge = FloatArray(w * h) { k -> if (k % w > 200) 60f else -60f }
        val image = gray(plus(smooth(w, h), edge), w, h)
        val found = mutableListOf<ReferenceCleaner.Lattice>()
        val cleaned = ReferenceCleaner.removeLattice(image, found)
        assertTrue(found.isEmpty(), "误检 $found")
        assertContentEquals(image.pixels, cleaned.pixels)
    }

    // ---------------------------------------------------------------- 抗锯齿缩放

    /**
     * 不做抗锯齿的双线性缩小会把 2px 棋盘格混叠成 3px 的斜向格纹（脸上“斜向网格”的来源之一）；
     * Lanczos 缩放几乎完全滤掉；先去格纹再缩放则彻底干净。
     */
    @Test
    fun antiAliasedResizeDoesNotFoldCheckerIntoDiagonalGrid() {
        val w = 480
        val h = 480
        val base = gray(smooth(w, h), w, h)
        val dirty = gray(plus(smooth(w, h), checker(w, h, 6f)), w, h)
        val dw = 360
        val dh = 360

        val naive = diffStd(naiveBilinear(dirty, dw, dh), naiveBilinear(base, dw, dh), inset = 4)
        val lanczos = diffStd(ReferenceCleaner.resize(dirty, dw, dh), ReferenceCleaner.resize(base, dw, dh), inset = 4)
        val cleaned = ReferenceCleaner.clean(dirty, 360).image
        val full = diffStd(cleaned, ReferenceCleaner.resize(base, dw, dh), inset = 4)

        println("2px 棋盘格（峰峰值 6）缩小到 0.75 后残余格纹：双线性 $naive，Lanczos $lanczos，去格纹 + Lanczos $full")
        assertTrue(naive > 0.5, "双线性混叠 $naive")
        assertTrue(lanczos < naive / 3, "Lanczos $lanczos")
        assertTrue(full < naive / 3, "完整清理 $full")
    }

    @Test
    fun resizeKeepsAspectAlphaAndAverageColour() {
        val w = 400
        val h = 300
        val pixels = IntArray(w * h) { k -> (0x80 shl 24) or (200 shl 16) or (100 shl 8) or 50 }
        val small = ReferenceCleaner.resize(Image(pixels, w, h), 200)
        assertEquals(200, small.width)
        assertEquals(150, small.height)
        val c = small.pixels[small.pixels.size / 2]
        assertEquals(0x80, c ushr 24)
        assertEquals(200, (c shr 16) and 0xFF)
        assertEquals(100, (c shr 8) and 0xFF)
        assertEquals(50, c and 0xFF)
        // 不放大
        val same = ReferenceCleaner.resize(Image(pixels, w, h), 1000)
        assertEquals(w, same.width)
    }

    // ---------------------------------------------------------------- 颗粒

    @Test
    fun smoothGrainReducesFlatNoiseButKeepsEdges() {
        val w = 200
        val h = 200
        val step = FloatArray(w * h) { k -> if (k % w < 100) 60f else 190f }
        val clean = gray(step, w, h)
        val grainy = gray(plus(step, noise(w, h, 1.5f, 5)), w, h)
        val smoothed = ReferenceCleaner.smoothGrain(grainy)

        // 远离边缘的平坦区域：噪声明显变小
        fun flatNoise(image: Image): Double {
            var sq = 0.0
            var n = 0
            for (y in 10 until h - 10) for (x in 10 until 80) {
                val d = (image.grayAt(y * w + x) - 60).toDouble()
                sq += d * d
                n++
            }
            return sqrt(sq / n)
        }
        assertTrue(flatNoise(smoothed) < flatNoise(grainy) * 0.7, "噪声 ${flatNoise(grainy)} → ${flatNoise(smoothed)}")
        // 边缘两侧的明暗保持
        for (y in 20 until h - 20 step 20) {
            assertTrue(abs(smoothed.grayAt(y * w + 97) - clean.grayAt(y * w + 97)) <= 4)
            assertTrue(abs(smoothed.grayAt(y * w + 102) - clean.grayAt(y * w + 102)) <= 4)
        }
        assertTrue(min(smoothed.grayAt(100 * w + 104), 255) - smoothed.grayAt(100 * w + 95) > 110)
    }

    /** 颜色只按亮度整体平移，彩色图的色相不变 */
    @Test
    fun colourIsPreserved() {
        val w = 384
        val h = 384
        val lattice = checker(w, h, 4f)
        val pixels = IntArray(w * h) { k ->
            val d = lattice[k]
            val r = (180 + d).roundToInt()
            val g = (120 + d).roundToInt()
            val b = (90 + d).roundToInt()
            (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
        val cleaned = ReferenceCleaner.removeLattice(Image(pixels, w, h))
        val c = cleaned.pixels[100 * w + 100]
        assertTrue(abs(((c shr 16) and 0xFF) - 180) <= 1)
        assertTrue(abs(((c shr 8) and 0xFF) - 120) <= 1)
        assertTrue(abs((c and 0xFF) - 90) <= 1)
    }
}
