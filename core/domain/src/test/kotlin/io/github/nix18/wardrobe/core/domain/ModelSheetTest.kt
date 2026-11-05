package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModelSheetTest {
    @org.junit.Test
    fun detailedSceneIsSplitWithoutBackgroundExtensionOrRecentering() {
        val width = 450; val height = 200
        val pixels = IntArray(width * height) { i -> 0xFF000000.toInt() or (i * 31 and 0xFFFFFF) }
        val image = ReferenceCleaner.Image(pixels, width, height)
        val panels = kotlin.test.assertNotNull(ModelSheet.splitViews(image, 3, preserveScene = true))
        kotlin.test.assertEquals(3, panels.size)
        for (i in 0..2) for (y in 0 until height) for (x in 0 until 150)
            kotlin.test.assertEquals(pixels[y * width + i * 150 + x], panels[i].pixels[y * 150 + x])
        kotlin.test.assertNull(ModelSheet.splitViews(ReferenceCleaner.Image(IntArray(20000), 100, 200), 3, preserveScene = true))
    }


    /** 多视角试穿图：三个（或两个）全身人物并排，切开后每张 3:4、各一个人、人物居中，顺序与列一致 */
    @Test
    fun splitsMultiViewTryOnSheets() {
        val three = assertNotNull(ModelSheet.splitViews(sheet(centers = listOf(250, 820, 1330)), 3))
        assertEquals(3, three.size)
        for (view in three) {
            assertEquals(H, view.height)
            assertEquals(H * 3 / 4, view.width)
            assertEquals(1, figures(view))
            assertTrue(kotlin.math.abs(centerOfFigure(view) - view.width / 2f) <= view.width * 0.02f, "人物居中")
        }
        val two = assertNotNull(ModelSheet.splitViews(sheet(centers = listOf(420, 1180)), 2))
        assertEquals(2, two.size)
        two.forEach { assertEquals(1, figures(it)) }
        // 人物跨过切线、少画了一个人：切不开
        assertNull(ModelSheet.splitViews(sheet(centers = listOf(250, 820, 1330), arms = 1 to 540), 3))
        assertNull(ModelSheet.splitViews(sheet(centers = listOf(420, 1180)), 3))
    }

    @Test
    fun splitsFourColumnsAtTheGaps() {
        // 人物不在四等分线正中（模型很少画得刚好等宽）：切线要落在人物之间的空隙里
        val sheet = sheet(centers = listOf(190, 610, 1010, 1420))
        val split = assertNotNull(ModelSheet.split(sheet))
        assertFalse(split.evenly)
        for (view in listOf(split.front, split.side, split.back)) {
            assertEquals(H, view.height, "全身视角保持设定图的高度（同一缩放）")
            assertEquals(H * 3 / 4, view.width)
            assertEquals(1, figures(view), "每张全身图里正好一个人")
            assertTrue(centerOfFigure(view) in view.width * 0.48f..view.width * 0.52f, "人物居中")
        }
        assertEquals(1, figures(split.head))
        assertEquals(split.head.width * 4, split.head.height * 3, "头肩特写也是 3:4")
    }

    /** 模型画的人常偏在列的一侧（真机：正面人物偏左约 5%）：补成 3:4 时以人物为中心，不以列为中心 */
    @Test
    fun centersEachFigureEvenWhenItSitsOffCentreInItsColumn() {
        // 正面人物在列 [390, 800) 里偏左 75px
        val split = assertNotNull(ModelSheet.split(sheet(centers = listOf(200, 520, 1080, 1400))))
        for (view in listOf(split.front, split.side, split.back)) {
            assertEquals(H * 3 / 4, view.width)
            assertEquals(1, figures(view))
            assertTrue(kotlin.math.abs(centerOfFigure(view) - view.width / 2f) <= view.width * 0.02f, "人物居中：${centerOfFigure(view)} / ${view.width}")
        }
    }

    /**
     * 特写画得很宽、浅灰 T 恤与背景太接近（不算前景）时，切线落在 T 恤上（gpt-image-2.5 实测）：
     * 正面图从列边缘延伸会把 T 恤拉成横条纹，只能从人物外接框外侧留边处开始延伸
     */
    @Test
    fun doesNotStretchAFaintNeighbourAtTheColumnEdge() {
        val split = assertNotNull(ModelSheet.split(sheet(centers = listOf(200, 600, 1000, 1400), faintShoulders = true)))
        assertFalse(split.front.pixels.any { it == FAINT }, "正面图里没有特写的 T 恤")
        assertEquals(1, figures(split.front))
    }

    @Test
    fun treatsThinDividerLinesAsBackground() {
        val sheet = sheet(centers = listOf(200, 600, 1000, 1400), dividers = listOf(400, 800, 1200))
        val split = assertNotNull(ModelSheet.split(sheet))
        for (view in listOf(split.front, split.side, split.back)) assertEquals(1, figures(view))
    }

    @Test
    fun keepsLooseHairStrandsNearTheGap() {
        // 两列之间飘过几根发丝：仍能找到空隙
        val sheet = sheet(centers = listOf(200, 600, 1000, 1400), strayStrands = true)
        assertNotNull(ModelSheet.split(sheet))
    }

    @Test
    fun keepsOutstretchedArmsInsideTheirColumn() {
        // 侧面人物张开手臂但没碰到旁边的人：切在手臂外侧的空隙里，手臂完整留在侧面图中
        val split = assertNotNull(ModelSheet.split(sheet(centers = listOf(200, 600, 1000, 1400), arms = 2 to 260)))
        assertEquals(1, figures(split.side))
        assertEquals(1, figures(split.back))
    }

    /**
     * 模型常把特写画得比列宽，肩膀一直顶到画面左边缘（gpt-image-2.5 实测）：按列宽取 3:4、裁掉下面的胸口，
     * 不能左右延伸（边缘的衣服会被拉成横条纹）
     */
    @Test
    fun cropsAWideCloseUpInsteadOfStretchingIt() {
        val split = assertNotNull(ModelSheet.split(sheet(centers = listOf(190, 610, 1010, 1420), wideHead = true)))
        val head = split.head
        assertEquals(head.width * 4, head.height * 3)
        assertTrue(head.height < H, "裁掉了下面的胸口")
        // 衣服带横向渐变：左右延伸的话最左边一段会是同一种颜色
        val row = head.height - 2
        val left = (0 until 20).map { head.pixels[row * head.width + it] }.toSet()
        assertTrue(left.size > 1, "最左边不是被拉伸出来的同一种颜色")
    }

    @Test
    fun givesUpWhenAFigureCrossesTheCut() {
        // 侧面人物的手臂一直伸到相邻人物身上：找不到空隙，四等分线也穿过人物
        assertNull(ModelSheet.split(sheet(centers = listOf(200, 600, 1000, 1400), arms = 2 to 420)))
    }

    @Test
    fun givesUpWhenAViewIsMissing() {
        // 只画了三个人（少了背面）
        assertNull(ModelSheet.split(sheet(centers = listOf(250, 800, 1350))))
    }

    @Test
    fun mirrorsLeftToRight() {
        val image = Image(intArrayOf(1, 2, 3, 4, 5, 6), 3, 2)
        assertEquals(listOf(3, 2, 1, 6, 5, 4), ModelSheet.mirror(image).pixels.toList())
    }

    @Test
    fun detectsWhichWayTheProfileFaces() {
        fun landmarks(noseX: Float, earX: Float, confidence: Float = 0.9f) = List<PoseFitter.Landmark?>(PoseFitter.BLAZEPOSE_LANDMARKS) { i ->
            when (i) {
                0 -> PoseFitter.Landmark(noseX, 100f, confidence)
                7, 8 -> PoseFitter.Landmark(earX, 95f, confidence)
                11, 12 -> PoseFitter.Landmark(earX, 180f, confidence)
                else -> null
            }
        }
        assertEquals(false, ModelSheet.facesRight(landmarks(noseX = 260f, earX = 300f)), "鼻尖在耳朵左边：面朝左（约定方向）")
        assertEquals(true, ModelSheet.facesRight(landmarks(noseX = 340f, earX = 300f)), "鼻尖在耳朵右边：面朝右，需要翻转")
        assertNull(ModelSheet.facesRight(landmarks(noseX = 303f, earX = 300f)), "鼻尖与耳朵几乎重合，不像侧脸")
        assertNull(ModelSheet.facesRight(landmarks(noseX = 340f, earX = 300f, confidence = 0.2f)), "关键点不可信")
        assertNull(ModelSheet.facesRight(emptyList()))
    }

    // ---------------------------------------------------------------- 合成的设定图

    /**
     * 浅灰背景上的几个人物：[centers] 为各人物的中心横坐标，第一个是头肩特写（大头、宽肩），其余为全身（小头、长身体）。
     * 背景上下有轻微的明暗渐变，底部有地面阴影。
     */
    private fun sheet(
        centers: List<Int>,
        dividers: List<Int> = emptyList(),
        strayStrands: Boolean = false,
        arms: Pair<Int, Int>? = null,
        wideHead: Boolean = false,
        faintShoulders: Boolean = false,
    ): Image {
        val px = IntArray(W * H) { k ->
            val y = k / W
            val shade = (y * 12 / H)
            rgb(204 - shade, 204 - shade, 210 - shade)
        }
        fun fill(x0: Int, y0: Int, x1: Int, y1: Int, c: Int) {
            for (y in y0.coerceAtLeast(0) until y1.coerceAtMost(H)) for (x in x0.coerceAtLeast(0) until x1.coerceAtMost(W)) px[y * W + x] = c
        }
        fun disc(cx: Int, cy: Int, r: Int, c: Int) {
            for (y in cy - r..cy + r) for (x in cx - r..cx + r) {
                if (x in 0 until W && y in 0 until H && hypot((x - cx).toFloat(), (y - cy).toFloat()) <= r) px[y * W + x] = c
            }
        }
        val skin = rgb(232, 196, 176)
        val hair = rgb(40, 30, 26)
        val shirt = rgb(120, 140, 170)
        val trousers = rgb(30, 30, 36)
        centers.forEachIndexed { i, cx ->
            if (i == 0 && centers.size == ModelSheet.PANELS) {
                // 和背景很接近的浅灰 T 恤，一直延伸到正面人物旁边
                if (faintShoulders) fill(0, 520, cx + 280, H, FAINT)
                // 头肩特写
                if (wideHead) {
                    // 肩膀顶到画面左边缘、一直到底，衣服带横向渐变
                    for (x in 0 until cx + 150) fill(x, 520, x + 1, H, rgb(90 + x / 4, 120, 160))
                } else {
                    fill(cx - 150, 520, cx + 150, 760, shirt)
                }
                fill(cx - 40, 430, cx + 40, 540, skin)
                disc(cx, 330, 120, hair)
                disc(cx, 350, 100, skin)
            } else {
                disc(cx, 80, 32, hair)
                disc(cx, 86, 26, skin)
                fill(cx - 10, 110, cx + 10, 130, skin)
                fill(cx - 55, 130, cx + 55, 400, shirt)
                fill(cx - 45, 400, cx + 45, 740, trousers)
                fill(cx - 50, 740, cx + 50, 760, rgb(245, 245, 245))
                if (arms != null && i == arms.first) fill(cx - arms.second, 160, cx + arms.second, 180, skin)
            }
            // 地面阴影
            fill(cx - 90, 768, cx + 90, 780, rgb(170, 170, 176))
        }
        for (d in dividers) fill(d - 1, 0, d + 1, H, rgb(150, 150, 155))
        if (strayStrands) {
            // 第二列人物旁飘出两根细发丝（1px 宽、几十像素长）
            fill(centers[1] + 140, 60, centers[1] + 141, 110, hair)
            fill(centers[2] - 150, 70, centers[2] - 149, 100, hair)
        }
        return Image(px, W, H)
    }

    /** 图中相互分开的人物数：按列统计非背景像素，连续的非空列算一个 */
    private fun figures(image: Image): Int {
        val bg = ModelSheet.background(image)
        var count = 0
        var inside = false
        for (x in 0 until image.width) {
            val any = (0 until image.height * 95 / 100).any { y -> differs(image.pixels[y * image.width + x], bg) }
            if (any && !inside) count++
            inside = any
        }
        return count
    }

    private fun centerOfFigure(image: Image): Float {
        val bg = ModelSheet.background(image)
        val cols = (0 until image.width).filter { x -> (0 until image.height * 95 / 100).any { y -> differs(image.pixels[y * image.width + x], bg) } }
        return (cols.first() + cols.last()) / 2f
    }

    private fun differs(p: Int, bg: Int): Boolean =
        intArrayOf(16, 8, 0).any { s -> kotlin.math.abs(((p ushr s) and 0xFF) - ((bg ushr s) and 0xFF)) > 40 }

    private fun rgb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    private companion object {
        const val W = 1600
        const val H = 800

        /** 与背景只差十几的浅灰（低于前景阈值），背景各行都不是这个颜色 */
        val FAINT = (0xFF shl 24) or (183 shl 16) or (184 shl 8) or 190
    }
}
