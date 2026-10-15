package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.PoseFitter.Landmark
import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class FaceRepairTest {

    // ---------------------------------------------------------------- 关键点

    /** BlazePose 33 点，只填给出的下标；[hidden] 中的点可信度很低 */
    private fun landmarks(points: Map<Int, Pair<Float, Float>>, hidden: Set<Int> = emptySet()): List<Landmark?> =
        List(33) { i -> points[i]?.let { (x, y) -> Landmark(x, y, if (i in hidden) 0.1f else 0.95f) } }

    /** 正脸：头宽约 150 像素（10 像素/厘米），眼睛一线在 y=300 */
    private val frontal = landmarks(
        mapOf(
            0 to (500f to 340f), // 鼻尖
            2 to (468.5f to 300f), 5 to (531.5f to 300f), // 两眼
            3 to (452.5f to 300f), 6 to (547.5f to 300f), // 外眼角
            7 to (430f to 305f), 8 to (570f to 305f), // 两耳
            9 to (475f to 365f), 10 to (525f to 365f), // 嘴角
            11 to (300f to 550f), 12 to (700f to 550f), // 两肩
        ),
    )

    @Test
    fun locate_frontalFace() {
        val head = assertNotNull(FaceRepair.locate(frontal))
        assertTrue(abs(head.centerX - 500f) < 5f, "中心在两耳之间：${head.centerX}")
        assertTrue(abs(head.centerY - 302f) < 8f, "中心高度在眼睛一线：${head.centerY}")
        assertTrue(head.size in 130f..180f, "头宽约 150：${head.size}")
        assertTrue(abs(head.faceX - 500f) < 5f, "正脸的脸部中心与头部中心重合")
        assertEquals(365f, head.mouthY)
        assertTrue(abs(head.faceBottom - (head.centerY + (365f - head.centerY) * 1.65f)) < 1f, "下巴底部按眼睛到嘴的距离推算：${head.faceBottom}")
    }

    /** 头宽取几个线索的最大值，常估大：看得到嘴时按眼睛到嘴的距离推算下巴底部，但不低于按头宽推算的下巴 */
    @Test
    fun faceBottom_followsTheMouth() {
        val head = FaceRepair.Head(centerX = 500f, centerY = 300f, size = 200f, faceX = 500f)
        assertEquals(head.chinY, head.faceBottom, "没有嘴时按头宽推算")
        assertEquals(300f + 60f * 1.65f, head.copy(mouthY = 360f).faceBottom)
        assertEquals(head.chinY, head.copy(mouthY = 420f).faceBottom, "不低于按头宽推算的下巴")
        assertEquals(300f + 80f, head.copy(mouthY = 305f).faceBottom, "至少在眼睛下方 0.4 倍头宽")
        val scaled = head.copy(mouthY = 360f).scaled(0.5f)
        assertEquals(180f, scaled.mouthY)
        assertEquals(head.copy(mouthY = 360f).faceBottom / 2, scaled.faceBottom, 0.01f)
        assertEquals(null, head.scaled(0.5f).mouthY)
    }

    /** 侧脸（面朝画面左侧）：只看得到一只眼睛和一只耳朵，头宽主要由鼻尖到耳朵的距离推算 */
    @Test
    fun locate_profileFace() {
        val profile = landmarks(
            mapOf(
                0 to (450f to 340f),
                2 to (475f to 300f), 5 to (480f to 300f),
                7 to (545f to 305f), 8 to (548f to 306f),
            ),
            hidden = setOf(5, 8),
        )
        val head = assertNotNull(FaceRepair.locate(profile))
        assertTrue(head.size in 130f..180f, "侧脸头宽：${head.size}")
        assertTrue(abs(head.centerX - 497f) < 5f, "中心在鼻尖与耳朵之间：${head.centerX}")
        assertTrue(head.faceX < head.centerX - 10f, "脸部中心偏向鼻子一侧")
    }

    @Test
    fun locate_needsNoseAndEyesOrEars() {
        assertNull(FaceRepair.locate(landmarks(mapOf(2 to (468f to 300f), 5 to (531f to 300f)))), "没有鼻子")
        assertNull(FaceRepair.locate(landmarks(mapOf(0 to (500f to 340f), 11 to (300f to 550f), 12 to (700f to 550f)))), "只有鼻子和肩")
        assertNull(FaceRepair.locate(landmarks(mapOf(0 to (500f to 340f), 2 to (468f to 300f)), hidden = setOf(0))), "鼻子可信度太低")
    }

    @Test
    fun repairBox_coversHairAndChinAndStaysInside() {
        val head = assertNotNull(FaceRepair.locate(frontal))
        val box = FaceRepair.repairBox(head, 1000, 2000)
        assertTrue(box.size in (head.size * 2).toInt()..(head.size * 2.3f).toInt(), "边长约两倍头宽：${box.size}")
        assertTrue(box.top <= head.centerY - head.size * 0.85f, "头顶的头发在框内")
        assertTrue(box.bottom >= head.chinY + head.size * 0.1f, "下巴与少量脖子在框内")
        assertTrue(abs(box.left + box.size / 2f - head.centerX) < 2f, "左右居中")

        // 靠近画面边缘时移回图内
        val corner = FaceRepair.repairBox(head.copy(centerX = 40f, centerY = 50f, faceX = 40f), 1000, 2000)
        assertEquals(0, corner.left)
        assertEquals(0, corner.top)
        // 画面比特写还小时缩小到画面尺寸
        val tiny = FaceRepair.repairBox(head, 200, 260)
        assertEquals(200, tiny.size)
    }

    /** 下巴与下巴两侧在完全替换的内圈里（羽化带在脖子上），原图下巴边缘的暗块不会经羽化带混回来 */
    @Test
    fun faceEllipse_fullyReplacesTheChin() {
        val head = assertNotNull(FaceRepair.locate(frontal))
        val face = FaceRepair.faceEllipse(head)
        assertTrue(face.radius(head.faceX, head.chinY) < 0.72f, "下巴：${face.radius(head.faceX, head.chinY)}")
        for (side in listOf(-1, 1)) {
            val r = face.radius(head.faceX + side * head.size * 0.18f, head.chinY - head.size * 0.06f)
            assertTrue(r < 0.75f, "下巴两侧：$r")
        }
        assertTrue(face.radius(head.faceX, head.chinY + head.size * 0.2f) < 1f, "延伸到脖子上缘")
        assertTrue(face.radius(head.faceX, head.centerY - head.size * 0.45f) >= 1f, "不含额头上方的头发")
    }

    @Test
    fun belowHead_startsUnderTheChin() {
        val head = assertNotNull(FaceRepair.locate(frontal))
        val rect = assertNotNull(FaceRepair.belowHead(head, 2000))
        assertTrue(rect.top * 2000 > head.chinY, "从下巴以下开始")
        assertEquals(0f, rect.left)
        assertEquals(1f, rect.right)
        assertEquals(1f, rect.bottom)
        assertNull(FaceRepair.belowHead(head.copy(centerY = 1500f), 2000), "头在画面下半部分多半是检测错了")
    }

    // ---------------------------------------------------------------- 贴回

    /** 示例场景：平滑背景 + 两只“眼睛”与“嘴”的暗斑（让脸有结构，可以对齐） */
    private fun scene(x: Float, y: Float): Float {
        fun blob(cx: Float, cy: Float, sx: Float, sy: Float, a: Float) =
            a * exp(-((x - cx) * (x - cx) / (2 * sx * sx) + (y - cy) * (y - cy) / (2 * sy * sy)))
        return 130 + 25 * sin(x / 40f) + 20 * cos(y / 55f) +
            blob(268f, 260f, 7f, 5f, -60f) + blob(332f, 260f, 7f, 5f, -60f) +
            blob(300f, 300f, 5f, 10f, -25f) + blob(300f, 330f, 18f, 5f, -45f)
    }

    private fun rgb(g: Float, extra: Float = 0f): Int {
        val r = (g + 20 + extra).roundToInt().coerceIn(0, 255)
        val gg = (g + extra).roundToInt().coerceIn(0, 255)
        val b = (g - 15 + extra).roundToInt().coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (gg shl 8) or b
    }

    private val width = 600
    private val height = 800
    private val head = FaceRepair.Head(centerX = 300f, centerY = 262f, size = 150f, faceX = 300f)

    /** 额头上方的头发（场景坐标） */
    private fun isHair(x: Float, y: Float) = y < 235f

    /** 原图：场景 + 脸上的 2px 格纹（±6 灰阶），模拟多轮编辑留下的伪影；[hair] 不为 null 时额头上方是这个颜色的头发 */
    private fun damaged(hair: Int? = null) = Image(
        IntArray(width * height) { k ->
            val x = k % width
            val y = k / width
            val artifact = if ((x + y) % 2 == 0) 6f else -6f
            if (hair != null && isHair(x + 0.5f, y + 0.5f)) hair else rgb(scene(x + 0.5f, y + 0.5f) + artifact)
        },
        width,
        height,
    )

    /**
     * 模型重画的头部特写（[side]×[side]）：没有格纹，但整体偏亮 [brighten] 灰阶，
     * 内容相对原图放大 [zoom] 倍并平移 ([tx], [ty]) 像素（原图尺度）；[hair] 不为 null 时额头上方是这个颜色的头发。
     */
    private fun repaired(box: FaceRepair.Box, side: Int, zoom: Float, tx: Float, ty: Float, brighten: Float, hair: Int? = null): Image {
        val c = box.size / 2f
        val k = box.size.toFloat() / side
        return Image(
            IntArray(side * side) { i ->
                // 特写坐标 → 原图特写坐标 p，内容 q 满足 p = c + zoom·(q − c) + t
                val px = (i % side + 0.5f) * k
                val py = (i / side + 0.5f) * k
                val qx = (px - tx - c) / zoom + c
                val qy = (py - ty - c) / zoom + c
                if (hair != null && isHair(box.left + qx, box.top + qy)) hair else rgb(scene(box.left + qx, box.top + qy), brighten)
            },
            side,
            side,
        )
    }

    private fun Image.green(x: Int, y: Int) = (pixels[y * width + x] shr 8) and 0xFF

    @Test
    fun blend_alignsColourMatchesAndReplacesOnlyTheFace() {
        val original = damaged()
        val box = FaceRepair.repairBox(head, width, height)
        val face = FaceRepair.faceEllipse(head)
        val patch = repaired(box, side = 512, zoom = 1.03f, tx = 5f, ty = -4f, brighten = 8f)
        val result = assertNotNull(FaceRepair.blend(original, patch, box, face))

        var before = 0.0
        var after = 0.0
        var n = 0
        for (y in 0 until height) {
            for (x in 0 until width) {
                val r = face.radius(x + 0.5f, y + 0.5f)
                if (r < 0.6f) {
                    val truth = scene(x + 0.5f, y + 0.5f)
                    before += abs(original.green(x, y) - truth)
                    after += abs(result.green(x, y) - truth)
                    n++
                } else if (x < box.left || x >= box.right || y < box.top || y >= box.bottom) {
                    assertEquals(original.pixels[y * width + x], result.pixels[y * width + x], "特写以外不变 ($x, $y)")
                }
            }
        }
        assertTrue(n > 1000)
        assertTrue(before / n > 5.5, "原图脸上有格纹：${before / n}")
        assertTrue(after / n < 2.5, "对齐、匀色后接近干净的场景：${after / n}")
    }

    /**
     * 羽化带上方是头发，模型画的头发比原图浅得多（常见：发色、发丝的明暗都会变）：
     * 匀色只按皮肤计算，脸仍然校正到原图的肤色，不被头发带偏。
     */
    @Test
    fun blend_matchesColourOnSkinOnly() {
        val original = damaged(hair = 0xFF1E1914.toInt())
        val box = FaceRepair.repairBox(head, width, height)
        val face = FaceRepair.faceEllipse(head)
        val patch = repaired(box, side = 512, zoom = 1f, tx = 0f, ty = 0f, brighten = 8f, hair = 0xFF5A5046.toInt())
        val result = assertNotNull(FaceRepair.blend(original, patch, box, face))

        var error = 0.0
        var n = 0
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (face.radius(x + 0.5f, y + 0.5f) >= 0.6f) continue
                error += result.green(x, y) - scene(x + 0.5f, y + 0.5f)
                n++
            }
        }
        assertTrue(n > 1000)
        assertTrue(abs(error / n) < 1.5, "脸的整体亮度与原图一致：${error / n}")
    }

    /** 模型返回的不是正方形时居中裁成正方形再贴回 */
    @Test
    fun blend_acceptsNonSquarePatches() {
        val box = FaceRepair.repairBox(head, width, height)
        val square = repaired(box, side = 480, zoom = 1f, tx = 0f, ty = 0f, brighten = 0f)
        val wide = Image(
            IntArray(560 * 480) { k ->
                val x = k % 560 - 40
                if (x in 0 until 480) square.pixels[(k / 560) * 480 + x] else 0xFF000000.toInt()
            },
            560,
            480,
        )
        assertEquals(480, FaceRepair.centerSquare(wide).width)
        assertNotNull(FaceRepair.blend(damaged(), wide, box, FaceRepair.faceEllipse(head)))
    }

    /** 模型画了别的东西（这里是随机噪声）时不贴回 */
    @Test
    fun blend_rejectsUnrelatedPatches() {
        val box = FaceRepair.repairBox(head, width, height)
        val random = Random(3)
        val noise = Image(IntArray(256 * 256) { rgb(random.nextInt(40, 220).toFloat()) }, 256, 256)
        assertNull(FaceRepair.blend(damaged(), noise, box, FaceRepair.faceEllipse(head)))
    }
}
