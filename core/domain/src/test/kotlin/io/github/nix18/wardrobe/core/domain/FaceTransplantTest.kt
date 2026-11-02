package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.domain.FaceRepair.Head
import io.github.nix18.wardrobe.core.domain.ReferenceCleaner.Image
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FaceTransplantTest {

    @Test
    fun replacesBlotchedFaceWithPortraitFace() {
        val source = render(cx = 200f, cy = 180f, scale = 100f)
        // 生成结果：同一张脸平移、放大 5%、歪头 3°，脸颊和嘴角外侧有灰黄色块
        val pose = Pose(cx = 212f, cy = 171f, scale = 105f, angle = 3f)
        val clean = render(pose.cx, pose.cy, pose.scale, pose.angle)
        val target = render(pose.cx, pose.cy, pose.scale, pose.angle, blotches = true)
        // 头部定位有误差（关键点在小脸上常偏几个像素）
        val result = FaceTransplant.transplant(target, head(pose, error = 6f), source, head(Pose(200f, 180f, 100f)))
        assertNotNull(result)

        val inner = facePixels(pose, maxRadius = 0.6f)
        val toClean = meanDiff(result, clean, inner)
        val before = meanDiff(target, clean, BLOTCHES.map { pose.toImage(it.first, it.second) }.flatMap { (x, y) -> around(x, y, 3) })
        val after = meanDiff(result, clean, BLOTCHES.map { pose.toImage(it.first, it.second) }.flatMap { (x, y) -> around(x, y, 3) })
        assertTrue(toClean < 8f, "脸部与干净的脸相差 $toClean")
        assertTrue(before > 25f && after < 10f, "色块处：贴回前相差 $before，贴回后 $after")
    }

    @Test
    fun keepsNewCollarCoveringTheChin() {
        val source = render(200f, 180f, 100f)
        val pose = Pose(200f, 180f, 100f)
        val target = render(pose.cx, pose.cy, pose.scale, collar = true)
        val result = FaceTransplant.transplant(target, head(pose), source, head(pose))
        assertNotNull(result)
        // 新衣领在脖子上（模特形象这里是皮肤）：保留结果图的衣领颜色
        val (x, y) = pose.toImage(0f, 0.97f)
        val p = result.pixels[y * result.width + x]
        assertTrue(((p shr 16) and 0xFF) < 80 && (p and 0xFF) > 100, "衣领被盖掉了：#${Integer.toHexString(p)}")
    }

    @Test
    fun usesPortraitFeaturesInsteadOfMixingBoth() {
        val source = render(200f, 180f, 100f)
        val pose = Pose(200f, 180f, 100f)
        // 生成结果的眉毛更粗、位置更高：模特形象那里是额头的皮肤，但不能当成遮挡把生成的眉毛留下
        val target = render(pose.cx, pose.cy, pose.scale, thickBrows = true)
        val result = FaceTransplant.transplant(target, head(pose), source, head(pose))
        assertNotNull(result)
        val (x, y) = pose.toImage(0.18f, -0.18f)
        val p = result.pixels[y * result.width + x]
        assertTrue(((p shr 16) and 0xFF) > 180, "留下了生成结果的眉毛：#${Integer.toHexString(p)}")
    }

    @Test
    fun givesUpWhenTheFaceIsNotThere() {
        val source = render(200f, 180f, 100f)
        val pose = Pose(200f, 180f, 100f)
        val back = render(pose.cx, pose.cy, pose.scale, backOfHead = true)
        assertNull(FaceTransplant.transplant(back, head(pose), source, head(pose)))
    }

    @Test
    fun givesUpWhenTheHeadTiltsMoreThanTheSearchCovers() {
        val source = render(200f, 180f, 100f)
        val portrait = head(Pose(200f, 180f, 100f))
        // 套用动作后低头 15°：超出对齐搜索的旋转范围，亮度相关性仍有 0.83 左右（足够通过），
        // 但脸的轮廓、下巴和脖子在椭圆边缘的过渡带里整片错开，贴回会留下双重轮廓和接缝
        val tilted = Pose(200f, 180f, 100f, angle = 15f)
        assertNull(FaceTransplant.transplant(render(tilted.cx, tilted.cy, tilted.scale, tilted.angle), head(tilted), source, portrait))
        // 10° 以内能对齐，照常贴回
        val slight = Pose(200f, 180f, 100f, angle = 10f)
        assertNotNull(FaceTransplant.transplant(render(slight.cx, slight.cy, slight.scale, slight.angle), head(slight), source, portrait))
    }

    // ---------------------------------------------------------------- 合成的脸

    /** 头部位置：[cx]、[cy] 为眼睛一线的中点，[scale] 为头宽（像素），[angle] 为歪头角度（度） */
    private class Pose(val cx: Float, val cy: Float, val scale: Float, val angle: Float = 0f) {
        /** 以头宽为单位的脸部坐标 → 图像坐标 */
        fun toImage(u: Float, v: Float): Pair<Int, Int> {
            val a = Math.toRadians(angle.toDouble())
            val x = cx + (u * cos(a) - v * sin(a)).toFloat() * scale
            val y = cy + (u * sin(a) + v * cos(a)).toFloat() * scale
            return x.roundToInt() to y.roundToInt()
        }
    }

    private fun head(p: Pose, error: Float = 0f) =
        Head(p.cx + error, p.cy - error * 0.5f, p.scale, p.cx + error, mouthY = p.cy + 0.38f * p.scale + error * 0.7f)

    private fun render(
        cx: Float,
        cy: Float,
        scale: Float,
        angle: Float = 0f,
        blotches: Boolean = false,
        collar: Boolean = false,
        backOfHead: Boolean = false,
        thickBrows: Boolean = false,
    ): Image {
        val a = Math.toRadians(angle.toDouble())
        val ca = cos(a).toFloat()
        val sa = sin(a).toFloat()
        val px = IntArray(W * H) { k ->
            val dx = (k % W + 0.5f - cx) / scale
            val dy = (k / W + 0.5f - cy) / scale
            // 图像坐标 → 脸部坐标（逆旋转）
            val u = ca * dx + sa * dy
            val v = -sa * dx + ca * dy
            color(u, v, blotches, collar, backOfHead, thickBrows)
        }
        return Image(px, W, H)
    }

    private fun color(u: Float, v: Float, blotches: Boolean, collar: Boolean, backOfHead: Boolean, thickBrows: Boolean): Int {
        val bg = rgb(200, 200, 206)
        val hair = rgb(45, 32, 28)
        val inFace = hypot(u / 0.42f, (v - 0.25f) / 0.62f) < 1f
        val inNeck = kotlin.math.abs(u) < 0.2f && v > 0.7f && v < 1.4f
        val inHair = hypot(u / 0.52f, (v - 0.05f) / 0.6f) < 1f && v < 0.05f
        if (backOfHead && (inFace || inHair)) return shade(hair, texture(u, v) * 0.6f)
        if (collar && v > 0.9f && v < 1.3f && abs(u) < 0.45f) return rgb(40, 60, 140)
        if (!inFace && inHair) return shade(hair, texture(u, v) * 0.6f)
        if (!inFace && !inNeck) return bg
        // 皮肤：上亮下略暗的平滑明暗 + 纹理
        var c = shade(rgb(232, 194, 172), -12f * v + texture(u, v))
        fun near(fu: Float, fv: Float, ru: Float, rv: Float) = hypot((u - fu) / ru, (v - fv) / rv) < 1f
        if (near(-0.18f, 0f, 0.07f, 0.035f) || near(0.18f, 0f, 0.07f, 0.035f)) c = rgb(40, 30, 28)
        val browV = if (thickBrows) -0.14f else -0.09f
        val browH = if (thickBrows) 0.05f else 0.015f
        if (near(-0.18f, browV, 0.09f, browH) || near(0.18f, browV, 0.09f, browH)) c = rgb(60, 45, 40)
        if (near(0f, 0.22f, 0.05f, 0.03f)) c = shade(c, -25f)
        if (near(0f, 0.38f, 0.13f, 0.04f)) c = rgb(200, 100, 105)
        if (blotches && BLOTCHES.any { (bu, bv) -> hypot(u - bu, v - bv) < 0.07f }) c = shade(rgb(185, 170, 140), texture(u, v))
        return c
    }

    /** 确定性的细纹理：对齐靠它和五官 */
    private fun texture(u: Float, v: Float): Float {
        val n = sin(u * 91f) * cos(v * 77f) + sin((u + v) * 53f) * 0.7f
        return n * 6f
    }

    private fun shade(c: Int, d: Float): Int =
        rgb(((c shr 16) and 0xFF) + d.roundToInt(), ((c shr 8) and 0xFF) + d.roundToInt(), (c and 0xFF) + d.roundToInt())

    private fun rgb(r: Int, g: Int, b: Int) =
        (0xFF shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)

    private fun facePixels(p: Pose, maxRadius: Float): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>()
        var u = -0.42f
        while (u <= 0.42f) {
            var v = -0.37f
            while (v <= 0.87f) {
                if (hypot(u / 0.42f, (v - 0.25f) / 0.62f) < maxRadius) out += p.toImage(u, v)
                v += 0.02f
            }
            u += 0.02f
        }
        return out
    }

    private fun around(x: Int, y: Int, r: Int) = (-r..r).flatMap { dy -> (-r..r).map { dx -> (x + dx) to (y + dy) } }

    private fun meanDiff(a: Image, b: Image, points: List<Pair<Int, Int>>): Float {
        var sum = 0.0
        for ((x, y) in points) {
            val p = a.pixels[y * a.width + x]
            val q = b.pixels[y * b.width + x]
            for (shift in intArrayOf(16, 8, 0)) sum += abs(((p shr shift) and 0xFF) - ((q shr shift) and 0xFF))
        }
        return (sum / (points.size * 3)).toFloat()
    }

    private companion object {
        const val W = 420
        const val H = 420

        /** 色块的位置（脸部坐标）：两颊与嘴角外侧 */
        val BLOTCHES = listOf(-0.25f to 0.3f, 0.24f to 0.42f, -0.17f to 0.5f)
    }
}
