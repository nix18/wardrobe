package io.github.nix18.wardrobe.ui.settings.prompt

import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PromptTemplate
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.PromptRepository
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.theme.extraColors
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PromptTemplatesUiState(
    val selected: ModelFamily? = null,
    val overrides: Map<Pair<ModelFamily, AiTask>, PromptTemplate> = emptyMap(),
    val providers: List<AiProviderConfig> = emptyList(),
    val defaultFamily: ModelFamily = ModelFamily.GENERIC,
) {
    val family: ModelFamily get() = selected ?: defaultFamily

    /** 使用某个家族模板的服务名称 */
    fun providersUsing(family: ModelFamily): List<String> = providers.filter { it.effectiveFamily == family }.map { it.name }
}

@HiltViewModel
class PromptTemplatesViewModel @Inject constructor(
    private val prompts: PromptRepository,
    providers: AiProviderRepository,
    settings: SettingsRepository,
) : ViewModel() {
    private val selected = MutableStateFlow<ModelFamily?>(null)

    val state: StateFlow<PromptTemplatesUiState> = combine(
        selected,
        prompts.overrides,
        providers.providers,
        settings.settings,
    ) { sel, overrides, list, s ->
        val defaultProvider = list.firstOrNull { it.id == s.defaultProviderId } ?: list.firstOrNull()
        PromptTemplatesUiState(sel, overrides, list, defaultProvider?.effectiveFamily ?: ModelFamily.GENERIC)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PromptTemplatesUiState())

    fun select(family: ModelFamily) {
        selected.value = family
    }

    fun template(family: ModelFamily, task: AiTask): PromptTemplate =
        state.value.overrides[family to task] ?: prompts.default(family, task)

    fun reset(family: ModelFamily, task: AiTask) {
        viewModelScope.launch { prompts.reset(family, task) }
    }
}

@Composable
fun PromptTemplatesScreen(
    onBack: () -> Unit,
    onEdit: (ModelFamily, AiTask) -> Unit,
    viewModel: PromptTemplatesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val family = state.family
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { SubPageTopBar(stringResource(R.string.settings_prompts), onBack) },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item {
                Text(
                    stringResource(R.string.prompt_intro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ModelFamily.entries) { f ->
                        TagPill(f.localizedLabel(), selected = f == family, onClick = { viewModel.select(f) }, onCanvas = true)
                    }
                }
            }
            item {
                val users = state.providersUsing(family)
                Text(
                    if (users.isEmpty()) stringResource(R.string.prompt_family_unused)
                    else stringResource(R.string.prompt_family_used_by, users.joinToString("、")),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            items(AiTask.entries) { task ->
                val overridden = state.overrides.containsKey(family to task)
                val template = viewModel.template(family, task)
                Surface(
                    onClick = { onEdit(family, task) },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.extraColors.card,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                ) {
                    Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(task.label, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
                            Surface(
                                color = if (overridden) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (overridden) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                shape = CircleShape,
                            ) {
                                Text(
                                    stringResource(if (overridden) R.string.prompt_custom else R.string.prompt_builtin),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            AppIcon(R.drawable.ic_chevron_right, null, tint = MaterialTheme.colorScheme.outline, size = 18.dp, modifier = Modifier.padding(start = 4.dp))
                        }
                        Text(
                            template.user,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 6.dp, end = 8.dp, bottom = 8.dp),
                        )
                        if (overridden) {
                            TextButton(onClick = { viewModel.reset(family, task) }) { Text(stringResource(R.string.action_reset)) }
                        }
                    }
                }
            }
        }
    }
}
