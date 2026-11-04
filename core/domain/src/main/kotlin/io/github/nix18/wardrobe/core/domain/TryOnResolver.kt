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
     * 这张照片按哪几类试穿（只含能试穿的类别）：
     * - 手动选了几类就是这几类；手动选了一类就是这一类；
     * - “自动”：AI 在照片里识别到几类衣物（[TryOnSpec.detected]），衣物类别 [categoryTypes] 也包含这几类时，就是这几类
     *   （类别都没有对应的试穿类别时只看识别结果）；否则是推断出的一类。要求两边对得上，是因为旧版识别的衣物没有
     *   [TryOnSpec.detected]，而一件衣物常同时属于“针织毛衣”“外套”这样对应不同试穿类别的两个类别，不能拆成两件。
     *
     * [categoryTypes] 是衣物类别对应的试穿类别（按类别顺序，第一个也是推断主要那件的依据）。
     */
    fun resolveTypes(spec: TryOnSpec, categoryTypes: List<GarmentType>, tags: GarmentTags): List<GarmentType> {
        val main = resolveType(spec.copy(type = GarmentType.AUTO), categoryTypes.firstOrNull(), tags)
        val types = when {
            spec.multiPart -> spec.parts.distinct()
            spec.type == GarmentType.AUTO -> autoTypes(spec, categoryTypes, main) ?: listOf(main)
            else -> listOf(spec.type)
        }
        return types.filter { it.wearable }
    }

    /** “自动”时照片里的几类衣物（主要的那件排在最前）；不足两类时为 null */
    private fun autoTypes(spec: TryOnSpec, categoryTypes: List<GarmentType>, main: GarmentType): List<GarmentType>? {
        val detected = spec.detected.map { it.type }.filter { it.wearable }.distinct()
        val known = categoryTypes.filter { it.wearable }
        val agreed = if (known.isEmpty()) detected else detected.filter { it in known }
        if (agreed.size < 2) return null
        return (listOf(main).filter { it in agreed } + agreed).distinct()
    }

    /**
     * 这张照片可以穿上的各部分：按 [resolveTypes] 的每一类各一部分。
     * 位置与名称取 AI 在照片里识别到的同类衣物；没识别到时，主要的那件（只有一类时就是它）用整件衣物的位置 [TryOnSpec.bbox]，
     * 其余不裁剪、整张照片发送，由提示词说明只取哪一类。
     */
    fun resolveParts(spec: TryOnSpec, categoryTypes: List<GarmentType>, tags: GarmentTags): List<TryOnPart> {
        val main = resolveType(spec.copy(type = GarmentType.AUTO), categoryTypes.firstOrNull(), tags)
        val types = resolveTypes(spec, categoryTypes, tags)
        return types.map { type ->
            val found = spec.detected.firstOrNull { it.type == type }
            val bbox = found?.bbox ?: spec.bbox.takeIf { types.size == 1 || type == main || type == spec.type && main !in types }
            TryOnPart(type, bbox, found?.name.orEmpty())
        }
    }
}
