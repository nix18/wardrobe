package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/**
 * 衣物的多维标签。
 *
 * 用 “维度 key -> 取值列表” 的 Map 存储，便于：
 * - AI 输出直接映射（JSON 对象）；
 * - 后续增加新维度时无需改表结构；
 * - 向量化时按维度加权。
 */
@Serializable
data class GarmentTags(
    val values: Map<String, List<String>> = emptyMap(),
    /** 一句话外观描述，帮助区分相似单品（也参与检索） */
    val description: String = "",
) {
    operator fun get(dimension: TagDimension): List<String> = values[dimension.key].orEmpty()

    fun with(dimension: TagDimension, list: List<String>): GarmentTags =
        copy(values = values + (dimension.key to list)).normalized()

    fun isEmpty(): Boolean = values.values.all { it.isEmpty() } && description.isBlank()

    /** 所有标签取值（去重），用于展示和关键词匹配 */
    fun allValues(): List<String> = values.values.flatten().distinct()

    /** 清洗：去空白、去重、限制每个维度的数量，丢弃空维度 */
    fun normalized(maxPerDimension: Int = 8): GarmentTags {
        val cleaned = values.mapNotNull { (key, list) ->
            val items = list.asSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .take(maxPerDimension)
                .toList()
            if (items.isEmpty()) null else key.trim() to items
        }.toMap()
        return GarmentTags(cleaned, description.trim())
    }

    /** 合并另一组标签：other 中非空的维度覆盖当前维度 */
    fun mergedWith(other: GarmentTags): GarmentTags {
        val merged = values.toMutableMap()
        other.values.forEach { (k, v) -> if (v.isNotEmpty()) merged[k] = v }
        return GarmentTags(merged, other.description.ifBlank { description }).normalized()
    }

    companion object {
        fun of(vararg pairs: Pair<TagDimension, List<String>>): GarmentTags =
            GarmentTags(pairs.associate { it.first.key to it.second }).normalized()
    }
}

/**
 * 标签维度定义。[weight] 用于向量化与检索时的加权，[examples] 会写进提示词，引导模型输出规范取值。
 */
enum class TagDimension(
    val key: String,
    val label: String,
    val weight: Float,
    val multiValue: Boolean,
    val examples: List<String>,
) {
    CATEGORY(
        "category", "品类", 3.0f, false,
        listOf("T恤", "衬衫", "卫衣", "毛衣", "针织开衫", "背心", "夹克", "西装", "风衣", "大衣", "羽绒服",
            "牛仔裤", "休闲裤", "运动裤", "短裤", "半身裙", "连衣裙", "运动鞋", "皮鞋", "靴子", "凉鞋", "包", "帽子"),
    ),
    COLOR(
        "color", "颜色", 2.5f, true,
        listOf("白色", "黑色", "灰色", "米色", "卡其色", "棕色", "红色", "粉色", "橙色", "黄色", "绿色",
            "蓝色", "藏青色", "紫色", "牛仔蓝", "多色"),
    ),
    PATTERN("pattern", "图案", 1.5f, true, listOf("纯色", "条纹", "格纹", "印花", "波点", "拼色", "字母", "刺绣", "迷彩", "碎花")),
    MATERIAL(
        "material", "材质", 1.5f, true,
        listOf("棉", "麻", "真丝", "羊毛", "羊绒", "牛仔", "皮革", "针织", "雪纺", "涤纶", "灯芯绒", "羽绒", "摇粒绒"),
    ),
    STYLE(
        "style", "风格", 1.2f, true,
        listOf("休闲", "通勤", "简约", "运动", "街头", "复古", "前卫", "优雅", "甜美", "学院", "商务", "中性", "日系", "法式", "工装", "机能", "暗黑"),
    ),
    SEASON("season", "季节", 1.0f, true, listOf("春", "夏", "秋", "冬")),
    OCCASION("occasion", "场合", 1.0f, true, listOf("日常", "通勤", "运动", "约会", "正式", "居家", "度假", "聚会")),
    FIT("fit", "版型", 1.0f, false, listOf("修身", "常规", "宽松", "oversize")),
    LENGTH("length", "衣长", 1.0f, false, listOf("短款", "常规", "中长款", "长款")),
    NECKLINE("neckline", "领型", 0.8f, false, listOf("圆领", "V领", "翻领", "立领", "高领", "连帽", "一字领", "方领", "无领")),
    SLEEVE("sleeve", "袖长", 0.8f, false, listOf("无袖", "短袖", "五分袖", "七分袖", "长袖")),
    THICKNESS("thickness", "厚度", 0.6f, false, listOf("轻薄", "适中", "厚实")),
    DETAILS("details", "细节", 0.6f, true, listOf("口袋", "纽扣", "拉链", "抽绳", "褶皱", "破洞", "刺绣", "蕾丝", "Logo")),
    BRAND("brand", "品牌", 0.8f, false, emptyList()),
    KEYWORDS("keywords", "关键词", 0.8f, true, emptyList()),
    ;

    companion object {
        private val byKey = entries.associateBy { it.key }

        fun fromKey(key: String): TagDimension? = byKey[key.trim().lowercase()]

        /** 兼容模型输出中文维度名，如 “颜色” */
        fun fromKeyOrLabel(raw: String): TagDimension? {
            val k = raw.trim()
            return fromKey(k) ?: entries.firstOrNull { it.label == k }
        }
    }
}
