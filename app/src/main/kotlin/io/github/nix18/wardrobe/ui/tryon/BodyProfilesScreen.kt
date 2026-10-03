package io.github.nix18.wardrobe.ui.tryon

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
import io.github.nix18.wardrobe.core.domain.BodyEstimator
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BodyProfilesUiState(
    val loading: Boolean = true,
    val profiles: List<BodyProfile> = emptyList(),
)

@HiltViewModel
class BodyProfilesViewModel @Inject constructor(
    private val repository: BodyProfileRepository,
) : ViewModel() {

    val state: StateFlow<BodyProfilesUiState> = repository.profiles
        .map { BodyProfilesUiState(loading = false, profiles = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BodyProfilesUiState())

    fun setDefault(id: String) {
        viewModelScope.launch { repository.setDefault(id) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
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

    Scaffold(
        topBar = { SubPageTopBar(stringResource(R.string.body_list_title), onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onEdit(null) },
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
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item {
                Text(
                    stringResource(R.string.body_list_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(state.profiles, key = { it.id }) { profile ->
                BodyProfileCard(
                    profile = profile,
                    onClick = { onEdit(profile.id) },
                    onSetDefault = { viewModel.setDefault(profile.id) },
                    onDelete = { deleting = profile },
                )
            }
        }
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
private fun BodyProfileCard(
    profile: BodyProfile,
    onClick: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val sizeCode = BodyEstimator.sizeCode(profile.gender, profile.heightCm, profile.bustCm, profile.waistCm)
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(profile.name, style = MaterialTheme.typography.titleSmall)
                    if (profile.isDefault) {
                        Spacer(Modifier.width(8.dp))
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                            Text(
                                stringResource(R.string.body_default),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    stringResource(R.string.body_summary, profile.gender.label, profile.heightCm.format(), profile.weightKg.format()),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    stringResource(
                        R.string.body_summary_measurements,
                        profile.bustCm.format(),
                        profile.waistCm.format(),
                        profile.hipCm.format(),
                        sizeCode,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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

/** 保留一位小数并去掉多余的 “.0” */
internal fun Float.format(): String {
    val rounded = kotlin.math.round(this * 10f) / 10f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else rounded.toString()
}
