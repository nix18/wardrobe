package io.github.nix18.wardrobe.ui.tryon

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.domain.BodyEstimator
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyMeasurements
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.image.importErrorMessage
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.tryon.ModelImageGenerator
import io.github.nix18.wardrobe.data.tryon.ModelJob
import io.github.nix18.wardrobe.data.tryon.StepState
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SectionHeader
import io.github.nix18.wardrobe.ui.components.SegmentedChoice
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import io.github.nix18.wardrobe.ui.navigation.BodyProfileEditRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 可编辑的数值字段及其合理范围 */
enum class BodyField(val min: Float, val max: Float) {
    HEIGHT(100f, 230f),
    WEIGHT(25f, 250f),
    BUST(50f, 200f),
    WAIST(40f, 200f),
    HIP(50f, 200f),
    SHOULDER(25f, 70f),
    INSEAM(40f, 120f),
}

/** 表单状态：数值用字符串保存，便于输入过程中的中间状态 */
data class BodyForm(
    val id: String = "",
    val name: String = "",
    val gender: BodyGender = BodyGender.FEMALE,
    val values: Map<BodyField, String> = emptyMap(),
    val appearance: String = "",
    val isDefault: Boolean = false,
    val skinColor: Long = BodyProfile.DEFAULT_SKIN,
    val createdAt: Long = 0,
) {
    fun text(field: BodyField): String = values[field].orEmpty()

    fun number(field: BodyField): Float? =
        values[field]?.trim()?.toFloatOrNull()?.takeIf { it >= field.min && it <= field.max }

    fun isInvalid(field: BodyField): Boolean = values[field].orEmpty().isNotBlank() && number(field) == null

    val measurements: BodyMeasurements?
        get() {
            return BodyMeasurements(
                heightCm = number(BodyField.HEIGHT) ?: return null,
                weightKg = number(BodyField.WEIGHT) ?: return null,
                bustCm = number(BodyField.BUST) ?: return null,
                waistCm = number(BodyField.WAIST) ?: return null,
                hipCm = number(BodyField.HIP) ?: return null,
                shoulderCm = number(BodyField.SHOULDER) ?: return null,
                inseamCm = number(BodyField.INSEAM) ?: return null,
            )
        }

    fun withMeasurements(m: BodyMeasurements) = copy(
        values = mapOf(
            BodyField.HEIGHT to m.heightCm.format(),
            BodyField.WEIGHT to m.weightKg.format(),
            BodyField.BUST to m.bustCm.format(),
            BodyField.WAIST to m.waistCm.format(),
            BodyField.HIP to m.hipCm.format(),
            BodyField.SHOULDER to m.shoulderCm.format(),
            BodyField.INSEAM to m.inseamCm.format(),
        ),
    )

    companion object {
        fun from(p: BodyProfile) = BodyForm(
            id = p.id,
            name = p.name,
            gender = p.gender,
            appearance = p.appearance,
            isDefault = p.isDefault,
            skinColor = p.skinColor,
            createdAt = p.createdAt,
        ).withMeasurements(
            BodyMeasurements(p.heightCm, p.weightKg, p.bustCm, p.waistCm, p.hipCm, p.shoulderCm, p.inseamCm),
        )

        fun recommended(gender: BodyGender, heightCm: Float, weightKg: Float) =
            BodyForm(gender = gender).withMeasurements(BodyEstimator.recommend(gender, heightCm, weightKg).measurements)
    }
}

data class BodyEditUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val form: BodyForm = BodyForm(),
    /** 已保存的模特（形象图来自数据库，随生成进度刷新） */
    val profile: BodyProfile? = null,
    val job: ModelJob? = null,
    val hasImageProvider: Boolean = false,
    @param:StringRes val message: Int? = null,
    val messageArg: String? = null,
) {
    val recommendation: BodyEstimator.Recommendation?
        get() {
            val h = form.number(BodyField.HEIGHT) ?: return null
            val w = form.number(BodyField.WEIGHT) ?: return null
            return BodyEstimator.recommend(form.gender, h, w)
        }

    val warnings: List<String> get() = form.measurements?.let(BodyEstimator::warnings).orEmpty()

    val generating: Boolean get() = job?.running == true

    val hasAnyImage: Boolean get() = TryOnView.entries.any { profile?.image(it) != null }
}

sealed interface BodyEditEvent {
    data object Saved : BodyEditEvent
}

@HiltViewModel
class BodyProfileEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BodyProfileRepository,
    private val generator: ModelImageGenerator,
    providers: AiProviderRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<BodyProfileEditRoute>()
    private val _state = MutableStateFlow(BodyEditUiState(isNew = route.id == null))
    val state: StateFlow<BodyEditUiState> = _state.asStateFlow()
    private val _events = Channel<BodyEditEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    private var observing: Job? = null

    init {
        viewModelScope.launch {
            val existing = route.id?.let { repository.get(it) }
            val form = existing?.let(BodyForm::from) ?: BodyForm.recommended(BodyGender.FEMALE, 160f, 52f)
            _state.update { it.copy(loading = false, isNew = existing == null, form = form, profile = existing) }
            existing?.let { observe(it.id) }
        }
        viewModelScope.launch {
            providers.providers.collect { list -> _state.update { it.copy(hasImageProvider = list.any { p -> p.apiFormat.generatesImages }) } }
        }
    }

    private fun observe(id: String) {
        if (observing != null) return
        observing = viewModelScope.launch {
            launch { repository.observe(id).collect { p -> _state.update { it.copy(profile = p) } } }
            launch { generator.jobs.collect { jobs -> _state.update { it.copy(job = jobs[id]) } } }
        }
    }

    fun setName(name: String) = _state.update { it.copy(form = it.form.copy(name = name)) }

    fun setGender(gender: BodyGender) = _state.update { it.copy(form = it.form.copy(gender = gender)) }

    fun setAppearance(text: String) = _state.update { it.copy(form = it.form.copy(appearance = text.take(200))) }

    fun setValue(field: BodyField, text: String) = _state.update {
        // 只允许数字和一个小数点
        val clean = text.filter { c -> c.isDigit() || c == '.' }.take(6)
        it.copy(form = it.form.copy(values = it.form.values + (field to clean)))
    }

    fun setDefault(value: Boolean) = _state.update { it.copy(form = it.form.copy(isDefault = value)) }

    /** 用身高体重推荐其余尺寸 */
    fun applyRecommendation() {
        val rec = _state.value.recommendation ?: return
        _state.update { it.copy(form = it.form.withMeasurements(rec.measurements), message = R.string.body_recommended) }
    }

    fun consumeMessage() = _state.update { it.copy(message = null, messageArg = null) }

    fun save() {
        viewModelScope.launch {
            if (persist() != null) _events.send(BodyEditEvent.Saved)
        }
    }

    /** 生成全部三视图（有原始照片时先预处理照片） */
    fun generateAll() = withSaved { id -> start(generator.generate(id)) }

    /** 用照片生成：[cleanup] 为 true 时 AI 预处理成干净全身像，否则直接作为正面 */
    fun generateFromPhoto(photo: Uri, cleanup: Boolean) = withSaved { id -> start(generator.generateFromPhoto(id, photo, cleanup)) }

    fun generateView(view: TryOnView) = withSaved { id ->
        if (view != TryOnView.FRONT && _state.value.profile?.frontImage == null) {
            _state.update { it.copy(message = R.string.body_need_front) }
        } else {
            start(generator.generate(id, setOf(view)))
        }
    }

    fun replaceView(view: TryOnView, photo: Uri) = withSaved { id ->
        try {
            generator.setViewPhoto(id, view, photo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update { it.copy(message = R.string.body_job_error, messageArg = e.importErrorMessage()) }
        }
    }

    fun clearView(view: TryOnView) = withSaved { id -> generator.clearView(id, view) }

    fun cancelJob() {
        _state.value.profile?.id?.let(generator::cancel)
    }

    fun dismissJob() {
        _state.value.profile?.id?.let(generator::dismiss)
    }

    /** 重试失败的视角 */
    fun retryFailed() {
        val id = _state.value.profile?.id ?: return
        start(generator.retryFailed(id))
    }

    private fun start(started: Boolean) =
        _state.update { it.copy(message = if (started) R.string.body_generation_started else R.string.body_busy) }

    /** 生成前先保存表单（新建的模特此时获得 id） */
    private fun withSaved(block: suspend (String) -> Unit) {
        viewModelScope.launch { persist()?.let { block(it) } }
    }

    private suspend fun persist(): String? {
        val form = _state.value.form
        val m = form.measurements
        if (m == null) {
            _state.update { it.copy(message = R.string.body_check_values) }
            return null
        }
        val saved = repository.save(
            BodyProfile(
                id = form.id,
                name = form.name,
                gender = form.gender,
                heightCm = m.heightCm,
                weightKg = m.weightKg,
                bustCm = m.bustCm,
                waistCm = m.waistCm,
                hipCm = m.hipCm,
                shoulderCm = m.shoulderCm,
                inseamCm = m.inseamCm,
                skinColor = form.skinColor,
                isDefault = form.isDefault,
                appearance = form.appearance,
                createdAt = form.createdAt,
                updatedAt = 0,
            ),
        )
        _state.update { it.copy(isNew = false, form = it.form.copy(id = saved.id, createdAt = saved.createdAt), profile = saved) }
        observe(saved.id)
        return saved.id
    }
}

/** 选完照片后要做的事 */
private sealed interface PhotoTarget {
    data object Generate : PhotoTarget
    data class Replace(val view: TryOnView) : PhotoTarget
}

@Composable
fun BodyProfileEditScreen(
    onBack: () -> Unit,
    onOpenAiSettings: () -> Unit,
    viewModel: BodyProfileEditViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var photoTarget by remember { mutableStateOf<PhotoTarget?>(null) }
    var pickedPhoto by remember { mutableStateOf<Uri?>(null) }
    var confirm by remember { mutableStateOf<(() -> Unit)?>(null) }
    val pickers = rememberImagePickers(maxItems = 1) { uris ->
        val uri = uris.firstOrNull() ?: return@rememberImagePickers
        when (val target = photoTarget) {
            PhotoTarget.Generate -> pickedPhoto = uri
            is PhotoTarget.Replace -> viewModel.replaceView(target.view, uri)
            null -> Unit
        }
        photoTarget = null
    }

    LaunchedEffect(Unit) { viewModel.events.collect { if (it == BodyEditEvent.Saved) onBack() } }
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbar.showSnackbar(state.messageArg?.let { context.getString(message, it) } ?: context.getString(message))
        viewModel.consumeMessage()
    }

    Scaffold(

        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SubPageTopBar(
                stringResource(if (state.isNew) R.string.body_new_title else R.string.body_edit_title),
                onBack,
            ) {
                TextButton(onClick = viewModel::save, enabled = !state.loading) { Text(stringResource(R.string.action_save)) }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox(Modifier.padding(padding))
            return@Scaffold
        }
        val form = state.form
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            SectionHeader(stringResource(R.string.body_section_images))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!state.hasImageProvider) {
                    NoticeCard(
                        text = stringResource(R.string.body_need_image_provider),
                        icon = R.drawable.ic_warning,
                        action = { TextButton(onClick = onOpenAiSettings) { Text(stringResource(R.string.body_add_image_provider)) } },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TryOnView.entries.forEach { view ->
                        val path = state.profile?.image(view)
                        ViewSlot(
                            view = view,
                            path = path,
                            step = state.job?.views?.get(view),
                            canGenerate = state.hasImageProvider && !state.generating,
                            onGenerate = {
                                if (path != null) confirm = { viewModel.generateView(view) } else viewModel.generateView(view)
                            },
                            onReplace = {
                                photoTarget = PhotoTarget.Replace(view)
                                pickers.pickSingle()
                            },
                            onClear = { viewModel.clearView(view) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                state.job?.let { job ->
                    if (job.running || job.failedCount > 0 || job.error != null) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(Modifier.padding(12.dp)) {
                                if (job.running && job.queued) {
                                    Text(
                                        stringResource(R.string.body_job_queued),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 6.dp),
                                    )
                                }
                                ViewProgressRows(job)
                                Row(Modifier.align(Alignment.End)) {
                                    TextButton(onClick = if (job.running) viewModel::cancelJob else viewModel::dismissJob) {
                                        Text(stringResource(if (job.running) R.string.action_cancel else R.string.action_close))
                                    }
                                    if (job.retryableViews.isNotEmpty() && state.hasImageProvider) {
                                        TextButton(onClick = viewModel::retryFailed) {
                                            Text(stringResource(R.string.tryon_retry_failed, job.retryableViews.size))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { if (state.hasAnyImage) confirm = viewModel::generateAll else viewModel.generateAll() },
                        enabled = state.hasImageProvider && !state.generating,
                        modifier = Modifier.weight(1f),
                    ) {
                        AppIcon(R.drawable.ic_auto_awesome, null, size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.body_generate_all), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            photoTarget = PhotoTarget.Generate
                            pickers.pickSingle()
                        },
                        enabled = state.hasImageProvider && !state.generating,
                        modifier = Modifier.weight(1f),
                    ) {
                        AppIcon(R.drawable.ic_add_photo_alternate, null, size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.body_generate_from_photo), maxLines = 1)
                    }
                }
                Text(
                    stringResource(R.string.body_images_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionHeader(stringResource(R.string.body_section_basic))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.name,
                    onValueChange = viewModel::setName,
                    label = { Text(stringResource(R.string.body_name)) },
                    placeholder = { Text(stringResource(R.string.body_name_placeholder)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.body_gender), style = MaterialTheme.typography.labelLarge)
                SegmentedChoice(
                    options = BodyGender.entries,
                    selected = form.gender,
                    label = { it.label },
                    onSelect = viewModel::setGender,
                )
                OutlinedTextField(
                    value = form.appearance,
                    onValueChange = viewModel::setAppearance,
                    label = { Text(stringResource(R.string.body_appearance)) },
                    supportingText = {
                        Text(stringResource(R.string.body_appearance_hint, ImagePrompts.defaultAppearance(form.gender, english = false)))
                    },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NumberField(form, BodyField.HEIGHT, R.string.body_height, R.string.unit_cm, viewModel::setValue, Modifier.weight(1f))
                    NumberField(form, BodyField.WEIGHT, R.string.body_weight, R.string.unit_kg, viewModel::setValue, Modifier.weight(1f))
                }
                state.recommendation?.let { rec ->
                    Text(
                        stringResource(R.string.body_size_code, rec.sizeCode, rec.bmi.format(), rec.bmiLabel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(
                    onClick = viewModel::applyRecommendation,
                    enabled = state.recommendation != null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(R.drawable.ic_auto_awesome, null, size = 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.body_recommend))
                }
                Text(
                    stringResource(R.string.body_recommend_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionHeader(stringResource(R.string.body_section_measurements))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NumberField(form, BodyField.BUST, R.string.body_bust, R.string.unit_cm, viewModel::setValue, Modifier.weight(1f))
                    NumberField(form, BodyField.WAIST, R.string.body_waist, R.string.unit_cm, viewModel::setValue, Modifier.weight(1f))
                    NumberField(form, BodyField.HIP, R.string.body_hip, R.string.unit_cm, viewModel::setValue, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NumberField(form, BodyField.SHOULDER, R.string.body_shoulder, R.string.unit_cm, viewModel::setValue, Modifier.weight(1f))
                    NumberField(form, BodyField.INSEAM, R.string.body_inseam, R.string.unit_cm, viewModel::setValue, Modifier.weight(1f))
                }
                Text(
                    stringResource(R.string.body_measurements_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                state.warnings.forEach { warning ->
                    NoticeCard(text = warning, icon = R.drawable.ic_warning)
                }
            }

            Spacer(Modifier.height(8.dp))
            ListItem(
                headlineContent = { Text(stringResource(R.string.body_as_default)) },
                trailingContent = { Switch(checked = form.isDefault, onCheckedChange = viewModel::setDefault) },
            )
        }
    }

    pickedPhoto?.let { uri ->
        PhotoUsageDialog(
            onChoose = { cleanup ->
                pickedPhoto = null
                viewModel.generateFromPhoto(uri, cleanup)
            },
            onDismiss = { pickedPhoto = null },
        )
    }
    confirm?.let { action ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(stringResource(R.string.body_regenerate_title)) },
            text = { Text(stringResource(R.string.body_regenerate_message)) },
            confirmButton = {
                TextButton(onClick = { confirm = null; action() }) { Text(stringResource(R.string.body_regenerate_confirm)) }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/** 一个视角的底图：点按弹出菜单（AI 生成、用照片替换、清除） */
@Composable
private fun ViewSlot(
    view: TryOnView,
    path: String?,
    step: StepState?,
    canGenerate: Boolean,
    onGenerate: () -> Unit,
    onReplace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menu by remember { mutableStateOf(false) }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(MaterialTheme.shapes.medium)
                .border(selectionBorder(false), MaterialTheme.shapes.medium)
                .clickable(enabled = step != StepState.Running) { menu = true },
        ) {
            if (path != null) {
                GeneratedImage(path, Modifier.fillMaxSize())
            } else {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                    AppIcon(R.drawable.ic_add, null, tint = MaterialTheme.colorScheme.outline)
                }
            }
            if (step == StepState.Running) GeneratingOverlay()
            if (step is StepState.Failed) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                ) {
                    AppIcon(R.drawable.ic_error, null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(2.dp))
                }
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(if (path == null) R.string.body_view_generate else R.string.body_view_regenerate)) },
                    leadingIcon = { AppIcon(R.drawable.ic_auto_awesome, null) },
                    enabled = canGenerate,
                    onClick = { menu = false; onGenerate() },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.body_view_replace)) },
                    leadingIcon = { AppIcon(R.drawable.ic_photo_library, null) },
                    onClick = { menu = false; onReplace() },
                )
                if (path != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.body_view_clear)) },
                        leadingIcon = { AppIcon(R.drawable.ic_delete, null) },
                        onClick = { menu = false; onClear() },
                    )
                }
            }
        }
        Text(stringResource(view.labelRes()), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun PhotoUsageDialog(onChoose: (cleanup: Boolean) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.body_photo_title)) },
        text = {
            Column {
                Surface(onClick = { onChoose(true) }, shape = MaterialTheme.shapes.medium) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.body_photo_cleanup)) },
                        supportingContent = { Text(stringResource(R.string.body_photo_cleanup_desc)) },
                        leadingContent = { AppIcon(R.drawable.ic_auto_awesome, null) },
                    )
                }
                Surface(onClick = { onChoose(false) }, shape = MaterialTheme.shapes.medium) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.body_photo_direct)) },
                        supportingContent = { Text(stringResource(R.string.body_photo_direct_desc)) },
                        leadingContent = { AppIcon(R.drawable.ic_person, null) },
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun NumberField(
    form: BodyForm,
    field: BodyField,
    label: Int,
    unit: Int,
    onChange: (BodyField, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val invalid = form.isInvalid(field)
    OutlinedTextField(
        value = form.text(field),
        onValueChange = { onChange(field, it) },
        label = { Text(stringResource(label)) },
        suffix = { Text(stringResource(unit)) },
        isError = invalid,
        supportingText = if (invalid) {
            { Text(stringResource(R.string.body_invalid_number, field.min.format(), field.max.format())) }
        } else {
            null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        modifier = modifier,
    )
}
