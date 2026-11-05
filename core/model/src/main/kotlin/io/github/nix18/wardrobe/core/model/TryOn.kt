package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** AI 试穿的三个视角 */
enum class TryOnView(val label: String) {
    FRONT("正面"),
    SIDE("侧面"),
    BACK("背面"),
}

/** 衣物的试穿类别：决定它在试穿时属于哪个位置（同一位置可以叠穿多件，按选择顺序由内到外） */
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
    ACCESSORY("配饰", TryOnSlot.ACCESSORY),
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
            ACCESSORY to listOf("包", "围巾", "腰带", "配饰", "首饰", "袜", "bag", "scarf", "belt", "accessory", "jewelry", "sock", "stocking", "leg warmer"),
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

/** 试穿时的“位置槽”；同一槽可以叠穿多件 */
enum class TryOnSlot(val label: String) {
    TOP("上装"),
    OUTER("外套"),
    BOTTOM("下装"),
    DRESS("连衣裙"),
    SHOES("鞋"),
    HAT("帽子"),
    ACCESSORY("配饰"),
    NONE("无"),
}

/** 归一化矩形（0..1），用于标记照片中衣物的位置 */
@Serializable
data class NormalizedRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    /** 与 AI 参考图相同的安全边距，避免裁掉衣角。 */
    fun padded(margin: Float = 0.06f): NormalizedRect = NormalizedRect(
        (left - margin).coerceAtLeast(0f), (top - margin).coerceAtLeast(0f),
        (right + margin).coerceAtMost(1f), (bottom + margin).coerceAtMost(1f),
    )

    fun isValid(): Boolean =
        left in 0f..1f && right in 0f..1f && top in 0f..1f && bottom in 0f..1f && width > 0.05f && height > 0.05f

    companion object {
        val FULL = NormalizedRect(0f, 0f, 1f, 1f)
    }
}

/**
 * [detected] 是有序的独立单品清单，同类别允许多件；[parts] / [type] 兼容旧版手动类别筛选。
 * 没有单品清单时，AUTO 仍可由类别或标签推断整件衣物；[partsEdited] 标明用户已逐件校正。
 * [bbox] 是旧版主体范围，新单品使用自己的范围及来源照片。
 */
@Serializable
data class TryOnSpec(
    val type: GarmentType = GarmentType.AUTO,
    val bbox: NormalizedRect? = null,
    val parts: List<GarmentType> = emptyList(),
    val detected: List<TryOnPart> = emptyList(),
    /** 用户逐件校正后，后台补标签不覆盖这份清单。主动重新识别可替换。 */
    val partsEdited: Boolean = false,
) {
    /** 老数据没有逐件 id；生成可重复的兼容键，不随读取或重排而随机改变。 */
    val identifiedParts: List<TryOnPart>
        get() {
            val used = mutableSetOf<String>()
            return detected.mapIndexed { index, part ->
                val candidate = part.id.ifBlank { "legacy-${part.type.name}-$index" }
                var id = candidate
                var suffix = index
                while (!used.add(id)) id = "$candidate-${suffix++}"
                part.copy(id = id)
            }
        }

    /** 是否选了多个试穿类别 */
    val multiPart: Boolean get() = parts.size >= 2

    /** 用户手动选的试穿类别（不含“自动”“不参与试穿”） */
    val chosenTypes: List<GarmentType> get() = if (multiPart) parts else listOfNotNull(type.takeIf { it.wearable })

    /**
     * 点选一个试穿类别：“自动”“不参与试穿”单选；其余可以多选（一张照片里有几类衣物，如整套穿搭），
     * 选了不止一个时记在 [parts]，第一个同时写在 [type]。
     * [current] 是当前勾选的类别：“自动”识别出照片里有几类衣物时这几类显示为已勾选，点选以它们为起点
     */
    fun toggle(choice: GarmentType, current: List<GarmentType> = chosenTypes): TryOnSpec {
        val next = when {
            !choice.wearable -> emptyList()
            choice in current -> current - choice
            else -> current + choice
        }
        return when {
            choice == GarmentType.NONE -> copy(type = GarmentType.NONE, parts = emptyList())
            next.isEmpty() -> copy(type = GarmentType.AUTO, parts = emptyList())
            next.size == 1 -> copy(type = next.single(), parts = emptyList())
            else -> copy(type = next.first(), parts = next)
        }
    }
}

/** 照片里的一件衣物：试穿类别、在照片中的位置、简短名称（如“蓝色直筒牛仔裤”） */
@Serializable
data class TryOnPart(
    val type: GarmentType,
    val bbox: NormalizedRect? = null,
    val name: String = "",
    /** 同一照片内每件衣物的稳定标识，允许同类别多件。 */
    val id: String = "",
    val description: String = "",
    val enabled: Boolean = true,
    /** 来自哪张衣物照片；旧数据为空时使用封面。 */
    val imageId: String? = null,
)

/** 按 [partId] 选择具体单品；旧记录仅有 [type] 时按类别展开；两者为空时带入整套启用单品。 */
@Serializable
data class WornGarment(val garmentId: String, val type: GarmentType? = null, val partId: String? = null) {
    /** 新记录按件选择；旧的照片/类别选择仍可解码。 */
    val key: String get() = when {
        partId != null -> "$garmentId#part:$partId"
        type != null -> "$garmentId#${type.name}"
        else -> garmentId
    }
}
