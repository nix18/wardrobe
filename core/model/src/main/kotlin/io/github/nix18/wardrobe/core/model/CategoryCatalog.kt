package io.github.nix18.wardrobe.core.model

/** 分类、同义名称和生成部位只在此处定义；用户分类使用自己的稳定 id。 */
class CategoryCatalog(items: List<TaxonomyItem>) {
    val categories = items.filter { it.kind == TaxonomyKind.CATEGORY && it.deletedAt == null }
    private val byId = categories.associateBy { it.id }
    fun get(id: String?) = byId[id]
    fun lineage(id: String?): List<TaxonomyItem> {
        val result = mutableListOf<TaxonomyItem>()
        var current = get(id)
        while (current != null) {
            val item = current
            if (result.any { it.id == item.id }) break
            result += item
            current = get(item.parentId ?: defaultParent(item.id))
        }
        return result
    }
    fun type(id: String?): GarmentType = lineage(id).firstOrNull { it.garmentType != GarmentType.NONE }?.garmentType ?: GarmentType.NONE
    fun name(id: String?) = get(id)?.name ?: "未分类"
    fun names(id: String?) = lineage(id).map { it.name }
    fun aliases(id: String?) = aliases[id].orEmpty()
    fun matches(id: String?, selected: Set<String>) = selected.isEmpty() || lineage(id).any { it.id in selected }

    fun classify(part: TryOnPart, preferred: List<String> = emptyList()): TryOnPart {
        val text = (part.name + " " + part.tags[TagDimension.CATEGORY].joinToString(" ")).lowercase()
        fun bestTextMatch(pool: List<TaxonomyItem>): TaxonomyItem? =
            pool.filter { item -> listOf(item.name.lowercase()).plus(aliases(item.id)).any { it.isNotBlank() && text.contains(it) } }
                .maxByOrNull { item -> listOf(item.name.lowercase()).plus(aliases(item.id)).filter { text.contains(it) }.maxOf { it.length } }
        val hasConcreteType = part.type != GarmentType.AUTO && part.type != GarmentType.NONE
        val typedPool = if (hasConcreteType) categories.filter { type(it.id) == part.type } else categories
        val category = get(part.categoryId)
            ?: bestTextMatch(typedPool)
            ?: preferred.mapNotNull(::get).firstOrNull { !hasConcreteType || type(it.id) == part.type }
            ?: (if (hasConcreteType) get(defaultCategory(part.type))?.takeIf { it.id != "cat-unclassified" } else null)
            ?: bestTextMatch(categories)
            ?: preferred.firstNotNullOfOrNull(::get)
            ?: get(defaultCategory(part.type))
        return part.copy(categoryId = category?.id ?: "cat-unclassified", type = category?.let { type(it.id) } ?: GarmentType.NONE,
            tags = part.tags.copy(values = part.tags.values - TagDimension.CATEGORY.key))
    }
    companion object {
        private val hair = setOf("cat-headband", "cat-hairclip", "cat-hairtie")
        private val accessories = setOf("cat-hair", "cat-socks", "cat-legwarmers", "cat-necklace", "cat-earrings", "cat-bracelet", "cat-belt", "cat-scarf", "cat-bag", "cat-hat")
        fun defaultParent(id: String): String? = when (id) {
            in hair -> "cat-hair"
            in accessories -> "cat-accessory"
            "cat-shirt", "cat-knit", "cat-hoodie" -> "cat-top"
            "cat-shorts" -> "cat-pants"
            else -> null
        }
        fun defaultCategory(type: GarmentType): String = when (type) {
            GarmentType.TOP -> "cat-top"; GarmentType.OUTERWEAR -> "cat-outer"
            GarmentType.DRESS -> "cat-dress"; GarmentType.SKIRT -> "cat-skirt"
            GarmentType.PANTS -> "cat-pants"; GarmentType.SHORTS -> "cat-shorts"
            GarmentType.SHOES -> "cat-shoes"; GarmentType.HAT -> "cat-hat"
            GarmentType.ACCESSORY -> "cat-accessory"; else -> "cat-unclassified"
        }
        val aliases: Map<String, List<String>> = mapOf(
            "cat-headband" to listOf("发箍", "头箍", "headband", "hairband"),
            "cat-hairclip" to listOf("发夹", "发卡", "hairclip", "barrette"),
            "cat-hairtie" to listOf("发圈", "头绳", "发绳", "scrunchie"),
            "cat-hair" to listOf("发饰", "头饰"),
            "cat-socks" to listOf("袜", "sock", "stocking"),
            "cat-legwarmers" to listOf("腿套", "leg warmer"),
            "cat-necklace" to listOf("项链", "颈链", "necklace", "choker"),
            "cat-earrings" to listOf("耳环", "耳钉", "earring"),
            "cat-bracelet" to listOf("手链", "手镯", "戒指", "bracelet"),
            "cat-belt" to listOf("腰带", "belt"), "cat-scarf" to listOf("围巾", "scarf"),
            "cat-bag" to listOf("手袋", "手提包", "背包", "挎包", "bag"),
            "cat-knit" to listOf("针织", "毛衣", "开衫", "cardigan"),
            "cat-shoes" to listOf("靴", "鞋", "boot", "shoe"),
        )
    }
}
