package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyMeasurements
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 根据身高、体重推荐身体尺寸，并给出国标服装号型（GB/T 1335，如 160/84A）。
 *
 * 方法：以标准体（女 160cm/52kg：84/67/90，男 170cm/63kg：88/74/90）为基准，
 * 围度近似与 sqrt(体重/身高) 成正比；腰围对体重更敏感（指数更大），肩宽主要随身高变化。
 * 腿长（会阴高）取身高的固定比例（女 0.466、男 0.472，参考 GB/T 10000 中国成年人人体尺寸）。
 * 这是用于 3D 人台的“合理初值”，用户可以在此基础上手动微调后保存。
 */
object BodyEstimator {

    data class Recommendation(
        val measurements: BodyMeasurements,
        /** 号型，如 160/84A */
        val sizeCode: String,
        /** 体型分类 Y/A/B/C */
        val bodyType: Char,
        val bmi: Float,
        val bmiLabel: String,
    )

    private data class Reference(
        val height: Float,
        val weight: Float,
        val bust: Float,
        val waist: Float,
        val hip: Float,
        val shoulder: Float,
        val inseamRatio: Float,
    )

    private val female = Reference(160f, 52f, 84f, 67f, 90f, 38.5f, 0.466f)
    private val male = Reference(170f, 63f, 88f, 74f, 90f, 44f, 0.472f)
    private val neutral = Reference(165f, 57.5f, 86f, 70.5f, 90f, 41f, 0.469f)

    private fun reference(gender: BodyGender) = when (gender) {
        BodyGender.FEMALE -> female
        BodyGender.MALE -> male
        BodyGender.NEUTRAL -> neutral
    }

    fun recommend(gender: BodyGender, heightCm: Float, weightKg: Float): Recommendation {
        val h = heightCm.coerceIn(100f, 230f)
        val w = weightKg.coerceIn(25f, 250f)
        val ref = reference(gender)
        val k = (w / h) / (ref.weight / ref.height)

        val measurements = BodyMeasurements(
            heightCm = h,
            weightKg = w,
            bustCm = round1(ref.bust * k.pow(0.5f)),
            waistCm = round1(ref.waist * k.pow(0.8f)),
            hipCm = round1(ref.hip * k.pow(0.45f)),
            shoulderCm = round1(ref.shoulder * (h / ref.height).pow(0.8f) * k.pow(0.12f)),
            inseamCm = round1(h * ref.inseamRatio),
        )
        val bmi = bmi(h, w)
        return Recommendation(
            measurements = measurements,
            sizeCode = sizeCode(gender, h, measurements.bustCm, measurements.waistCm),
            bodyType = bodyType(gender, measurements.bustCm, measurements.waistCm),
            bmi = bmi,
            bmiLabel = bmiLabel(bmi),
        )
    }

    fun bmi(heightCm: Float, weightKg: Float): Float = weightKg / ((heightCm / 100f) * (heightCm / 100f))

    /** 中国成人 BMI 标准 */
    fun bmiLabel(bmi: Float): String = when {
        bmi < 18.5f -> "偏瘦"
        bmi < 24f -> "正常"
        bmi < 28f -> "超重"
        else -> "肥胖"
    }

    /**
     * 体型分类（胸腰差，cm）：
     * 女 Y 19~24 / A 14~18 / B 9~13 / C 4~8；男 Y 17~22 / A 12~16 / B 7~11 / C 2~6。
     */
    fun bodyType(gender: BodyGender, bustCm: Float, waistCm: Float): Char {
        val diff = bustCm - waistCm
        val (y, a, b) = when (gender) {
            BodyGender.FEMALE -> Triple(19f, 14f, 9f)
            BodyGender.MALE -> Triple(17f, 12f, 7f)
            BodyGender.NEUTRAL -> Triple(18f, 13f, 8f)
        }
        return when {
            diff >= y - 0.5f -> 'Y'
            diff >= a - 0.5f -> 'A'
            diff >= b - 0.5f -> 'B'
            else -> 'C'
        }
    }

    /** 号取 5cm 分档，型取 4cm 分档 */
    fun sizeCode(gender: BodyGender, heightCm: Float, bustCm: Float, waistCm: Float): String {
        val height = (heightCm / 5f).roundToInt() * 5
        val bust = (bustCm / 4f).roundToInt() * 4
        return "$height/$bust${bodyType(gender, bustCm, waistCm)}"
    }

    /** 参数合理性提示（不阻止保存） */
    fun warnings(m: BodyMeasurements): List<String> = buildList {
        if (m.waistCm > m.bustCm + 15) add("腰围明显大于胸围，请确认数据")
        if (m.hipCm < m.waistCm - 10) add("臀围明显小于腰围，请确认数据")
        if (m.inseamCm > m.heightCm * 0.55f || m.inseamCm < m.heightCm * 0.35f) add("腿长与身高比例不常见")
        if (m.shoulderCm > m.heightCm * 0.32f || m.shoulderCm < m.heightCm * 0.18f) add("肩宽与身高比例不常见")
    }

    private fun round1(v: Float): Float = (v * 10f).roundToInt() / 10f
}
