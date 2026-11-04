package io.github.nix18.wardrobe.ui.garment

import io.github.nix18.wardrobe.core.domain.TryOnResolver
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.data.repo.GarmentDraft
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot

/**
 * 试穿类别为“自动”、AI 识别出照片里有几类衣物（衣物类别也对得上）时的这几类，编辑页里显示为已勾选；
 * 不是“自动”或只有一类时为空
 */
internal fun GarmentDraft.autoTryOnTypes(taxonomy: TaxonomySnapshot): List<GarmentType> {
    if (tryOn.type != GarmentType.AUTO || tryOn.multiPart) return emptyList()
    return TryOnResolver.resolveTypes(tryOn, taxonomy.garmentTypesOf(categoryIds), tags).takeIf { it.size >= 2 }.orEmpty()
}
