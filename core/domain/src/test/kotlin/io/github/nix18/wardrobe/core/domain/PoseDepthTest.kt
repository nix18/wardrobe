package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PosePoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.PoseTemplate
import io.github.nix18.wardrobe.core.model.TryOnView
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * 照片生成的动作：深度重建（[PoseDepth]）与按骨骼写出的说明（[PoseDescriber]）。
 * 真值取内置动作的骨骼，按标准人体比例把每根骨头调成同样长（内置动作的深度是手调的，加深度时没有相应缩短骨头在画面里的长度，
 * 骨头长短不一，不是刚体）；把它的深度改成 ML Kit 那样（幅度偏大、带噪声、脸部没有深度）当作照片识别的结果，
 * 重建后应回到真值附近，推算出的侧面骨骼与真值一致，写出的说明也与直接用真值写出的一致。
 */
class PoseDepthTest {

    private val face = setOf(PoseJoint.NOSE, PoseJoint.RIGHT_EYE, PoseJoint.LEFT_EYE, PoseJoint.RIGHT_EAR, PoseJoint.LEFT_EAR)

    /** ML Kit 式的深度：幅度放大 [gain] 倍，加上固定的“噪声”，脸部关键点不计算深度（这里给 0） */
    private fun mlKitLike(skeleton: PoseSkeleton, gain: Float = 3f): PoseSkeleton = PoseSkeleton(
        PoseJoint.entries.mapIndexed { i, joint ->
            skeleton[joint]?.let { p ->
                val noise = if (i % 2 == 0) 0.012f else -0.012f
                PosePoint(p.x, p.y, if (joint in face) 0f else (p.z ?: 0f) * gain + noise)
            }
        },
    )

    /** 按标准人体比例把四肢调成刚体：方向不变，长度取标准值（与 PoseDepth 的比例相同） */
    private fun rigid(skeleton: PoseSkeleton): PoseSkeleton {
        val a = PoseSkeleton.ASPECT
        val p = PoseJoint.entries.associateWith { skeleton[it] }.toMutableMap()
        val neck = p[PoseJoint.NECK]!!
        val hips = listOf(p[PoseJoint.RIGHT_HIP]!!, p[PoseJoint.LEFT_HIP]!!)
        val torso = hypot((neck.x - hips.map { it.x }.average().toFloat()) * a, neck.y - hips.map { it.y }.average().toFloat())
        listOf(
            Triple(PoseJoint.RIGHT_SHOULDER, PoseJoint.RIGHT_ELBOW, 0.572f), Triple(PoseJoint.RIGHT_ELBOW, PoseJoint.RIGHT_WRIST, 0.495f),
            Triple(PoseJoint.LEFT_SHOULDER, PoseJoint.LEFT_ELBOW, 0.572f), Triple(PoseJoint.LEFT_ELBOW, PoseJoint.LEFT_WRIST, 0.495f),
            Triple(PoseJoint.RIGHT_HIP, PoseJoint.RIGHT_KNEE, 0.778f), Triple(PoseJoint.RIGHT_KNEE, PoseJoint.RIGHT_ANKLE, 0.745f),
            Triple(PoseJoint.LEFT_HIP, PoseJoint.LEFT_KNEE, 0.778f), Triple(PoseJoint.LEFT_KNEE, PoseJoint.LEFT_ANKLE, 0.745f),
        ).forEach { (parent, child, ratio) ->
            val from = p[parent]!!
            // 原始方向用改动前的子关节（父关节可能已经挪过）
            val to = skeleton[child]!!
            val orig = skeleton[parent]!!
            val dx = (to.x - orig.x) * a
            val dy = to.y - orig.y
            val dz = to.z!! - orig.z!!
            val k = ratio * torso / kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
            p[child] = PosePoint(from.x + dx * k / a, from.y + dy * k, from.z!! + dz * k)
        }
        // 两髋、两肩与 PoseDepth 一样：宽度取标准值时深度为 0（内置动作的躯干都正对镜头）
        listOf(PoseJoint.RIGHT_HIP, PoseJoint.LEFT_HIP, PoseJoint.NECK, PoseJoint.RIGHT_SHOULDER, PoseJoint.LEFT_SHOULDER).forEach { j ->
            p[j] = p[j]!!.let { PosePoint(it.x, it.y, 0f) }
        }
        return PoseSkeleton(PoseJoint.entries.map { j -> p[j] })
    }

    private fun sideError(a: PoseSkeleton, b: PoseSkeleton): Float {
        val sa = PoseViews.project(a, TryOnView.SIDE)!!
        val sb = PoseViews.project(b, TryOnView.SIDE)!!
        val joints = PoseJoint.entries.filter { it !in face && sa[it] != null && sb[it] != null }
        return joints.maxOf { j -> hypot((sa[j]!!.x - sb[j]!!.x) * PoseSkeleton.ASPECT, sa[j]!!.y - sb[j]!!.y) }
    }

    @Test
    fun rebuiltDepthMatchesThePresets() {
        PosePresets.all.forEach { preset ->
            val truth = rigid(preset.skeleton)
            val raw = mlKitLike(truth, gain = 4f)
            val rebuilt = PoseDepth.rebuild(raw)
            PoseJoint.entries.filter { it !in face }.forEach { j ->
                val t = truth[j]!!.z!!
                val r = rebuilt[j]!!.z!!
                assertTrue(abs(t - r) < 0.02f, "${preset.id} ${j.label}：真值 $t，重建 $r")
            }
            // 侧面骨骼：重建后与真值相差很小，直接用原始深度则相差很大（手臂、腿伸得过远）
            val rebuiltError = sideError(rebuilt, truth)
            assertTrue(rebuiltError < 0.02f, "${preset.id} 侧面骨骼相差 $rebuiltError")
            if (preset.id in setOf("pose-walk", "pose-sit", "pose-arms-crossed")) {
                assertTrue(sideError(raw, truth) > 2 * rebuiltError, "${preset.id} 原始深度的侧面骨骼应明显偏离")
            }
        }
    }

    @Test
    fun skeletonWithoutDepthIsUnchanged() {
        val flat = PoseSkeleton(PosePresets.all.first().skeleton.points.map { it?.let { p -> PosePoint(p.x, p.y) } })
        assertEquals(flat, PoseDepth.rebuild(flat))
    }

    /** 按内置动作的骨骼写出的说明，与内置动作的人工说明意思一致 */
    @Test
    fun describesThePresets() {
        val expected = mapOf(
            "pose-stand" to listOf("双臂自然下垂"),
            "pose-hand-hip" to listOf("画面左侧那只手（人物的右手）叉腰、手肘向外", "画面右侧的手臂自然下垂"),
            "pose-hands-hips" to listOf("双手叉腰、手肘向外"),
            "pose-pockets" to listOf("双手放在胯部两侧（插兜）"),
            "pose-one-pocket" to listOf("画面左侧那只手（人物的右手）放在胯部（插兜）", "画面右侧的手臂自然下垂"),
            "pose-walk" to listOf("画面左侧的腿（人物的右腿）在前、画面右侧的腿在后", "画面左侧的手臂向后摆", "画面右侧的手臂向前摆"),
            "pose-arms-crossed" to listOf("双臂交叉抱在胸前"),
            "pose-wave" to listOf("画面左侧那只手（人物的右手）举过头顶", "画面右侧的手臂自然下垂"),
            "pose-cross-legs" to listOf("双腿在脚踝处交叉站立", "画面左侧那只手（人物的右手）叉腰"),
            "pose-hand-head" to listOf("画面右侧那只手（人物的左手）抬起扶在头侧", "画面左侧的手臂自然下垂"),
            "pose-sit" to listOf("坐姿", "双手放在大腿上"),
        )
        assertEquals(PosePresets.all.map { it.id }.toSet(), expected.keys)
        PosePresets.all.forEach { preset ->
            val text = assertNotNull(PoseDescriber.describe(preset.skeleton), preset.id)
            expected.getValue(preset.id).forEach { assertTrue(it in text.zh, "${preset.id}：$text") }
            assertTrue(text.en.isNotBlank())
            // 刚体化后、再当作照片识别的结果（ML Kit 式深度）重建后，写出的说明都不变
            val truth = rigid(preset.skeleton)
            assertEquals(text, PoseDescriber.describe(truth), preset.id)
            assertEquals(text, PoseDescriber.describe(PoseDepth.rebuild(mlKitLike(truth))), preset.id)
        }
    }

    /** 用户模板：骨骼深度重建；发给图像模型的说明 = 用户写的说明 + 按骨骼写出的说明，编辑页仍只显示用户写的 */
    @Test
    fun templateGuideCarriesRebuiltDepthAndDescription() {
        val walk = rigid(PosePresets.get("pose-walk")!!.skeleton)
        val template = PoseTemplate("t", "我的动作", "", mlKitLike(walk), 0, 0)
        val guide = template.toGuide()
        assertEquals("", guide.description)
        assertTrue("画面左侧的腿（人物的右腿）在前" in guide.promptText, guide.promptText)
        assertTrue("the leg on the left side of the image (the model's right leg) is forward" in guide.promptTextEn, guide.promptTextEn)
        assertTrue(sideError(guide.skeleton, walk) < 0.02f)

        val noted = template.copy(description = "边走边回头").toGuide()
        assertEquals("边走边回头", noted.description)
        assertTrue(noted.promptText.startsWith("边走边回头；"), noted.promptText)
        assertTrue(noted.promptTextEn.endsWith("(the user's note: 边走边回头)"), noted.promptTextEn)
    }
}
