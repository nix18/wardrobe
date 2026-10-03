package io.github.nix18.wardrobe.ui.wardrobe

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.image.StoredImage
import io.github.nix18.wardrobe.data.image.importErrorMessage
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.work.WorkScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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
    val totalCount: Int = 0,
    val taxonomy: TaxonomySnapshot = TaxonomySnapshot(emptyList()),
    val filters: WardrobeFilters = WardrobeFilters(),
    val pendingAnalysis: Int = 0,
    val aiConfigured: Boolean = false,
)

/** 批量导入进度 */
data class ImportProgress(val done: Int, val total: Int)

@HiltViewModel
class WardrobeViewModel @Inject constructor(
    private val garments: GarmentRepository,
    taxonomy: TaxonomyRepository,
    providers: AiProviderRepository,
    private val imageStore: ImageStore,
    private val scheduler: WorkScheduler,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val filters = MutableStateFlow(WardrobeFilters())
    private val _importProgress = MutableStateFlow<ImportProgress?>(null)
    val importProgress: StateFlow<ImportProgress?> = _importProgress.asStateFlow()

    private val _messages = MutableStateFlow<String?>(null)
    val messages: StateFlow<String?> = _messages.asStateFlow()

    /** AI 识别失败的衣物数量 */
    val failedAnalysis: StateFlow<Int> = garments.failedAnalysisCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val state: StateFlow<WardrobeUiState> = combine(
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
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WardrobeUiState())

    fun selectCategory(id: String?) = filters.update { it.copy(categoryId = id) }

    fun selectLocation(id: String?) = filters.update { it.copy(locationId = id) }

    fun toggleFavoritesOnly() = filters.update { it.copy(favoritesOnly = !it.favoritesOnly) }

    fun setSort(sort: WardrobeSort) = filters.update { it.copy(sort = sort) }

    fun toggleFavorite(garment: GarmentSummary) {
        viewModelScope.launch { garments.setFavorite(garment.id, !garment.favorite) }
    }

    fun consumeMessage() {
        _messages.value = null
    }

    /** 识别失败的衣物重新排队识别 */
    fun retryFailedAnalysis() {
        viewModelScope.launch {
            val count = garments.requeueFailed()
            if (count > 0) {
                scheduler.enqueuePendingAnalysis()
                _messages.value = "已重新识别 $count 件衣物"
            }
        }
    }

    /** 批量导入：每张照片创建一件衣物，有 AI 服务时排队后台识别 */
    fun batchImport(uris: List<Uri>) {
        if (uris.isEmpty() || _importProgress.value != null) return
        viewModelScope.launch {
            val stored = mutableListOf<StoredImage>()
            val failures = mutableListOf<String>()
            uris.forEachIndexed { index, uri ->
                _importProgress.value = ImportProgress(index, uris.size)
                runCatching { imageStore.import(uri) }.onSuccess { stored += it }.onFailure { failures += it.importErrorMessage() }
            }
            val autoAnalyze = state.value.aiConfigured && settings.current().autoAnalyze
            garments.createFromImages(stored, pendingAnalysis = autoAnalyze)
            if (autoAnalyze) scheduler.enqueuePendingAnalysis()
            _importProgress.value = null
            _messages.value = buildString {
                append("已导入 ${stored.size} 件")
                if (failures.isNotEmpty()) append("，${failures.size} 张图片读取失败：${failures.distinct().joinToString("；")}")
                if (autoAnalyze) append("，正在后台识别")
            }
        }
    }
}
