package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyProfile

/**
 * 预置模特：身材数据 + 外貌描述。用户选用后由图像模型生成正面、侧面、背面形象，
 * 不随应用分发真人照片（避免肖像权问题），也方便按自己的服务重新生成。
 */
object ModelPresets {

    data class Preset(
        val id: String,
        val name: String,
        val gender: BodyGender,
        val heightCm: Float,
        val weightKg: Float,
        val appearance: String,
    )

    val all: List<Preset> = listOf(
        Preset("female-fresh", "清爽女生 160", BodyGender.FEMALE, 160f, 50f, "22 岁左右的东亚女性，黑色及肩直发，五官清秀，自然淡妆"),
        Preset("female-tall", "高挑女生 170", BodyGender.FEMALE, 170f, 55f, "26 岁左右的东亚女性，黑色长发扎成低马尾，气质干练"),
        Preset("female-curvy", "丰满女生 162", BodyGender.FEMALE, 162f, 66f, "28 岁左右的东亚女性，栗色中长卷发，面容亲和"),
        Preset("male-standard", "标准男生 175", BodyGender.MALE, 175f, 68f, "25 岁左右的东亚男性，黑色短发，五官干净"),
        Preset("male-athletic", "健壮男生 182", BodyGender.MALE, 182f, 80f, "28 岁左右的东亚男性，黑色寸头，肩宽背厚，身材健硕"),
        Preset("male-relaxed", "微胖男生 172", BodyGender.MALE, 172f, 82f, "30 岁左右的东亚男性，黑色短发，戴细框眼镜，面容随和"),
    )

    /** 按预置创建模特（尺寸由身高体重推算，尚无形象图） */
    fun toProfile(preset: Preset): BodyProfile {
        val m = BodyEstimator.recommend(preset.gender, preset.heightCm, preset.weightKg).measurements
        return BodyProfile(
            id = "",
            name = preset.name,
            gender = preset.gender,
            heightCm = m.heightCm,
            weightKg = m.weightKg,
            bustCm = m.bustCm,
            waistCm = m.waistCm,
            hipCm = m.hipCm,
            shoulderCm = m.shoulderCm,
            inseamCm = m.inseamCm,
            appearance = preset.appearance,
            createdAt = 0,
            updatedAt = 0,
        )
    }
}
