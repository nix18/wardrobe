package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnPart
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

    /**
     * 这张照片可以穿上的各部分（只含能试穿的类别）：选了多个试穿类别时每类一部分，否则只有推断出的那一类。
     * 位置与名称取 AI 在照片里识别到的同类衣物；没识别到时，主要的那件（只有一类时就是它）用整件衣物的位置 [TryOnSpec.bbox]，
     * 其余不裁剪、整张照片发送，由提示词说明只取哪一类。
     */
    fun resolveParts(spec: TryOnSpec, categoryType: GarmentType?, tags: GarmentTags): List<TryOnPart> {
        val main = resolveType(spec.copy(type = GarmentType.AUTO), categoryType, tags)
        val types = if (spec.multiPart) spec.parts.distinct() else listOf(resolveType(spec, categoryType, tags))
        return types.filter { it.wearable }.map { type ->
            val found = spec.detected.firstOrNull { it.type == type }
            val bbox = found?.bbox ?: spec.bbox.takeIf { types.size == 1 || type == main || type == spec.type && main !in types }
            TryOnPart(type, bbox, found?.name.orEmpty())
        }
    }
}
