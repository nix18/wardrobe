package io.github.nix18.wardrobe.core.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * AI 生成的图片在再次交给图像模型（试穿、生成侧/背面）之前的清理。
 *
 * 多轮参考编辑会逐轮放大上一轮留下的细微伪影，最后在脸部等平滑区域变成网格、斜纹或颗粒：
 * - 解码器残留的周期格纹：VAE 最后一级上采样留下 2px 周期的棋盘/条纹（幅度约 1～5/255，见 ComfyUI-DeGrid），
 *   8px（VAE 下采样倍数、JPEG 分块）与 16px（DiT 的 2×2 patch）周期的块状格纹；Mi-Ripple（arXiv 2609.11317）
 *   把这类周期格纹与细碎颗粒分开处理，用只改亮度的陷波去除格纹，再用清理过的参考图重新生成；
 * - 缩小图片时没有抗锯齿：双线性缩放会把 2px 棋盘格混叠成 3px 左右的斜向格纹，模型会把它当成真实纹理继续放大；
 * - 逐轮累积的颗粒噪声（Banana100，arXiv 2604.03400；FreqEdit，arXiv 2512.01755 指出多轮编辑的高频信息逐步崩坏）。
 *
 * 对应的三步处理：
 * 1. [removeLattice]：相位锁定地测量 2、8、16px 周期的格纹（同一相位的像素取平均，普通内容相互抵消、格纹保留），
 *    全图格纹形状取各块的中位数，各块只调整强弱；只处理显著、全图一致且幅度很小（像伪影而不是衣物条纹）的格纹，
 *    只改亮度，不改颜色；
 * 2. [resize]：Lanczos-3 抗锯齿缩放，替代双线性；
 * 3. [smoothGrain]：自引导滤波轻度去除颗粒，只抹平幅度几个灰阶的细碎起伏，边缘与真实纹理基本不受影响。
 *
 * 像素为 ARGB_8888（Android Bitmap.getPixels 的格式，非预乘），纯 Kotlin 实现，便于在 JVM 上测试。
 */
object ReferenceCleaner {

    /** 一张图：[pixels] 按行存放的 ARGB */
    class Image(val pixels: IntArray, val width: Int, val height: Int) {
        init {
            require(width > 0 && height > 0 && pixels.size == width * height) { "图片尺寸与像素数不符" }
        }
    }

    /** 检测到的格纹：周期、去除前的平均峰峰值（0～255 灰阶）、处理的区域占比 */
    data class Lattice(val period: Int, val amplitude: Float, val coverage: Float)

    data class Result(val image: Image, val lattices: List<Lattice>)

    /** 检测的格纹周期：2px（VAE 末级上采样），8px（VAE 下采样倍数、JPEG 分块），16px（DiT patch） */
    val PERIODS = listOf(2, 8, 16)

    /**
     * 清理并缩放到长边不超过 [maxSide]：先在原分辨率去格纹（缩放前去掉才不会混叠），再抗锯齿缩放，
     * [grain] 时最后轻度去颗粒（同一张图只做一次，避免反复平滑损失细节）。
     */
    fun clean(image: Image, maxSide: Int, grain: Boolean = true): Result {
        val lattices = mutableListOf<Lattice>()
        var current = removeLattice(image, lattices)
        current = resize(current, maxSide)
        if (grain) current = smoothGrain(current)
        return Result(current, lattices)
    }

    // ---------------------------------------------------------------- 1. 周期格纹

    /** 去掉 [PERIODS] 中各周期的格纹，检测结果加入 [found] */
    fun removeLattice(image: Image, found: MutableList<Lattice>? = null): Image {
        val w = image.width
        val h = image.height
        val luma = luma(image)
        val total = FloatArray(w * h)
        for (p in PERIODS) {
            if (w < p * 4 || h < p * 4) continue
            val hit = removePeriod(luma, w, h, p, total) ?: continue
            found?.add(hit)
        }
        if (total.all { it == 0f }) return image
        return shiftLuma(image, total)
    }

    /**
     * 相位锁定地估计周期为 [p] 的格纹并从 [luma] 中减去，减去的量累加到 [removed]；没有可信的格纹时返回 null。
     *
     * 高通残差 r = 亮度 − p×p 盒式均值（盒宽正好一个周期，均值里不含格纹）。把图分成边长 [tileSize] 的块，
     * 块内按 (y mod p, x mod p) 相位对 r 取平均：与周期无关的内容相互抵消，格纹留下。
     * 解码器留下的格纹在整张图上形状、相位一致，只是强弱随区域变化；衣物边缘、条纹等真实内容在各块里各不相同。
     * 因此取各块逐相位的中位数作为全图的格纹形状（少数含强边缘的块不影响结果），各块只按投影系数调整强弱，
     * 不会凭空造出新的图案；块与块之间按块中心双线性插值，避免块状接缝。
     */
    private fun removePeriod(luma: FloatArray, w: Int, h: Int, p: Int, removed: FloatArray): Lattice? {
        val low = boxMean(luma, w, h, p / 2, p - 1 - p / 2)
        val tile = tileSize(p)
        val tilesX = ceil(w / tile.toDouble()).toInt()
        val tilesY = ceil(h / tile.toDouble()).toInt()
        val phases = p * p
        // 各块逐相位的均值（去掉块内平均）；样本不全的块为 null
        val tileMeans = arrayOfNulls<FloatArray>(tilesX * tilesY)
        // 各块每个相位均值的噪声水平：残差标准差 / sqrt(每个相位的样本数)
        val tileNoise = FloatArray(tilesX * tilesY)
        val sums = DoubleArray(phases)
        val counts = IntArray(phases)
        for (ty in 0 until tilesY) for (tx in 0 until tilesX) {
            sums.fill(0.0)
            counts.fill(0)
            var sq = 0.0
            var n = 0
            // 边缘 p 像素内盒式均值的窗口不完整，不计入统计
            for (y in max(ty * tile, p) until min(h - p, (ty + 1) * tile)) {
                val row = y * w
                val py = (y % p) * p
                for (x in max(tx * tile, p) until min(w - p, (tx + 1) * tile)) {
                    val k = py + x % p
                    val v = (luma[row + x] - low[row + x]).toDouble()
                    sums[k] += v
                    counts[k]++
                    sq += v * v
                    n++
                }
            }
            if (counts.any { it < MIN_SAMPLES }) continue
            tileNoise[ty * tilesX + tx] = (sqrt(sq / n) / sqrt(n / phases.toDouble())).toFloat()
            val means = FloatArray(phases) { (sums[it] / counts[it]).toFloat() }
            val mean = means.average().toFloat()
            for (k in 0 until phases) means[k] -= mean
            tileMeans[ty * tilesX + tx] = means
        }
        val valid = tileMeans.filterNotNull()
        if (valid.isEmpty()) return null

        // 全图格纹形状：逐相位取中位数
        val shape = FloatArray(phases) { k -> median(valid.map { it[k] }) }
        val shapeMean = shape.average().toFloat()
        for (k in 0 until phases) shape[k] -= shapeMean
        val amplitude = shape.max() - shape.min()
        if (amplitude < MIN_AMPLITUDE || amplitude > MAX_AMPLITUDE) return null
        val norm = shape.sumOf { (it * it).toDouble() }.toFloat()
        // 显著性：中位数的噪声约为单块噪声的 1.25 / sqrt(块数)；格纹的均方根要明显高于它，噪声才不会被当成格纹
        val medianNoise = 1.2533f * tileNoise.filterIndexed { t, _ -> tileMeans[t] != null }.average().toFloat() / sqrt(valid.size.toFloat())
        if (sqrt(norm / phases) < SIGNIFICANCE * medianNoise) return null

        // 各块的强度：在全图形状上的投影；与形状一致（相关）的块占比太低，说明不是解码器格纹
        val alphas = FloatArray(tilesX * tilesY)
        var consistent = 0
        for (t in tileMeans.indices) {
            val m = tileMeans[t] ?: continue
            var dot = 0.0
            var mm = 0.0
            for (k in 0 until phases) {
                dot += m[k] * shape[k]
                mm += m[k] * m[k]
            }
            if (mm > 0 && dot / sqrt(mm * norm) >= CONSISTENT_CORRELATION) consistent++
            alphas[t] = (dot / norm).toFloat().coerceIn(0f, MAX_ALPHA)
        }
        if (consistent < valid.size * MIN_CONSISTENT_SHARE) return null

        for (y in 0 until h) {
            // 以块中心为插值节点
            val fy = ((y + 0.5f) / tile - 0.5f).coerceIn(0f, (tilesY - 1).toFloat())
            val ty0 = floor(fy).toInt()
            val ty1 = min(ty0 + 1, tilesY - 1)
            val wy = fy - ty0
            val py = (y % p) * p
            val row = y * w
            for (x in 0 until w) {
                val fx = ((x + 0.5f) / tile - 0.5f).coerceIn(0f, (tilesX - 1).toFloat())
                val tx0 = floor(fx).toInt()
                val tx1 = min(tx0 + 1, tilesX - 1)
                val wx = fx - tx0
                val alpha = lerp(
                    lerp(alphas[ty0 * tilesX + tx0], alphas[ty0 * tilesX + tx1], wx),
                    lerp(alphas[ty1 * tilesX + tx0], alphas[ty1 * tilesX + tx1], wx),
                    wy,
                )
                if (alpha == 0f) continue
                val g = (alpha * shape[py + x % p]).coerceIn(-MAX_CORRECTION, MAX_CORRECTION)
                luma[row + x] -= g
                removed[row + x] += g
            }
        }
        return Lattice(p, amplitude, consistent / valid.size.toFloat())
    }

    private fun median(values: List<Float>): Float {
        val sorted = values.sorted()
        val n = sorted.size
        return if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2f
    }

    /** 相位锁定地测量周期 [p] 的格纹峰峰值（整张图一起平均），用于检测与测试 */
    fun measureLattice(image: Image, p: Int): Float {
        val w = image.width
        val h = image.height
        val luma = luma(image)
        val low = boxMean(luma, w, h, p / 2, p - 1 - p / 2)
        val sums = DoubleArray(p * p)
        val counts = IntArray(p * p)
        // 边缘 p 像素内盒式均值不完整，不计入
        for (y in p until h - p) for (x in p until w - p) {
            val k = (y % p) * p + x % p
            sums[k] += (luma[y * w + x] - low[y * w + x]).toDouble()
            counts[k]++
        }
        val means = DoubleArray(p * p) { sums[it] / max(1, counts[it]) }
        return (means.max() - means.min()).toFloat()
    }

    private fun tileSize(p: Int): Int = when {
        p <= 2 -> 32
        p <= 8 -> 64
        else -> 128
    }

    // ---------------------------------------------------------------- 2. 抗锯齿缩放

    /** Lanczos-3 缩放到长边不超过 [maxSide]（不放大）；缩小时滤波核按比例展宽，起到抗锯齿的低通作用 */
    fun resize(image: Image, maxSide: Int): Image {
        val longSide = max(image.width, image.height)
        if (longSide <= maxSide) return image
        val scale = maxSide.toDouble() / longSide
        val dw = max(1, (image.width * scale).roundToInt())
        val dh = max(1, (image.height * scale).roundToInt())
        return resize(image, dw, dh)
    }

    fun resize(image: Image, dw: Int, dh: Int): Image {
        val sw = image.width
        val sh = image.height
        if (sw == dw && sh == dh) return image
        val xs = weights(sw, dw)
        val ys = weights(sh, dh)
        val out = IntArray(dw * dh)
        val horizontal = FloatArray(dw * sh)
        for (channel in 0 until 4) {
            val shift = 24 - channel * 8
            // 横向：sw → dw
            for (y in 0 until sh) {
                val row = y * sw
                for (x in 0 until dw) {
                    val taps = xs[x]
                    var acc = 0f
                    for (i in taps.weights.indices) acc += taps.weights[i] * ((image.pixels[row + taps.start + i] ushr shift) and 0xFF)
                    horizontal[y * dw + x] = acc
                }
            }
            // 纵向：sh → dh
            for (y in 0 until dh) {
                val taps = ys[y]
                for (x in 0 until dw) {
                    var acc = 0f
                    for (i in taps.weights.indices) acc += taps.weights[i] * horizontal[(taps.start + i) * dw + x]
                    val v = acc.roundToInt().coerceIn(0, 255)
                    out[y * dw + x] = out[y * dw + x] or (v shl shift)
                }
            }
        }
        return Image(out, dw, dh)
    }

    /** 一个输出像素的取样：从源像素 [start] 起连续 weights.size 个，权重已归一化 */
    private class Taps(val start: Int, val weights: FloatArray)

    private fun weights(src: Int, dst: Int): Array<Taps> {
        val scale = dst.toDouble() / src
        val filterScale = min(1.0, scale)
        val support = LANCZOS_A / filterScale
        return Array(dst) { i ->
            val center = (i + 0.5) / scale - 0.5
            val first = max(0, ceil(center - support).toInt())
            val last = min(src - 1, floor(center + support).toInt())
            val raw = DoubleArray(last - first + 1) { j -> lanczos((first + j - center) * filterScale) }
            val sum = raw.sum().takeIf { abs(it) > 1e-9 } ?: 1.0
            Taps(first, FloatArray(raw.size) { (raw[it] / sum).toFloat() })
        }
    }

    private fun lanczos(x: Double): Double {
        val ax = abs(x)
        if (ax < 1e-9) return 1.0
        if (ax >= LANCZOS_A) return 0.0
        val px = PI * x
        return LANCZOS_A * sin(px) * sin(px / LANCZOS_A) / (px * px)
    }

    // ---------------------------------------------------------------- 3. 颗粒

    /**
     * 自引导滤波（He 等，Guided Image Filtering）轻度去颗粒：局部方差远小于 [GRAIN_EPS] 的平坦区域被抹平，
     * 方差大的边缘、衣物纹理基本保持原样；只改亮度。
     */
    fun smoothGrain(image: Image): Image {
        val w = image.width
        val h = image.height
        val i = luma(image)
        val r = GRAIN_RADIUS
        val meanI = boxMean(i, w, h, r, r)
        val sq = FloatArray(w * h) { i[it] * i[it] }
        val meanII = boxMean(sq, w, h, r, r)
        val a = FloatArray(w * h)
        val b = FloatArray(w * h)
        for (k in 0 until w * h) {
            val variance = max(0f, meanII[k] - meanI[k] * meanI[k])
            a[k] = variance / (variance + GRAIN_EPS)
            b[k] = meanI[k] - a[k] * meanI[k]
        }
        val meanA = boxMean(a, w, h, r, r)
        val meanB = boxMean(b, w, h, r, r)
        val delta = FloatArray(w * h) { k ->
            val q = meanA[k] * i[k] + meanB[k]
            ((i[k] - q) * GRAIN_STRENGTH).coerceIn(-MAX_GRAIN_CORRECTION, MAX_GRAIN_CORRECTION)
        }
        return shiftLuma(image, delta)
    }

    // ---------------------------------------------------------------- 工具

    /** 亮度（0～255），Rec.709 系数 */
    private fun luma(image: Image): FloatArray = FloatArray(image.pixels.size) {
        val c = image.pixels[it]
        0.2126f * ((c shr 16) and 0xFF) + 0.7152f * ((c shr 8) and 0xFF) + 0.0722f * (c and 0xFF)
    }

    /** 三个颜色通道同时减去 [delta]：只改亮度，不改色相（系数之和为 1） */
    private fun shiftLuma(image: Image, delta: FloatArray): Image {
        val out = IntArray(image.pixels.size) { k ->
            val c = image.pixels[k]
            val d = delta[k]
            if (d == 0f) return@IntArray c
            val r = (((c shr 16) and 0xFF) - d).roundToInt().coerceIn(0, 255)
            val g = (((c shr 8) and 0xFF) - d).roundToInt().coerceIn(0, 255)
            val b = ((c and 0xFF) - d).roundToInt().coerceIn(0, 255)
            (c and 0xFF000000.toInt()) or (r shl 16) or (g shl 8) or b
        }
        return Image(out, image.width, image.height)
    }

    /** 盒式均值：横向窗口 [x − left, x + right]、纵向同样，越界部分不计（边缘窗口缩小） */
    private fun boxMean(src: FloatArray, w: Int, h: Int, left: Int, right: Int): FloatArray {
        val tmp = FloatArray(w * h)
        val out = FloatArray(w * h)
        val prefix = DoubleArray(max(w, h) + 1)
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) prefix[x + 1] = prefix[x] + src[row + x]
            for (x in 0 until w) {
                val a = max(0, x - left)
                val b = min(w - 1, x + right)
                tmp[row + x] = ((prefix[b + 1] - prefix[a]) / (b - a + 1)).toFloat()
            }
        }
        for (x in 0 until w) {
            for (y in 0 until h) prefix[y + 1] = prefix[y] + tmp[y * w + x]
            for (y in 0 until h) {
                val a = max(0, y - left)
                val b = min(h - 1, y + right)
                out[y * w + x] = ((prefix[b + 1] - prefix[a]) / (b - a + 1)).toFloat()
            }
        }
        return out
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private const val LANCZOS_A = 3.0

    /** 格纹峰峰值的下限与上限（灰阶）：低于下限不处理；高于上限多半是条纹等真实图案 */
    private const val MIN_AMPLITUDE = 0.5f
    private const val MAX_AMPLITUDE = 10f

    /** 格纹的均方根至少是噪声水平的几倍才算显著 */
    private const val SIGNIFICANCE = 4f

    /** 块内每个相位至少的样本数 */
    private const val MIN_SAMPLES = 16

    /** 与全图格纹形状的相关系数达到多少算一致，以及一致的块至少占多少 */
    private const val CONSISTENT_CORRELATION = 0.5
    private const val MIN_CONSISTENT_SHARE = 0.25f

    /** 单块的格纹强度最多是全图形状的几倍 */
    private const val MAX_ALPHA = 3f

    /** 每个像素去格纹的最大改动（灰阶） */
    private const val MAX_CORRECTION = 6f

    /** 去颗粒：窗口半径、方差阈值（约 2.5 灰阶的标准差）、强度、每像素最大改动 */
    private const val GRAIN_RADIUS = 2
    private const val GRAIN_EPS = 2.5f * 2.5f
    private const val GRAIN_STRENGTH = 0.8f
    private const val MAX_GRAIN_CORRECTION = 4f
}
