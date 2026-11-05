package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 模特设定图的切分（纯 Kotlin，便于在 JVM 上测试）。
 *
 * 生成模特时一次调用画出一张横版设定图：从左到右四个等宽的列，依次是头肩特写、正面全身、侧面全身、背面全身，纯色背景。
 * 同一次生成画出的几个视角天然是同一个人、同一身衣服（多视图设定图 turnaround sheet 的做法），
 * 不再由正面形象逐个改出侧面、背面，每个视角都只经过一代生成。这里把它切成单独的图：
 * 1. 背景色取画面边缘的中位数；在缩小的副本上标出与背景色差异明显的像素（前景）；
 * 2. 统计每一列的前景像素数，在四等分线附近找没有前景的空隙作为切线（贯穿上下的细分隔线当作背景）；
 *    空隙不明显时，四等分线本身落在空白处也可以用；切线穿过人物时放弃；
 * 3. 全身的三个视角保持同样的缩放：取整列的全部高度，左右按边缘像素延伸补成 3:4，以人物外接框的中心为画面中心
 *    （模型画的人常偏在列的一侧，按列居中时正面人物偏左约 5%，试穿图随底图一起偏）。延伸只从人物外接框外侧留一点边开始：
 *    特写画得很宽时，浅灰 T 恤与背景太接近、不算前景，切线会落在 T 恤上，从列边缘延伸会把它拉成横条纹；
 *    头肩特写裁到人物范围（留边）后同样补成 3:4。
 *
 * 多视角试穿图（[splitViews]）用同样的办法切开：几个视角在同一张图里一起画出来，穿法、动作和光线共享上下文，
 * 每个视角仍只比模特形象多一代生成。
 */
object ModelSheet {

    /** 切好的四张图；[evenly] 为 true 表示没找到明显的空隙，按四等分切开（切线处仍是空白） */
    class Split(val head: Image, val front: Image, val side: Image, val back: Image, val evenly: Boolean)

    /** 切分设定图；不像四列人物（列数不对、切线穿过人物、某一列没有完整的人）时返回 null */
    fun split(sheet: Image): Split? {
        val columns = columns(sheet, PANELS) ?: return null
        // 全身的三列人物要占到画面高度的一半以上
        if (columns.boxes.drop(1).any { it.bottom - it.top < columns.smallHeight * MIN_FIGURE_HEIGHT }) return null
        val bodies = columns.panels.drop(1).zip(columns.boxes.drop(1)).map { (cols, box) -> bodyPanel(sheet, cols, box, columns.scale) }
        val head = headPanel(sheet, columns.panels[0], columns.boxes[0], columns.smallHeight.toFloat() / sheet.height, columns.scale)
        return Split(head, bodies[0], bodies[1], bodies[2], columns.evenly)
    }

    /**
     * 切开多视角试穿图：[count] 个等宽的列，每列一个全身人物，从左到右与请求的视角顺序一致。
     * 每张补成 3:4、人物居中；切线穿过人物、某一列没有完整的人时返回 null
     */
    fun splitViews(sheet: Image, count: Int, preserveScene: Boolean = false): List<Image>? {
        require(count >= 2) { "count must be >= 2" }
        if (preserveScene) {
            // 复杂场景无法用“与灰底不同的像素”定位人物。按明确约定的等宽分栏切图，保留场景像素，不补边或重心裁剪。
            val panelAspect = sheet.width.toFloat() / count / sheet.height
            if (panelAspect !in 0.60f..0.90f || sheet.width < count * 64) return null
            return (0 until count).map { i ->
                val left = sheet.width * i / count
                val right = sheet.width * (i + 1) / count
                val width = right - left
                val pixels = IntArray(width * sheet.height)
                for (y in 0 until sheet.height) sheet.pixels.copyInto(pixels, y * width, y * sheet.width + left, y * sheet.width + right)
                Image(pixels, width, sheet.height)
            }
        }
        val columns = columns(sheet, count) ?: return null
        if (columns.boxes.any { it.bottom - it.top < columns.smallHeight * MIN_FIGURE_HEIGHT }) return null
        return columns.panels.zip(columns.boxes).map { (cols, box) -> bodyPanel(sheet, cols, box, columns.scale) }
    }

    /** 各列在原图中的范围、列中人物在缩小图中的外接框，以及缩小图到原图的比例 */
    private class Columns(val panels: List<IntRange>, val boxes: List<Box>, val scale: Float, val smallHeight: Int, val evenly: Boolean)

    /** 把横版图切成 [count] 列：在等分线附近的空隙处切开，每一列都要有人物 */
    private fun columns(sheet: Image, count: Int): Columns? {
        if (sheet.width < sheet.height) return null
        val bg = background(sheet)
        val small = ReferenceCleaner.resize(sheet, min(ANALYSIS_WIDTH, sheet.width), max(1, sheet.height * min(ANALYSIS_WIDTH, sheet.width) / sheet.width))
        val mask = foreground(small, bg)
        val profile = columnProfile(mask, small.width, small.height)
        val cuts = findCuts(profile, small.width, small.height, count) ?: return null
        // 换算回原图坐标
        val scale = sheet.width.toFloat() / small.width
        val edges = listOf(0) + cuts.first.map { (it * scale).roundToInt().coerceIn(1, sheet.width - 1) } + listOf(sheet.width)
        val panels = (0 until count).map { i -> trimDividers(sheet, bg, edges[i] until edges[i + 1]) }
        val boxes = panels.map { cols -> bbox(mask, small.width, small.height, (cols.first / scale).toInt(), ((cols.last + 1) / scale).toInt()) ?: return null }
        return Columns(panels, boxes, scale, small.height, cuts.second)
    }

    /** 全身视角：取整列高度补成 3:4。列比 3:4 宽时以人物为中心取 3:4；窄时整列都取、左右延伸，延伸后人物在画面正中 */
    private fun bodyPanel(sheet: Image, cols: IntRange, box: Box, scale: Float): Image {
        val w = sheet.height * 3 / 4
        val center = ((box.left + box.right) / 2f * scale).roundToInt().coerceIn(cols.first, cols.last + 1)
        return if (cols.count() > w) {
            val x0 = (center - w / 2).coerceIn(cols.first, cols.last + 1 - w)
            padToPortrait(sheet, x0, x0 + w, 0, sheet.height)
        } else {
            val margin = (sheet.height * BODY_MARGIN).roundToInt()
            val x0 = max(cols.first, (box.left * scale).roundToInt() - margin)
            val x1 = min(cols.last + 1, (box.right * scale).roundToInt() + margin)
            padToPortrait(sheet, x0, x1, 0, sheet.height, center)
        }
    }

    /** 左右翻转（侧面画成面朝右时改成约定的面朝画面左侧） */
    fun mirror(image: Image): Image {
        val w = image.width
        return Image(IntArray(image.pixels.size) { k -> image.pixels[(k / w) * w + (w - 1 - k % w)] }, w, image.height)
    }

    /**
     * 侧面人物是否面朝画面右侧（约定面朝左侧，模型偶尔画反，翻转即可）：鼻尖在耳朵右边即面朝右。
     * [landmarks] 为姿态检测的 BlazePose 关键点；鼻子、耳朵或肩膀不够可信，或鼻尖与耳朵几乎重合（不像侧脸）时返回 null，不处理。
     */
    fun facesRight(landmarks: List<PoseFitter.Landmark?>): Boolean? {
        fun point(index: Int) = landmarks.getOrNull(index)?.takeIf { it.confidence >= PoseFitter.DEFAULT_MIN_CONFIDENCE }
        val nose = point(NOSE) ?: return null
        val ears = listOfNotNull(point(LEFT_EAR), point(RIGHT_EAR)).ifEmpty { return null }
        val shoulders = listOfNotNull(point(LEFT_SHOULDER), point(RIGHT_SHOULDER)).ifEmpty { return null }
        // 头部尺度：鼻尖到肩膀的竖直距离；侧脸的鼻尖比耳朵靠前约这个距离的一半
        val scale = abs(shoulders.map { it.y }.average().toFloat() - nose.y)
        val dx = nose.x - ears.map { it.x }.average().toFloat()
        if (scale <= 0f || abs(dx) < scale * MIN_PROFILE_OFFSET) return null
        return dx > 0
    }

    /** 背景色：上边缘与左右边缘上半部分像素的各通道中位数（下边缘常有地面阴影） */
    internal fun background(image: Image): Int {
        val w = image.width
        val h = image.height
        val samples = ArrayList<Int>()
        val step = max(1, w / 400)
        for (y in 0 until max(1, h / 50)) for (x in 0 until w step step) samples += image.pixels[y * w + x]
        for (y in 0 until h * 6 / 10 step max(1, h / 300)) {
            samples += image.pixels[y * w]
            samples += image.pixels[y * w + w - 1]
        }
        fun median(shift: Int) = samples.map { (it ushr shift) and 0xFF }.sorted()[samples.size / 2]
        return (0xFF shl 24) or (median(16) shl 16) or (median(8) shl 8) or median(0)
    }

    /** 与背景色任一通道相差超过 [FOREGROUND_DIFF] 的像素 */
    private fun foreground(image: Image, bg: Int): BooleanArray = BooleanArray(image.pixels.size) { k ->
        val p = image.pixels[k]
        var d = 0
        for (shift in intArrayOf(16, 8, 0)) d = max(d, abs(((p ushr shift) and 0xFF) - ((bg ushr shift) and 0xFF)))
        d > FOREGROUND_DIFF
    }

    /**
     * 每一列的前景像素数，只统计中间一段高度（上下边缘的阴影、地面不算）。
     * 两侧都是空白的窄条计为 0：分隔线（缩小后颜色变淡、覆盖不全，按“贯穿上下”判断不可靠）或飘到两列之间的发丝
     */
    private fun columnProfile(mask: BooleanArray, w: Int, h: Int): IntArray {
        val top = h / 50
        val bottom = h - h * 6 / 100
        val counts = IntArray(w) { x -> (top until bottom).count { y -> mask[y * w + x] } }
        val empty = max(1, (h * EMPTY_COLUMN).roundToInt())
        val maxNarrow = max(1, (w * DIVIDER_WIDTH).roundToInt())
        var x = 0
        while (x < w) {
            if (counts[x] > empty) {
                var end = x
                while (end + 1 < w && counts[end + 1] > empty) end++
                val isolated = x > 0 && end < w - 1
                if (isolated && end - x + 1 <= maxNarrow) for (i in x..end) counts[i] = 0
                x = end + 1
            } else {
                x++
            }
        }
        return counts
    }

    /**
     * [count] - 1 条切线（缩小图坐标）：每条等分线附近（±1/8 宽）找最宽的空隙，切在空隙中间。
     * 找不到空隙时，等分线本身是空白也可以；第二个值表示是否用了等分。都不行时返回 null。
     */
    private fun findCuts(profile: IntArray, w: Int, h: Int, count: Int): Pair<List<Int>, Boolean>? {
        val empty = max(1, (h * EMPTY_COLUMN).roundToInt())
        val cuts = ArrayList<Int>()
        var evenly = false
        for (i in 1 until count) {
            val expected = w * i / count
            val range = (expected - w / 8).coerceAtLeast(1)..(expected + w / 8).coerceAtMost(w - 2)
            var best: IntRange? = null
            var x = range.first
            while (x <= range.last) {
                if (profile[x] <= empty) {
                    var end = x
                    while (end + 1 <= range.last && profile[end + 1] <= empty) end++
                    val run = x..end
                    if (best == null || run.count() > best.count() ||
                        (run.count() == best.count() && abs((run.first + run.last) / 2 - expected) < abs((best.first + best.last) / 2 - expected))
                    ) {
                        best = run
                    }
                    x = end + 1
                } else {
                    x++
                }
            }
            val cut = when {
                best != null && best.count() >= MIN_GAP -> (best.first + best.last) / 2
                profile[expected] <= empty -> expected.also { evenly = true }
                else -> return null
            }
            cuts += cut
        }
        // 切线要从左到右排开，相邻两列不能太窄
        if (cuts.zipWithNext().any { (a, b) -> b - a < w / 8 } || cuts.first() < w / 8 || w - cuts.last() < w / 8) return null
        return cuts to evenly
    }

    private class Box(val left: Int, val top: Int, val right: Int, val bottom: Int)

    /**
     * 去掉列范围 [cols] 两端贯穿上下的分隔线（只看两端各 [DIVIDER_SEARCH] 宽度内）：切线常正好落在分隔线上，
     * 留在边上会被补边延伸成一条色带
     */
    private fun trimDividers(image: Image, bg: Int, cols: IntRange): IntRange {
        val reach = max(2, (cols.count() * DIVIDER_SEARCH).roundToInt())
        val top = image.height / 50
        val bottom = image.height - image.height * 6 / 100
        val step = max(1, (bottom - top) / 200)
        fun isDivider(x: Int): Boolean {
            var hit = 0
            var total = 0
            for (y in top until bottom step step) {
                total++
                val p = image.pixels[y * image.width + x]
                var d = 0
                for (shift in intArrayOf(16, 8, 0)) d = max(d, abs(((p ushr shift) and 0xFF) - ((bg ushr shift) and 0xFF)))
                if (d > FOREGROUND_DIFF) hit++
            }
            return hit >= total * DIVIDER_COVERAGE
        }
        var first = cols.first
        var last = cols.last
        // 从边上往里找：最外侧 reach 列内最后一条分隔线之外的都去掉
        for (x in cols.first until (cols.first + reach).coerceAtMost(cols.last)) if (isDivider(x)) first = x + 1
        for (x in cols.last downTo (cols.last - reach).coerceAtLeast(cols.first)) if (isDivider(x)) last = x - 1
        return if (last - first > cols.count() / 2) first..last else cols
    }

    /** 缩小图中 [x0, x1) 列范围内前景的外接框（不含下边缘的地面阴影）；没有前景时返回 null */
    private fun bbox(mask: BooleanArray, w: Int, h: Int, x0: Int, x1: Int): Box? {
        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        val maxY = h - h * 3 / 100
        for (y in 0 until maxY) for (x in x0.coerceAtLeast(0) until x1.coerceAtMost(w)) {
            if (!mask[y * w + x]) continue
            left = min(left, x)
            right = max(right, x + 1)
            top = min(top, y)
            bottom = max(bottom, y + 1)
        }
        // 零星的噪点不算人物
        if (right < 0 || (right - left) * (bottom - top) < MIN_FIGURE_AREA * w * h) return null
        return Box(left, top, right, bottom)
    }

    /**
     * 原图 [x0, x1) × [y0, y1) 补成 3:4 竖图，原图的 [center] 列落在画面正中：宽度不够时左右按各行最外侧的像素延伸
     * （背景的明暗渐变和地面阴影随之延续），超出画面的部分裁掉
     */
    private fun padToPortrait(image: Image, x0: Int, x1: Int, y0: Int, y1: Int, center: Int = (x0 + x1) / 2): Image {
        val h = y1 - y0
        val w = (h * 3 / 4).coerceAtLeast(1)
        val offset = w / 2 - (center - x0)
        val out = IntArray(w * h)
        for (y in 0 until h) {
            val row = (y0 + y) * image.width
            for (x in 0 until w) {
                val sx = (x - offset + x0).coerceIn(x0, x1 - 1)
                out[y * w + x] = image.pixels[row + sx]
            }
        }
        return Image(out, w, h)
    }

    /**
     * 头肩特写：从人物外接框顶部（留边）起取 3:4（[ky]、[kx] 为缩小图到原图的换算）。
     * 模型常把特写画得比列宽、肩膀一直顶到画面边缘：这时不左右延伸（边缘的衣服会被拉成横条纹），
     * 而是按列宽取 3:4、裁掉下面的胸口，脸在画面里反而更大
     */
    private fun headPanel(image: Image, cols: IntRange, box: Box, ky: Float, kx: Float): Image {
        val top = (box.top / ky).roundToInt()
        val bottom = (box.bottom / ky).roundToInt()
        val margin = ((bottom - top) * HEAD_MARGIN).roundToInt()
        val y0 = (top - margin).coerceAtLeast(0)
        val y1 = (bottom + margin).coerceAtMost(image.height)
        val left = (box.left * kx).roundToInt().coerceAtLeast(cols.first)
        val right = (box.right * kx).roundToInt().coerceAtMost(cols.last + 1)
        // 取 4 的倍数，宽高正好 3:4
        val h = min(y1 - y0, cols.count() * 4 / 3) / 4 * 4
        val w = h * 3 / 4
        val center = (left + right) / 2
        val x0 = (center - w / 2).coerceIn(cols.first, cols.last + 1 - w)
        return padToPortrait(image, x0, x0 + w, y0, y0 + h)
    }

    /** 设定图的列数：头肩特写、正面、侧面、背面 */
    const val PANELS = 4

    /** BlazePose 关键点下标 */
    private const val NOSE = 0
    private const val LEFT_EAR = 7
    private const val RIGHT_EAR = 8
    private const val LEFT_SHOULDER = 11
    private const val RIGHT_SHOULDER = 12

    /** 鼻尖与耳朵的横向距离至少为头部尺度的这个比例才算侧脸 */
    private const val MIN_PROFILE_OFFSET = 0.15f

    /** 分析用的缩小宽度 */
    private const val ANALYSIS_WIDTH = 640

    /** 与背景相差多少灰阶算前景（浅灰 T 恤等与背景接近的衣物可能漏掉，但头发、皮肤、裤子足以确定人物所在的列） */
    private const val FOREGROUND_DIFF = 28

    /** 一列的前景像素不超过高度的这个比例算空白（发丝、噪点） */
    private const val EMPTY_COLUMN = 0.004f

    /** 空隙至少几列（缩小图）才可靠 */
    private const val MIN_GAP = 3

    /** 分隔线：在原图中覆盖高度的比例；缩小图中当作空白的窄条最宽多少（占画面宽度） */
    private const val DIVIDER_COVERAGE = 0.85f
    private const val DIVIDER_WIDTH = 0.008f

    /** 在列两端多宽的范围内找分隔线（列宽的比例） */
    private const val DIVIDER_SEARCH = 0.04f

    /** 全身人物至少占画面高度的比例 */
    private const val MIN_FIGURE_HEIGHT = 0.5f

    /** 人物外接框至少占缩小图面积的比例（排除噪点） */
    private const val MIN_FIGURE_AREA = 0.004f

    /** 头肩特写四周留边（人物高度的比例） */
    private const val HEAD_MARGIN = 0.06f

    /** 全身视角左右延伸前，在人物外接框外保留的背景宽度 / 设定图高度（人物边缘颜色接近背景的部分也留在里面） */
    private const val BODY_MARGIN = 0.03f
}
