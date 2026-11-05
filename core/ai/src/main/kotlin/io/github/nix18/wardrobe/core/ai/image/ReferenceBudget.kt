package io.github.nix18.wardrobe.core.ai.image

/** 所有模式都保留用户选择的动作和场景；只有衣物可本地拼图，特写在有空位时附加。 */
object ReferenceBudget {
    data class Plan(val garmentImages: Int, val identity: Boolean)
    fun plan(limit: Int, bases: Int, pose: Boolean, scene: Boolean, garments: Int, identity: Boolean): Plan? {
        require(bases > 0 && garments > 0)
        val fixed = bases + (if (pose) 1 else 0) + (if (scene) 1 else 0)
        val budget = limit - fixed
        if (budget < 1) return null
        val clothing = minOf(garments, budget)
        return Plan(clothing, identity && fixed + clothing < limit)
    }
}
