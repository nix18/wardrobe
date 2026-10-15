package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.Test

class FaceToneTest {

    private val width = 400
    private val height = 500

    /** 眼睛一线在 y=150，头宽 150 */
    private val head = FaceRepair.Head(centerX = 200f, centerY = 150f, size = 150f, faceX = 200f)
    private val s = head.size
    private val cx = head.faceX
    private val eyeY = head.centerY

    /** 两颊的参考肤色（L*、a*、b*），色相约 49° */
    private val skin = floatArrayOf(75f, 14f, 16f)

    /** 以脸部中心为原点、头宽为单位的坐标 */
    private fun u(x: Float) = (x - cx) / s
    private fun v(y: Float) = (y - eyeY) / s

    private fun inFace(x: Float, y: Float) = hypot(u(x) / 0.46f, (v(y) - 0.22f) / 0.60f) < 1f
    private fun inNeck(x: Float, y: Float) = abs(u(x)) < 0.22f && v(y) > 0.7f && v(y) < 1.6f
    private fun near(x: Float, y: Float, du: Float, dv: Float, r: Float) = hypot(u(x) - du, v(y) - dv) < r

    /**
     * 合成的脸（CIELAB）：浅灰背景、额头上方的头发、红润的脸。[flawed] 时加上多轮生成常见的问题：
     * 右侧嘴角外偏黄（只是色相）、左侧下巴边缘一块柔和的暗区、脖子比脸黄；另有不应被改动的左颊腮红和嘴唇。
     * [darkLeftNeck] 时左半边脖子比右半边暗（光从右侧来），不应因左右对称被提亮。
     */
    private fun lab(x: Float, y: Float, flawed: Boolean, darkLeftNeck: Boolean = false): FloatArray = when {
        hypot(u(x) - BLUSH.first, v(y) - BLUSH.second) < 0.06f && inFace(x, y) -> floatArrayOf(75f, 19f, 14f)
        hypot(u(x) / 0.12f, (v(y) - 0.50f) / 0.035f) < 1f -> floatArrayOf(55f, 35f, 18f)
        flawed && near(x, y, YELLOW.first, YELLOW.second, 0.14f) && inFace(x, y) -> floatArrayOf(75f, 9f, 20f)
        inFace(x, y) -> {
            val d = if (flawed) hypot(u(x) - DARK.first, v(y) - DARK.second) else 9f
            floatArrayOf(skin[0] - DARK_DIP * exp(-d * d / (2 * 0.10f * 0.10f)), skin[1], skin[2])
        }
        inNeck(x, y) -> when {
            flawed -> floatArrayOf(70f, 10f, 20f)
            darkLeftNeck && u(x) < 0f -> floatArrayOf(62f, skin[1], skin[2])
            else -> skin
        }
        v(y) < -0.2f && abs(u(x)) < 0.55f -> floatArrayOf(20f, 3f, 5f)
        else -> floatArrayOf(85f, 0f, 2f)
    }

    private fun image(flawed: Boolean, darkLeftNeck: Boolean = false) = Image(
        IntArray(width * height) { k ->
            val p = lab(k % width + 0.5f, k / width + 0.5f, flawed, darkLeftNeck)
            FaceTone.rgbOf(p[0], p[1], p[2], 0xFF)
        },
        width,
        height,
    )

    /** 以 ([du], [dv])（头宽为单位）为中心、半径 3 像素内的平均 L*、a*、b* 与色相 */
    private fun Image.sample(du: Float, dv: Float): FloatArray {
        val x0 = cx + du * s
        val y0 = eyeY + dv * s
        val sum = FloatArray(3)
        val px = FloatArray(3)
        var n = 0
        for (y in (y0 - 3).toInt()..(y0 + 3).toInt()) {
            for (x in (x0 - 3).toInt()..(x0 + 3).toInt()) {
                if (hypot(x + 0.5f - x0, y + 0.5f - y0) > 3f) continue
                FaceTone.labOf(pixels[y * width + x], px)
                for (c in 0 until 3) sum[c] += px[c]
                n++
            }
        }
        val l = sum[0] / n
        val a = sum[1] / n
        val b = sum[2] / n
        return floatArrayOf(l, a, b, Math.toDegrees(atan2(b, a).toDouble()).toFloat())
    }

    private val refHue = Math.toDegrees(atan2(skin[2], skin[1]).toDouble()).toFloat()

    @Test
    fun lab_roundTrips() {
        val px = FloatArray(3)
        for (c in listOf(0xFFC89682.toInt(), 0xFF2A2A2A.toInt(), 0xFFFFFFFF.toInt(), 0xFF6080A0.toInt())) {
            FaceTone.labOf(c, px)
            assertEquals(c, FaceTone.rgbOf(px[0], px[1], px[2], 0xFF), "%08x".format(c))
        }
    }

    @Test
    fun even_pullsYellowPatchesBackToTheCheekTone() {
        val before = image(flawed = true)
        val after = FaceTone.even(before, head, frontal = true)
        val b = before.sample(YELLOW.first, YELLOW.second)
        val a = after.sample(YELLOW.first, YELLOW.second)
        assertTrue(b[3] - refHue > 15f, "偏黄：${b[3]}")
        assertTrue(a[3] - refHue < 5f, "转回两颊的色相：${b[3]} → ${a[3]}")
        assertTrue(abs(hypot(a[1], a[2]) - hypot(b[1], b[2])) < 1f, "彩度不变")
        assertTrue(abs(a[0] - b[0]) < 1.5f, "亮度基本不变：${b[0]} → ${a[0]}")
    }

    @Test
    fun even_liftsTheDarkPatchAtTheChinEdge() {
        val before = image(flawed = true)
        val after = FaceTone.even(before, head, frontal = true)
        val dark = before.sample(DARK.first, DARK.second)[0]
        val lifted = after.sample(DARK.first, DARK.second)[0]
        val mirror = after.sample(-DARK.first, DARK.second)[0]
        assertTrue(lifted - dark > 7f, "暗块提亮：$dark → $lifted")
        assertTrue(mirror - lifted < 4f, "与另一侧对称位置接近：$lifted / $mirror")

        // 侧脸不用镜像参考，仍按脸部均值与允许的自然衰减提亮
        val profile = FaceTone.even(before, head, frontal = false).sample(DARK.first, DARK.second)[0]
        assertTrue(profile - dark > 4f, "侧脸也提亮：$dark → $profile")
    }

    @Test
    fun even_keepsBlushLipsAndBackground() {
        val before = image(flawed = true)
        val after = FaceTone.even(before, head, frontal = true)
        val blushBefore = before.sample(BLUSH.first, BLUSH.second)
        val blushAfter = after.sample(BLUSH.first, BLUSH.second)
        assertTrue(abs(blushAfter[3] - blushBefore[3]) < 1f, "腮红比参考更红润，不转色相：${blushBefore[3]} → ${blushAfter[3]}")
        assertTrue(abs(blushAfter[0] - blushBefore[0]) < 1.5f, "腮红亮度不变")
        val lipsBefore = before.sample(0f, 0.50f)
        val lipsAfter = after.sample(0f, 0.50f)
        for (c in 0 until 3) assertTrue(abs(lipsAfter[c] - lipsBefore[c]) < 0.5f, "嘴唇不变：${lipsBefore.toList()} → ${lipsAfter.toList()}")

        for ((x, y) in listOf(5 to 5, 200 to 480, 330 to 150, 200 to 110)) {
            assertEquals(before.pixels[y * width + x], after.pixels[y * width + x], "背景与头发不变 ($x, $y)")
        }
        // 两颊参考区不变
        assertEquals(before.pixels[(eyeY + 0.2f * s).toInt() * width + (cx + 0.2f * s).toInt()], after.pixels[(eyeY + 0.2f * s).toInt() * width + (cx + 0.2f * s).toInt()])
    }

    @Test
    fun even_turnsTheNeckOnlyPartly() {
        val before = image(flawed = true)
        val after = FaceTone.even(before, head, frontal = true)
        val b = before.sample(0f, 1.0f)
        val a = after.sample(0f, 1.0f)
        val turned = b[3] - a[3]
        assertTrue(turned in 3f..10f, "脖子偏黄部分转回，保留比脸略黄的自然差别：${b[3]} → ${a[3]}")
        assertTrue(abs(a[0] - b[0]) < 1f, "脖子不提亮：${b[0]} → ${a[0]}")
    }

    /**
     * 头宽估大（这里大了 30%）时，按头宽推算的轮廓会延伸到脖子上：靠嘴的位置推算下巴底部，
     * 脖子不按对侧提亮，脸的下缘附近提亮量连续变化，不出现一条过渡带。
     */
    @Test
    fun even_staysOnTheFaceWhenTheHeadIsOverestimated() {
        val big = head.copy(size = s * 1.3f, mouthY = eyeY + 0.50f * s)
        val before = image(flawed = false, darkLeftNeck = true)
        val after = FaceTone.even(before, big, frontal = true)
        val neck = after.sample(-0.12f, 0.95f)[0] - before.sample(-0.12f, 0.95f)[0]
        assertTrue(neck < 1f, "下巴下方的脖子不提亮：$neck")

        val x = (cx - 0.12f * s).toInt()
        val px = FloatArray(3)
        fun lightness(im: Image, y: Int): Float {
            FaceTone.labOf(im.pixels[y * width + x], px)
            return px[0]
        }
        val lift = ((eyeY + 0.55f * s).toInt()..(eyeY + 1.0f * s).toInt()).map { lightness(after, it) - lightness(before, it) }
        val jump = lift.zipWithNext { a, b -> abs(b - a) }.max()
        assertTrue(jump < 1.5f, "提亮量连续变化：$lift")
    }

    @Test
    fun even_leavesAnEvenFaceAlone() {
        val before = image(flawed = false)
        val after = FaceTone.even(before, head, frontal = true)
        var changed = 0
        for (k in before.pixels.indices) if (before.pixels[k] != after.pixels[k]) changed++
        assertTrue(changed < 50, "肤色均匀的脸几乎不改：$changed 个像素")
    }

    @Test
    fun even_needsSkin() {
        val grey = Image(IntArray(width * height) { 0xFF808080.toInt() }, width, height)
        assertSame(grey, FaceTone.even(grey, head, frontal = true), "找不到参考肤色时返回原图")
        val tiny = head.copy(size = 5f)
        val face = image(flawed = true)
        assertSame(face, FaceTone.even(face, tiny, frontal = true), "头太小时返回原图")
    }

    private companion object {
        /** 左颊腮红、右侧嘴角外的偏黄色块、左侧下巴边缘暗区的中心（头宽为单位） */
        val BLUSH = -0.27f to 0.36f
        val YELLOW = 0.27f to 0.52f
        val DARK = -0.16f to 0.66f

        /** 下巴边缘暗区中心比周围暗多少 L* */
        const val DARK_DIP = 12f
    }
}
