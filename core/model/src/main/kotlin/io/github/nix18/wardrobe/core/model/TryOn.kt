package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** 3D 试穿中衣物的版型类别，决定用哪种几何外壳来模拟 */
enum class GarmentType(val label: String, val slot: TryOnSlot) {
    AUTO("自动", TryOnSlot.NONE),
    TOP("上装", TryOnSlot.TOP),
    OUTERWEAR("外套", TryOnSlot.OUTER),
    DRESS("连衣裙", TryOnSlot.DRESS),
    SKIRT("半身裙", TryOnSlot.BOTTOM),
    PANTS("长裤", TryOnSlot.BOTTOM),
    SHORTS("短裤", TryOnSlot.BOTTOM),
    SHOES("鞋", TryOnSlot.SHOES),
    HAT("帽子", TryOnSlot.HAT),
    ACCESSORY("配饰", TryOnSlot.NONE),
    NONE("不参与试穿", TryOnSlot.NONE),
    ;

    val wearable: Boolean get() = slot != TryOnSlot.NONE

    companion object {
        private val aliases: List<Pair<GarmentType, List<String>>> = listOf(
            DRESS to listOf("连衣裙", "长裙", "dress", "jumpsuit", "连体"),
            SKIRT to listOf("半身裙", "短裙", "裙", "skirt"),
            SHORTS to listOf("短裤", "shorts"),
            PANTS to listOf("裤", "pants", "trousers", "jeans", "leggings"),
            OUTERWEAR to listOf("外套", "夹克", "大衣", "风衣", "羽绒", "西装", "开衫", "coat", "jacket", "blazer", "outer", "cardigan", "parka"),
            SHOES to listOf("鞋", "靴", "shoe", "boot", "sneaker", "sandal", "heel"),
            HAT to listOf("帽", "hat", "cap", "beanie"),
            ACCESSORY to listOf("包", "围巾", "腰带", "配饰", "首饰", "袜", "bag", "scarf", "belt", "accessory", "jewelry"),
            TOP to listOf("上衣", "上装", "t恤", "衬衫", "卫衣", "毛衣", "针织", "背心", "polo", "top", "shirt", "tee", "sweater", "hoodie", "blouse", "vest"),
        )

        /** 宽松解析：枚举名 / 中文 / 英文关键词都可以 */
        fun parse(raw: String?): GarmentType? {
            if (raw.isNullOrBlank()) return null
            val s = raw.trim()
            entries.firstOrNull { it.name.equals(s, ignoreCase = true) || it.label == s }?.let { return it }
            val lower = s.lowercase()
            return aliases.firstOrNull { (_, keys) -> keys.any { lower.contains(it) } }?.first
        }
    }
}

/** 试穿时的“位置槽”，同一槽同时只穿一件 */
enum class TryOnSlot(val label: String) {
    TOP("上装"),
    OUTER("外套"),
    BOTTOM("下装"),
    DRESS("连衣裙"),
    SHOES("鞋"),
    HAT("帽子"),
    NONE("无"),
}

enum class SleeveLength(val label: String) { NONE("无袖"), SHORT("短袖"), ELBOW("五分袖"), THREE_QUARTER("七分袖"), LONG("长袖") ;

    companion object {
        fun parse(raw: String?): SleeveLength? {
            val s = raw?.trim().orEmpty()
            if (s.isEmpty()) return null
            entries.firstOrNull { it.name.equals(s, true) || it.label == s }?.let { return it }
            return when {
                s.contains("无袖") || s.contains("吊带") || s.contains("背心") -> NONE
                s.contains("短") -> SHORT
                s.contains("五分") || s.contains("中袖") -> ELBOW
                s.contains("七分") || s.contains("九分") -> THREE_QUARTER
                s.contains("长") -> LONG
                else -> null
            }
        }
    }
}

enum class FitLevel(val label: String) { TIGHT("修身"), REGULAR("常规"), LOOSE("宽松") ;

    companion object {
        fun parse(raw: String?): FitLevel? {
            val s = raw?.trim()?.lowercase().orEmpty()
            if (s.isEmpty()) return null
            entries.firstOrNull { it.name.equals(s, true) || it.label == s }?.let { return it }
            return when {
                s.contains("修身") || s.contains("紧") || s.contains("slim") -> TIGHT
                s.contains("宽松") || s.contains("oversize") || s.contains("落肩") || s.contains("loose") -> LOOSE
                else -> REGULAR
            }
        }
    }
}

/** 归一化矩形（0..1），用于标记照片中衣物的位置 */
@Serializable
data class NormalizedRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun isValid(): Boolean =
        left in 0f..1f && right in 0f..1f && top in 0f..1f && bottom in 0f..1f && width > 0.05f && height > 0.05f

    companion object {
        val FULL = NormalizedRect(0f, 0f, 1f, 1f)
    }
}

/**
 * 试穿参数。全部可选：为空时由类别、AI 标签推断。
 * [length] 为 0..1 的相对长度系数（含义随类型变化，如上衣 0=露脐 1=及臀）。
 */
@Serializable
data class TryOnSpec(
    val type: GarmentType = GarmentType.AUTO,
    val sleeve: SleeveLength? = null,
    val fit: FitLevel? = null,
    val length: Float? = null,
    val bbox: NormalizedRect? = null,
)
