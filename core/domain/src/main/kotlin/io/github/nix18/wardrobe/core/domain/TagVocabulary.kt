package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.TagDimension

/** 统计衣橱中已有的标签词，用于搜索页的“常用标签”与编辑页的输入建议 */
object TagVocabulary {

    data class Term(val dimension: TagDimension, val value: String, val count: Int)

    fun build(all: List<GarmentTags>, limitPerDimension: Int = 24): Map<TagDimension, List<Term>> {
        val counts = HashMap<Pair<TagDimension, String>, Int>()
        all.forEach { tags ->
            tags.values.forEach { (key, values) ->
                val dimension = TagDimension.fromKey(key) ?: return@forEach
                values.forEach { v -> counts.merge(dimension to v, 1, Int::plus) }
            }
        }
        return counts.entries
            .groupBy({ it.key.first }, { Term(it.key.first, it.key.second, it.value) })
            .mapValues { (dimension, terms) ->
                // 有示例词的维度：示例词排前；其余按出现次数
                terms.sortedWith(compareByDescending<Term> { it.count }.thenBy { dimension.examples.indexOf(it.value).let { i -> if (i < 0) Int.MAX_VALUE else i } })
                    .take(limitPerDimension)
            }
            .toSortedMap(compareBy { it.ordinal })
    }

    /** 某维度的输入建议：已有词在前，内置示例词补充 */
    fun suggestions(dimension: TagDimension, vocabulary: Map<TagDimension, List<Term>>, limit: Int = 16): List<String> =
        (vocabulary[dimension].orEmpty().map { it.value } + dimension.examples).distinct().take(limit)
}
