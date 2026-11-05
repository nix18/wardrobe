package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PosePoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * 按骨骼写出动作的文字说明（中文与英文），写法与内置动作相同：用“画面左侧/右侧”指明是哪只手、哪条腿（以正面视角为准），
 * 发给图像模型时再按视角改写（见 ImagePrompts.poseTextForView）。
 *
 * 照片生成的动作没有说明，只靠骨骼图：各视角分别生成时，侧面、背面骨骼里朝向镜头的手臂只剩一个点，模型各猜各的，
 * 三个视角的动作就对不上。所以给它补上与骨骼一致的说明，作为各视角共同的依据。只写判断得有把握的部分，拿不准的不写。
 * 需要带深度的骨骼（先经过 [PoseDepth.rebuild]），没有深度时不判断前后。
 */
object PoseDescriber {

    data class Description(val zh: String, val en: String)

    private enum class Arm { HEAD, OVERHEAD, CROSSED, HIP, THIGH, POCKET, FORWARD, SIDEWAYS, SWING_FORWARD, SWING_BACK, DOWN }

    private enum class Side(val zhHand: String, val zhArm: String, val zhLeg: String, val enHand: String, val enArm: String, val enLeg: String) {
        RIGHT(
            "画面左侧那只手（人物的右手）", "画面左侧的手臂", "画面左侧的腿（人物的右腿）",
            "the hand on the left side of the image (the model's right hand)", "the arm on the left side of the image",
            "the leg on the left side of the image (the model's right leg)",
        ),
        LEFT(
            "画面右侧那只手（人物的左手）", "画面右侧的手臂", "画面右侧的腿（人物的左腿）",
            "the hand on the right side of the image (the model's left hand)", "the arm on the right side of the image",
            "the leg on the right side of the image (the model's left leg)",
        ),
    }

    /** @return 一条也判断不出来时为 null */
    fun describe(skeleton: PoseSkeleton): Description? {
        val p = Points(skeleton)
        val torso = p.torso() ?: return null
        val sitting = p.sitting(torso)
        val arms = Side.entries.associateWith { p.arm(it, torso, sitting) }
        val zh = mutableListOf<String>()
        val en = mutableListOf<String>()
        if (sitting) {
            zh += "坐姿：大腿向前，小腿自然垂下"
            en += "sitting with the thighs pointing forward and the lower legs hanging down"
        }
        armClauses(arms, zh, en)
        if (!sitting) legClauses(p, torso, zh, en)
        if (zh.isEmpty()) return null
        return Description(zh.joinToString("，"), en.joinToString("; "))
    }

    /** 照片模板只描述可见的二维位置，不把透视缩短或实验性深度推断成坐、走、插兜等语义。 */
    fun describePhoto(skeleton: PoseSkeleton): Description? {
        val p = Points(skeleton)
        val torso = p.torso() ?: return null
        val zh = mutableListOf<String>()
        val en = mutableListOf<String>()
        Side.entries.forEach { side ->
            val right = side == Side.RIGHT
            val shoulder = p[if (right) PoseJoint.RIGHT_SHOULDER else PoseJoint.LEFT_SHOULDER]
            val wrist = p[if (right) PoseJoint.RIGHT_WRIST else PoseJoint.LEFT_WRIST]
            if (shoulder != null && wrist != null) {
                val height = (wrist.y - shoulder.y) / torso
                val z = when { height < -0.15f -> "高于肩部"; height < 0.25f -> "接近肩部高度"; else -> "低于肩部" }
                val e = when { height < -0.15f -> "above the shoulder"; height < 0.25f -> "near shoulder height"; else -> "below the shoulder" }
                zh += "${side.zhHand}的手腕$z，手肘弯曲方向以骨骼为准"
                en += "${side.enHand} has its wrist $e; follow the skeleton for the elbow bend"
            }
        }
        val rk = p[PoseJoint.RIGHT_KNEE]
        val lk = p[PoseJoint.LEFT_KNEE]
        if (rk != null && lk != null && abs(rk.y - lk.y) > 0.12f * torso) {
            val (higher, lower) = if (rk.y < lk.y) Side.RIGHT to Side.LEFT else Side.LEFT to Side.RIGHT
            zh += "${higher.zhLeg}的膝盖高于${lower.zhLeg.substringBefore("（")}，保持两腿的不对称姿态"
            en += "the knee of ${higher.enLeg} is higher than the other knee; preserve the asymmetric legs"
        }
        if (zh.isEmpty()) return null
        zh += "可见关节的位置以正面骨骼为准，缺失关节与深度不能确定坐姿、站姿或支撑物"
        en += "visible joint positions follow the front skeleton; missing joints and depth do not establish sitting, standing or a support object"
        return Description(zh.joinToString("，"), en.joinToString("; "))
    }

    private fun armClauses(arms: Map<Side, Arm?>, zh: MutableList<String>, en: MutableList<String>) {
        val r = arms[Side.RIGHT]
        val l = arms[Side.LEFT]
        if (r != null && r == l && r != Arm.SWING_FORWARD && r != Arm.SWING_BACK) {
            val (z, e) = when (r) {
                Arm.HEAD -> "双手抬起扶在头上" to "both hands raised to the head"
                Arm.OVERHEAD -> "双手举过头顶" to "both hands raised above the head"
                Arm.CROSSED -> "双臂交叉抱在胸前" to "arms crossed over the chest"
                Arm.HIP -> "双手叉腰、手肘向外" to "both hands on the hips with the elbows pointing out"
                Arm.THIGH -> "双手放在大腿上" to "both hands resting on the thighs"
                Arm.POCKET -> "双手放在胯部两侧（插兜）" to "both hands at the hips, as if in the pockets"
                Arm.FORWARD -> "双臂向前伸出" to "both arms reaching forward"
                Arm.SIDEWAYS -> "双臂向两侧平举" to "both arms raised out to the sides"
                else -> "双臂自然下垂" to "both arms hanging relaxed"
            }
            zh += z
            en += e
            return
        }
        Side.entries.forEach { side ->
            val arm = arms[side] ?: return@forEach
            val (z, e) = when (arm) {
                Arm.HEAD -> "${side.zhHand}抬起扶在头侧" to "${side.enHand} is raised to the side of the head"
                Arm.OVERHEAD -> "${side.zhHand}举过头顶" to "${side.enHand} is raised above the head"
                Arm.CROSSED -> "${side.zhArm}横在胸前" to "${side.enArm} is folded across the chest"
                Arm.HIP -> "${side.zhHand}叉腰、手肘向外" to "${side.enHand} rests on the hip with the elbow pointing out"
                Arm.THIGH -> "${side.zhHand}放在大腿上" to "${side.enHand} rests on the thigh"
                Arm.POCKET -> "${side.zhHand}放在胯部（插兜）" to "${side.enHand} is at the hip, as if in the pocket"
                Arm.FORWARD -> "${side.zhArm}向前伸出" to "${side.enArm} reaches forward"
                Arm.SIDEWAYS -> "${side.zhArm}向侧面平举" to "${side.enArm} is raised out to the side"
                Arm.SWING_FORWARD -> "${side.zhArm}向前摆" to "${side.enArm} swings forward"
                Arm.SWING_BACK -> "${side.zhArm}向后摆" to "${side.enArm} swings back"
                Arm.DOWN -> "${side.zhArm}自然下垂" to "${side.enArm} hangs relaxed"
            }
            zh += z
            en += e
        }
    }

    private fun legClauses(p: Points, torso: Float, zh: MutableList<String>, en: MutableList<String>) {
        val ra = p[PoseJoint.RIGHT_ANKLE] ?: return
        val la = p[PoseJoint.LEFT_ANKLE] ?: return
        val rh = p[PoseJoint.RIGHT_HIP]
        val lh = p[PoseJoint.LEFT_HIP]
        // 正面视角人物的右侧在画面左侧；两只脚踝左右换了位置就是交叉腿
        if (rh != null && lh != null && rh.x < lh.x && ra.x > la.x + 0.01f) {
            zh += "双腿在脚踝处交叉站立"
            en += "standing with the legs crossed at the ankles"
            return
        }
        val dz = (ra.z ?: return) - (la.z ?: return)
        if (abs(dz) > STEP * torso) {
            val (front, back) = if (dz < 0f) Side.RIGHT to Side.LEFT else Side.LEFT to Side.RIGHT
            zh += "${front.zhLeg}在前、${back.zhLeg.substringBefore("（")}在后，像在迈步"
            en += "${front.enLeg} is forward and ${back.enLeg.substringBefore(" (")} is behind, mid-stride"
        }
    }

    // 阈值按内置动作的骨骼校准（以躯干长度为单位），见 PoseDescriberTest
    private const val STEP = 0.3f

    /** 以画布高度为单位的三维坐标（x 乘以宽高比） */
    private class Points(private val skeleton: PoseSkeleton) {
        operator fun get(joint: PoseJoint): PosePoint? = skeleton[joint]?.let { PosePoint(it.x * PoseSkeleton.ASPECT, it.y, it.z) }

        fun torso(): Float? {
            val neck = get(PoseJoint.NECK) ?: return null
            val hips = listOfNotNull(get(PoseJoint.RIGHT_HIP), get(PoseJoint.LEFT_HIP)).takeIf { it.isNotEmpty() } ?: return null
            return hypot(neck.x - hips.map { it.x }.average().toFloat(), neck.y - hips.map { it.y }.average().toFloat()).takeIf { it > 0f }
        }

        /** 两边大腿都接近水平（膝盖与髋差不多高） */
        fun sitting(torso: Float): Boolean {
            val hips = listOf(get(PoseJoint.RIGHT_HIP), get(PoseJoint.LEFT_HIP))
            val knees = listOf(get(PoseJoint.RIGHT_KNEE), get(PoseJoint.LEFT_KNEE))
            if (hips.any { it == null } || knees.any { it == null }) return false
            // 屈膝朝向相机时，单腿也会在照片里缩短；不能只用“大腿短”判成坐姿。
            if (abs(knees[0]!!.y - knees[1]!!.y) > 0.12f * torso) return false
            return hips.zip(knees).all { (hip, knee) ->
                knee!!.y - hip!!.y in (0.15f * torso)..(0.5f * torso)
            }
        }

        fun arm(side: Side, torso: Float, sitting: Boolean): Arm? {
            val right = side == Side.RIGHT
            val s = get(if (right) PoseJoint.RIGHT_SHOULDER else PoseJoint.LEFT_SHOULDER) ?: return null
            val e = get(if (right) PoseJoint.RIGHT_ELBOW else PoseJoint.LEFT_ELBOW) ?: return null
            val w = get(if (right) PoseJoint.RIGHT_WRIST else PoseJoint.LEFT_WRIST) ?: return null
            val h = get(if (right) PoseJoint.RIGHT_HIP else PoseJoint.LEFT_HIP) ?: return null
            val neck = get(PoseJoint.NECK) ?: return null
            val nose = get(PoseJoint.NOSE)
            val ear = get(if (right) PoseJoint.RIGHT_EAR else PoseJoint.LEFT_EAR) ?: nose
            // 朝身体外侧为正
            val outward = if (right) -1f else 1f
            val sz = s.z
            val wz = w.z
            val elbowOut = (abs(e.x - neck.x) - abs(s.x - neck.x)) / torso
            val wristAcross = (w.x - neck.x) * -outward / torso
            return when {
                ear != null && dist(w, ear) < 0.45f * torso && w.y < s.y -> Arm.HEAD
                nose != null && w.y < nose.y - 0.15f * torso -> Arm.OVERHEAD
                wristAcross > -0.1f && w.y < h.y - 0.2f * torso -> Arm.CROSSED
                sitting && thigh(side)?.let { dist(w, it) < 0.3f * torso } == true -> Arm.THIGH
                elbowOut > 0.25f && dist(w, h) < 0.5f * torso && w.y > h.y - 0.5f * torso -> Arm.HIP
                !sitting && dist(w, h) < 0.3f * torso && elbowOut < 0.25f && w.y > h.y - 0.15f * torso -> Arm.POCKET
                (w.x - s.x) * outward > 0.6f * torso && w.y < s.y + 0.15f * torso -> Arm.SIDEWAYS
                sz != null && wz != null && wz - sz < -0.5f * torso && w.y < h.y - 0.1f * torso -> Arm.FORWARD
                w.y > h.y - 0.1f * torso && sz != null && wz != null && wz - sz < -0.2f * torso -> Arm.SWING_FORWARD
                w.y > h.y - 0.1f * torso && sz != null && wz != null && wz - sz > 0.2f * torso -> Arm.SWING_BACK
                w.y > h.y - 0.1f * torso && dist(w, h) > 0.3f * torso -> Arm.DOWN
                else -> null
            }
        }

        /** 大腿中点 */
        private fun thigh(side: Side): PosePoint? {
            val h = get(if (side == Side.RIGHT) PoseJoint.RIGHT_HIP else PoseJoint.LEFT_HIP) ?: return null
            val k = get(if (side == Side.RIGHT) PoseJoint.RIGHT_KNEE else PoseJoint.LEFT_KNEE) ?: return null
            return PosePoint((h.x + k.x) / 2, (h.y + k.y) / 2, ((h.z ?: 0f) + (k.z ?: 0f)) / 2)
        }

        private fun dist(a: PosePoint, b: PosePoint): Float {
            val dz = if (a.z != null && b.z != null) a.z!! - b.z!! else 0f
            return sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + dz * dz)
        }
    }
}
