package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.vector.TagDocument
import io.github.nix18.wardrobe.core.vector.TextNormalizer

/** 标签/文字检索条件 */
data class SearchQuery(
    val text: String = "",
    val tags: GarmentTags = GarmentTags(),
    val categoryIds: Set<String> = emptySet(),
    val styleIds: Set<String> = emptySet(),
    val locationIds: Set<String> = emptySet(),
    val favoritesOnly: Boolean = false,
) {
    val hasSemanticPart: Boolean get() = text.isNotBlank() || !tags.isEmpty()

    fun toDocument(): TagDocument = TagDocument(tags.values, text.trim())

    /** 需要逐字命中的词：标签取值 + 文本按空格/标点切分 */
    fun terms(): List<String> {
        val fromTags = tags.allValues()
        val fromText = text.split(Regex("[\\s,，、;；/|]+")).filter { it.isNotBlank() }
        return (fromTags + fromText).map { TextNormalizer.normalize(it) }.filter { it.isNotEmpty() }.distinct()
    }
}

data class SearchHit(
    val garmentId: String,
    val score: Float,
    val vectorScore: Float,
    val matchedTerms: List<String>,
)

/**
 * 混合排序：向量相似度（语义/模糊）+ 关键词命中率（精确），并应用结构化过滤。
 * 结构化过滤（类别、风格、位置、收藏）在数据库层完成，这里只负责打分排序。
 */
object SearchRanker {

    data class Candidate(
        val id: String,
        /** 已规范化的可检索文本（名称、标签、备注等拼接） */
        val searchText: String,
        val updatedAt: Long,
    )

    const val VECTOR_WEIGHT = 0.65f
    const val KEYWORD_WEIGHT = 0.35f

    /**
     * @param vectorScores 候选 id -> 向量相似度（-1..1）；缺失视为 0
     * @param minScore 低于该综合分的结果被丢弃（仅在有检索词时生效）
     */
    fun rank(
        query: SearchQuery,
        candidates: List<Candidate>,
        vectorScores: Map<String, Float>,
        minScore: Float = 0.12f,
    ): List<SearchHit> {
        if (!query.hasSemanticPart) {
            return candidates.sortedByDescending { it.updatedAt }.map { SearchHit(it.id, 1f, 0f, emptyList()) }
        }
        val terms = query.terms()
        return candidates.mapNotNull { c ->
            val matched = terms.filter { c.searchText.contains(it) }
            val keyword = if (terms.isEmpty()) 0f else matched.size.toFloat() / terms.size
            val vector = (vectorScores[c.id] ?: 0f).coerceAtLeast(0f)
            val score = VECTOR_WEIGHT * vector + KEYWORD_WEIGHT * keyword
            if (score < minScore && matched.isEmpty()) null else SearchHit(c.id, score, vector, matched)
        }.sortedWith(compareByDescending<SearchHit> { it.score }.thenByDescending { it.matchedTerms.size })
    }

    /** 构造候选的可检索文本 */
    fun searchText(vararg parts: String?, tags: GarmentTags): String = buildString {
        parts.forEach { if (!it.isNullOrBlank()) append(TextNormalizer.normalize(it)).append(' ') }
        tags.allValues().forEach { append(TextNormalizer.normalize(it)).append(' ') }
        if (tags.description.isNotBlank()) append(TextNormalizer.normalize(tags.description))
    }
}
