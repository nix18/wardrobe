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
    )

    private val locations = listOf(
        Seed("loc-wardrobe-hang", "衣柜·挂衣区"),
        Seed("loc-wardrobe-drawer", "衣柜·抽屉"),
        Seed("loc-shoe-cabinet", "鞋柜"),
        Seed("loc-storage-box", "收纳箱"),
        Seed("loc-off-season", "换季收纳"),
    )

    fun all(now: Long): List<TaxonomyItem> =
        categories.toItems(TaxonomyKind.CATEGORY, now) +
            styles.toItems(TaxonomyKind.STYLE, now) +
            locations.toItems(TaxonomyKind.LOCATION, now)

    private fun List<Seed>.toItems(kind: TaxonomyKind, now: Long) = mapIndexed { index, seed ->
        TaxonomyItem(
            id = seed.id,
            kind = kind,
            name = seed.name,
            note = seed.note,
            garmentType = seed.type,
            sortOrder = index,
            createdAt = now,
            updatedAt = now,
        )
    }
}
