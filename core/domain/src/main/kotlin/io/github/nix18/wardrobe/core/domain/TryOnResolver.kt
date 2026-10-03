package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnSpec

/**
 * 推断衣物的试穿类别（决定试穿时占用的位置），优先级：用户在编辑页手动设置 > 类别默认 > AI 标签。
 */
object TryOnResolver {

    fun resolveType(spec: TryOnSpec, categoryType: GarmentType?, tags: GarmentTags): GarmentType {
        if (spec.type != GarmentType.AUTO) return spec.type
        if (categoryType != null && categoryType != GarmentType.AUTO && categoryType != GarmentType.NONE) return categoryType
        return tags[TagDimension.CATEGORY].firstNotNullOfOrNull { GarmentType.parse(it) }
            ?: categoryType
            ?: GarmentType.NONE
    }
}
