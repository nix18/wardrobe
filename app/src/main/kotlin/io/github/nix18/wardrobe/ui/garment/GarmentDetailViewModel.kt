package io.github.nix18.wardrobe.ui.garment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.navigation.GarmentDetailRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GarmentDetailUiState(
    val loading: Boolean = true,
    val garment: Garment? = null,
    val taxonomy: TaxonomySnapshot = TaxonomySnapshot(emptyList()),
)

@HiltViewModel
class GarmentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val garments: GarmentRepository,
    taxonomy: TaxonomyRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<GarmentDetailRoute>()
    private val id = route.id
    val focusedPartId = route.partId

    val state: StateFlow<GarmentDetailUiState> = combine(garments.observe(id), taxonomy.snapshot) { garment, snapshot ->
        GarmentDetailUiState(loading = false, garment = garment, taxonomy = snapshot)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GarmentDetailUiState())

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
}
