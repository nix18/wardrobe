package io.github.nix18.wardrobe.data.search

import io.github.nix18.wardrobe.core.domain.SearchQuery
import io.github.nix18.wardrobe.core.domain.SearchRanker
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.data.db.GarmentDao
import io.github.nix18.wardrobe.data.db.allCategoryIds
import io.github.nix18.wardrobe.data.db.aspectOf
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class SearchResult(
    val garment: GarmentSummary,
    val score: Float,
    val matchedTerms: List<String>,
)

/**
 * 按标签/文字检索：数据库层做结构化过滤，本地向量库给语义相似度，再与关键词命中率混合排序。
 */
@Singleton
class SearchService @Inject constructor(
    private val garmentDao: GarmentDao,
    private val vectorIndex: VectorIndexManager,
) {
    suspend fun search(query: SearchQuery): List<SearchResult> = withContext(Dispatchers.Default) {
        val rows = garmentDao.getAllActive()
        val filtered = rows.filter { row ->
            val g = row.garment
            (query.categoryIds.isEmpty() || g.allCategoryIds.any { it in query.categoryIds }) &&
                (query.styleIds.isEmpty() || g.styleIds.any { it in query.styleIds }) &&
                (query.locationIds.isEmpty() || g.locationId in query.locationIds) &&
                (!query.favoritesOnly || g.favorite)
        }
        val vectorScores = if (query.hasSemanticPart && filtered.isNotEmpty()) {
            try { vectorIndex.scoreAll(query.toDocument(), filtered.map { it.garment.id }) }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { emptyMap() }
        } else {
            emptyMap()
        }
        val candidates = filtered.map { SearchRanker.Candidate(it.garment.id, it.garment.searchText, it.garment.updatedAt) }
        val byId = filtered.associateBy { it.garment.id }
        SearchRanker.rank(query, candidates, vectorScores).mapNotNull { hit ->
            val row = byId[hit.garmentId] ?: return@mapNotNull null
            val g = row.garment
            val cover = row.images.filter { it.deletedAt == null }.minByOrNull { it.sortOrder }
            SearchResult(
                garment = GarmentSummary(
                    id = g.id,
                    name = g.name.ifBlank {
                        (g.tags[TagDimension.COLOR].firstOrNull().orEmpty() + g.tags[TagDimension.CATEGORY].firstOrNull().orEmpty())
                            .ifBlank { "未命名衣物" }
                    },
                    categoryIds = g.allCategoryIds,
                    locationId = g.locationId,
                    thumbName = cover?.thumbName,
                    favorite = g.favorite,
                    primaryColor = g.tags[TagDimension.COLOR].firstOrNull(),
                    aiStatus = g.aiStatus,
                    createdAt = g.createdAt,
                    updatedAt = g.updatedAt,
                    coverAspect = aspectOf(cover?.width, cover?.height),
                    parts = g.tryOn.identifiedParts,
                ),
                score = hit.score,
                matchedTerms = hit.matchedTerms,
            )
        }
    }
}
