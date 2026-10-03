package io.github.nix18.wardrobe.ui.tryon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.domain.ModelPresets
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.tryon.ModelImageGenerator
import io.github.nix18.wardrobe.data.tryon.ModelJob
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BodyProfilesUiState(
    val loading: Boolean = true,
    val profiles: List<BodyProfile> = emptyList(),
    val jobs: Map<String, ModelJob> = emptyMap(),
    val hasImageProvider: Boolean = false,
)

@HiltViewModel
class BodyProfilesViewModel @Inject constructor(
    private val repository: BodyProfileRepository,
    private val generator: ModelImageGenerator,
    providers: AiProviderRepository,
) : ViewModel() {

    val state: StateFlow<BodyProfilesUiState> = combine(repository.profiles, generator.jobs, providers.providers) { list, jobs, p ->
        BodyProfilesUiState(loading = false, profiles = list, jobs = jobs, hasImageProvider = p.any { it.apiFormat.generatesImages })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BodyProfilesUiState())

    /** 新建的模特 id（跳转到编辑页查看生成进度） */
    private val _created = Channel<String>(Channel.BUFFERED)
    val created = _created.receiveAsFlow()

    fun setDefault(id: String) {
        viewModelScope.launch { repository.setDefault(id) }
    }

    fun delete(id: String) {
        generator.cancel(id)
        viewModelScope.launch { repository.delete(id) }
    }

    /** 按预置创建模特；已配置图像服务时立即开始生成三视图 */
    fun addPreset(preset: ModelPresets.Preset) {
        viewModelScope.launch {
            val saved = repository.save(ModelPresets.toProfile(preset))
            if (state.value.hasImageProvider) generator.generate(saved.id)
            _created.send(saved.id)
        }
    }
}

@Composable
fun BodyProfilesScreen(
    onBack: () -> Unit,
    onEdit: (String?) -> Unit,
    viewModel: BodyProfilesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf<BodyProfile?>(null) }
    var adding by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { viewModel.created.collect { onEdit(it) } }

    Scaffold(
        topBar = { SubPageTopBar(stringResource(R.string.body_list_title), onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = { AppIcon(R.drawable.ic_person_add, null) },
                text = { Text(stringResource(R.string.body_add)) },
            )
        },
    ) { padding ->
        if (!state.loading && state.profiles.isEmpty()) {
            EmptyState(
                icon = R.drawable.ic_accessibility_new,
                title = stringResource(R.string.body_empty_title),
                message = stringResource(R.string.body_empty_message),
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.body_list_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(state.profiles, key = { it.id }) { profile ->
                ModelCard(
                    profile = profile,
                    generating = state.jobs[profile.id]?.running == true,
                    onClick = { onEdit(profile.id) },
                    onSetDefault = { viewModel.setDefault(profile.id) },
                    onDelete = { deleting = profile },
                )
            }
        }
    }

    if (adding) {
        AddModelSheet(
            onPreset = { preset ->
                adding = false
                viewModel.addPreset(preset)
            },
            onCustom = {
                adding = false
                onEdit(null)
            },
            onDismiss = { adding = false },
        )
    }

    deleting?.let { profile ->
        ConfirmDialog(
            title = stringResource(R.string.body_delete_title, profile.name),
            message = stringResource(R.string.body_delete_message),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = { viewModel.delete(profile.id) },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun ModelCard(
    profile: BodyProfile,
    generating: Boolean,
    onClick: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(3f / 4f)) {
            ModelImageOrPlaceholder(profile.frontImage, Modifier.fillMaxSize())
            if (generating) GeneratingOverlay()
            if (profile.isDefault) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                ) {
                    Text(
                        stringResource(R.string.body_default),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Row(Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    stringResource(R.string.body_summary, profile.gender.label, profile.heightCm.format(), profile.weightKg.format()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            IconButton(onClick = { menu = true }) {
                AppIcon(R.drawable.ic_more_vert, stringResource(R.string.action_more))
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    if (!profile.isDefault) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.body_set_default)) },
                            onClick = { menu = false; onSetDefault() },
                        )
                    }
                    DropdownMenuItem(text = { Text(stringResource(R.string.action_edit)) }, onClick = { menu = false; onClick() })
                    DropdownMenuItem(text = { Text(stringResource(R.string.action_delete)) }, onClick = { menu = false; onDelete() })
                }
            }
        }
    }
}

@Composable
private fun AddModelSheet(
    onPreset: (ModelPresets.Preset) -> Unit,
    onCustom: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 16.dp)) {
            Surface(onClick = onCustom, modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.body_add_custom)) },
                    supportingContent = { Text(stringResource(R.string.body_add_custom_desc)) },
                    leadingContent = { AppIcon(R.drawable.ic_add_photo_alternate, null) },
                )
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            Text(
                stringResource(R.string.body_add_presets),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp),
            )
            Text(
                stringResource(R.string.body_add_presets_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            ModelPresets.all.forEach { preset ->
                Surface(onClick = { onPreset(preset) }, modifier = Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text(preset.name) },
                        supportingContent = {
                            Text(
                                "${preset.gender.label} · ${preset.heightCm.format()}cm · ${preset.weightKg.format()}kg\n${preset.appearance}",
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingContent = { AppIcon(R.drawable.ic_person, null) },
                    )
                }
            }
        }
    }
}

/** 保留一位小数并去掉多余的 “.0” */
internal fun Float.format(): String {
    val rounded = kotlin.math.round(this * 10f) / 10f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else rounded.toString()
}
