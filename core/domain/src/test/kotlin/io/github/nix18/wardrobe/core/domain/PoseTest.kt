package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PoseTest {

    /** OpenPose 关节 → BlazePose 下标（与 PoseFitter 相同，测试里用来反向构造检测结果） */
    private val toBlazePose = mapOf(
        PoseJoint.NOSE to 0, PoseJoint.LEFT_EYE to 2, PoseJoint.RIGHT_EYE to 5, PoseJoint.LEFT_EAR to 7, PoseJoint.RIGHT_EAR to 8,
        PoseJoint.LEFT_SHOULDER to 11, PoseJoint.RIGHT_SHOULDER to 12, PoseJoint.LEFT_ELBOW to 13, PoseJoint.RIGHT_ELBOW to 14,
        PoseJoint.LEFT_WRIST to 15, PoseJoint.RIGHT_WRIST to 16, PoseJoint.LEFT_HIP to 23, PoseJoint.RIGHT_HIP to 24,
        PoseJoint.LEFT_KNEE to 25, PoseJoint.RIGHT_KNEE to 26, PoseJoint.LEFT_ANKLE to 27, PoseJoint.RIGHT_ANKLE to 28,
    )

    /** 把骨骼放进一张 w×h 的照片（缩放 + 平移），生成 33 个 BlazePose 关键点 */
    private fun photoOf(
        skeleton: PoseSkeleton,
        w: Float,
        h: Float,
        scale: Float,
        dx: Float,
        dy: Float,
        drop: Set<PoseJoint> = emptySet(),
    ): List<PoseFitter.Landmark?> {
        val list = MutableList<PoseFitter.Landmark?>(PoseFitter.BLAZEPOSE_LANDMARKS) { null }
        toBlazePose.forEach { (joint, index) ->
            val p = skeleton[joint] ?: return@forEach
            if (joint in drop) return@forEach
            // 骨骼坐标以画布高度为单位：x 先换回高度单位
            val x = p.x * PoseSkeleton.ASPECT * h * scale + dx
            val y = p.y * h * scale + dy
            list[index] = PoseFitter.Landmark(x.coerceIn(0f, w), y.coerceIn(0f, h), 0.99f)
        }
        // 两个不用的点（如手指）不应影响结果
        list[19] = PoseFitter.Landmark(1f, 1f, 0.99f)
        return list
    }

    @Test
    fun presetsAreCompleteAndInsideTheCanvas() {
        val presets = PosePresets.all
        assertTrue(presets.size >= 8)
        assertEquals(presets.size, presets.map { it.id }.toSet().size)
        presets.forEach { p ->
            assertEquals(PoseJoint.entries.size, p.skeleton.points.size, p.id)
            assertTrue(p.skeleton.isUsable, p.id)
            p.skeleton.points.filterNotNull().forEach { pt ->
                assertTrue(pt.x in 0f..1f && pt.y in 0f..1f, "${p.id} 超出画布：$pt")
            }
            assertTrue(p.description.isNotBlank() && p.descriptionEn.isNotBlank(), p.id)
        }
    }

    @Test
    fun photoOfAStandingPersonRoundTripsToTheSameSkeleton() {
        val stand = PosePresets.get("pose-stand")!!.skeleton
        // 人物在一张 1200×1600 的照片里偏左、缩小
        val landmarks = photoOf(stand, 1200f, 1600f, scale = 0.7f, dx = -180f, dy = 120f)
        val fitted = assertNotNull(PoseFitter.fromBlazePose(landmarks))
        assertTrue(PoseFitter.distance(stand, fitted) < 0.01f, "距离 ${PoseFitter.distance(stand, fitted)}")
        // 颈部由两肩中点得到
        val neck = fitted[PoseJoint.NECK]!!
        assertTrue(abs(neck.y - 0.232f) < 0.005f)
    }

    @Test
    fun halfBodyPhotoKeepsNormalBodyScale() {
        val stand = PosePresets.get("pose-stand")!!.skeleton
        val legs = setOf(PoseJoint.LEFT_KNEE, PoseJoint.RIGHT_KNEE, PoseJoint.LEFT_ANKLE, PoseJoint.RIGHT_ANKLE)
        val fitted = assertNotNull(PoseFitter.fromBlazePose(photoOf(stand, 1000f, 1000f, scale = 1.5f, dx = -300f, dy = -100f, drop = legs)))
        val neck = fitted[PoseJoint.NECK]!!
        val hip = fitted[PoseJoint.RIGHT_HIP]!!
        // 躯干长度与内置动作一致，而不是被放大到占满画面
        assertTrue(abs(hypot((hip.x - neck.x) * PoseSkeleton.ASPECT, hip.y - neck.y) - 0.28f) < 0.02f)
        assertNull(fitted[PoseJoint.LEFT_ANKLE])
    }

    @Test
    fun everyPresetSurvivesTheFitInsideTheCanvas() {
        PosePresets.all.forEach { preset ->
            val fitted = assertNotNull(PoseFitter.fromBlazePose(photoOf(preset.skeleton, 900f, 1600f, 1.1f, 0f, -200f)), preset.id)
            fitted.points.filterNotNull().forEach { assertTrue(it.x in 0f..1f && it.y in 0f..1f, preset.id) }
        }
    }

    @Test
    fun lowConfidenceOrMissingTorsoGivesNothing() {
        val stand = PosePresets.get("pose-stand")!!.skeleton
        val unsure = photoOf(stand, 1000f, 1400f, 1f, 0f, 0f).map { it?.copy(confidence = 0.2f) }
        assertNull(PoseFitter.fromBlazePose(unsure))
        val noHips = setOf(PoseJoint.LEFT_HIP, PoseJoint.RIGHT_HIP, PoseJoint.LEFT_KNEE, PoseJoint.RIGHT_KNEE, PoseJoint.LEFT_ANKLE, PoseJoint.RIGHT_ANKLE)
        assertNull(PoseFitter.fromBlazePose(photoOf(stand, 1000f, 1400f, 1f, 0f, 0f, drop = noHips)))
    }
}
