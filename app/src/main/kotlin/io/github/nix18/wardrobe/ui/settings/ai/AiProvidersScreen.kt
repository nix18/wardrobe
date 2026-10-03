package io.github.nix18.wardrobe.ui.settings.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AiProvidersUiState(
    val loading: Boolean = true,
    val providers: List<AiProviderConfig> = emptyList(),
    val defaultId: String? = null,
)

@HiltViewModel
class AiProvidersViewModel @Inject constructor(
    private val repository: AiProviderRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    val state: StateFlow<AiProvidersUiState> = combine(repository.providers, settings.settings) { list, s ->
        AiProvidersUiState(false, list, s.defaultProviderId ?: list.firstOrNull { !it.apiFormat.generatesImages }?.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AiProvidersUiState())

    fun setDefault(id: String) {
        viewModelScope.launch { settings.setDefaultProvider(id) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }
}

@Composable
fun AiProvidersScreen(
    onBack: () -> Unit,
    onEdit: (String?) -> Unit,
    viewModel: AiProvidersViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf<AiProviderConfig?>(null) }

    Scaffold(
        topBar = { SubPageTopBar(stringResource(R.string.settings_ai_providers), onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onEdit(null) },
                icon = { AppIcon(R.drawable.ic_add, null) },
                text = { Text(stringResource(R.string.provider_add)) },
            )
        },
    ) { padding ->
        if (!state.loading && state.providers.isEmpty()) {
            EmptyState(
                icon = R.drawable.ic_smart_toy,
                title = stringResource(R.string.provider_empty_title),
                message = stringResource(R.string.provider_empty_message),
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item {
                Text(
                    stringResource(R.string.provider_list_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(provider.name, style = MaterialTheme.typography.titleSmall)
                    if (isDefault) {
                        Spacer(Modifier.width(8.dp))
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                            Text(
                                stringResource(R.string.provider_default),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(provider.model, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${provider.apiFormat.label} · ${provider.effectiveFamily.label}" +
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
                AppIcon(R.drawable.ic_more_vert, stringResource(R.string.action_more))
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    if (!isDefault && !provider.apiFormat.generatesImages) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.provider_set_default)) },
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
