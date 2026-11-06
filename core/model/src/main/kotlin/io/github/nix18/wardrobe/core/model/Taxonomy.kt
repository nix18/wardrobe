package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** 用户可编辑的分类体系：类别 / 风格 / 存放位置共用一张表 */
enum class TaxonomyKind(val label: String) {
    CATEGORY("类别"),
    STYLE("风格"),
    LOCATION("存放位置"),
}

@Serializable
data class TaxonomyItem(
    override val id: String,
    val kind: TaxonomyKind,
    val name: String,
    val note: String = "",
    /** 仅 CATEGORY 使用：该类别默认对应的试穿版型 */
    val garmentType: GarmentType = GarmentType.NONE,
    val parentId: String? = null,
    val sortOrder: Int = 0,
    val createdAt: Long,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
) : SyncEntity

/**
 * 首次启动写入的默认分类。使用固定 id，
 * 这样多台设备各自初始化后再同步也不会产生重复项。
 */
object DefaultTaxonomy {
    private data class Seed(val id: String, val name: String, val type: GarmentType = GarmentType.NONE, val note: String = "")

    private val categories = listOf(
        Seed("cat-top", "上衣", GarmentType.TOP),
        Seed("cat-shirt", "衬衫", GarmentType.TOP),
        Seed("cat-knit", "针织毛衣", GarmentType.TOP),
        Seed("cat-hoodie", "卫衣", GarmentType.TOP),
        Seed("cat-outer", "外套", GarmentType.OUTERWEAR),
        Seed("cat-pants", "裤装", GarmentType.PANTS),
        Seed("cat-shorts", "短裤", GarmentType.SHORTS),
        Seed("cat-skirt", "半身裙", GarmentType.SKIRT),
        Seed("cat-dress", "连衣裙", GarmentType.DRESS),
        Seed("cat-shoes", "鞋履", GarmentType.SHOES),
        Seed("cat-hat", "帽子", GarmentType.HAT),
        Seed("cat-bag", "包袋", GarmentType.ACCESSORY),
        Seed("cat-accessory", "配饰", GarmentType.ACCESSORY),
        Seed("cat-home", "内衣家居", GarmentType.NONE),
    )

    /** 后续版本新增的默认风格：新安装直接写入；已有数据的设备通过 [addedLater] 补上一次（需声明在 styles 之前） */
    private val addedStyles = listOf(
        Seed("style-avantgarde", "前卫"),
        Seed("style-dark", "暗黑"),
        Seed("style-techwear", "机能"),
        Seed("style-neutral", "中性"),
        Seed("style-japanese", "日系"),
        Seed("style-french", "法式"),
    )

    private val addedCategories = listOf(
        Seed("cat-headband", "发箍", GarmentType.ACCESSORY),
        Seed("cat-hairclip", "发夹", GarmentType.ACCESSORY),
        Seed("cat-hairtie", "发圈", GarmentType.ACCESSORY),
        Seed("cat-hair", "发饰", GarmentType.ACCESSORY),
        Seed("cat-socks", "袜子", GarmentType.ACCESSORY),
        Seed("cat-legwarmers", "腿套", GarmentType.ACCESSORY),
        Seed("cat-necklace", "项链", GarmentType.ACCESSORY),
        Seed("cat-earrings", "耳饰", GarmentType.ACCESSORY),
        Seed("cat-bracelet", "手饰", GarmentType.ACCESSORY),
        Seed("cat-belt", "腰带", GarmentType.ACCESSORY),
        Seed("cat-scarf", "围巾", GarmentType.ACCESSORY),
        Seed("cat-unclassified", "未分类"),
    )

    private val styles = listOf(
        Seed("style-casual", "休闲"),
        Seed("style-commute", "通勤"),
        Seed("style-minimal", "简约"),
        Seed("style-sport", "运动"),
        Seed("style-street", "街头"),
        Seed("style-vintage", "复古"),
        Seed("style-elegant", "优雅"),
        Seed("style-sweet", "甜美"),
        Seed("style-preppy", "学院"),
        Seed("style-business", "商务"),
        Seed("style-outdoor", "户外"),
        Seed("style-vacation", "度假"),
    ) + addedStyles

    private val locations = listOf(
        Seed("loc-wardrobe-hang", "衣柜·挂衣区"),
        Seed("loc-wardrobe-drawer", "衣柜·抽屉"),
        Seed("loc-shoe-cabinet", "鞋柜"),
        Seed("loc-storage-box", "收纳箱"),
        Seed("loc-off-season", "换季收纳"),
    )

    fun all(now: Long): List<TaxonomyItem> =
        (categories + addedCategories).toItems(TaxonomyKind.CATEGORY, now) +
            styles.toItems(TaxonomyKind.STYLE, now) +
            locations.toItems(TaxonomyKind.LOCATION, now)

    /**
     * 已有数据的设备需要补充的默认项（调用方跳过 id 已存在——包括用户删过——或已有同名项的）。
     * 修改时间取一个很早的固定值：任何设备上的真实修改（包括删除）在同步合并时都会胜出，补项不会把用户删掉的项“复活”。
     */
    fun addedLater(now: Long): List<TaxonomyItem> =
        (addedStyles.toItems(TaxonomyKind.STYLE, now) + addedCategories.toItems(TaxonomyKind.CATEGORY, now)).map { it.copy(updatedAt = SEEDED_AT) }

    private const val SEEDED_AT = 1L

    private fun List<Seed>.toItems(kind: TaxonomyKind, now: Long) = mapIndexed { index, seed ->
        TaxonomyItem(
            id = seed.id,
            kind = kind,
            name = seed.name,
            note = seed.note,
            garmentType = seed.type,
            parentId = if (kind == TaxonomyKind.CATEGORY) CategoryCatalog.defaultParent(seed.id) else null,
            sortOrder = index,
            createdAt = now,
            updatedAt = now,
        )
    }
}
