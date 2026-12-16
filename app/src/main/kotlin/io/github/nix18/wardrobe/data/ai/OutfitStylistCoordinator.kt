package io.github.nix18.wardrobe.data.ai

import dagger.Lazy
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.AiOutfitProposal
import io.github.nix18.wardrobe.core.ai.ClosetStylistItem
import io.github.nix18.wardrobe.core.domain.TryOnResolver
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class AiStylistUiState(
    val wish: String = "",
    val generating: Boolean = false,
    val proposals: List<AiOutfitProposal> = emptyList(),
    val activeIndex: Int = 0,
    /** 每套推荐方案中当前被用户勾选准备带去 AI 试穿的衣物 id */
    val checkedIdsByProposal: Map<Int, Set<String>> = emptyMap(),
    /** 用户指定「必穿主角」的衣物 id（换一批灵感时围绕它搭配） */
    val pinnedIds: Set<String> = emptySet(),
    val error: String? = null,
) {
    val activeProposal: AiOutfitProposal?
        get() = proposals.getOrNull(activeIndex)

    /** 当前选中方案里被用户勾选的单品列表（保持由内到外的叠穿顺序） */
    val activeCheckedIds: List<String>
        get() {
            val proposal = activeProposal ?: return emptyList()
            val checked = checkedIdsByProposal[activeIndex] ?: proposal.garmentIds.toSet()
            return proposal.garmentIds.filter { it in checked }
        }
}

/**
 * 跨「衣柜首页」与「AI 试穿页」共享的 AI 穿搭灵感师状态协调器：
 * 1. 读取用户真实衣橱中的可试穿单品（含色彩、材质、季节、场合与分类）；
 * 2. 调用用户配置的对话模型生成 2～3 套有穿搭理由的完整方案；
 * 3. 支持用户在任意方案内自由勾选/取消单件衣服，再一键预填到 AI 试穿模特身上。
 */
@Singleton
class OutfitStylistCoordinator @Inject constructor(
    private val aiService: Lazy<AiService>,
    private val garments: GarmentRepository,
    private val taxonomy: TaxonomyRepository,
) {
    private val _state = MutableStateFlow(AiStylistUiState())
    val state: StateFlow<AiStylistUiState> = _state.asStateFlow()

    fun setWish(wish: String) {
        _state.update { it.copy(wish = wish.take(120), error = null) }
    }

    fun selectProposal(index: Int) {
        _state.update { s ->
            if (index in s.proposals.indices) s.copy(activeIndex = index) else s
        }
    }

    /** 用户点击某件灵感单品：勾选或取消勾选该单品进入本次 AI 试穿组合 */
    fun toggleChecked(garmentId: String) {
        _state.update { s ->
            val proposal = s.activeProposal ?: return@update s
            val current = s.checkedIdsByProposal[s.activeIndex] ?: proposal.garmentIds.toSet()
            val next = if (garmentId in current) current - garmentId else current + garmentId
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
    fun togglePinned(garmentId: String) {
        _state.update { s ->
            val next = if (garmentId in s.pinnedIds) s.pinnedIds - garmentId else (s.pinnedIds + garmentId).take(3).toSet()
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
            val stylistItems = allGarments.mapNotNull { g ->
                if (g.images.isEmpty()) return@mapNotNull null
                val resolvedParts = TryOnResolver.resolveParts(
                    spec = g.tryOn,
                    categoryTypes = snap.garmentTypesOf(g.categoryIds),
                    tags = g.tags,
                )
                val primarySlot = resolvedParts.firstOrNull()?.type?.slot?.takeIf { it != TryOnSlot.NONE }
                    ?: return@mapNotNull null

                ClosetStylistItem(
                    id = g.id,
                    name = g.displayName,
                    slot = primarySlot.name,
                    categories = snap.names(g.categoryIds),
                    colors = g.tags[TagDimension.COLOR],
                    seasons = g.tags[TagDimension.SEASON],
                    styles = (snap.names(g.styleIds) + g.tags[TagDimension.STYLE]).distinct(),
                    materials = g.tags[TagDimension.MATERIAL],
                    occasions = g.tags[TagDimension.OCCASION],
                    description = g.tags.description.ifBlank { g.notes },
                    favorite = g.favorite,
                )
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
