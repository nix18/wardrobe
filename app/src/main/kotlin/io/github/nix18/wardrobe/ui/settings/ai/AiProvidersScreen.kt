package io.github.nix18.wardrobe.ui.settings.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.ProviderPresets
import io.github.nix18.wardrobe.core.ai.WizardBundle
import io.github.nix18.wardrobe.core.ai.WizardBundles
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.ui.components.ActionSheet
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.BottomActionBar
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.SheetAction
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.localizedLabel
import io.github.nix18.wardrobe.ui.theme.extraColors
import io.github.nix18.wardrobe.work.WorkScheduler
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AiProvidersUiState(
    val loading: Boolean = true,
    val providers: List<AiProviderConfig> = emptyList(),
    val defaultId: String? = null,
)

@HiltViewModel
class AiProvidersViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: AiProviderRepository,
    private val settings: SettingsRepository,
    private val ai: AiService,
    private val garments: GarmentRepository,
    private val scheduler: WorkScheduler,
) : ViewModel() {

    val state: StateFlow<AiProvidersUiState> = combine(repository.providers, settings.settings) { list, s ->
        AiProvidersUiState(false, list, s.defaultProviderId ?: list.firstOrNull { !it.apiFormat.generatesImages }?.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AiProvidersUiState())

    val activeBundleId: StateFlow<String?> = savedStateHandle.getStateFlow(KEY_ACTIVE_BUNDLE_ID, null)
    // 仅驻留 ViewModel 内存（跨旋转存活），绝不写入 SavedStateHandle / Bundle 落盘泄露明文密钥
    private val _prefillKey = MutableStateFlow("")
    val prefillKey: StateFlow<String> = _prefillKey.asStateFlow()

    private val _activation = MutableStateFlow<BundleActivationState>(BundleActivationState.Idle)
    val activation: StateFlow<BundleActivationState> = _activation.asStateFlow()
    private var activationJob: Job? = null

    fun setDefault(id: String) {
        viewModelScope.launch { settings.setDefaultProvider(id) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun openBundle(bundle: WizardBundle, initialKey: String = "") {
        activationJob?.cancel()
        activationJob = null
        _activation.value = BundleActivationState.Idle
        _prefillKey.value = initialKey
        savedStateHandle[KEY_ACTIVE_BUNDLE_ID] = bundle.id
    }

    fun dismissBundle() {
        activationJob?.cancel()
        activationJob = null
        savedStateHandle[KEY_ACTIVE_BUNDLE_ID] = null
        _prefillKey.value = ""
        _activation.value = BundleActivationState.Idle
    }

    /**
     * 一键双配/三配点亮魔法套装：
     * 1. 根据套装角色自动拼装全部服务配置（幂等复用已有同协议同模型记录，避免重复堆叠）；
     * 2. 自动跑一次极速连通性对暗号测试；
     * 3. 成功后加密保存并把 6 项 AI 任务路由自动对号入座！
     */
    fun activateBundle(bundle: WizardBundle, cleanKey: String, isChinese: Boolean) {
        if (cleanKey.isBlank() || _activation.value == BundleActivationState.Verifying) return
        savedStateHandle[KEY_ACTIVE_BUNDLE_ID] = bundle.id
        activationJob?.cancel()
        activationJob = viewModelScope.launch {
            _activation.value = BundleActivationState.Verifying
            try {
                val existingAll = repository.getAll()
                val drafts = bundle.roles.map { role ->
                    val preset = requireNotNull(ProviderPresets.byId(role.presetId))
                    val targetModel = role.modelOverride ?: preset.defaultModel
                    val matched = existingAll.firstOrNull {
                        it.apiFormat == preset.format && it.baseUrl == preset.baseUrl && it.model == targetModel
                    }
                    role to AiProviderConfig(
                        id = matched?.id.orEmpty(),
                        name = matched?.name ?: role.friendlyName(isChinese),
                        apiFormat = preset.format,
                        baseUrl = preset.baseUrl,
                        apiKey = cleanKey.trim(),
                        model = targetModel,
                        jsonMode = preset.jsonMode,
                        supportsVision = preset.supportsVision,
                        authStyle = preset.authStyle,
                        extraBody = role.extraBody,
                        maxConcurrency = role.maxConcurrency,
                    )
                }

                // 对识图对话角色执行 <1 秒的轻量连通性校验，零生图扣费
                val chatPair = drafts.firstOrNull { !it.second.apiFormat.generatesImages } ?: drafts.first()
                val probe = ai.testConnection(chatPair.second)

                val savedNames = mutableListOf<String>()
                for ((role, config) in drafts) {
                    val saved = repository.save(config)
                    savedNames += saved.name
                    if (role.setAsDefaultChat) {
                        settings.setDefaultProvider(saved.id, userChange = true)
                    }
                    for (task in role.routeTasks) {
                        settings.setTaskProvider(task, saved.id)
                    }
                }

                val summaries = garments.summaries.first()
                val untagged = summaries.count { it.aiStatus == AnalysisStatus.NONE || it.aiStatus == AnalysisStatus.FAILED }
                _activation.value = BundleActivationState.Celebrated(
                    bundleId = bundle.id,
                    createdNames = savedNames,
                    latencyMs = probe.latencyMs,
                    untaggedCount = untagged,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: AiException) {
                val msg = e.userMessage
                val kind = when {
                    e.kind == AiException.Kind.AUTH -> FailureKind.AUTH
                    e.kind == AiException.Kind.NOT_FOUND ||
                        msg.contains("ModelNotOpen", ignoreCase = true) ||
                        msg.contains("not activated", ignoreCase = true) -> FailureKind.MODEL_NOT_OPEN
                    e.kind == AiException.Kind.NETWORK -> FailureKind.NETWORK
                    else -> FailureKind.OTHER
                }
                _activation.value = BundleActivationState.GentleFailure(
                    kind = kind,
                    rawDetail = msg,
                    actionUrl = if (kind == FailureKind.MODEL_NOT_OPEN) bundle.activationUrl ?: bundle.planUrl ?: bundle.apiKeyUrl else null,
                )
            } catch (e: Exception) {
                _activation.value = BundleActivationState.GentleFailure(
                    kind = FailureKind.OTHER,
                    rawDetail = e.message ?: e.javaClass.simpleName,
                )
            }
        }
    }

    fun finishCelebration(tagExisting: Boolean) {
        activationJob = null
        savedStateHandle[KEY_ACTIVE_BUNDLE_ID] = null
        _prefillKey.value = ""
        _activation.value = BundleActivationState.Idle
        if (tagExisting) {
            viewModelScope.launch {
                if (garments.enqueueUnanalyzed() > 0) {
                    scheduler.enqueuePendingAnalysis()
                }
            }
        }
    }

    private companion object {
        const val KEY_ACTIVE_BUNDLE_ID = "active_wizard_bundle_id"
    }
}

@Composable
fun AiProvidersScreen(
    onBack: () -> Unit,
    onEdit: (String?) -> Unit,
    viewModel: AiProvidersViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activation by viewModel.activation.collectAsStateWithLifecycle()
    val activeBundleId by viewModel.activeBundleId.collectAsStateWithLifecycle()
    val prefillKey by viewModel.prefillKey.collectAsStateWithLifecycle()
    val activeBundle = remember(activeBundleId) { activeBundleId?.let(WizardBundles::byId) }
    val locale = LocalConfiguration.current.locales[0]
    val isChinese = locale?.language == "zh"

    var deleting by remember { mutableStateOf<AiProviderConfig?>(null) }
    var showCatalogSheet by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SubPageTopBar(stringResource(R.string.settings_ai_providers), onBack, containerColor = MaterialTheme.colorScheme.background)
        },
        bottomBar = {
            if (state.providers.isNotEmpty()) {
                BottomActionBar(stringResource(R.string.provider_add), onClick = { onEdit(null) })
            }
        },
    ) { padding ->
        if (state.loading) {
            LoadingBox(Modifier.padding(padding))
            return@Scaffold
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            if (state.providers.isEmpty()) {
                item(key = "concierge_empty") {
                    AiConciergeCatalog(
                        showEmptyAnchor = true,
                        onPickBundle = viewModel::openBundle,
                        onManualSetup = { onEdit(null) },
                    )
                }
            } else {
                item(key = "concierge_quick_btn") {
                    FilledTonalButton(
                        onClick = { showCatalogSheet = true },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                    ) {
                        AppIcon(R.drawable.ic_camellia_blossom, null, size = 17.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.v2_wizard_open_btn))
                    }
                }
                val (imageProviders, chatProviders) = state.providers.partition { it.apiFormat.generatesImages }
                listOf(
                    R.string.provider_section_chat to chatProviders,
                    R.string.provider_section_image to imageProviders,
                ).forEach { (title, list) ->
                    if (list.isEmpty()) return@forEach
                    item(key = "header_$title") {
                        Text(
                            stringResource(title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                        )
                    }
                    items(list, key = { it.id }) { provider ->
                        ProviderCard(
                            provider = provider,
                            isDefault = provider.id == state.defaultId,
                            onClick = { onEdit(provider.id) },
                            onSetDefault = { viewModel.setDefault(provider.id) },
                            onDelete = { deleting = provider },
                        )
                    }
                }
            }
        }
    }

    if (showCatalogSheet) {
        AppBottomSheet(
            onDismissRequest = { showCatalogSheet = false },
            title = stringResource(R.string.v2_wizard_header_title),
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            ) {
                item {
                    AiConciergeCatalog(
                        showEmptyAnchor = false,
                        onPickBundle = {
                            showCatalogSheet = false
                            viewModel.openBundle(it)
                        },
                        onManualSetup = {
                            showCatalogSheet = false
                            onEdit(null)
                        },
                    )
                }
            }
        }
    }

    val currentBundle = activeBundle
    if (currentBundle != null && activation !is BundleActivationState.Celebrated) {
        BundleKeyActivationSheet(
            bundle = currentBundle,
            activationState = activation,
            initialKey = prefillKey,
            onSwitchBundle = { target, carriedKey -> viewModel.openBundle(target, carriedKey) },
            onActivate = { b, key -> viewModel.activateBundle(b, key, isChinese) },
            onDismiss = viewModel::dismissBundle,
        )
    }

    (activation as? BundleActivationState.Celebrated)?.let { celebrated ->
        SparkleCelebrationDialog(
            celebration = celebrated,
            onDismiss = { tagExisting ->
                viewModel.finishCelebration(tagExisting)
            },
        )
    }

    deleting?.let { provider ->
        ConfirmDialog(
            title = stringResource(R.string.provider_delete_title, provider.name),
            message = stringResource(R.string.provider_delete_message),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = { viewModel.delete(provider.id) },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun ProviderCard(
    provider: AiProviderConfig,
    isDefault: Boolean,
    onClick: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.extraColors.card),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(provider.name, style = MaterialTheme.typography.titleSmall)
                    if (isDefault) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
                            shape = CircleShape,
                        ) {
                            Text(
                                stringResource(R.string.provider_default),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(provider.model, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${provider.apiFormat.label} · ${provider.effectiveFamily.localizedLabel()}" +
                        if (provider.supportsVision && !provider.apiFormat.generatesImages) " · " + stringResource(R.string.provider_vision) else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (provider.apiKey.isBlank()) {
                    Text(
                        stringResource(R.string.provider_key_missing),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            IconButton(onClick = { menu = true }) {
                AppIcon(R.drawable.ic_more_horiz, stringResource(R.string.action_more), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (menu) {
                ActionSheet(
                    onDismissRequest = { menu = false },
                    title = provider.name,
                    actions = listOfNotNull(
                        if (!isDefault && !provider.apiFormat.generatesImages) {
                            SheetAction(stringResource(R.string.provider_set_default), onSetDefault)
                        } else {
                            null
                        },
                        SheetAction(stringResource(R.string.action_edit), onClick),
                        SheetAction(stringResource(R.string.action_delete), onDelete, destructive = true),
                    ),
                )
            }
        }
    }
}
