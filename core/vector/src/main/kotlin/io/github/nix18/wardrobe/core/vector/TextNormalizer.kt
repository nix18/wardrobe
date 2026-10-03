package io.github.nix18.wardrobe.core.vector

/**
 * 文本规范化 + 同义词扩展。
 *
 * 目的：让 “白”/“白色”/“米白色”、“牛仔裤”/“jeans”、“藏青”/“蓝色” 之类的说法在向量空间里靠近。
 * 词表刻意保持小而精，用户可通过 AI 打标（模型被要求优先使用规范词）进一步保证一致性。
 */
object TextNormalizer {

    /** 全角转半角、小写、去掉空白与标点 */
    fun normalize(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            val c = when (ch) {
                '　' -> ' '
                in '！'..'～' -> (ch.code - 0xFEE0).toChar()
                else -> ch
            }
            if (c.isWhitespace() || isPunctuation(c)) continue
            sb.append(c.lowercaseChar())
        }
        return sb.toString()
    }

    /** 颜色值去掉末尾的 “色”，使 “白” 与 “白色” 等价 */
    fun normalizeValue(dimension: String?, raw: String): String {
        val n = normalize(raw)
        return if (dimension == "color" && n.length > 1 && n.endsWith("色")) n.dropLast(1) else n
    }

    private fun isPunctuation(c: Char): Boolean = when (Character.getType(c).toByte()) {
        Character.CONNECTOR_PUNCTUATION, Character.DASH_PUNCTUATION, Character.START_PUNCTUATION,
        Character.END_PUNCTUATION, Character.INITIAL_QUOTE_PUNCTUATION, Character.FINAL_QUOTE_PUNCTUATION,
        Character.OTHER_PUNCTUATION, Character.MATH_SYMBOL,
        -> true
        else -> false
    }

    fun isCjk(c: Char): Boolean = Character.UnicodeScript.of(c.code) == Character.UnicodeScript.HAN

    /**
     * 语义扩展：返回 “组:规范名” 形式的特征，例如 藏青 -> color:蓝。
     * 对所有维度都尝试匹配，因此自由文本里的 “牛仔” 也能命中。
     */
    fun expansions(normalized: String): List<String> {
        if (normalized.isEmpty()) return emptyList()
        val out = ArrayList<String>(4)
        for (group in synonymGroups) {
            if (group.keys.any { normalized.contains(it) }) out += group.feature
        }
        seasons.forEach { (key, season) -> if (normalized.contains(key)) out += "season:$season" }
        if (normalized.contains("四季") || normalized.contains("全年")) {
            listOf("春", "夏", "秋", "冬").forEach { out += "season:$it" }
        }
        return out
    }

    private class Group(val feature: String, val keys: List<String>)

    private fun group(feature: String, vararg keys: String) = Group(feature, keys.map { normalize(it) })

    private val seasons = listOf("春" to "春", "夏" to "夏", "秋" to "秋", "冬" to "冬",
        "spring" to "春", "summer" to "夏", "autumn" to "秋", "fall" to "秋", "winter" to "冬")

    private val synonymGroups: List<Group> = listOf(
        // 颜色族
        group("color:白", "白", "white", "ivory", "乳白", "奶白", "象牙"),
        group("color:黑", "黑", "black"),
        group("color:灰", "灰", "grey", "gray", "银", "silver"),
        group("color:米驼", "米", "卡其", "驼", "杏", "燕麦", "beige", "khaki", "camel", "cream"),
        group("color:棕", "棕", "咖啡", "咖色", "巧克力", "焦糖", "brown", "coffee"),
        group("color:红", "红", "red", "burgundy", "wine", "酒红"),
        group("color:粉", "粉", "玫红", "pink", "rose"),
        group("color:橙", "橙", "橘", "orange"),
        group("color:黄", "黄", "姜黄", "芥末", "yellow", "mustard"),
        group("color:绿", "绿", "橄榄", "薄荷", "green", "olive", "mint"),
        group("color:蓝", "蓝", "藏青", "海军", "靛", "天青", "navy", "blue", "denim", "indigo"),
        group("color:紫", "紫", "薰衣草", "香芋", "purple", "violet", "lavender"),
        group("color:金属", "金色", "银色", "金属", "gold", "metallic"),
        // 品类
        group("cat:t恤", "t恤", "tee", "tshirt", "短袖衫", "体恤"),
        group("cat:衬衫", "衬衫", "衬衣", "shirt", "blouse"),
        group("cat:卫衣", "卫衣", "hoodie", "连帽衫", "sweatshirt"),
        group("cat:毛衣", "毛衣", "针织衫", "针织", "开衫", "sweater", "knit", "cardigan"),
        group("cat:外套", "外套", "夹克", "jacket", "coat", "大衣", "风衣", "trench", "羽绒", "downjacket", "西装", "西服", "blazer", "冲锋衣"),
        group("cat:裤", "裤", "pants", "trousers", "jeans", "leggings"),
        group("cat:牛仔", "牛仔", "丹宁", "denim", "jeans"),
        group("cat:裙", "裙", "skirt", "dress"),
        group("cat:鞋", "鞋", "靴", "shoe", "boot", "sneaker", "sandal", "heels"),
        group("cat:包", "包袋", "手提包", "背包", "斜挎包", "单肩包", "钱包", "bag", "tote", "backpack"),
        group("cat:帽", "帽子", "棒球帽", "渔夫帽", "毛线帽", "贝雷帽", "hat", "beanie"),
        // 材质
        group("mat:棉", "棉", "cotton"),
        group("mat:麻", "麻", "linen"),
        group("mat:丝", "真丝", "桑蚕丝", "丝绸", "silk", "satin", "缎"),
        group("mat:毛", "羊毛", "羊绒", "毛呢", "wool", "cashmere"),
        group("mat:皮", "皮革", "真皮", "pu皮", "leather"),
        // 图案
        group("pat:条纹", "条纹", "stripe"),
        group("pat:格纹", "格纹", "格子", "千鸟格", "苏格兰格", "plaid", "tartan"),
        group("pat:印花", "印花", "print", "碎花", "floral"),
        group("pat:纯色", "纯色", "素色", "solid", "plain"),
        // 场合
        group("occ:正式", "正式", "商务", "formal", "office", "婚礼", "面试"),
        group("occ:运动", "运动", "健身", "跑步", "sport", "gym", "瑜伽"),
        group("occ:约会", "约会"),
        group("occ:居家", "居家", "睡衣", "家居服", "pajama"),
    )
}
