package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** AI 对一张衣物照片的识别结果 */
@Serializable
data class GarmentAnalysis(
    val name: String = "",
    /** 从用户“类别”列表中挑选的名称（可多个，如“上衣”和“衬衫”） */
    val categories: List<String> = emptyList(),
    /** 从用户“风格”列表中挑选的名称 */
    val styles: List<String> = emptyList(),
    val garmentType: GarmentType? = null,
    val tags: GarmentTags = GarmentTags(),
    /** 衣物在照片中的位置（归一化），用于试穿贴图裁剪 */
    val bbox: NormalizedRect? = null,
    /** 照片里能看清、可以单独穿上的各件衣物（含主要的那件）；照片里有几类衣物时，用户选多个试穿类别要用到 */
    val parts: List<TryOnPart> = emptyList(),
    /** 识别所用模型 */
    val model: String? = null,
)

/** 两件衣物是否为同一件的判断 */
@Serializable
data class ComparisonVerdict(
    val same: Boolean,
    /** 0..1 */
    val confidence: Float,
    val reason: String = "",
    val differences: List<String> = emptyList(),
)

/** 自然语言搜索语句被模型拆解后的结构化条件 */
@Serializable
data class QueryInterpretation(
    val tags: GarmentTags = GarmentTags(),
    val category: String? = null,
    val styles: List<String> = emptyList(),
    val keywords: List<String> = emptyList(),
)
