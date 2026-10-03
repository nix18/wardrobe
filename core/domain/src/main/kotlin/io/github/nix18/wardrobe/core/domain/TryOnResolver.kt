package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.FitLevel
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.SleeveLength
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnSpec

/** 试穿时实际使用的参数（全部已确定） */
data class ResolvedTryOn(
    val type: GarmentType,
    val sleeve: SleeveLength,
    val fit: FitLevel,
    /** 0..1 */
    val length: Float,
)

/**
 * 推断试穿参数，优先级：用户在试穿页手动设置 > 类别默认版型 > AI 标签。
 */
object TryOnResolver {

    fun resolve(spec: TryOnSpec, categoryType: GarmentType?, tags: GarmentTags): ResolvedTryOn {
        val type = resolveType(spec, categoryType, tags)
        return ResolvedTryOn(
            type = type,
            sleeve = spec.sleeve ?: tags[TagDimension.SLEEVE].firstNotNullOfOrNull { SleeveLength.parse(it) } ?: defaultSleeve(type),
            fit = spec.fit ?: tags[TagDimension.FIT].firstNotNullOfOrNull { FitLevel.parse(it) } ?: FitLevel.REGULAR,
            length = (spec.length ?: lengthFromTags(tags[TagDimension.LENGTH]) ?: defaultLength(type)).coerceIn(0f, 1f),
        )
    }

    fun resolveType(spec: TryOnSpec, categoryType: GarmentType?, tags: GarmentTags): GarmentType {
        if (spec.type != GarmentType.AUTO) return spec.type
        if (categoryType != null && categoryType != GarmentType.AUTO && categoryType != GarmentType.NONE) return categoryType
        return tags[TagDimension.CATEGORY].firstNotNullOfOrNull { GarmentType.parse(it) }
            ?: categoryType
            ?: GarmentType.NONE
    }

    private fun defaultSleeve(type: GarmentType) = when (type) {
        GarmentType.OUTERWEAR -> SleeveLength.LONG
        GarmentType.DRESS -> SleeveLength.NONE
        else -> SleeveLength.SHORT
    }

    private fun lengthFromTags(values: List<String>): Float? = values.firstNotNullOfOrNull { v ->
        when {
            v.contains("超短") || v.contains("露脐") -> 0.1f
            v.contains("短") -> 0.3f
            v.contains("中长") -> 0.75f
            v.contains("长") -> 1.0f
            v.contains("常规") || v.contains("标准") -> 0.5f
            else -> null
        }
    }

    private fun defaultLength(type: GarmentType) = when (type) {
        GarmentType.OUTERWEAR -> 0.5f
        GarmentType.DRESS, GarmentType.SKIRT -> 0.5f
        GarmentType.PANTS -> 1.0f
        GarmentType.SHORTS -> 0.4f
        else -> 0.5f
    }
}
