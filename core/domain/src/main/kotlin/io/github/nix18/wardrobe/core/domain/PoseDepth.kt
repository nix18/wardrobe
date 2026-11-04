package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PosePoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sqrt

/**
 * 重建从照片识别出的骨骼的深度，用来推算侧面、背面骨骼（[PoseViews]）。
 *
 * ML Kit 给出的深度 z 是“实验性的值”，官方说明它比 x、y 不准，脸部关键点根本不计算深度（应忽略）；
 * 实际的数值幅度也常常偏大。直接拿来投影，侧面骨骼里的手臂、腿会伸得过远或前后颠倒，脸的点落到奇怪的位置，
 * 正面、侧面、背面三个视角的动作就对不上（v1.0.13 用户反馈：照片生成的动作，三个视角动作不一致）。
 *
 * 这里只信 ML Kit 深度的“前后顺序”（它的训练数据就是人工标注的骨骼前后顺序，一致性很高），幅度按骨头长度重新算：
 * 每根骨头的真实长度按标准人体比例（与内置动作相同，以躯干长度为单位）估计，照片里看起来越短，说明它朝镜头或背离镜头
 * 伸得越多：深度差 = √(真实长度² − 照片中的长度²)（Taylor 2000 的单目重建方法）。脸部的深度按头部的标准位置给出。
 */
object PoseDepth {

    // 各骨头相对躯干长度（颈部到两髋中点）的比例，与内置动作的人体比例一致
    private const val SHOULDER_HALF = 0.363f
    private const val HIP_HALF = 0.162f
    private const val UPPER_ARM = 0.572f
    private const val FOREARM = 0.495f
    private const val THIGH = 0.778f
    private const val SHIN = 0.745f

    // 脸部相对颈部的深度（负值朝向镜头），与内置动作相同
    private val FACE_DEPTH = mapOf(
        PoseJoint.NOSE to -0.090f,
        PoseJoint.RIGHT_EYE to -0.069f,
        PoseJoint.LEFT_EYE to -0.069f,
        PoseJoint.RIGHT_EAR to 0.036f,
        PoseJoint.LEFT_EAR to 0.036f,
    )

    /** 原始深度差小于骨头长度的这个比例时，认为前后看不出来，按朝前处理（手臂、腿朝前比朝后常见得多） */
    private const val AMBIGUOUS = 0.1f

    private class Bone(val parent: PoseJoint, val child: PoseJoint, val ratio: Float, val mirror: Pair<PoseJoint, PoseJoint>)

    private val limbs = listOf(
        Bone(PoseJoint.RIGHT_SHOULDER, PoseJoint.RIGHT_ELBOW, UPPER_ARM, PoseJoint.LEFT_SHOULDER to PoseJoint.LEFT_ELBOW),
        Bone(PoseJoint.RIGHT_ELBOW, PoseJoint.RIGHT_WRIST, FOREARM, PoseJoint.LEFT_ELBOW to PoseJoint.LEFT_WRIST),
        Bone(PoseJoint.LEFT_SHOULDER, PoseJoint.LEFT_ELBOW, UPPER_ARM, PoseJoint.RIGHT_SHOULDER to PoseJoint.RIGHT_ELBOW),
        Bone(PoseJoint.LEFT_ELBOW, PoseJoint.LEFT_WRIST, FOREARM, PoseJoint.RIGHT_ELBOW to PoseJoint.RIGHT_WRIST),
        Bone(PoseJoint.RIGHT_HIP, PoseJoint.RIGHT_KNEE, THIGH, PoseJoint.LEFT_HIP to PoseJoint.LEFT_KNEE),
        Bone(PoseJoint.RIGHT_KNEE, PoseJoint.RIGHT_ANKLE, SHIN, PoseJoint.LEFT_KNEE to PoseJoint.LEFT_ANKLE),
        Bone(PoseJoint.LEFT_HIP, PoseJoint.LEFT_KNEE, THIGH, PoseJoint.RIGHT_HIP to PoseJoint.RIGHT_KNEE),
        Bone(PoseJoint.LEFT_KNEE, PoseJoint.LEFT_ANKLE, SHIN, PoseJoint.RIGHT_KNEE to PoseJoint.RIGHT_ANKLE),
    )

    /**
     * @param skeleton 带原始深度的骨骼（[PoseSkeleton.hasDepth]），坐标与 [PoseFitter.fit] 的输出相同
     * @return x、y 不变、深度重建后的骨骼；没有原始深度或看不到躯干时原样返回
     */
    fun rebuild(skeleton: PoseSkeleton): PoseSkeleton {
        if (!skeleton.hasDepth) return skeleton
        val raw = PoseJoint.entries.associateWith { skeleton[it] }
        val neck = raw[PoseJoint.NECK] ?: return skeleton
        val rHip = raw[PoseJoint.RIGHT_HIP]
        val lHip = raw[PoseJoint.LEFT_HIP]
        val hipMid = when {
            rHip != null && lHip != null -> PosePoint((rHip.x + lHip.x) / 2, (rHip.y + lHip.y) / 2, ((rHip.z ?: 0f) + (lHip.z ?: 0f)) / 2)
            else -> rHip ?: lHip ?: return skeleton
        }
        val torso = dist2(neck, hipMid).takeIf { it > 0f } ?: return skeleton

        val z = mutableMapOf<PoseJoint, Float>()
        // 两髋、两肩：宽度看起来变窄，说明身体侧转了，按前后顺序分给两边
        pair(raw, PoseJoint.RIGHT_HIP, PoseJoint.LEFT_HIP, HIP_HALF * 2 * torso, center = 0f, z)
        z[PoseJoint.NECK] = 0f
        pair(raw, PoseJoint.RIGHT_SHOULDER, PoseJoint.LEFT_SHOULDER, SHOULDER_HALF * 2 * torso, center = 0f, z)
        // 四肢：从肩、髋往外，一节一节推
        limbs.forEach { bone ->
            val p = raw[bone.parent] ?: return@forEach
            val c = raw[bone.child] ?: return@forEach
            val parentZ = z[bone.parent] ?: return@forEach
            val (mp, mc) = bone.mirror
            val mirrorLength = raw[mp]?.let { a -> raw[mc]?.let { b -> dist2(a, b) } } ?: 0f
            val length = max(bone.ratio * torso, max(dist2(p, c), mirrorLength))
            val depth = sqrt(max(0f, length * length - dist2(p, c).let { it * it }))
            z[bone.child] = parentZ + depth * sign((c.z ?: 0f) - (p.z ?: 0f), depth)
        }
        FACE_DEPTH.forEach { (joint, d) -> if (raw[joint] != null) z[joint] = d * torso }

        return PoseSkeleton(PoseJoint.entries.map { joint -> raw[joint]?.let { PosePoint(it.x, it.y, z[joint] ?: 0f) } })
    }

    /** 一对左右对称的关节（两肩或两髋）：真实宽度 [width] 与照片中的宽度之差就是两边的前后差 */
    private fun pair(raw: Map<PoseJoint, PosePoint?>, right: PoseJoint, left: PoseJoint, width: Float, center: Float, z: MutableMap<PoseJoint, Float>) {
        val r = raw[right]
        val l = raw[left]
        if (r == null || l == null) {
            if (r != null) z[right] = center
            if (l != null) z[left] = center
            return
        }
        val seen = dist2(r, l)
        val depth = sqrt(max(0f, max(width, seen).let { it * it } - seen * seen))
        val s = sign((r.z ?: 0f) - (l.z ?: 0f), depth)
        z[right] = center + s * depth / 2
        z[left] = center - s * depth / 2
    }

    /** 前后顺序：原始深度差明显时取它的方向，否则按朝前（朝向镜头，负值） */
    private fun sign(rawDelta: Float, depth: Float): Float = when {
        depth == 0f -> 0f
        abs(rawDelta) < AMBIGUOUS * depth -> -1f
        rawDelta < 0f -> -1f
        else -> 1f
    }

    /** 画布上两点的距离，以画布高度为单位（x 乘以宽高比） */
    private fun dist2(a: PosePoint, b: PosePoint): Float = hypot((a.x - b.x) * PoseSkeleton.ASPECT, a.y - b.y)
}
