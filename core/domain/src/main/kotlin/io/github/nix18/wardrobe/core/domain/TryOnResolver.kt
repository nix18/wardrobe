package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.core.model.TryOnSpec
import io.github.nix18.wardrobe.core.model.WornGarment

/** 用户逐件校正 > 识别的各件衣物 > 旧版类别/标签推断。类别是筛选标签，不再丢弃已识别的单品。 */
object TryOnResolver {
    fun resolveType(spec: TryOnSpec, categoryType: GarmentType?, tags: GarmentTags): GarmentType {
        if (spec.type != GarmentType.AUTO) return spec.type
        if (categoryType != null && categoryType.wearable) return categoryType
        return tags[TagDimension.CATEGORY].firstNotNullOfOrNull { GarmentType.parse(it) }
            ?: categoryType ?: GarmentType.NONE
    }

    fun resolveTypes(spec: TryOnSpec, categoryTypes: List<GarmentType>, tags: GarmentTags): List<GarmentType> =
        resolveParts(spec, categoryTypes, tags).map { it.type }.distinct()

    /** 精确选件丢失时停止，不回退为同类别的另一件。旧记录按类别或整张照片展开。 */
    fun selectedParts(parts: List<TryOnPart>, selection: WornGarment): List<TryOnPart> = when {
        selection.partId != null -> listOf(parts.firstOrNull { it.id == selection.partId }
            ?: error("所选单品已修改、移除或停用，请重新选择衣物"))
        selection.type != null -> parts.filter { it.type == selection.type }.also {
            check(it.isNotEmpty()) { "所选部位已修改，请重新选择衣物" }
        }
        else -> parts
    }

    /** 有序的逐件清单，同一部位允许多件；列表顺序也是该部位由内到外的顺序。 */
    fun resolveParts(spec: TryOnSpec, categoryTypes: List<GarmentType>, tags: GarmentTags): List<TryOnPart> {
        if (spec.detected.isNotEmpty() && spec.detected.all { it.categoryId != null }) return spec.identifiedParts.filter { it.enabled && it.type.wearable }
        if (spec.type == GarmentType.NONE) return emptyList()
        val main = resolveType(spec.copy(type = GarmentType.AUTO), categoryTypes.firstOrNull(), tags)
        val all = spec.identifiedParts
        val active = all.filter { it.enabled && it.type.wearable }
        val types = when {
            spec.multiPart -> spec.parts.distinct().filter { it.wearable }
            spec.type != GarmentType.AUTO -> listOf(spec.type).filter { it.wearable }
            all.isNotEmpty() || spec.partsEdited -> return active
            else -> listOf(resolveType(spec, categoryTypes.firstOrNull(), tags)).filter { it.wearable }
        }
        return types.flatMap { type ->
            val found = active.filter { it.type == type }
            when {
                found.isNotEmpty() -> found
                all.any { it.type == type } -> emptyList() // 用户禁用的单品不能被类别回退重新启用
                else -> listOf(TryOnPart(type, spec.bbox.takeIf { types.size == 1 || type == main }, id = "type-${type.name}"))
            }
        }
    }
}
