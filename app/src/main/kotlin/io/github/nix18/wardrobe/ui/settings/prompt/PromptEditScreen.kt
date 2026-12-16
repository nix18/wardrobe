package io.github.nix18.wardrobe.ui.settings.prompt

import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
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
import io.github.nix18.wardrobe.core.ai.prompt.PromptVariables
import io.github.nix18.wardrobe.core.ai.prompt.TaxonomyContext
import io.github.nix18.wardrobe.core.ai.prompt.TemplateRenderer
import io.github.nix18.wardrobe.core.domain.ModelPresets
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PromptTemplate
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.repo.PromptRepository
import io.github.nix18.wardrobe.ui.components.ActionSheet
import io.github.nix18.wardrobe.ui.components.AppDialog
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.FormBlock
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SheetAction
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.TopBarPillButton
import io.github.nix18.wardrobe.ui.navigation.PromptEditRoute
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PromptEditUiState(
    val loading: Boolean = true,
    val system: String = "",
    val user: String = "",
    val overridden: Boolean = false,
    val context: TaxonomyContext = TaxonomyContext(emptyList(), emptyList()),
) {
    fun unknownVariables(task: AiTask): Set<String> {
        val known = PromptVariables.documentation[task].orEmpty().map { it.first }.toSet()
        return (TemplateRenderer.placeholders(system) + TemplateRenderer.placeholders(user)) - known
    }
}

@HiltViewModel
class PromptEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val prompts: PromptRepository,
    private val ai: AiService,
) : ViewModel() {
    private val route = savedStateHandle.toRoute<PromptEditRoute>()
    val family: ModelFamily = ModelFamily.valueOf(route.family)
    val task: AiTask = AiTask.valueOf(route.task)

    private val _state = MutableStateFlow(PromptEditUiState())
    val state: StateFlow<PromptEditUiState> = _state.asStateFlow()
    private val _saved = Channel<Unit>(Channel.BUFFERED)
    val saved = _saved.receiveAsFlow()

    init {
        viewModelScope.launch {
            val override = prompts.overrides.first()[family to task]
            val template = override ?: prompts.default(family, task)
            _state.value = PromptEditUiState(false, template.system, template.user, override != null, ai.taxonomyContext())
        }
    }

    fun setSystem(value: String) = _state.update { it.copy(system = value) }

    fun setUser(value: String) = _state.update { it.copy(user = value) }

    fun resetToDefault() {
        val d = prompts.default(family, task)
        _state.update { it.copy(system = d.system, user = d.user) }
    }

    fun save() {
        viewModelScope.launch {
            prompts.save(family, task, PromptTemplate(_state.value.system, _state.value.user))
            _saved.send(Unit)
        }
    }

    /** 用示例数据渲染，便于检查变量替换效果 */
    fun preview(): String {
        val s = _state.value
        if (task.generatesImage) return previewImagePrompt(s)
        val vars = when (task) {
            AiTask.ANALYZE -> PromptVariables.forAnalyze(s.context, "（示例）这件是去年在商场买的")
            AiTask.COMPARE -> PromptVariables.forCompare(
                PromptVariables.describe("白色纯棉T恤", listOf("上衣"), listOf("休闲"), GarmentTags.of(TagDimension.COLOR to listOf("白色"))),
                PromptVariables.describe("米白色短袖T恤", listOf("上衣"), listOf("简约"), GarmentTags.of(TagDimension.COLOR to listOf("米白色"))),
            )
            else -> PromptVariables.forQuery("适合夏天约会的白色上衣", s.context)
        }
        return "【System】\n" + TemplateRenderer.render(s.system, vars) + "\n\n【User】\n" + TemplateRenderer.render(s.user, vars)
    }
}

/** 图像任务的预览：用示例模特与衣物渲染，system 与 user 合并为一段 */
private fun PromptEditViewModel.previewImagePrompt(s: PromptEditUiState): String {
    val english = ImagePrompts.isEnglish(family)
    val sample = ModelPresets.toProfile(ModelPresets.all.first())
    val vars = when (task) {
        AiTask.TRY_ON -> ImagePrompts.forTryOn(
            view = TryOnView.SIDE,
            baseView = TryOnView.SIDE,
            garments = listOf(
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "白色短款夹克，棉"))),
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.BOTTOM, "浅蓝色直筒牛仔裤"))),
            ),
            note = "（示例）外套敞开穿",
            english = english,
            look = sample.look,
            gender = sample.gender,
            identity = ImagePrompts.Identity.HEAD,
        )
        AiTask.MODEL_CLEANUP -> ImagePrompts.forModelCleanup(sample, "", english)
        else -> ImagePrompts.forModelCreate(sample, "", english)
    }
    return ImagePrompts.render(PromptTemplate(s.system, s.user), vars)
}

@Composable
fun PromptEditScreen(onBack: () -> Unit, viewModel: PromptEditViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var menu by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<String?>(null) }
    // 用户提示词使用 TextFieldValue，以便在光标处插入变量
    var userField by remember { mutableStateOf(TextFieldValue("")) }
    LaunchedEffect(state.loading) { if (!state.loading) userField = TextFieldValue(state.user) }
    LaunchedEffect(Unit) { viewModel.saved.collect { onBack() } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SubPageTopBar(
                title = "${viewModel.family.localizedLabel()} · ${viewModel.task.localizedLabel()}",
                onBack = onBack,
                actions = {
                    TopBarPillButton(
                        text = stringResource(R.string.action_save),
                        onClick = viewModel::save,
                    )
                    IconButton(onClick = { menu = true }) {
                        AppIcon(R.drawable.ic_more_horiz, stringResource(R.string.action_more))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val unknown = state.unknownVariables(viewModel.task)
            if (unknown.isNotEmpty()) {
                NoticeCard(
                    text = stringResource(R.string.prompt_unknown_vars, unknown.joinToString("、") { "{{$it}}" }),
                    icon = R.drawable.ic_warning,
                    isError = true,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
            FormCard(title = stringResource(R.string.prompt_variables)) {
                FormBlock {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PromptVariables.documentation[viewModel.task].orEmpty().forEach { (name, desc) ->
                            TagPill(
                                text = "{{$name}} $desc",
                                selected = false,
                                onClick = {
                                    val token = "{{$name}}"
                                    val text = userField.text
                                    val start = userField.selection.start.coerceIn(0, text.length)
                                    val end = userField.selection.end.coerceIn(start, text.length)
                                    val newText = text.replaceRange(start, end, token)
                                    userField = TextFieldValue(newText, TextRange(start + token.length))
                                    viewModel.setUser(newText)
                                },
                            )
                        }
                    }
                }
            }
            FormCard {
                AppTextField(
                    value = state.system,
                    onValueChange = viewModel::setSystem,
                    label = { Text(stringResource(if (viewModel.task.generatesImage) R.string.prompt_system_image else R.string.prompt_system)) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    minLines = if (viewModel.task.generatesImage) 2 else 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                AppTextField(
                    value = userField,
                    onValueChange = {
                        userField = it
                        viewModel.setUser(it.text)
                    },
                    label = { Text(stringResource(R.string.prompt_user)) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    minLines = 10,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (menu) {
        ActionSheet(
            onDismissRequest = { menu = false },
            actions = listOf(
                SheetAction(stringResource(R.string.prompt_preview), { preview = viewModel.preview() }),
                SheetAction(stringResource(R.string.action_reset), {
                    viewModel.resetToDefault()
                    userField = TextFieldValue(viewModel.state.value.user)
                }),
            ),
        )
    }

    preview?.let { text ->
        AppDialog(
            onDismissRequest = { preview = null },
            title = stringResource(R.string.prompt_preview),
            confirmText = stringResource(R.string.action_close),
            onConfirm = { preview = null },
            dismissText = null,
        ) {
            SelectionContainer {
                Text(
                    text,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                )
            }
        }
    }
}
