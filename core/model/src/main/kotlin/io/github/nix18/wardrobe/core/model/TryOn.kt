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

    fun isValid(): Boolean =
        left in 0f..1f && right in 0f..1f && top in 0f..1f && bottom in 0f..1f && width > 0.05f && height > 0.05f

    companion object {
        val FULL = NormalizedRect(0f, 0f, 1f, 1f)
    }
}

/**
 * 试穿参数。全部可选：[type] 为 AUTO 时由类别、AI 标签推断；
 * [bbox] 是 AI 识别出的衣物在照片中的位置，试穿时据此裁出衣物作为参考图。
 *
 * 一张照片里可以有几类衣物（整套穿搭、上下装套装等）：[parts] 是用户选的几个试穿类别（不少于两个时生效，
 * 第一个也写在 [type] 里，旧版本仍能当作一件衣物来用），试穿时这张照片分别出现在这几个位置，每次选其中一类穿上。
 * [detected] 是 AI 在照片里识别到的各件衣物（类别、位置、名称）：给选中的类别找到裁剪位置和名称；
 * 类别为“自动”时，识别到几类衣物、衣物类别也对得上，就按这几类试穿（见 TryOnResolver.resolveTypes）。
 */
@Serializable
data class TryOnSpec(
    val type: GarmentType = GarmentType.AUTO,
    val bbox: NormalizedRect? = null,
    val parts: List<GarmentType> = emptyList(),
    val detected: List<TryOnPart> = emptyList(),
) {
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
)

/**
 * 试穿时穿上的一件衣物：[type] 不为空时只穿这张照片里的这一类（照片里有几类衣物、选了多个试穿类别时），
 * 为空时就是这件衣物本身
 */
@Serializable
data class WornGarment(val garmentId: String, val type: GarmentType? = null) {
    /** 试穿页选择用的键：同一张照片的不同类别各算一件 */
    val key: String get() = if (type == null) garmentId else "$garmentId#${type.name}"
}
