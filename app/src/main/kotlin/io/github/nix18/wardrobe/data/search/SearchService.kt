package io.github.nix18.wardrobe.data.search

import io.github.nix18.wardrobe.core.domain.*
import io.github.nix18.wardrobe.core.model.*
import io.github.nix18.wardrobe.data.db.*
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class SearchResult(val garment: GarmentSummary, val score: Float, val matchedTerms: List<String>, val matchedParts: List<TryOnPart> = emptyList(), val partImages: Map<String, String> = emptyMap())
data class SearchResponse(val results: List<SearchResult>, val warning: String? = null)

@Singleton
class SearchService @Inject constructor(private val garmentDao: GarmentDao, private val vectorIndex: VectorIndexManager, private val taxonomy: TaxonomyRepository) {
    suspend fun search(query: SearchQuery): SearchResponse = withContext(Dispatchers.Default) {
        val catalog = taxonomy.current().catalog
        val garments = garmentDao.getAllActive().map { GarmentClassification.normalize(it.toDomain(), catalog) }.filter { g ->
            (query.styleIds.isEmpty() || g.styleIds.any { it in query.styleIds }) &&
            (query.locationIds.isEmpty() || g.locationId in query.locationIds) && (!query.favoritesOnly || g.favorite)
        }
        val docs = garments.flatMap { SearchDocumentFactory.documents(it, catalog) }.filter { doc ->
            val part = doc.part
            if (part != null) catalog.matches(part.categoryId, query.categoryIds)
            else query.categoryIds.isEmpty()
        }
        var warning: String? = null
        val scores = if (query.hasSemanticPart) try { vectorIndex.scoreAll(query.toDocument(), docs.map { it.key }) }
            catch (e: CancellationException) { throw e } catch (_: Exception) {
                warning = "语义检索暂不可用，已显示本地文字匹配结果"; emptyMap()
            } else emptyMap()
        if (query.hasSemanticPart && warning == null && vectorIndex.missing(docs.map { it.key }).isNotEmpty()) warning = "部分单品的语义索引尚未就绪，文字匹配仍可使用"
        val terms = SearchDocumentFactory.terms(query)
        val categoryTerms = terms.filter { group -> CategoryCatalog.aliases.values.any { values -> values.map(io.github.nix18.wardrobe.core.vector.TextNormalizer::normalize) == group } }
        val hits = docs.mapNotNull { doc ->
            if (doc.part == null && (categoryTerms.isNotEmpty() || terms.size > 1)) return@mapNotNull null
            if (categoryTerms.any { group -> group.none { doc.text.contains(it) } }) return@mapNotNull null
            val exact = SearchDocumentFactory.lexicalMatch(doc, terms)
            val semantic = scores[doc.key] ?: 0f
            // 明确的组合条件必须在同一单品内满足；不把白衬衫的颜色借给蓝发箍。
            val allowed = !query.hasSemanticPart || exact || (terms.size <= 1 && semantic >= 0.2f)
            if (!allowed) null else Triple(doc, if (exact) 1f + semantic.coerceAtLeast(0f) else semantic, exact)
        }.groupBy { it.first.garmentId }
        val results = garments.mapNotNull { g ->
            val found = hits[g.id] ?: return@mapNotNull null
            val matched = found.sortedByDescending { it.second }.mapNotNull { it.first.part }.distinctBy { it.id }
            val cover = g.coverImage
            SearchResult(GarmentSummary(g.id, g.displayName, g.categoryIds, g.locationId, cover?.thumbName, g.favorite,
                g.tags[TagDimension.COLOR].firstOrNull(), g.aiStatus, g.createdAt, g.updatedAt,
                aspectOf(cover?.width, cover?.height), g.tryOn.identifiedParts),
                found.maxOf { it.second }, if (found.any { it.third }) terms.map { it.first() } else emptyList(), matched, matched.mapNotNull { p -> g.imageFor(p)?.let { p.id to it.fileName } }.toMap())
        }.sortedWith(compareByDescending<SearchResult> { it.score }.thenByDescending { it.garment.updatedAt })
        SearchResponse(results, warning)
    }
}
