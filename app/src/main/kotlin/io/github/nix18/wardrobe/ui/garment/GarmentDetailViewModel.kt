package io.github.nix18.wardrobe.ui.garment

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.navigation.GarmentDetailRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class GarmentDetailUiState(
    val loading: Boolean = true,
    val garment: Garment? = null,
    val taxonomy: TaxonomySnapshot = TaxonomySnapshot(emptyList()),
    val missingImageCount: Int = 0,
)

@HiltViewModel
class GarmentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val garments: GarmentRepository,
    private val imageStore: ImageStore,
    taxonomy: TaxonomyRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<GarmentDetailRoute>()
    private val id = route.id
    val focusedPartId = route.partId
    private val auditRefresh = MutableStateFlow(0)
    @Volatile private var needsAuditOnResume = false

    val state: StateFlow<GarmentDetailUiState> = combine(
        garments.observe(id),
        taxonomy.snapshot,
        auditRefresh,
    ) { garment, snapshot, _ ->
        val missing = if (garment == null || garment.images.isEmpty()) {
            0
        } else {
            withContext(Dispatchers.IO) {
                val missingFiles = garment.images.map { it.fileName }.filterNot { imageStore.exists(it) }
                if (missingFiles.isNotEmpty()) {
                    Log.w(TAG, "Garment ${garment.id} has ${missingFiles.size} missing original images: ${missingFiles.joinToString()}")
                }
                missingFiles.size
            }
        }
        GarmentDetailUiState(
            loading = false,
            garment = garment,
            taxonomy = snapshot,
            missingImageCount = missing,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GarmentDetailUiState())

    /** 离开详情页（退到后台或导航进入编辑/备份页）时标记，返回恢复时执行一次磁盘存在性复检 */
    fun markNeedsImageAudit() {
        needsAuditOnResume = true
    }

    /** 仅在真正离开并返回后复检原图存在性，避免首次进入页面时重复检查 */
    fun refreshImageAuditIfNeeded() {
        if (needsAuditOnResume) {
            needsAuditOnResume = false
            auditRefresh.update { it + 1 }
        }
    }

    fun toggleFavorite() {
        val garment = state.value.garment ?: return
        viewModelScope.launch { garments.setFavorite(garment.id, !garment.favorite) }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            garments.delete(id)
            onDone()
        }
    }

    private companion object {
        const val TAG = "GarmentDetailVM"
    }
}
