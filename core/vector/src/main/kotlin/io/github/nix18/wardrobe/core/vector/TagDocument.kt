package io.github.nix18.wardrobe.core.vector

import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.TagDimension

/**
 * 待向量化的结构化文档：按维度组织的标签 + 自由文本（名称、备注、描述等）。
 * 本地哈希向量器直接利用维度结构；远程 Embedding 模型则使用 [toPlainText]。
 */
data class TagDocument(
    val fields: Map<String, List<String>>,
    val text: String = "",
) {
    fun isEmpty(): Boolean = fields.values.all { it.isEmpty() } && text.isBlank()

    /** 稳定的文本表示，也用来计算内容指纹以跳过未变化文档的重复向量化 */
    fun toPlainText(): String = buildString {
        fields.toSortedMap().forEach { (key, values) ->
            if (values.isEmpty()) return@forEach
            val label = TagDimension.fromKey(key)?.label ?: key
            append(label).append("：").append(values.joinToString("、")).append("；")
        }
        if (text.isNotBlank()) append(text.trim())
    }

    /** 64 位内容指纹（FNV-1a） */
    fun fingerprint(): Long {
        var hash = -0x340d631b7bdddcdbL
        for (c in toPlainText()) {
            hash = hash xor c.code.toLong()
            hash *= 0x100000001b3L
        }
        return hash
    }

    companion object {
        /**
         * 由衣物信息构造文档。
         * [categories]/[styles] 是用户分类名称，作为额外维度参与匹配。
         */
        fun of(
            tags: GarmentTags,
            name: String = "",
            categories: List<String> = emptyList(),
            styles: List<String> = emptyList(),
            notes: String = "",
        ): TagDocument {
            val fields = tags.values.toMutableMap()
            categories.filter { it.isNotBlank() }.takeIf { it.isNotEmpty() }?.let { fields[USER_CATEGORY] = it }
            if (styles.isNotEmpty()) fields[USER_STYLE] = styles
            val text = listOf(name, tags.description, notes).filter { it.isNotBlank() }.joinToString(" ")
            return TagDocument(fields, text)
        }

        /** 用户分类维度的 key（与 AI 标签维度区分） */
        const val USER_CATEGORY = "user_category"
        const val USER_STYLE = "user_style"
    }
}
