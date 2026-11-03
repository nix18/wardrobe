package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

enum class BodyGender(val label: String) { FEMALE("女"), MALE("男"), NEUTRAL("中性") }

/**
 * 模特：身材参数（单位：cm / kg）+ AI 试穿用的底图（正面 / 侧面 / 背面全身照）与头肩特写。
 * 身材参数用于生成模特形象时描述体型；三围之外的肩宽、腿长可以留默认值，由 BodyEstimator 根据身高体重推算。
 * 底图与特写由一张设定图切出（同一次生成，见 ModelSheet），为应用私有目录下的相对路径（images/xxx.jpg），同步时作为 blob 传输。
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
    /** ARGB 肤色（旧版 3D 人台使用，保留字段以兼容已有数据与同步） */
    val skinColor: Long = DEFAULT_SKIN,
    val isDefault: Boolean = false,
    /** 外貌描述（年龄、发型、肤色等），用于 AI 生成模特形象 */
    val appearance: String = "",
    /** 用户上传的原始照片（预处理前），用于重新预处理 */
    val sourceImage: String? = null,
    val frontImage: String? = null,
    val sideImage: String? = null,
    val backImage: String? = null,
    /** 头肩特写：脸画得大、细节多，试穿时作为长相参考（旧版生成的模特没有） */
    val headImage: String? = null,
    /** 默认外观（妆容、美颜、表情、画面风格），生成形象时使用，也是试穿的默认值 */
    val look: ModelLook = ModelLook(),
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
) : SyncEntity {
    val bmi: Float get() = weightKg / ((heightCm / 100f) * (heightCm / 100f))

    fun image(view: TryOnView): String? = when (view) {
        TryOnView.FRONT -> frontImage
        TryOnView.SIDE -> sideImage
        TryOnView.BACK -> backImage
    }

    fun withImage(view: TryOnView, path: String?): BodyProfile = when (view) {
        TryOnView.FRONT -> copy(frontImage = path)
        TryOnView.SIDE -> copy(sideImage = path)
        TryOnView.BACK -> copy(backImage = path)
    }

    /** 本模特引用的全部图片文件 */
    val imageFiles: List<String> get() = listOfNotNull(sourceImage, frontImage, sideImage, backImage, headImage)

    /**
     * 旧版本应用同步上来的这条记录（不认识头肩特写与外观，编辑后上传的记录里没有这两个字段）：
     * 正面形象没换时保留本地的特写与外观；换了正面就不保留，旧特写不再对应这张脸
     */
    fun fromLegacyDevice(local: BodyProfile?): BodyProfile =
        if (local != null && local.frontImage == frontImage) copy(headImage = local.headImage, look = local.look) else this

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
