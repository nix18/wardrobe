package io.github.nix18.wardrobe.ui.settings

import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.saveable.rememberSaveable
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.FormValueRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.domain.DedupeSettings
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.vector.IndexStats
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.settings.AppSettings
import io.github.nix18.wardrobe.data.settings.EmbeddingMode
import io.github.nix18.wardrobe.data.settings.EmbeddingSettings
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.FormDivider
import io.github.nix18.wardrobe.ui.components.FormSwitchRow
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SegmentedChoice
import io.github.nix18.wardrobe.ui.components.SelectField
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.theme.extraColors
import io.github.nix18.wardrobe.work.ReindexWorker
import io.github.nix18.wardrobe.work.WorkScheduler
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecognitionUiState(
    val settings: AppSettings = AppSettings(),
    val providers: List<AiProviderConfig> = emptyList(),
    val reindex: WorkInfo? = null,
)

@HiltViewModel
class RecognitionSettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsRepository,
    providers: AiProviderRepository,
    private val vectorIndex: VectorIndexManager,
    private val scheduler: WorkScheduler,
    private val ai: AiService,
) : ViewModel() {

    val state: StateFlow<RecognitionUiState> = combine(
        settings.settings,
        providers.providers,
        scheduler.observeReindex(),
    ) { s, list, work -> RecognitionUiState(s, list, work) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecognitionUiState())

    /** 尚未应用的向量化设置草稿 */
    private val _embeddingDraft = MutableStateFlow<EmbeddingSettings?>(null)
    val embeddingDraft: StateFlow<EmbeddingSettings?> = _embeddingDraft.asStateFlow()

    private val _stats = MutableStateFlow<IndexStats?>(null)
    val stats: StateFlow<IndexStats?> = _stats.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _probing = MutableStateFlow(false)
    val probing: StateFlow<Boolean> = _probing.asStateFlow()

    init {
        refreshStats()
    }

    fun refreshStats() {
        viewModelScope.launch { _stats.value = runCatching { vectorIndex.stats() }.getOrNull() }
    }

    fun setAutoAnalyze(enabled: Boolean) {
        viewModelScope.launch { settings.setAutoAnalyze(enabled) }
    }

    fun setCheckDuplicateOnAdd(enabled: Boolean) {
        viewModelScope.launch { settings.setCheckDuplicateOnAdd(enabled) }
    }

    fun setTaskProvider(task: AiTask, providerId: String?) {
        viewModelScope.launch { settings.setTaskProvider(task, providerId) }
    }

    fun updateDedupe(transform: (DedupeSettings) -> DedupeSettings) {
        viewModelScope.launch { settings.setDedupe(transform(settings.current().dedupe)) }
    }

    fun editEmbedding(transform: (EmbeddingSettings) -> EmbeddingSettings) {
        _embeddingDraft.update { transform(it ?: state.value.settings.embedding) }
    }

    fun probeDimension() {
        val draft = _embeddingDraft.value ?: state.value.settings.embedding
        val provider = state.value.providers.firstOrNull { it.id == draft.providerId } ?: run {
            _message.value = context.getString(R.string.recog_embedding_provider_required)
            return
        }
        viewModelScope.launch {
            _probing.value = true
            try {
                val dimension = ai.probeEmbeddingDimension(provider, draft.model)
                editEmbedding { it.copy(dimension = dimension) }
                _message.value = context.getString(R.string.recog_embedding_dimensions, dimension)
            } catch (e: Exception) {
                _message.value = (e as? AiException)?.userMessage ?: e.message ?: context.getString(R.string.recog_embedding_probe_failed)
            } finally {
                _probing.value = false
            }
        }
    }

    fun applyEmbedding() {
        val draft = _embeddingDraft.value ?: return
        viewModelScope.launch {
            settings.setEmbedding(draft)
            _embeddingDraft.value = null
            scheduler.enqueueReindex()
            _message.value = context.getString(R.string.recog_index_mode_switch)
        }
    }

    fun rebuildIndex() {
        scheduler.enqueueReindex()
        _message.value = context.getString(R.string.recog_index_restart)
    }

    fun consumeMessage() {
        _message.value = null
    }
}

@Composable
fun RecognitionSettingsScreen(onBack: () -> Unit, viewModel: RecognitionSettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val draft by viewModel.embeddingDraft.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val probing by viewModel.probing.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() } }
    val reindexState = state.reindex?.state
    LaunchedEffect(reindexState) { if (reindexState == WorkInfo.State.SUCCEEDED) viewModel.refreshStats() }

    val s = state.settings
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { SubPageTopBar(stringResource(R.string.settings_recognition), onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FormCard(title = stringResource(R.string.recog_section_auto)) {
                FormSwitchRow(
                    label = stringResource(R.string.recog_auto_analyze),
                    description = stringResource(R.string.recog_auto_analyze_desc),
                    checked = s.autoAnalyze,
                    onCheckedChange = viewModel::setAutoAnalyze,
                )
                FormSwitchRow(
                    label = stringResource(R.string.recog_check_dup),
                    description = stringResource(R.string.recog_check_dup_desc),
                    checked = s.checkDuplicateOnAdd,
                    onCheckedChange = viewModel::setCheckDuplicateOnAdd,
                )
            }

            var advancedExpanded by rememberSaveable { mutableStateOf(false) }
            val showAdvanced = advancedExpanded || draft != null
            FormCard {
                FormValueRow(
                    label = stringResource(R.string.provider_advanced),
                    value = null,
                    placeholder = stringResource(R.string.v2_wizard_geek_accordion),
                    onClick = { advancedExpanded = !showAdvanced },
                    trailing = {
                        AppIcon(
                            if (showAdvanced) R.drawable.ic_expand_less else R.drawable.ic_expand_more,
                            null,
                            tint = MaterialTheme.colorScheme.outline,
                            size = 18.dp,
                        )
                    },
                )
            }

            AnimatedVisibility(showAdvanced) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val defaultLabel = stringResource(R.string.recog_use_default)
            val firstImageLabel = stringResource(R.string.recog_use_first_image)
            val imageSuffix = stringResource(R.string.recog_needs_image_provider)
            val visionSuffix = stringResource(R.string.recog_needs_vision)
            FormCard(title = stringResource(R.string.recog_section_routing), footer = stringResource(R.string.recog_routing_desc)) {
                AiTask.entries.forEach { task ->
                    // 对话任务只能选对话服务，图像任务只能选图像生成服务
                    val candidates = state.providers.filter { it.apiFormat.generatesImages == task.generatesImage }
                    SelectField(
                        label = task.localizedLabel() + when {
                            task.generatesImage -> imageSuffix
                            task.needsVision -> visionSuffix
                            else -> ""
                        },
                        value = s.taskProviders[task]?.takeIf { id -> candidates.any { it.id == id } },
                        options = listOf<String?>(null) + candidates.map { it.id },
                        optionLabel = { id ->
                            id?.let { pid -> candidates.firstOrNull { it.id == pid }?.name }
                                ?: if (task.generatesImage) firstImageLabel else defaultLabel
                        },
                        onSelect = { viewModel.setTaskProvider(task, it) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            FormCard(title = stringResource(R.string.recog_section_dedupe), footer = stringResource(R.string.recog_dedupe_desc)) {
                SliderItem(
                    title = stringResource(R.string.recog_min_similarity),
                    value = s.dedupe.minTagSimilarity,
                    range = 0.2f..0.9f,
                    format = { "${(it * 100).roundToInt()}%" },
                    onDone = { v -> viewModel.updateDedupe { it.copy(minTagSimilarity = v) } },
                )
                SliderItem(
                    title = stringResource(R.string.recog_top_k),
                    value = s.dedupe.candidateTopK.toFloat(),
                    range = 3f..20f,
                    steps = 16,
                    format = { it.roundToInt().toString() },
                    onDone = { v -> viewModel.updateDedupe { it.copy(candidateTopK = v.roundToInt()) } },
                )
                SliderItem(
                    title = stringResource(R.string.recog_max_pairs),
                    value = s.dedupe.maxPairwiseChecks.toFloat(),
                    range = 1f..10f,
                    steps = 8,
                    format = { it.roundToInt().toString() },
                    onDone = { v -> viewModel.updateDedupe { it.copy(maxPairwiseChecks = v.roundToInt()) } },
                )
                SliderItem(
                    title = stringResource(R.string.recog_image_weight),
                    value = s.dedupe.imageWeight,
                    range = 0f..0.6f,
                    format = { "${(it * 100).roundToInt()}%" },
                    onDone = { v -> viewModel.updateDedupe { it.copy(imageWeight = v) } },
                )
                SliderItem(
                    title = stringResource(R.string.recog_stop_confidence),
                    value = s.dedupe.stopConfidence,
                    range = 0.6f..1f,
                    format = { "${(it * 100).roundToInt()}%" },
                    onDone = { v -> viewModel.updateDedupe { it.copy(stopConfidence = v) } },
                )
                FormSwitchRow(
                    label = stringResource(R.string.recog_verify_single),
                    description = stringResource(R.string.recog_verify_single_desc),
                    checked = s.dedupe.verifySingleCandidate,
                    onCheckedChange = { v -> viewModel.updateDedupe { it.copy(verifySingleCandidate = v) } },
                )
            }

            EmbeddingSection(
                applied = s.embedding,
                draft = draft,
                providers = state.providers.filter { !it.apiFormat.generatesImages },
                stats = stats,
                reindex = state.reindex,
                probing = probing,
                onEdit = viewModel::editEmbedding,
                onProbe = viewModel::probeDimension,
                onApply = viewModel::applyEmbedding,
                onRebuild = viewModel::rebuildIndex,
            )
                }
            }
        }
    }
}

/** 卡片里的滑杆行：标签与当前值在上，滑杆在下 */
@Composable
private fun SliderItem(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: (Float) -> String,
    onDone: (Float) -> Unit,
    steps: Int = 0,
) {
    var current by remember(value) { mutableFloatStateOf(value) }
    Column {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
                Text(format(current), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = current,
                onValueChange = { current = it },
                onValueChangeFinished = { onDone(current) },
                valueRange = range,
                steps = steps,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.extraColors.brand,
                    activeTrackColor = MaterialTheme.extraColors.brand,
                    inactiveTrackColor = MaterialTheme.extraColors.trackOff,
                    activeTickColor = Color.White.copy(alpha = 0.6f),
                    inactiveTickColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                ),
            )
        }
        FormDivider()
    }
}

@Composable
private fun EmbeddingSection(
    applied: EmbeddingSettings,
    draft: EmbeddingSettings?,
    providers: List<AiProviderConfig>,
    stats: IndexStats?,
    reindex: WorkInfo?,
    probing: Boolean,
    onEdit: ((EmbeddingSettings) -> EmbeddingSettings) -> Unit,
    onProbe: () -> Unit,
    onApply: () -> Unit,
    onRebuild: () -> Unit,
) {
    val current = draft ?: applied
    FormCard(title = stringResource(R.string.recog_section_vector), footer = stringResource(R.string.recog_vector_desc)) {
        SegmentedChoice(
            options = EmbeddingMode.entries,
            selected = current.mode,
            label = { if (it == EmbeddingMode.LOCAL) stringResource(R.string.recog_index_local) else stringResource(R.string.recog_index_remote) },
            onSelect = { m -> onEdit { it.copy(mode = m) } },
        )
        if (current.mode == EmbeddingMode.REMOTE) {
            val noneLabel = stringResource(R.string.recog_pick_provider)
            SelectField(
                label = stringResource(R.string.recog_embedding_provider),
                value = current.providerId,
                options = listOf<String?>(null) + providers.map { it.id },
                optionLabel = { id -> id?.let { pid -> providers.firstOrNull { it.id == pid }?.name } ?: noneLabel },
                onSelect = { id -> onEdit { it.copy(providerId = id) } },
                supportingText = stringResource(R.string.recog_embedding_provider_hint),
            )
            AppTextField(
                value = current.model,
                onValueChange = { v -> onEdit { it.copy(model = v) } },
                label = { Text(stringResource(R.string.recog_embedding_model)) },
                placeholder = { Text("text-embedding-v4") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            AppTextField(
                value = current.dimension.toString(),
                onValueChange = { v -> v.toIntOrNull()?.let { d -> onEdit { it.copy(dimension = d) } } },
                label = { Text(stringResource(R.string.recog_embedding_dimension)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                trailingIcon = {
                    TextButton(onClick = onProbe, enabled = !probing && current.model.isNotBlank()) {
                        if (probing) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        else Text(stringResource(R.string.recog_probe))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            FormSwitchRow(
                label = stringResource(R.string.recog_send_dimensions),
                checked = current.sendDimensions,
                onCheckedChange = { v -> onEdit { it.copy(sendDimensions = v) } },
            )
        }
    }
    Column(Modifier.padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (draft != null && draft != applied) {
            NoticeCard(text = stringResource(R.string.recog_apply_hint), icon = R.drawable.ic_warning, onCanvas = true)
            Button(onClick = onApply, modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)) { Text(stringResource(R.string.recog_apply)) }
        }
        stats?.let {
            Text(
                stringResource(R.string.recog_index_stats, it.embedderId, it.dimension, it.count),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        val running = reindex?.state == WorkInfo.State.RUNNING || reindex?.state == WorkInfo.State.ENQUEUED
        if (running) {
            val done = reindex?.progress?.getInt(ReindexWorker.KEY_DONE, 0) ?: 0
            val total = reindex?.progress?.getInt(ReindexWorker.KEY_TOTAL, 0) ?: 0
            Text(stringResource(R.string.recog_reindexing, done, total), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 4.dp))
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else done.toFloat() / total },
                color = MaterialTheme.extraColors.brand,
                trackColor = MaterialTheme.extraColors.trackOff,
                modifier = Modifier.fillMaxWidth(),
            )
        } else if (reindex?.state == WorkInfo.State.FAILED) {
            NoticeCard(
                text = reindex.outputData.getString(ReindexWorker.KEY_ERROR) ?: stringResource(R.string.recog_reindex_failed),
                isError = true,
                icon = R.drawable.ic_error,
            )
        }
        OutlinedButton(onClick = onRebuild, enabled = !running, modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)) {
            Text(stringResource(R.string.recog_rebuild))
        }
    }
}
