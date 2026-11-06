package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.*
import io.github.nix18.wardrobe.core.vector.*

data class PieceDocument(val key: String, val garmentId: String, val part: TryOnPart?, val document: TagDocument) {
    val text get() = TextNormalizer.normalize(document.toPlainText())
}

/** 关键词、向量与结果归因使用同一单品文档。整套备注只在记录级文档出现，避免属性串件。 */
object SearchDocumentFactory {
    const val VERSION = "pieces-v2"
    fun documents(garment: Garment, catalog: CategoryCatalog): List<PieceDocument> = buildList {
        add(PieceDocument("${garment.id}#record", garment.id, null,
            TagDocument(emptyMap(), listOf(garment.name, garment.notes, garment.brand, garment.size).filter { it.isNotBlank() }.joinToString(" "))))
        garment.tryOn.identifiedParts.forEach { part ->
            val categories = catalog.names(part.categoryId)
            val text = listOf(part.name, part.description, part.wearing.position, part.wearing.coverage).filter { it.isNotBlank() }.joinToString(" ")
            add(PieceDocument("${garment.id}#part:${part.id}", garment.id, part,
                TagDocument(part.tags.values + mapOf(TagDocument.USER_CATEGORY to (categories + catalog.aliases(part.categoryId))), text)))
        }
    }

    /** 拆出可明确识别的品类和颜色；它们必须同时属于同一单品。 */
    fun terms(query: SearchQuery): List<List<String>> {
        var text = TextNormalizer.normalize(query.text)
        val groups = mutableListOf<List<String>>()
        val aliases = CategoryCatalog.aliases.values.map { it.map(TextNormalizer::normalize) }
        aliases.sortedByDescending { it.maxOf(String::length) }.forEach { values ->
            val found = values.sortedByDescending(String::length).firstOrNull { text.contains(it) }
            if (found != null) { groups += values; text = text.replace(found, "") }
        }
        listOf("白色", "黑色", "蓝色", "红色", "绿色", "棕色", "粉色", "紫色", "灰色", "黄色").forEach { color ->
            if (text.contains(color)) { groups += listOf(color); text = text.replace(color, "") }
        }
        query.tags.allValues().forEach { value ->
            val normalized = TextNormalizer.normalize(value)
            if (groups.none { normalized in it }) groups += aliases.firstOrNull { normalized in it } ?: listOf(normalized)
        }
        if (groups.isEmpty() && text.isNotBlank()) groups += listOf(text)
        return groups
    }

    fun lexicalMatch(doc: PieceDocument, terms: List<List<String>>): Boolean = terms.isNotEmpty() && terms.all { group -> group.any { doc.text.contains(it) } }
}
