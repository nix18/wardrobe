package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

enum class BodyGender(val label: String) { FEMALE("女"), MALE("男"), NEUTRAL("中性") }

/**
 * 人体模型参数（单位：cm / kg）。用于生成 3D 参数化人体。
 * 三围之外的肩宽、腿长可以留默认值，由 BodyEstimator 根据身高体重推算。
 */
@Serializable
data class BodyProfile(
    override val id: String,
    val name: String,
    val gender: BodyGender = BodyGender.FEMALE,
    val heightCm: Float,
    val weightKg: Float,
    val bustCm: Float,
    val waistCm: Float,
    val hipCm: Float,
    val shoulderCm: Float,
    val inseamCm: Float,
    /** ARGB 肤色/人台颜色 */
    val skinColor: Long = DEFAULT_SKIN,
    val isDefault: Boolean = false,
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
) : SyncEntity {
    val bmi: Float get() = weightKg / ((heightCm / 100f) * (heightCm / 100f))

    companion object {
        const val DEFAULT_SKIN: Long = 0xFFE9CDB8
    }
}

/** 身体尺寸（不含身份信息），推荐算法的输出 */
@Serializable
data class BodyMeasurements(
    val heightCm: Float,
    val weightKg: Float,
    val bustCm: Float,
    val waistCm: Float,
    val hipCm: Float,
    val shoulderCm: Float,
    val inseamCm: Float,
)
