package io.github.nix18.wardrobe.ui.tryon

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.domain.ResolvedTryOn
import io.github.nix18.wardrobe.core.domain.TryOnResolver
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.navigation.TryOnRoute
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 可以穿到人体模型上的衣物（已解析出版型参数） */
data class WearableGarment(
    val id: String,
    val name: String,
    val thumbName: String?,
    val imageFile: String?,
    val bbox: NormalizedRect?,
    val resolved: ResolvedTryOn,
) {
    val slot: TryOnSlot get() = resolved.type.slot
}

data class TryOnUiState(
    val loading: Boolean = true,
    val profiles: List<BodyProfile> = emptyList(),
    val selectedProfileId: String? = null,
    val garments: List<WearableGarment> = emptyList(),
    /** 每个槽位当前穿着的衣物 id */
    val selection: Map<TryOnSlot, String> = emptyMap(),
    val slot: TryOnSlot = TryOnSlot.TOP,
    val autoRotate: Boolean = false,
) {
    val profile: BodyProfile?
        get() = profiles.firstOrNull { it.id == selectedProfileId }
            ?: profiles.firstOrNull { it.isDefault }
            ?: profiles.firstOrNull()

    /** 按穿着层次排序（内层在前） */
    val worn: List<WearableGarment>
        get() = SLOTS.mapNotNull { slot -> selection[slot]?.let { id -> garments.firstOrNull { it.id == id } } }

    fun garmentsFor(slot: TryOnSlot): List<WearableGarment> = garments.filter { it.slot == slot }

    companion object {
        /** 底部选择栏中槽位的顺序，同时也是由内到外的穿着层次 */
        val SLOTS = listOf(TryOnSlot.TOP, TryOnSlot.BOTTOM, TryOnSlot.DRESS, TryOnSlot.OUTER, TryOnSlot.SHOES, TryOnSlot.HAT)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TryOnViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    bodyProfiles: BodyProfileRepository,
    private val garmentRepository: GarmentRepository,
    taxonomyRepository: TaxonomyRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<TryOnRoute>()
    private var pendingGarmentId: String? = route.garmentId

    private val _state = MutableStateFlow(TryOnUiState())
    val state: StateFlow<TryOnUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            bodyProfiles.profiles.collect { profiles -> _state.update { it.copy(profiles = profiles) } }
        }
        viewModelScope.launch {
            combine(garmentRepository.summaries, taxonomyRepository.snapshot) { _, taxonomy -> taxonomy }
                .mapLatest { taxonomy -> garmentRepository.getAll().mapNotNull { it.toWearable(taxonomy) } }
                .collect { garments ->
                    _state.update { s ->
                        // 衣物被删除或改成不可试穿时，同步移除选择
                        val ids = garments.associateBy { it.id }
                        val selection = s.selection.filter { (slot, id) -> ids[id]?.slot == slot }
                        s.copy(loading = false, garments = garments, selection = selection)
                    }
                    pendingGarmentId?.let { id ->
                        garments.firstOrNull { it.id == id }?.let(::wear)
                        pendingGarmentId = null
                    }
                }
        }
    }

    fun selectProfile(id: String) = _state.update { it.copy(selectedProfileId = id) }

    fun selectSlot(slot: TryOnSlot) = _state.update { it.copy(slot = slot) }

    fun setAutoRotate(on: Boolean) = _state.update { it.copy(autoRotate = on) }

    /** 穿上/脱下（同一件再点一次即脱下） */
    fun toggle(garment: WearableGarment) {
        if (_state.value.selection[garment.slot] == garment.id) takeOff(garment.slot) else wear(garment)
    }

    fun takeOff(slot: TryOnSlot) = _state.update { it.copy(selection = it.selection - slot) }

    fun takeOffAll() = _state.update { it.copy(selection = emptyMap()) }

    private fun wear(garment: WearableGarment) = _state.update { s ->
        // 连衣裙与上装/下装互斥
        val cleared = when (garment.slot) {
            TryOnSlot.DRESS -> s.selection - TryOnSlot.TOP - TryOnSlot.BOTTOM
            TryOnSlot.TOP, TryOnSlot.BOTTOM -> s.selection - TryOnSlot.DRESS
            else -> s.selection
        }
        s.copy(selection = cleared + (garment.slot to garment.id), slot = garment.slot)
    }

    private fun Garment.toWearable(taxonomy: TaxonomySnapshot): WearableGarment? {
        val categoryType = taxonomy.item(categoryId)?.garmentType
        val resolved = TryOnResolver.resolve(tryOn, categoryType, tags)
        if (!resolved.type.wearable) return null
        val cover = coverImage
        return WearableGarment(
            id = id,
            name = displayName,
            thumbName = cover?.thumbName,
            imageFile = cover?.fileName,
            bbox = tryOn.bbox?.takeIf { it.isValid() },
            resolved = resolved,
        )
    }
}
