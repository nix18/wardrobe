package io.github.nix18.wardrobe

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.data.settings.AppSettings
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.tasks.BatchImporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val importer: BatchImporter,
) : ViewModel() {

    /** 批量导入（每张照片一件衣物）；已有导入进行中时返回 false */
    fun batchImport(uris: List<Uri>): Boolean = importer.import(uris)


    val settings: StateFlow<AppSettings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val _sharedImages = MutableStateFlow<List<Uri>>(emptyList())

    /** 通过系统分享进入的图片，界面消费后清空 */
    val sharedImages: StateFlow<List<Uri>> = _sharedImages.asStateFlow()

    fun onSharedImages(uris: List<Uri>) {
        _sharedImages.value = uris
    }

    fun consumeSharedImages() {
        _sharedImages.value = emptyList()
    }
}
