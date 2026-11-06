package io.github.nix18.wardrobe.ui.garment

import io.github.nix18.wardrobe.data.repo.GarmentDraft
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot

/** 清单展示包含停用单品；旧版的类别过滤在首次逐件编辑时转换为单品启用状态。 */
internal fun GarmentDraft.partsForEditing(taxonomy: TaxonomySnapshot): List<io.github.nix18.wardrobe.core.model.TryOnPart> {
    val provisional = io.github.nix18.wardrobe.core.model.Garment(id.orEmpty(), name, categoryIds = categoryIds, tags = tags, tryOn = tryOn,
        createdAt = 0, updatedAt = 0)
    return io.github.nix18.wardrobe.core.domain.GarmentClassification.normalize(provisional, taxonomy.catalog).tryOn.identifiedParts
}
