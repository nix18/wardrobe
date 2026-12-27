package io.github.nix18.wardrobe

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.data.settings.AppSettings
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.tasks.AnalysisTaskRepository
import io.github.nix18.wardrobe.data.tasks.BackgroundLimits
import io.github.nix18.wardrobe.data.tasks.BatchImporter
import io.github.nix18.wardrobe.data.tasks.GenerationKeeper
import io.github.nix18.wardrobe.data.background.BackgroundGenerator
import io.github.nix18.wardrobe.data.tryon.ModelImageGenerator
import io.github.nix18.wardrobe.data.tryon.TryOnGenerator
import io.github.nix18.wardrobe.data.update.AppUpdateManager
import io.github.nix18.wardrobe.data.update.ReleaseUpdateInfo
import io.github.nix18.wardrobe.data.update.UpdateState
import io.github.nix18.wardrobe.ui.settings.PrivacyPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val importer: BatchImporter,
    analysisTasks: AnalysisTaskRepository,
    tryOn: TryOnGenerator,
    models: ModelImageGenerator,
    backgrounds: BackgroundGenerator,
    generation: GenerationKeeper,
    private val backgroundLimits: BackgroundLimits,
    private val updateManager: AppUpdateManager,
) : ViewModel() {

    /** 后台任务数（排队、进行中与失败的）：底栏“我的”与抽屉“后台任务”上的角标 */
    val taskCount: StateFlow<Int> = combine(analysisTasks.tasks, tryOn.jobs, models.jobs, backgrounds.jobs) { analysis, tryOnJobs, modelJobs, backgroundJobs ->
        analysis.size + tryOnJobs.size + modelJobs.size + backgroundJobs.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    /** 批量导入（每张照片一件衣物）；已有导入进行中时返回 false */
    fun batchImport(uris: List<Uri>): Boolean = importer.import(uris)

    val settings: StateFlow<AppSettings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    /** 是否已同意当前版本的隐私政策；设置读出来之前为 null（此时不弹同意框，避免一闪而过） */
    val privacyAccepted: StateFlow<Boolean?> = settingsRepository.settings
        .map { it.privacyAcceptedVersion >= PrivacyPolicy.VERSION }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun acceptPrivacy() {
        viewModelScope.launch { settingsRepository.setPrivacyAccepted(PrivacyPolicy.VERSION) }
    }

    /** 第一次生图时提示到系统设置里允许后台行为（只在会冻结后台应用的系统上，只提示一次） */
    val backgroundTip: StateFlow<Boolean> = combine(generation.busy, backgroundLimits.tipShown) { busy, shown ->
        BackgroundLimits.strict && busy && !shown
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun dismissBackgroundTip() = backgroundLimits.markTipShown()

    private val _sharedImages = MutableStateFlow<List<Uri>>(emptyList())

    /** 通过系统分享进入的图片，界面消费后清空 */
    val sharedImages: StateFlow<List<Uri>> = _sharedImages.asStateFlow()

    fun onSharedImages(uris: List<Uri>) {
        _sharedImages.value = uris
    }

    fun consumeSharedImages() {
        _sharedImages.value = emptyList()
    }

    val updateState: StateFlow<UpdateState> = updateManager.state
    val availableUpdate: StateFlow<ReleaseUpdateInfo?> = updateManager.availableUpdate
    val updatePromptVisible: StateFlow<Boolean> = updateManager.promptVisible

    fun checkUpdatesIfDue(languageTag: String) = updateManager.checkIfDue(languageTag)

    fun startUpdateDownload(info: ReleaseUpdateInfo) = updateManager.startDownload(info)

    fun cancelUpdateDownload() = updateManager.cancelDownload()

    fun dismissUpdatePrompt() = updateManager.dismissPrompt()

    fun skipUpdateVersion(version: String) = updateManager.skipVersion(version)

    suspend fun verifyReadyApkOrReset(info: ReleaseUpdateInfo, apkFile: java.io.File): Boolean =
        updateManager.verifyReadyApkOrReset(info, apkFile)
}
