package io.github.nix18.wardrobe.ui.tryon

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import io.github.nix18.wardrobe.core.domain.BodyEstimator
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyMeasurements
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SectionHeader
import io.github.nix18.wardrobe.ui.components.SegmentedChoice
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.navigation.BodyProfileEditRoute
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    val message: String? = null,
) {
    val recommendation: BodyEstimator.Recommendation?
        get() {
            val h = form.number(BodyField.HEIGHT) ?: return null
            val w = form.number(BodyField.WEIGHT) ?: return null
            return BodyEstimator.recommend(form.gender, h, w)
        }

    val warnings: List<String> get() = form.measurements?.let(BodyEstimator::warnings).orEmpty()
}

sealed interface BodyEditEvent {
    data object Saved : BodyEditEvent
}

@HiltViewModel
class BodyProfileEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BodyProfileRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<BodyProfileEditRoute>()
    private val _state = MutableStateFlow(BodyEditUiState(isNew = route.id == null))
    val state: StateFlow<BodyEditUiState> = _state.asStateFlow()
    private val _events = Channel<BodyEditEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val existing = route.id?.let { repository.get(it) }
            val form = existing?.let(BodyForm::from) ?: BodyForm.recommended(BodyGender.FEMALE, 160f, 52f)
            _state.update { it.copy(loading = false, isNew = existing == null, form = form) }
        }
    }

    fun setName(name: String) = _state.update { it.copy(form = it.form.copy(name = name)) }

    fun setGender(gender: BodyGender) = _state.update { it.copy(form = it.form.copy(gender = gender)) }

    fun setValue(field: BodyField, text: String) = _state.update {
        // 只允许数字和一个小数点
        val clean = text.filter { c -> c.isDigit() || c == '.' }.take(6)
        it.copy(form = it.form.copy(values = it.form.values + (field to clean)))
    }

    fun setDefault(value: Boolean) = _state.update { it.copy(form = it.form.copy(isDefault = value)) }

    fun setSkin(color: Long) = _state.update { it.copy(form = it.form.copy(skinColor = color)) }

    /** 用身高体重推荐其余尺寸 */
    fun applyRecommendation() {
        val rec = _state.value.recommendation ?: return
        _state.update { it.copy(form = it.form.withMeasurements(rec.measurements), message = MSG_RECOMMENDED) }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }

    fun save() {
        val form = _state.value.form
        val m = form.measurements
        if (m == null) {
            _state.update { it.copy(message = MSG_CHECK_VALUES) }
            return
        }
        viewModelScope.launch {
            repository.save(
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
                    createdAt = form.createdAt,
                    updatedAt = 0,
                ),
            )
            _events.send(BodyEditEvent.Saved)
        }
    }

    companion object {
        // 由界面换成字符串资源显示
        const val MSG_RECOMMENDED = "recommended"
        const val MSG_CHECK_VALUES = "check_values"
    }
}

@Composable
fun BodyProfileEditScreen(onBack: () -> Unit, viewModel: BodyProfileEditViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val recommendedText = stringResource(R.string.body_recommended)
    val checkValuesText = stringResource(R.string.body_check_values)

    LaunchedEffect(Unit) { viewModel.events.collect { if (it == BodyEditEvent.Saved) onBack() } }
    LaunchedEffect(state.message) {
        when (state.message) {
            BodyProfileEditViewModel.MSG_RECOMMENDED -> snackbar.showSnackbar(recommendedText)
            BodyProfileEditViewModel.MSG_CHECK_VALUES -> snackbar.showSnackbar(checkValuesText)
            null -> return@LaunchedEffect
        }
        viewModel.consumeMessage()
    }

    Scaffold(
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
                state.warnings.forEach { warning ->
                    NoticeCard(text = warning, icon = R.drawable.ic_warning)
                }
            }

            SectionHeader(stringResource(R.string.body_skin))
            SkinPicker(selected = form.skinColor, onSelect = viewModel::setSkin, modifier = Modifier.padding(horizontal = 16.dp))

            Spacer(Modifier.height(8.dp))
            ListItem(
                headlineContent = { Text(stringResource(R.string.body_as_default)) },
                trailingContent = { Switch(checked = form.isDefault, onCheckedChange = viewModel::setDefault) },
            )
        }
    }
}

/** 肤色预设（ARGB），最后一个是中性的人台灰 */
private val SKIN_PRESETS = listOf(0xFFF3D9C8, BodyProfile.DEFAULT_SKIN, 0xFFD9B08C, 0xFFB98A64, 0xFF8D5A3B, 0xFFD7D5D2)

@Composable
private fun SkinPicker(selected: Long, onSelect: (Long) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SKIN_PRESETS.forEach { argb ->
            val isSelected = argb == selected
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(argb) },
            )
        }
    }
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
