package io.github.nix18.wardrobe.ui.wardrobe

import io.github.nix18.wardrobe.R
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.ai.AiStylistUiState
import io.github.nix18.wardrobe.data.ai.OutfitStylistCoordinator
import io.github.nix18.wardrobe.data.ai.StylistDeckPiece
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.tasks.BatchImporter
import io.github.nix18.wardrobe.data.tasks.ImportProgress
import io.github.nix18.wardrobe.ui.tryon.TryOnRequests
import io.github.nix18.wardrobe.work.WorkScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class WardrobeSort(val label: String) {
    NEWEST("最新添加"),
    OLDEST("最早添加"),
    RECENTLY_EDITED("最近修改"),
    NAME("名称"),
}

data class WardrobeFilters(
    val categoryId: String? = null,
    val locationId: String? = null,
    val favoritesOnly: Boolean = false,
    val sort: WardrobeSort = WardrobeSort.NEWEST,
)

data class WardrobeUiState(
    val loading: Boolean = true,
    val garments: List<GarmentSummary> = emptyList(),
    val deckPieces: List<StylistDeckPiece>? = null,
    val totalCount: Int = 0,
    val taxonomy: TaxonomySnapshot = TaxonomySnapshot(emptyList()),
    val filters: WardrobeFilters = WardrobeFilters(),
    val pendingAnalysis: Int = 0,
    val aiConfigured: Boolean = false,
)

@HiltViewModel
class WardrobeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val garments: GarmentRepository,
    taxonomy: TaxonomyRepository,
    providers: AiProviderRepository,
    private val scheduler: WorkScheduler,
    private val importer: BatchImporter,
    requests: WardrobeRequests,
    private val tryOnRequests: TryOnRequests,
    private val stylistCoordinator: OutfitStylistCoordinator,
) : ViewModel() {

    private val filters = MutableStateFlow(WardrobeFilters())

    /** 批量导入进度（导入由底栏的添加按钮发起，在后台进行） */
    val importProgress: StateFlow<ImportProgress?> = importer.progress

    private val _messages = MutableStateFlow<String?>(null)
    val messages: StateFlow<String?> = _messages.asStateFlow()

    init {
        // 其他页面要求显示全部 / 只看收藏：清掉类别与位置筛选，保留排序
        viewModelScope.launch {
            requests.favoritesOnly.filterNotNull().collect { only ->
                filters.update { it.copy(categoryId = null, locationId = null, favoritesOnly = only) }
                requests.consume()
            }
        }
        // 批量导入完成后的结果说明
        viewModelScope.launch {
            importer.result.filterNotNull().collect {
                _messages.value = it
                importer.consumeResult()
            }
        }
    }

    /** AI 识别失败的衣物数量 */
    val failedAnalysis: StateFlow<Int> = garments.failedAnalysisCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val baseState = combine(
        garments.summaries,
        taxonomy.snapshot,
        filters,
        garments.pendingAnalysisCount,
        providers.providers,
    ) { all, snapshot, f, pending, providerList ->
        val filtered = all.filter {
            (f.categoryId == null || f.categoryId in it.categoryIds) &&
                (f.locationId == null || it.locationId == f.locationId) &&
                (!f.favoritesOnly || it.favorite)
        }
        val sorted = when (f.sort) {
            WardrobeSort.NEWEST -> filtered.sortedByDescending { it.createdAt }
            WardrobeSort.OLDEST -> filtered.sortedBy { it.createdAt }
            WardrobeSort.RECENTLY_EDITED -> filtered.sortedByDescending { it.updatedAt }
            WardrobeSort.NAME -> filtered.sortedBy { it.name }
        }
        WardrobeUiState(
            loading = false,
            garments = sorted,
            totalCount = all.size,
            taxonomy = snapshot,
            filters = f,
            pendingAnalysis = pending,
            aiConfigured = providerList.any { !it.apiFormat.generatesImages },
        )
    }

    private val deckPiecesOrNull = stylistCoordinator.deckPieces
        .map<List<StylistDeckPiece>, List<StylistDeckPiece>?> { it }
        .onStart { emit(null) }

    val state: StateFlow<WardrobeUiState> = combine(baseState, deckPiecesOrNull) { s, pieces ->
        s.copy(deckPieces = pieces)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WardrobeUiState())

    fun selectCategory(id: String?) = filters.update { it.copy(categoryId = id) }

    fun selectLocation(id: String?) = filters.update { it.copy(locationId = id) }

    fun setFavoritesOnly(only: Boolean) = filters.update { it.copy(favoritesOnly = only) }

    fun setSort(sort: WardrobeSort) = filters.update { it.copy(sort = sort) }

    fun toggleFavorite(garment: GarmentSummary) {
        viewModelScope.launch { garments.setFavorite(garment.id, !garment.favorite) }
    }

    /** 空衣橱页面上的“批量导入” */
    fun batchImport(uris: List<Uri>) {
        if (!importer.import(uris) && uris.isNotEmpty()) _messages.value = context.getString(R.string.wardrobe_import_busy)
    }

    fun consumeMessage() {
        _messages.value = null
    }

    /** 把灵感搭配或随心翻牌选出的单品组合（保留逐件 WornGarment 身份）送进 AI 试穿预选 */
    fun prefillTryOn(items: List<WornGarment>) {
        tryOnRequests.prefillGarments(items)
    }

    /** AI 穿搭灵感师共享状态与交互 */
    val stylistState: StateFlow<AiStylistUiState> = stylistCoordinator.state

    fun setStylistWish(wish: String) = stylistCoordinator.setWish(wish)

    fun selectStylistProposal(index: Int) = stylistCoordinator.selectProposal(index)

    fun toggleStylistGarment(id: String) = stylistCoordinator.toggleChecked(id)

    fun selectAllStylistGarments() = stylistCoordinator.selectAllInActiveProposal()

    fun togglePinStylistGarment(id: String) = stylistCoordinator.togglePinned(id)

    fun generateAiOutfits(wishOverride: String? = null, languageTag: String = "zh-CN") {
        viewModelScope.launch {
            stylistCoordinator.generate(wishOverride = wishOverride, languageTag = languageTag)
        }
    }

    /** 识别失败的衣物重新排队识别 */
    fun retryFailedAnalysis() {
        viewModelScope.launch {
            val count = garments.requeueFailed()
            if (count > 0) {
                scheduler.enqueuePendingAnalysis()
                _messages.value = context.getString(R.string.wardrobe_reanalyze_count, count)
            }
        }
    }
}
