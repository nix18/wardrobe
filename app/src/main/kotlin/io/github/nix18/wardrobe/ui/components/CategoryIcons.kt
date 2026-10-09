package io.github.nix18.wardrobe.ui.components

import androidx.annotation.DrawableRes
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TaxonomyItem

/**
 * 类别对应的线性图标（信息流卡片左下角、类别管理）：优先按类别的试穿版型，
 * 版型未设置时按名称里的关键字猜（包、鞋、帽…），都不匹配时用衣架。
 */
@DrawableRes
fun categoryIcon(category: TaxonomyItem?): Int {
    if (category == null) return R.drawable.ic_hanger
    iconOf(category.garmentType)?.let { return it }
    val name = category.name
    return NAME_RULES.firstOrNull { (keys, _) -> keys.any { it in name } }?.second ?: R.drawable.ic_hanger
}

@DrawableRes
private fun iconOf(type: GarmentType): Int? = when (type) {
    GarmentType.TOP -> R.drawable.ic_cat_top
    GarmentType.OUTERWEAR -> R.drawable.ic_cat_outer
    GarmentType.DRESS -> R.drawable.ic_cat_dress
    GarmentType.SKIRT -> R.drawable.ic_cat_skirt
    GarmentType.PANTS -> R.drawable.ic_cat_pants
    GarmentType.SHORTS -> R.drawable.ic_cat_shorts
    GarmentType.SHOES -> R.drawable.ic_cat_shoes
    GarmentType.HAT -> R.drawable.ic_cat_hat
    GarmentType.ACCESSORY -> R.drawable.ic_cat_accessory
    GarmentType.AUTO, GarmentType.NONE -> null
}

/** 先匹配更具体的词（“连衣裙”先于“裙”，“短裤”先于“裤”） */
private val NAME_RULES: List<Pair<List<String>, Int>> = listOf(
    listOf("包", "袋") to R.drawable.ic_cat_bag,
    listOf("鞋", "靴") to R.drawable.ic_cat_shoes,
    listOf("帽") to R.drawable.ic_cat_hat,
    listOf("连衣裙", "长裙") to R.drawable.ic_cat_dress,
    listOf("裙") to R.drawable.ic_cat_skirt,
    listOf("短裤") to R.drawable.ic_cat_shorts,
    listOf("裤") to R.drawable.ic_cat_pants,
    listOf("外套", "大衣", "夹克", "羽绒", "风衣", "西装") to R.drawable.ic_cat_outer,
    listOf("上衣", "衬衫", "T恤", "卫衣", "毛衣", "针织", "背心") to R.drawable.ic_cat_top,
    listOf("配饰", "饰品", "首饰", "眼镜", "围巾", "腰带", "手表") to R.drawable.ic_cat_accessory,
)
