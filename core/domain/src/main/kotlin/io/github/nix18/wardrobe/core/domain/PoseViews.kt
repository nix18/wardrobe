package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PosePoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.TryOnView

/**
 * 由带深度的正面骨骼推算侧面、背面骨骼（绕竖直轴旋转后正交投影），让侧面、背面的试穿图也有明确的动作参考。
 *
 * - 侧面：与模特侧面形象一致，人物向右转 90 度、面朝画面左侧，水平位置取深度（越靠近镜头越靠左）；
 *   右眼、右耳被头部挡住，不画。
 * - 背面：转身 180 度，左右镜像；看不到五官，只保留耳朵。
 */
object PoseViews {

    private val hiddenInSide = setOf(PoseJoint.RIGHT_EYE, PoseJoint.RIGHT_EAR)
    private val hiddenInBack = setOf(PoseJoint.NOSE, PoseJoint.RIGHT_EYE, PoseJoint.LEFT_EYE)

    /**
     * 该视角下远离镜头一侧的关节：侧面朝画面左侧时，人物的右侧在后面。
     * 画骨骼时把这些肢体画得暗一些、细一些——侧面投影中两条手臂、两条腿几乎重叠，
     * 不区分远近的话模型分不清是哪只手、哪条腿在做动作，容易左右颠倒。
     */
    fun farJoints(view: TryOnView): Set<PoseJoint> = if (view == TryOnView.SIDE) PoseSkeleton.RIGHT_SIDE else emptySet()

    /** @return 该视角的骨骼；侧面需要深度；背面只镜像投影坐标，不交换关节身份，也不依赖猜测的深度 */
    fun project(skeleton: PoseSkeleton, view: TryOnView): PoseSkeleton? {
        if (view == TryOnView.FRONT) return skeleton
        if (view == TryOnView.SIDE && !skeleton.hasDepth) return null
        val aspect = PoseSkeleton.ASPECT
        val hips = listOfNotNull(skeleton[PoseJoint.RIGHT_HIP], skeleton[PoseJoint.LEFT_HIP])
        val hipX = if (hips.isEmpty()) 0.5f else hips.sumOf { it.x.toDouble() }.toFloat() / hips.size
        val hidden = if (view == TryOnView.SIDE) hiddenInSide else hiddenInBack
        return PoseSkeleton(
            PoseJoint.entries.map { joint ->
                val p = skeleton[joint] ?: return@map null
                if (joint in hidden) return@map null
                val z = p.z ?: 0f
                // 在以画布高度为单位的坐标系中计算，再换回相对宽度的 x
                val x = when (view) {
                    TryOnView.SIDE -> aspect / 2 + z
                    else -> aspect / 2 - (p.x - hipX) * aspect
                } / aspect
                PosePoint(x.coerceIn(0f, 1f), p.y, when (view) {
                    TryOnView.BACK -> p.z?.let { -it }
                    TryOnView.SIDE -> -(p.x - hipX) * aspect
                })
            },
        )
    }
}
