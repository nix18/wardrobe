package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PosePoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import kotlin.math.hypot
import kotlin.math.min

/**
 * 把照片中检测到的人体关键点转换成动作模板：
 * BlazePose 33 点（ML Kit / MediaPipe 的输出）→ OpenPose 18 点，再等比例缩放、居中到 3:4 画布，
 * 让模板与内置动作的位置和大小一致（颈部约在 23% 高度，躯干约占画面高度的 27%）。
 */
object PoseFitter {

    /**
     * 检测到的一个关键点：像素坐标与“在画面内”的可信度（0~1）。
     * [z] 为深度（与 x 同一尺度，负值朝向镜头），ML Kit 以两髋中点为原点；没有时为 null。
     */
    data class Landmark(val x: Float, val y: Float, val confidence: Float, val z: Float? = null)

    const val BLAZEPOSE_LANDMARKS = 33
    const val DEFAULT_MIN_CONFIDENCE = 0.5f

    /** OpenPose 关节 ← BlazePose 下标（颈部取两肩中点） */
    private val FROM_BLAZEPOSE: Map<PoseJoint, Int> = mapOf(
        PoseJoint.NOSE to 0,
        PoseJoint.LEFT_EYE to 2,
        PoseJoint.RIGHT_EYE to 5,
        PoseJoint.LEFT_EAR to 7,
        PoseJoint.RIGHT_EAR to 8,
        PoseJoint.LEFT_SHOULDER to 11,
        PoseJoint.RIGHT_SHOULDER to 12,
        PoseJoint.LEFT_ELBOW to 13,
        PoseJoint.RIGHT_ELBOW to 14,
        PoseJoint.LEFT_WRIST to 15,
        PoseJoint.RIGHT_WRIST to 16,
        PoseJoint.LEFT_HIP to 23,
        PoseJoint.RIGHT_HIP to 24,
        PoseJoint.LEFT_KNEE to 25,
        PoseJoint.RIGHT_KNEE to 26,
        PoseJoint.LEFT_ANKLE to 27,
        PoseJoint.RIGHT_ANKLE to 28,
    )

    // 画布以高度为 1 计量，宽度为 ASPECT
    private const val NECK_Y = 0.232f
    private const val TORSO = 0.276f
    private const val MARGIN = 0.04f
    private const val MAX_HEIGHT = 1f - 2 * MARGIN

    /**
     * @param landmarks 按 BlazePose 下标排列（长度 33），未检测到的为 null
     * @return 关键点太少（看不到躯干）时返回 null
     */
    fun fromBlazePose(landmarks: List<Landmark?>, minConfidence: Float = DEFAULT_MIN_CONFIDENCE): PoseSkeleton? =
        fit(mapBlazePose(landmarks, minConfidence))?.takeIf { it.isUsable }

    /** BlazePose 关键点 → OpenPose 关节（保持原坐标系），可信度不足的点丢弃 */
    fun mapBlazePose(landmarks: List<Landmark?>, minConfidence: Float = DEFAULT_MIN_CONFIDENCE): Map<PoseJoint, PosePoint> {
        val points = mutableMapOf<PoseJoint, PosePoint>()
        FROM_BLAZEPOSE.forEach { (joint, index) ->
            val l = landmarks.getOrNull(index) ?: return@forEach
            if (l.confidence >= minConfidence && l.x.isFinite() && l.y.isFinite()) {
                points[joint] = PosePoint(l.x, l.y, l.z?.takeIf { it.isFinite() })
            }
        }
        val rs = points[PoseJoint.RIGHT_SHOULDER]
        val ls = points[PoseJoint.LEFT_SHOULDER]
        if (rs != null && ls != null) {
            val rz = rs.z
            val lz = ls.z
            val z = if (rz != null && lz != null) (rz + lz) / 2 else null
            points[PoseJoint.NECK] = PosePoint((rs.x + ls.x) / 2, (rs.y + ls.y) / 2, z)
        }
        return points
    }

    /** 把任意坐标系（如像素）下的关节等比例缩放、居中到 3:4 画布 */
    fun fit(points: Map<PoseJoint, PosePoint>): PoseSkeleton? {
        if (points.size < 2) return null
        val minX = points.values.minOf { it.x }
        val maxX = points.values.maxOf { it.x }
        val minY = points.values.minOf { it.y }
        val maxY = points.values.maxOf { it.y }
        val width = maxX - minX
        val height = maxY - minY
        if (width <= 0f && height <= 0f) return null

        // 能完整放进画布的最大比例
        val fitScale = min(
            if (height > 0f) MAX_HEIGHT / height else Float.MAX_VALUE,
            if (width > 0f) (PoseSkeleton.ASPECT - 2 * MARGIN) / width else Float.MAX_VALUE,
        )
        // 按躯干长度换算的比例：半身照不会被放大成巨人
        val torsoScale = torsoLength(points)?.let { TORSO / it }
        val scale = min(fitScale, torsoScale ?: fitScale)

        // 水平居中；垂直方向把颈部放在与内置动作相同的高度，再保证整体不出画
        val centerX = (minX + maxX) / 2
        val hipZ = listOfNotNull(points[PoseJoint.RIGHT_HIP]?.z, points[PoseJoint.LEFT_HIP]?.z).let { if (it.isEmpty()) 0f else it.average().toFloat() }
        val anchorY = points[PoseJoint.NECK]?.y
        var offsetY = if (anchorY != null) NECK_Y - anchorY * scale else MARGIN - minY * scale
        offsetY = offsetY.coerceAtLeast(MARGIN - minY * scale)
        offsetY = offsetY.coerceAtMost(1f - MARGIN - maxY * scale)

        return PoseSkeleton.of(
            points.mapValues { (_, p) ->
                // 深度与 x、y 同比例缩放，原点移到两髋中点
                val z = p.z?.let { (it - hipZ) * scale }
                val x = (PoseSkeleton.ASPECT / 2 + (p.x - centerX) * scale) / PoseSkeleton.ASPECT
                val y = p.y * scale + offsetY
                PosePoint(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f), z)
            },
        )
    }

    /** 颈部到两髋中点的距离 */
    private fun torsoLength(points: Map<PoseJoint, PosePoint>): Float? {
        val neck = points[PoseJoint.NECK] ?: return null
        val hips = listOfNotNull(points[PoseJoint.RIGHT_HIP], points[PoseJoint.LEFT_HIP])
        if (hips.isEmpty()) return null
        val hx = hips.sumOf { it.x.toDouble() }.toFloat() / hips.size
        val hy = hips.sumOf { it.y.toDouble() }.toFloat() / hips.size
        return hypot(hx - neck.x, hy - neck.y).takeIf { it > 0f }
    }

    /** 两个骨骼共有关节的平均距离 */
    fun distance(a: PoseSkeleton, b: PoseSkeleton): Float {
        var sum = 0f
        var n = 0
        PoseJoint.entries.forEach { j ->
            val p = a[j] ?: return@forEach
            val q = b[j] ?: return@forEach
            sum += hypot(p.x - q.x, p.y - q.y)
            n++
        }
        return if (n == 0) Float.MAX_VALUE else sum / n
    }
}
