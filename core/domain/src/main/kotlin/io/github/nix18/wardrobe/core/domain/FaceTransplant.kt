package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.FaceRepair.Head
import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 把模特形象里的脸按像素贴回生成结果（纯 Kotlin，便于在 JVM 上测试）。
 *
 * 图像模型每次编辑都会把整张图重画一遍：上一轮的瑕疵被编码进去再放大，多轮生成后脸上出现灰黄色块、阴影和网格纹，
 * 让模型再重画一次脸（[FaceRepair.blend]）也只是多一代。这里不再让模型画脸，而是把试穿结果的脸换成模特同一视角形象里的脸：
 * 脸永远是模特形象本身，不随生成轮数累积伪影。
 * 1. 头部位置只用于粗定位：全身照里脸很小，人体关键点的误差常超过头宽的 10%，也算不准歪头的角度；
 * 2. 在脸部椭圆内按亮度相关性搜索平移、缩放与小角度旋转，精确对齐；相关性不够（转了头、换了表情或构图）时放弃；
 * 3. 结果图上遮住皮肤的东西（新衣领、垂下的发丝）保留结果图；
 * 4. 按羽化带里两边皮肤的颜色差小幅匀色，羽化贴回。
 */
object FaceTransplant {

    /**
     * 把 [source]（模特形象，头部为 [sourceHead]）中的脸贴到 [target]（生成结果，头部为 [targetHead]）的同一位置。
     * @return 贴好的新图；对不上或脸大部分被遮住时返回 null（调用方另行处理）
     */
    fun transplant(target: Image, targetHead: Head, source: Image, sourceHead: Head): Image? {
        val box = FaceRepair.repairBox(targetHead, target.width, target.height)
        val face = FaceRepair.local(FaceRepair.faceEllipse(targetHead), box)
        val original = FaceRepair.crop(target, box)
        val patch = resample(source, sourceHead, box, targetHead)
        val transform = FaceRepair.align(original, patch, face, SEARCH) ?: return null
        // 粗定位与对齐合成一次变换，从原图只取样一次（两次双线性插值叠加，脸会明显发虚）
        val warped = render(source, sourceHead, box, targetHead, transform)
        val keep = occlusion(original, warped, face, targetHead.size) ?: return null
        val offset = FaceRepair.colorOffset(original, warped, face, MAX_COLOR_OFFSET)
        // 色差只用于脸的边缘与周围衔接：脸中间保持模特形象原来的肤色，否则生成结果的整体偏色会跟着带进脸里
        return FaceRepair.composite(target, box, face, warped, offset, keep, offsetFrom = OFFSET_FROM)
    }

    /**
     * 按两边头部的位置与大小，把 [source] 中对应 [box]（[target] 坐标）的区域重采样成 box 大小的贴片（双线性），
     * 落在 [source] 外的像素标为透明。锚点取脸的中线与眼睛一线；大小优先按眼睛到嘴的距离（比头宽准）。
     */
    internal fun resample(source: Image, sourceHead: Head, box: FaceRepair.Box, targetHead: Head): Image {
        val k = scaleOf(sourceHead, targetHead)
        val size = box.size
        val w = source.width
        val h = source.height
        val out = IntArray(size * size) { i ->
            val sx = sourceHead.faceX + (box.left + i % size + 0.5f - targetHead.faceX) * k - 0.5f
            val sy = sourceHead.centerY + (box.top + i / size + 0.5f - targetHead.centerY) * k - 0.5f
            if (sx < 0f || sy < 0f || sx > w - 1f || sy > h - 1f) return@IntArray FaceRepair.TRANSPARENT
            bilinear(source, sx, sy)
        }
        return Image(out, size, size)
    }

    /**
     * 按粗定位（见 [resample]）再叠加对齐结果 [t]（与 [FaceRepair.warp] 相同的映射），从 [source] 直接取样出 [box] 大小的贴片
     * （Catmull-Rom 双三次插值），落在 [source] 外的像素标为透明
     */
    private fun render(source: Image, sourceHead: Head, box: FaceRepair.Box, targetHead: Head, t: FaceRepair.Transform): Image {
        val k = scaleOf(sourceHead, targetHead)
        val size = box.size
        val c = size / 2f
        val dx = t.dx * size / FaceRepair.ALIGN_SIDE
        val dy = t.dy * size / FaceRepair.ALIGN_SIDE
        val rad = Math.toRadians(t.angle.toDouble())
        val cos = kotlin.math.cos(rad).toFloat()
        val sin = kotlin.math.sin(rad).toFloat()
        val out = IntArray(size * size) { i ->
            val u = i % size + 0.5f - c - dx
            val v = i / size + 0.5f - c - dy
            // 贴片中的位置（像素下标），再换算到 source
            val px = (cos * u + sin * v) / t.scale + c - 0.5f
            val py = (-sin * u + cos * v) / t.scale + c - 0.5f
            if (px < 0f || py < 0f || px > size - 1f || py > size - 1f) return@IntArray FaceRepair.TRANSPARENT
            val sx = sourceHead.faceX + (box.left + px + 0.5f - targetHead.faceX) * k - 0.5f
            val sy = sourceHead.centerY + (box.top + py + 0.5f - targetHead.centerY) * k - 0.5f
            if (sx < 0f || sy < 0f || sx > source.width - 1f || sy > source.height - 1f) return@IntArray FaceRepair.TRANSPARENT
            bicubic(source, sx, sy)
        }
        return Image(out, size, size)
    }

    /** Catmull-Rom 双三次取样（[x]、[y] 为像素下标坐标，边缘处按最近的像素延伸） */
    private fun bicubic(image: Image, x: Float, y: Float): Int {
        val w = image.width
        val h = image.height
        val x0 = floor(x).toInt()
        val y0 = floor(y).toInt()
        val wx = cubicWeights(x - x0)
        val wy = cubicWeights(y - y0)
        val acc = FloatArray(3)
        for (j in 0 until 4) {
            val row = (y0 - 1 + j).coerceIn(0, h - 1) * w
            for (i in 0 until 4) {
                val p = image.pixels[row + (x0 - 1 + i).coerceIn(0, w - 1)]
                val weight = wx[i] * wy[j]
                acc[0] += ((p shr 16) and 0xFF) * weight
                acc[1] += ((p shr 8) and 0xFF) * weight
                acc[2] += (p and 0xFF) * weight
            }
        }
        return (0xFF shl 24) or
            (acc[0].roundToInt().coerceIn(0, 255) shl 16) or
            (acc[1].roundToInt().coerceIn(0, 255) shl 8) or
            acc[2].roundToInt().coerceIn(0, 255)
    }

    private fun cubicWeights(t: Float): FloatArray {
        fun near(d: Float) = 1.5f * d * d * d - 2.5f * d * d + 1f
        fun far(d: Float) = -0.5f * d * d * d + 2.5f * d * d - 4f * d + 2f
        return floatArrayOf(far(1 + t), near(t), near(1 - t), far(2 - t))
    }

    /** [source] 上的长度 / [target] 上的长度 */
    private fun scaleOf(source: Head, target: Head): Float {
        val s = source.mouthY?.minus(source.centerY)
        val t = target.mouthY?.minus(target.centerY)
        val k = if (s != null && t != null && s > 0f && t > 0f) s / t else source.size / target.size
        return k.coerceIn(MIN_SCALE, MAX_SCALE)
    }

    /**
     * 每个像素保留原图的比例：结果图上不是皮肤、模特形象对应处却是皮肤的地方，是新出现的遮挡（衣领、发丝）。
     * 先做开运算去掉对齐误差在五官边缘留下的细条，只留从椭圆外伸进来的部分，再羽化；
     * 内圈被遮住太多（口罩、围巾、识别不出皮肤）时返回 null。
     */
    internal fun occlusion(original: Image, warped: Image, face: FaceRepair.Ellipse, headSize: Float): FloatArray? {
        val size = original.width
        val lab = FloatArray(3)
        val skin = FaceTone.SkinRef.of(
            warped.pixels.indices
                .filter { face.radius(it % size + 0.5f, it / size + 0.5f) < 0.5f && warped.pixels[it] != FaceRepair.TRANSPARENT }
                .map { k -> FloatArray(3).also { FaceTone.labOf(warped.pixels[k], it) } },
        ) ?: return null
        fun isSkin(c: Int): Boolean {
            FaceTone.labOf(c, lab)
            return skin.matches(lab[0], lab[1], lab[2])
        }
        // 在比椭圆稍大的范围里找：衣领、发丝要能延伸到椭圆外面
        val occluded = BooleanArray(size * size) { k ->
            val r = face.radius(k % size + 0.5f, k / size + 0.5f)
            val p = warped.pixels[k]
            r < REACH && p != FaceRepair.TRANSPARENT && isSkin(p) && !isSkin(original.pixels[k])
        }
        val r = max(1, (OPEN_RADIUS * headSize).roundToInt())
        val opened = fromOutside(dilate(erode(occluded, size, r), size, r + 1), size, face)
        var inner = 0
        var covered = 0
        for (k in opened.indices) {
            if (face.radius(k % size + 0.5f, k / size + 0.5f) >= INNER) continue
            inner++
            if (opened[k]) covered++
        }
        if (inner == 0 || covered > MAX_OCCLUDED * inner) return null
        return feather(opened, size, max(1, r / 2))
    }

    /**
     * 只留下从脸部椭圆外面伸进来的遮挡（与椭圆外的遮挡像素连通）：衣领从脖子上来，发丝从头发里垂下来；
     * 椭圆里孤立的几块是两边五官（眉形、眼形）的细微差别，要换成模特形象的五官，不能留下生成的五官拼成“混合脸”
     */
    private fun fromOutside(mask: BooleanArray, size: Int, face: FaceRepair.Ellipse): BooleanArray {
        val out = BooleanArray(size * size)
        val queue = ArrayDeque<Int>()
        for (k in mask.indices) {
            if (mask[k] && face.radius(k % size + 0.5f, k / size + 0.5f) >= 1f) {
                out[k] = true
                queue.addLast(k)
            }
        }
        while (queue.isNotEmpty()) {
            val k = queue.removeFirst()
            val x = k % size
            val y = k / size
            for ((nx, ny) in arrayOf(x - 1 to y, x + 1 to y, x to y - 1, x to y + 1)) {
                if (nx !in 0 until size || ny !in 0 until size) continue
                val n = ny * size + nx
                if (mask[n] && !out[n]) {
                    out[n] = true
                    queue.addLast(n)
                }
            }
        }
        return out
    }

    private fun bilinear(image: Image, x: Float, y: Float): Int {
        val w = image.width
        val x0 = floor(x).toInt().coerceIn(0, w - 2)
        val y0 = floor(y).toInt().coerceIn(0, image.height - 2)
        val fx = x - x0
        val fy = y - y0
        val a = image.pixels[y0 * w + x0]
        val b = image.pixels[y0 * w + x0 + 1]
        val c = image.pixels[(y0 + 1) * w + x0]
        val d = image.pixels[(y0 + 1) * w + x0 + 1]
        var px = 0xFF000000.toInt()
        for (shift in intArrayOf(16, 8, 0)) {
            fun ch(p: Int) = ((p ushr shift) and 0xFF).toFloat()
            val v = (ch(a) + (ch(b) - ch(a)) * fx) * (1 - fy) + (ch(c) + (ch(d) - ch(c)) * fx) * fy
            px = px or (v.roundToInt().coerceIn(0, 255) shl shift)
        }
        return px
    }

    private fun erode(mask: BooleanArray, size: Int, r: Int): BooleanArray = morph(mask, size, r, all = true)

    private fun dilate(mask: BooleanArray, size: Int, r: Int): BooleanArray = morph(mask, size, r, all = false)

    /** 方形结构元素的腐蚀（[all]）或膨胀，横竖分两遍 */
    private fun morph(mask: BooleanArray, size: Int, r: Int, all: Boolean): BooleanArray {
        fun pass(src: BooleanArray, horizontal: Boolean): BooleanArray = BooleanArray(size * size) { k ->
            val x = k % size
            val y = k / size
            var hit = all
            for (d in -r..r) {
                val xx = if (horizontal) x + d else x
                val yy = if (horizontal) y else y + d
                val v = xx in 0 until size && yy in 0 until size && src[yy * size + xx]
                if (all && !v) { hit = false; break }
                if (!all && v) { hit = true; break }
            }
            hit
        }
        return pass(pass(mask, true), false)
    }

    /** 掩码羽化成 0～1 的权重（盒式模糊两遍） */
    private fun feather(mask: BooleanArray, size: Int, r: Int): FloatArray {
        var cur = FloatArray(size * size) { if (mask[it]) 1f else 0f }
        repeat(2) {
            val tmp = FloatArray(size * size)
            for (y in 0 until size) for (x in 0 until size) {
                var sum = 0f
                for (d in -r..r) sum += cur[y * size + (x + d).coerceIn(0, size - 1)]
                tmp[y * size + x] = sum / (2 * r + 1)
            }
            val out = FloatArray(size * size)
            for (y in 0 until size) for (x in 0 until size) {
                var sum = 0f
                for (d in -r..r) sum += tmp[(y + d).coerceIn(0, size - 1) * size + x]
                out[y * size + x] = sum / (2 * r + 1)
            }
            cur = out
        }
        return FloatArray(size * size) { min(1f, cur[it] * 1.5f) }
    }

    /** 对齐的搜索范围：粗定位误差大，平移、缩放的范围比修复时宽，并允许 ±8° 以内的歪头 */
    private val SEARCH = FaceRepair.AlignSearch(
        shift = 9,
        scales = floatArrayOf(0.88f, 0.91f, 0.94f, 0.97f, 1f, 1.03f, 1.06f, 1.09f, 1.12f),
        angles = floatArrayOf(-8f, -4f, 0f, 4f, 8f),
        minCorrelation = 0.7f,
    )

    /** 两边头部大小之比的合理范围 */
    private const val MIN_SCALE = 0.6f
    private const val MAX_SCALE = 1.6f

    /** 匀色时每个通道最多调整多少灰阶：模特形象本身就是要保留的肤色，只校正光线的整体差别 */
    private const val MAX_COLOR_OFFSET = 12f

    /** 归一化半径从这里开始逐渐加上色差，到羽化带（[INNER]）加满 */
    private const val OFFSET_FROM = 0.45f

    /** 遮挡掩码开运算的半径（头宽的比例） */
    private const val OPEN_RADIUS = 0.03f

    /** 找遮挡的范围（归一化半径）：比椭圆稍大，才能判断遮挡是不是从椭圆外伸进来的 */
    private const val REACH = 1.2f

    /** 脸部内圈（与 [FaceRepair] 的完全替换区一致）被遮住超过这个比例时不贴回 */
    private const val INNER = 0.72f
    private const val MAX_OCCLUDED = 0.3f
}
