package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import io.github.nix18.wardrobe.core.model.NormalizedRect
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * 脸部修复的几何与混合（纯 Kotlin，便于在 JVM 上测试）。
 *
 * 多轮编辑的伪影集中在脸上（见 [ReferenceCleaner]）：生成后把头部特写连同模特最初的形象交给图像模型只重画脸，
 * 再把结果贴回原图。模型看到的是放大的头部，细节更好；贴回时只替换脸部椭圆，头发、衣领、背景保持原样。
 * - [locate]：由人体关键点（ML Kit / MediaPipe 的 BlazePose 33 点，像素坐标）估计头部的位置与大小；
 * - [repairBox]：送去修复的头部特写区域（正方形，含头发与少量脖子）；[faceEllipse]：贴回时替换的脸部范围；
 * - [belowHead]：去掉头部后的区域，正面试穿结果只作为衣物细节参考时用，避免把上一轮生成的脸再传下去；
 * - [blend]：把模型重画的头部特写对齐、匀色后羽化贴回原图。
 */
object FaceRepair {

    /**
     * 头部估计（像素）：[centerX]、[centerY] 为头部中心（高度约在眼睛一线），[size] 为头部宽度；
     * [faceX] 为脸部中心的横坐标（侧脸时偏向鼻子一侧）；[mouthY] 为嘴角的高度（没有检测到嘴时为 null）。
     */
    data class Head(val centerX: Float, val centerY: Float, val size: Float, val faceX: Float, val mouthY: Float? = null) {
        /** 下巴的大致高度，按头宽推算。头宽常估大，所以偏低，用于裁掉头部这类宁可多裁的地方 */
        val chinY: Float get() = centerY + size * CHIN

        /**
         * 脸的下缘（下巴底部）：看得到嘴时按眼睛到嘴的距离推算（成人约 [MOUTH_TO_CHIN] 倍），比按头宽推算准；
         * 不低于 [chinY]。用于只该作用在脸上、不该延伸到脖子的处理（见 [FaceTone]）。
         */
        val faceBottom: Float
            get() = mouthY?.let { (centerY + (it - centerY) * MOUTH_TO_CHIN).coerceIn(centerY + size * 0.4f, chinY) } ?: chinY

        fun scaled(factor: Float) = Head(centerX * factor, centerY * factor, size * factor, faceX * factor, mouthY?.times(factor))
    }

    /** 图中的正方形区域（像素） */
    data class Box(val left: Int, val top: Int, val size: Int) {
        val right: Int get() = left + size
        val bottom: Int get() = top + size
    }

    /** 椭圆（像素）：中心与两个半轴 */
    data class Ellipse(val cx: Float, val cy: Float, val rx: Float, val ry: Float) {
        /** 归一化半径：椭圆上为 1 */
        fun radius(x: Float, y: Float): Float {
            val dx = (x - cx) / rx
            val dy = (y - cy) / ry
            return sqrt(dx * dx + dy * dy)
        }
    }

    // BlazePose 下标（ML Kit PoseLandmark 的取值）
    private const val NOSE = 0
    private const val LEFT_EYE = 2
    private const val LEFT_EYE_OUTER = 3
    private const val RIGHT_EYE = 5
    private const val RIGHT_EYE_OUTER = 6
    private const val LEFT_EAR = 7
    private const val RIGHT_EAR = 8
    private const val MOUTH_LEFT = 9
    private const val MOUTH_RIGHT = 10
    private const val LEFT_SHOULDER = 11
    private const val RIGHT_SHOULDER = 12

    /**
     * 估计头部：至少要看到鼻子，以及眼睛或耳朵。
     *
     * 头部宽度取几个线索的最大值——转头、低头都会让水平距离变短（只会低估），取最大值最稳：
     * 两耳间距、两外眼角间距、两眼间距、鼻尖到耳朵（侧脸时最可靠）、眼睛到嘴的高度，
     * 比例按成人头宽约 15cm 换算。两肩宽度只作为下限，避免脸部关键点挤在一起时估得太小。
     */
    fun locate(landmarks: List<PoseFitter.Landmark?>, minConfidence: Float = PoseFitter.DEFAULT_MIN_CONFIDENCE): Head? {
        fun point(i: Int) = landmarks.getOrNull(i)?.takeIf { it.confidence >= minConfidence && it.x.isFinite() && it.y.isFinite() }
        fun dist(a: PoseFitter.Landmark?, b: PoseFitter.Landmark?) = if (a != null && b != null) hypot(a.x - b.x, a.y - b.y) else 0f

        val nose = point(NOSE) ?: return null
        val leftEye = point(LEFT_EYE)
        val rightEye = point(RIGHT_EYE)
        val leftEar = point(LEFT_EAR)
        val rightEar = point(RIGHT_EAR)
        val eyes = listOfNotNull(leftEye, rightEye)
        val ears = listOfNotNull(leftEar, rightEar)
        if (eyes.isEmpty() && ears.isEmpty()) return null

        val mouth = listOfNotNull(point(MOUTH_LEFT), point(MOUTH_RIGHT))
        val eyeY = if (eyes.isNotEmpty()) eyes.map { it.y }.average().toFloat() else ears.map { it.y }.average().toFloat()
        val cues = listOf(
            dist(leftEar, rightEar) * 1.1f,
            dist(point(LEFT_EYE_OUTER), point(RIGHT_EYE_OUTER)) * 1.6f,
            dist(leftEye, rightEye) * 2.3f,
            ears.maxOfOrNull { dist(nose, it) * 1.5f } ?: 0f,
            if (mouth.isNotEmpty() && eyes.isNotEmpty()) (mouth.map { it.y }.average().toFloat() - eyeY) * 2.2f else 0f,
            // 眼睛与鼻子在侧脸、正脸时都挨得很近，作为最小的下限
            eyes.maxOfOrNull { dist(nose, it) * 3f } ?: 0f,
        )
        val shoulders = dist(point(LEFT_SHOULDER), point(RIGHT_SHOULDER)) * 0.3f
        val size = max(cues.max(), shoulders)
        if (size < MIN_HEAD_SIZE) return null

        val face = listOf(nose) + eyes + ears
        val centerX = (face.minOf { it.x } + face.maxOf { it.x }) / 2
        val centerY = (listOf(eyeY) + ears.map { it.y }).average().toFloat()
        val mouthY = mouth.takeIf { it.isNotEmpty() }?.map { it.y }?.average()?.toFloat()?.takeIf { it > centerY + size * 0.15f }
        return Head(centerX, centerY, size, faceX = (nose.x + centerX) / 2, mouthY = mouthY)
    }

    /** 送去修复的头部特写：以头部为中心、边长约两倍头宽（含头发与少量脖子）的正方形，超出画面时移回图内 */
    fun repairBox(head: Head, width: Int, height: Int): Box {
        val size = min((head.size * BOX_SCALE).roundToInt(), min(width, height)).coerceAtLeast(1)
        val left = (head.centerX - size / 2f).roundToInt().coerceIn(0, width - size)
        val top = (head.centerY + head.size * BOX_SHIFT - size / 2f).roundToInt().coerceIn(0, height - size)
        return Box(left, top, size)
    }

    /**
     * 贴回时替换的脸部：从眉毛上方到下巴下方、两颊之间，不含大部分头发与耳朵。
     * 下巴与下颌落在完全替换的内圈里（羽化带在脖子上缘），否则原图下巴边缘的暗块会经羽化带混回来。
     */
    fun faceEllipse(head: Head): Ellipse =
        Ellipse(head.faceX, head.centerY + head.size * 0.32f, head.size * 0.48f, head.size * 0.70f)

    /**
     * 去掉头部（下巴以下）的区域，归一化坐标；头部位置不合理（太低，可能检测错了）时返回 null。
     */
    fun belowHead(head: Head, height: Int): NormalizedRect? {
        val top = (head.chinY + head.size * 0.1f) / height
        if (top < 0.03f || top > MAX_HEAD_BOTTOM) return null
        return NormalizedRect(0f, top, 1f, 1f)
    }

    // ---------------------------------------------------------------- 贴回

    /** 从 [image] 裁出 [box]（box 必须在图内） */
    fun crop(image: Image, box: Box): Image {
        require(box.left >= 0 && box.top >= 0 && box.right <= image.width && box.bottom <= image.height) { "裁剪区域超出图片" }
        val out = IntArray(box.size * box.size)
        for (y in 0 until box.size) System.arraycopy(image.pixels, (box.top + y) * image.width + box.left, out, y * box.size, box.size)
        return Image(out, box.size, box.size)
    }

    /** 居中裁成正方形（模型偶尔不按要求的比例出图） */
    fun centerSquare(image: Image): Image {
        val side = min(image.width, image.height)
        if (image.width == image.height) return image
        return crop(image, Box((image.width - side) / 2, (image.height - side) / 2, side))
    }

    /**
     * 把模型重画的头部特写 [patch]（内容对应原图的 [box]）贴回 [image]，只替换脸部椭圆 [face] 以内：
     * 1. 居中裁成正方形，缩放到 box 大小；
     * 2. 在小范围的平移、缩放内搜索与原图最相关的位置（模型的输出常有轻微的偏移和缩放）；
     * 3. 用椭圆边缘一圈的平均颜色差校正整体色调，贴回后不出现色块；
     * 4. 椭圆内部完全替换，外圈羽化过渡。
     * 对齐后与原图脸部的相关性太低（模型改了构图、换了角度或画了别的东西）时返回 null，调用方保留原图。
     */
    fun blend(image: Image, patch: Image, box: Box, face: Ellipse): Image? {
        val original = crop(image, box)
        val square = centerSquare(patch)
        // 椭圆换算到特写内的坐标
        val local = Ellipse(face.cx - box.left, face.cy - box.top, face.rx, face.ry)
        val transform = align(original, square, local) ?: return null

        val size = box.size
        val scaled = ReferenceCleaner.resize(square, size, size)
        val warped = warp(scaled, transform.scale, transform.dx * size / ALIGN_SIDE, transform.dy * size / ALIGN_SIDE)
        val offset = colorOffset(original, warped, local)

        val out = image.pixels.copyOf()
        for (y in 0 until size) {
            for (x in 0 until size) {
                val r = local.radius(x + 0.5f, y + 0.5f)
                if (r >= 1f) continue
                val p = warped.pixels[y * size + x]
                if (p == TRANSPARENT) continue
                val w = smoothstep(1f, INNER, r)
                val k = (box.top + y) * image.width + box.left + x
                val o = out[k]
                var c = o and 0xFF000000.toInt()
                for (shift in intArrayOf(16, 8, 0)) {
                    val ov = (o ushr shift) and 0xFF
                    val pv = (((p ushr shift) and 0xFF) + offset[2 - shift / 8]).coerceIn(0f, 255f)
                    c = c or ((ov + (pv - ov) * w).roundToInt().coerceIn(0, 255) shl shift)
                }
                out[k] = c
            }
        }
        return Image(out, image.width, image.height)
    }

    /** 对齐结果：在 [ALIGN_SIDE] 尺度下的平移与缩放，以及对齐后的相关系数 */
    internal data class Transform(val scale: Float, val dx: Float, val dy: Float, val correlation: Float)

    /**
     * 在 [ALIGN_SIDE]×[ALIGN_SIDE] 的小图上搜索：把 [patch] 以中心缩放 [ALIGN_SCALES]、平移 ±[ALIGN_SHIFT] 像素，
     * 取脸部椭圆内亮度与 [original] 相关系数最高的一组，再以半像素细化。相关系数低于 [MIN_CORRELATION] 时返回 null。
     */
    internal fun align(original: Image, patch: Image, face: Ellipse): Transform? {
        val o = luma(ReferenceCleaner.resize(original, ALIGN_SIDE, ALIGN_SIDE))
        val p = luma(ReferenceCleaner.resize(patch, ALIGN_SIDE, ALIGN_SIDE))
        val k = ALIGN_SIDE.toFloat() / original.width
        val e = Ellipse(face.cx * k, face.cy * k, face.rx * k, face.ry * k)
        val mask = BooleanArray(ALIGN_SIDE * ALIGN_SIDE) { i -> e.radius(i % ALIGN_SIDE + 0.5f, i / ALIGN_SIDE + 0.5f) < 1f }

        var best = Transform(1f, 0f, 0f, -1f)
        for (s in ALIGN_SCALES) {
            for (dy in -ALIGN_SHIFT..ALIGN_SHIFT) {
                for (dx in -ALIGN_SHIFT..ALIGN_SHIFT) {
                    val c = correlation(o, p, mask, s, dx.toFloat(), dy.toFloat())
                    if (c > best.correlation) best = Transform(s, dx.toFloat(), dy.toFloat(), c)
                }
            }
        }
        // 细化：缩放 ±1.5%，平移 ±0.5 像素
        val coarse = best
        for (ds in floatArrayOf(-0.015f, 0f, 0.015f)) {
            for (ddy in floatArrayOf(-0.5f, 0f, 0.5f)) {
                for (ddx in floatArrayOf(-0.5f, 0f, 0.5f)) {
                    val s = coarse.scale + ds
                    val c = correlation(o, p, mask, s, coarse.dx + ddx, coarse.dy + ddy)
                    if (c > best.correlation) best = Transform(s, coarse.dx + ddx, coarse.dy + ddy, c)
                }
            }
        }
        return best.takeIf { it.correlation >= MIN_CORRELATION }
    }

    /** [p] 以图中心缩放 [s]、再平移 ([dx], [dy]) 后，与 [o] 在 [mask] 内的皮尔逊相关系数 */
    private fun correlation(o: FloatArray, p: FloatArray, mask: BooleanArray, s: Float, dx: Float, dy: Float): Float {
        val n = ALIGN_SIDE
        val c = n / 2f
        var count = 0
        var so = 0.0
        var sp = 0.0
        var soo = 0.0
        var spp = 0.0
        var sop = 0.0
        for (y in 0 until n) {
            for (x in 0 until n) {
                val i = y * n + x
                if (!mask[i]) continue
                val v = sample(p, n, n, (x + 0.5f - c - dx) / s + c - 0.5f, (y + 0.5f - c - dy) / s + c - 0.5f)
                if (v.isNaN()) continue
                val a = o[i].toDouble()
                count++
                so += a
                sp += v
                soo += a * a
                spp += v * v
                sop += a * v
            }
        }
        if (count < 32) return -1f
        val cov = sop - so * sp / count
        val vo = soo - so * so / count
        val vp = spp - sp * sp / count
        if (vo <= 1e-6 || vp <= 1e-6) return -1f
        return (cov / sqrt(vo * vp)).toFloat()
    }

    /** 按 [transform] 的反向映射重采样（双线性），落在 [image] 外的像素标为 [TRANSPARENT] */
    private fun warp(image: Image, scale: Float, dx: Float, dy: Float): Image {
        val w = image.width
        val h = image.height
        val c = w / 2f
        val channels = Array(3) { ch -> FloatArray(w * h) { k -> ((image.pixels[k] ushr (16 - ch * 8)) and 0xFF).toFloat() } }
        val out = IntArray(w * h) { k ->
            val x = k % w
            val y = k / w
            val sx = (x + 0.5f - c - dx) / scale + c - 0.5f
            val sy = (y + 0.5f - c - dy) / scale + c - 0.5f
            if (sx < 0f || sy < 0f || sx > w - 1f || sy > h - 1f) return@IntArray TRANSPARENT
            var px = 0xFF000000.toInt()
            for (ch in 0 until 3) {
                val v = sample(channels[ch], w, h, sx, sy).roundToInt().coerceIn(0, 255)
                px = px or (v shl (16 - ch * 8))
            }
            px
        }
        return Image(out, w, h)
    }

    /** 双线性取样；超出范围返回 NaN */
    private fun sample(values: FloatArray, w: Int, h: Int, x: Float, y: Float): Float {
        if (x < 0f || y < 0f || x > w - 1f || y > h - 1f) return Float.NaN
        val x0 = floor(x).toInt().coerceAtMost(w - 2).coerceAtLeast(0)
        val y0 = floor(y).toInt().coerceAtMost(h - 2).coerceAtLeast(0)
        val fx = x - x0
        val fy = y - y0
        val a = values[y0 * w + x0]
        val b = values[y0 * w + x0 + 1]
        val c = values[(y0 + 1) * w + x0]
        val d = values[(y0 + 1) * w + x0 + 1]
        return (a + (b - a) * fx) * (1 - fy) + (c + (d - c) * fx) * fy
    }

    /**
     * 椭圆边缘一圈（羽化带）里原图与贴片的平均颜色差（R、G、B）。只统计两边都是皮肤的像素：
     * 羽化带里还有头发和背景，模型常把它们画得深浅不同，混在一起会把脸调成别的色调。皮肤像素太少时退回统计整圈。
     */
    private fun colorOffset(original: Image, warped: Image, face: Ellipse): FloatArray {
        val lab = FloatArray(3)
        val skin = FaceTone.SkinRef.of(
            original.pixels.indices
                .filter { face.radius(it % original.width + 0.5f, it / original.width + 0.5f) < 0.5f }
                .map { k -> FloatArray(3).also { FaceTone.labOf(original.pixels[k], it) } },
        )
        fun isSkin(c: Int): Boolean {
            FaceTone.labOf(c, lab)
            return skin?.matches(lab[0], lab[1], lab[2]) == true
        }
        val ring = original.pixels.indices.filter { k ->
            val r = face.radius(k % original.width + 0.5f, k / original.width + 0.5f)
            r >= INNER && r < 1f && warped.pixels[k] != TRANSPARENT
        }
        val skinRing = ring.filter { isSkin(original.pixels[it]) && isSkin(warped.pixels[it]) }
        val used = if (skinRing.size >= MIN_SKIN_RING) skinRing else ring
        if (used.isEmpty()) return FloatArray(3)
        val sum = DoubleArray(3)
        for (k in used) {
            val o = original.pixels[k]
            val p = warped.pixels[k]
            for (ch in 0 until 3) {
                val shift = 16 - ch * 8
                sum[ch] += ((o ushr shift) and 0xFF) - ((p ushr shift) and 0xFF)
            }
        }
        return FloatArray(3) { (sum[it] / used.size).toFloat().coerceIn(-MAX_COLOR_OFFSET, MAX_COLOR_OFFSET) }
    }

    private fun luma(image: Image): FloatArray = FloatArray(image.pixels.size) {
        val c = image.pixels[it]
        0.2126f * ((c shr 16) and 0xFF) + 0.7152f * ((c shr 8) and 0xFF) + 0.0722f * (c and 0xFF)
    }

    /** [edge0] 处为 0、[edge1] 处为 1 的平滑过渡（edge0 可以大于 edge1） */
    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3 - 2 * t)
    }

    /** 眼睛一线到下巴，约为头宽的 0.78 倍 */
    private const val CHIN = 0.78f

    /** 眼睛一线到下巴底部约为眼睛到嘴角的多少倍 */
    private const val MOUTH_TO_CHIN = 1.65f

    /** 头部特写边长与头宽之比，以及中心相对眼睛一线下移的比例（让头顶的头发与下巴下方的脖子都入画） */
    private const val BOX_SCALE = 2.1f
    private const val BOX_SHIFT = 0.05f

    /** 头宽至少多少像素才值得修复（太小的脸放大后也画不出细节） */
    private const val MIN_HEAD_SIZE = 12f

    /** 全身照中下巴不会低于画面一半 */
    private const val MAX_HEAD_BOTTOM = 0.5f

    /** 对齐用的小图边长、平移范围（像素）与缩放候选 */
    internal const val ALIGN_SIDE = 96
    private const val ALIGN_SHIFT = 6
    private val ALIGN_SCALES = floatArrayOf(0.94f, 0.97f, 1f, 1.03f, 1.06f)

    /** 对齐后脸部亮度的相关系数至少多少才贴回 */
    private const val MIN_CORRELATION = 0.6f

    /** 椭圆内这个半径以内完全替换，向外羽化到 1 */
    private const val INNER = 0.72f

    /** 匀色时每个通道最多调整多少灰阶（避免模型整体偏色时贴回一块怪色） */
    private const val MAX_COLOR_OFFSET = 24f

    /** 羽化带里至少要有这么多皮肤像素，才只按皮肤匀色 */
    private const val MIN_SKIN_RING = 50

    private const val TRANSPARENT = 0
}
