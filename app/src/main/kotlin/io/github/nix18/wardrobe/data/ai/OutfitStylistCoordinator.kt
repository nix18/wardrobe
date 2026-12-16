package io.github.nix18.wardrobe.data.ai

import dagger.Lazy
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.AiOutfitProposal
import io.github.nix18.wardrobe.core.ai.ClosetStylistItem
import io.github.nix18.wardrobe.core.domain.TryOnResolver
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnSpec
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 经 [TryOnResolver.resolveParts] 解析出的单件可试穿衣物（与试穿页同源）：
 * 多件叠穿照片中的每一件启用单品都拥有独立的 [key] 与 [worn]（含 [partId] 与 [bbox]），
 * 已禁用或不可试穿（[TryOnSlot.NONE]）的条目不会出现在灵感搭配或随心翻牌中。
 */
data class StylistDeckPiece(
    val key: String,
    val worn: WornGarment,
    val garmentId: String,
    val partId: String?,
    val name: String,
    val thumbName: String?,
    val bbox: NormalizedRect?,
    val slot: TryOnSlot,
    val categoryIds: List<String>,
)

fun Garment.toStylistDeckPieces(taxonomy: TaxonomySnapshot): List<StylistDeckPiece> =
    TryOnResolver.resolveParts(tryOn, taxonomy.garmentTypesOf(categoryIds), tags).mapNotNull { part ->
        val source = imageFor(part) ?: return@mapNotNull null
        val slot = part.type.slot.takeIf { it != TryOnSlot.NONE } ?: return@mapNotNull null
        val worn = WornGarment(id, part.type, part.id)
        StylistDeckPiece(
            key = worn.key,
            worn = worn,
            garmentId = id,
            partId = part.id,
            name = part.name.ifBlank { displayName },
            thumbName = source.thumbName.ifBlank { source.fileName },
            bbox = part.bbox,
            slot = slot,
            categoryIds = listOfNotNull(part.categoryId).ifEmpty { categoryIds },
        )
    }

/** 预览/截图测试无完整 [Garment] 实体时，仍通过 [TryOnResolver.resolveParts] 过滤已禁用与非试穿条目 */
fun GarmentSummary.toFallbackDeckPieces(taxonomy: TaxonomySnapshot): List<StylistDeckPiece> {
    if (thumbName == null) return emptyList()
    val spec = TryOnSpec(detected = parts)
    return TryOnResolver.resolveParts(spec, taxonomy.garmentTypesOf(categoryIds), GarmentTags()).mapNotNull { part ->
        val slot = part.type.slot.takeIf { it != TryOnSlot.NONE } ?: return@mapNotNull null
        val worn = WornGarment(id, part.type, part.id)
        StylistDeckPiece(
            key = worn.key,
            worn = worn,
            garmentId = id,
            partId = part.id,
            name = part.name.ifBlank { name },
            thumbName = thumbName,
            bbox = part.bbox,
            slot = slot,
            categoryIds = listOfNotNull(part.categoryId).ifEmpty { categoryIds },
        )
    }
}

data class AiStylistUiState(
    val wish: String = "",
    val generating: Boolean = false,
    val proposals: List<AiOutfitProposal> = emptyList(),
    val activeIndex: Int = 0,
    /** 每套推荐方案中当前被用户勾选准备带去 AI 试穿的单品 key（[WornGarment.key]） */
    val checkedIdsByProposal: Map<Int, Set<String>> = emptyMap(),
    /** 用户指定「必穿主角」的单品 key（换一批灵感时围绕它搭配） */
    val pinnedIds: Set<String> = emptySet(),
    val error: String? = null,
) {
    val activeProposal: AiOutfitProposal?
        get() = proposals.getOrNull(activeIndex)

    /** 当前选中方案里被用户勾选的单品 key 列表（保持由内到外的叠穿顺序） */
    val activeCheckedIds: List<String>
        get() {
            val proposal = activeProposal ?: return emptyList()
            val checked = checkedIdsByProposal[activeIndex] ?: proposal.garmentIds.toSet()
            return proposal.garmentIds.filter { it in checked }
        }
}

/**
 * 跨「衣柜首页」与「AI 试穿页」共享的 AI 穿搭灵感师状态协调器：
 * 1. 按 [TryOnResolver.resolveParts] 逐件读取用户真实衣橱中的启用可试穿单品（保留多件照片中各单品的独立 [WornGarment.key]）；
 * 2. 调用用户配置的对话模型生成 2～3 套有穿搭理由的完整方案；
 * 3. 支持用户在任意方案内自由勾选/取消单件衣服，再按精确的 [WornGarment] 预填到 AI 试穿模特身上。
 */
@Singleton
class OutfitStylistCoordinator @Inject constructor(
    private val aiService: Lazy<AiService>,
    private val garments: GarmentRepository,
    private val taxonomy: TaxonomyRepository,
) {
    private val _state = MutableStateFlow(AiStylistUiState())
    val state: StateFlow<AiStylistUiState> = _state.asStateFlow()

    /** 与试穿页严格一致的可试穿单品流（供 AI 灵感搭配卡片展示与 3D 随心翻牌发牌共用） */
    val deckPieces: Flow<List<StylistDeckPiece>> =
        combine(garments.summaries, taxonomy.snapshot) { summaries, snap -> summaries.isEmpty() to snap }
            .mapLatest { (isEmpty, snap) ->
                val list = if (isEmpty) emptyList() else garments.getAll().flatMap { it.toStylistDeckPieces(snap) }
                val validKeys = list.mapTo(mutableSetOf()) { it.key }
                _state.update { s ->
                    val prunedPinned = s.pinnedIds.intersect(validKeys)
                    val prunedChecked = s.checkedIdsByProposal.mapValues { (_, set) -> set.intersect(validKeys) }
                    if (prunedPinned == s.pinnedIds && prunedChecked == s.checkedIdsByProposal) {
                        s
                    } else {
                        s.copy(pinnedIds = prunedPinned, checkedIdsByProposal = prunedChecked)
                    }
                }
                list
            }

    fun setWish(wish: String) {
        _state.update { it.copy(wish = wish.take(120), error = null) }
    }

    fun selectProposal(index: Int) {
        _state.update { s ->
            if (index in s.proposals.indices) s.copy(activeIndex = index) else s
        }
    }

    /** 用户点击某件灵感单品：勾选或取消勾选该单品进入本次 AI 试穿组合 */
    fun toggleChecked(pieceKey: String) {
        _state.update { s ->
            val proposal = s.activeProposal ?: return@update s
            val current = s.checkedIdsByProposal[s.activeIndex] ?: proposal.garmentIds.toSet()
            val next = if (pieceKey in current) current - pieceKey else current + pieceKey
            s.copy(checkedIdsByProposal = s.checkedIdsByProposal + (s.activeIndex to next))
        }
    }

    /** 一键全选当前推荐套系中的所有单品 */
    fun selectAllInActiveProposal() {
        _state.update { s ->
            val proposal = s.activeProposal ?: return@update s
            s.copy(checkedIdsByProposal = s.checkedIdsByProposal + (s.activeIndex to proposal.garmentIds.toSet()))
        }
    }

    /** 用户将某件衣服设为/取消「必穿主角」，让 AI 围绕这件衣服重新搭配 */
    fun togglePinned(pieceKey: String) {
        _state.update { s ->
            val next = if (pieceKey in s.pinnedIds) s.pinnedIds - pieceKey else (s.pinnedIds + pieceKey).take(3).toSet()
            s.copy(pinnedIds = next)
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    suspend fun generate(
        wishOverride: String? = null,
        languageTag: String = "zh-CN",
    ) {
        if (_state.value.generating) return
        val effectiveWish = (wishOverride ?: _state.value.wish).trim()
        _state.update { it.copy(wish = effectiveWish, generating = true, error = null) }

        try {
            val snap = taxonomy.current()
            val allGarments = garments.getAll()
            val stylistItems = allGarments.flatMap { g ->
                val resolvedParts = TryOnResolver.resolveParts(
                    spec = g.tryOn,
                    categoryTypes = snap.garmentTypesOf(g.categoryIds),
                    tags = g.tags,
                )
                resolvedParts.mapNotNull { part ->
                    if (g.imageFor(part) == null) return@mapNotNull null
                    val slot = part.type.slot.takeIf { it != TryOnSlot.NONE } ?: return@mapNotNull null
                    val worn = WornGarment(g.id, part.type, part.id)
                    val catIds = listOfNotNull(part.categoryId).ifEmpty { g.categoryIds }
                    fun mergedTag(dim: TagDimension): List<String> =
                        (part.tags[dim] + g.tags[dim]).distinct()

                    ClosetStylistItem(
                        id = worn.key,
                        name = part.name.ifBlank { g.displayName },
                        slot = slot.name,
                        categories = snap.names(catIds),
                        colors = mergedTag(TagDimension.COLOR),
                        seasons = mergedTag(TagDimension.SEASON),
                        styles = (snap.names(g.styleIds) + mergedTag(TagDimension.STYLE)).distinct(),
                        materials = mergedTag(TagDimension.MATERIAL),
                        occasions = mergedTag(TagDimension.OCCASION),
                        description = part.description.ifBlank { g.tags.description.ifBlank { g.notes } },
                        favorite = g.favorite,
                    )
                }
            }

            if (stylistItems.size < 2) {
                _state.update {
                    it.copy(
                        generating = false,
                        error = "EMPTY_WEARABLE",
                    )
                }
                return
            }

            val validPinIds = _state.value.pinnedIds.filter { id -> stylistItems.any { it.id == id } }
            val proposals = withContext(Dispatchers.IO) {
                aiService.get().recommendOutfits(
                    items = stylistItems,
                    wish = effectiveWish,
                    pinnedIds = validPinIds,
                    languageTag = languageTag,
                )
            }

            if (proposals.isEmpty()) {
                _state.update {
                    it.copy(
                        generating = false,
                        error = "NO_PROPOSALS",
                    )
                }
                return
            }

            val initialChecked = proposals.mapIndexed { idx, p -> idx to p.garmentIds.toSet() }.toMap()
            _state.update {
                it.copy(
                    generating = false,
                    proposals = proposals,
                    activeIndex = 0,
                    checkedIdsByProposal = initialChecked,
                    error = null,
                )
            }
        } catch (ce: CancellationException) {
            _state.update { it.copy(generating = false) }
            throw ce
        } catch (ae: AiException) {
            _state.update { it.copy(generating = false, error = ae.message ?: "AI 灵感生成失败") }
        } catch (e: Exception) {
            _state.update { it.copy(generating = false, error = e.message ?: e.javaClass.simpleName) }
        }
    }
}
