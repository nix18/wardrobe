package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.*

/** 新写入、升级、导入共用的分类归一化入口。旧类别只在这里转换。 */
object GarmentClassification {
    fun normalize(garment: Garment, catalog: CategoryCatalog): Garment {
        val spec = garment.tryOn
        val active = TryOnResolver.resolveParts(spec, garment.categoryIds.map(catalog::type), garment.tags).map { it.id }.toSet()
        val original = spec.identifiedParts.ifEmpty {
            if (spec.partsEdited) emptyList() else {
                val type = TryOnResolver.resolveType(spec, garment.categoryIds.firstOrNull()?.let(catalog::type), garment.tags)
                listOf(TryOnPart(type, spec.bbox, garment.displayName, id = "type-${type.name}", description = garment.tags.description,
                    enabled = type.wearable, imageId = garment.coverImage?.id, tags = garment.tags))
            }
        }
        val parts = original.map { part ->
            catalog.classify(part.copy(
                name = part.name.ifBlank { garment.displayName },
                imageId = part.imageId ?: garment.coverImage?.id,
                enabled = if (part.categoryId == null && spec.detected.isNotEmpty()) part.id in active else part.enabled,
            ), garment.categoryIds)
        }
        val effectiveParts = parts.filter { it.enabled }.ifEmpty { parts }
        return garment.copy(categoryIds = effectiveParts.flatMap { catalog.lineage(it.categoryId).map { c -> c.id } }.distinct(),
            tags = garment.tags.copy(values = garment.tags.values - TagDimension.CATEGORY.key),
            tryOn = TryOnSpec(detected = parts, partsEdited = spec.partsEdited))
    }
}
