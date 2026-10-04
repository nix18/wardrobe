package io.github.nix18.wardrobe.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TaxonomyItem
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.SelectField
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.navigation.TaxonomyRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaxonomyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TaxonomyRepository,
) : ViewModel() {
    val kind: TaxonomyKind = TaxonomyKind.valueOf(savedStateHandle.toRoute<TaxonomyRoute>().kind)

    val items: StateFlow<List<TaxonomyItem>> = repository.snapshot.map { it.of(kind) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(name: String, note: String, type: GarmentType) {
        viewModelScope.launch { repository.add(kind, name, type, note) }
    }

    fun update(item: TaxonomyItem) {
        viewModelScope.launch { repository.update(item) }
    }

    fun delete(item: TaxonomyItem) {
        viewModelScope.launch { repository.delete(item) }
    }

    fun move(item: TaxonomyItem, offset: Int) {
        viewModelScope.launch { repository.move(item, offset) }
    }
}

@Composable
fun TaxonomyScreen(onBack: () -> Unit, viewModel: TaxonomyViewModel = hiltViewModel()) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<TaxonomyItem?>(null) }
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<TaxonomyItem?>(null) }
    val kind = viewModel.kind

    Scaffold(

        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { SubPageTopBar(kind.label, onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = { AppIcon(R.drawable.ic_add, null) },
                text = { Text(stringResource(R.string.taxonomy_add, kind.label)) },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item {
                Text(
                    stringResource(
                        when (kind) {
                            TaxonomyKind.CATEGORY -> R.string.taxonomy_hint_category
                            TaxonomyKind.STYLE -> R.string.taxonomy_hint_style
                            TaxonomyKind.LOCATION -> R.string.taxonomy_hint_location
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            itemsIndexed(items, key = { _, it -> it.id }) { index, item ->
                ListItem(
                    headlineContent = { Text(item.name) },
                    supportingContent = {
                        val parts = listOfNotNull(
                            item.garmentType.takeIf { kind == TaxonomyKind.CATEGORY }?.let {
                                stringResource(R.string.taxonomy_try_on_type, it.label)
                            },
                            item.note.takeIf { it.isNotBlank() },
                        )
                        if (parts.isNotEmpty()) Text(parts.joinToString(" · "))
                    },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.move(item, -1) }, enabled = index > 0) {
                                AppIcon(R.drawable.ic_arrow_upward, stringResource(R.string.action_move_up), size = 20.dp)
                            }
                            IconButton(onClick = { viewModel.move(item, 1) }, enabled = index < items.lastIndex) {
                                AppIcon(R.drawable.ic_arrow_downward, stringResource(R.string.action_move_down), size = 20.dp)
                            }
                            IconButton(onClick = { editing = item }) {
                                AppIcon(R.drawable.ic_edit, stringResource(R.string.action_edit), size = 20.dp)
                            }
                            IconButton(onClick = { deleting = item }) {
                                AppIcon(R.drawable.ic_delete, stringResource(R.string.action_delete), size = 20.dp)
                            }
                        }
                    },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }

    if (adding) {
        TaxonomyDialog(
            title = stringResource(R.string.taxonomy_add, kind.label),
            kind = kind,
            initial = null,
            onConfirm = { name, note, type -> viewModel.add(name, note, type) },
            onDismiss = { adding = false },
        )
    }
    editing?.let { item ->
        TaxonomyDialog(
            title = stringResource(R.string.action_edit),
            kind = kind,
            initial = item,
            onConfirm = { name, note, type -> viewModel.update(item.copy(name = name, note = note, garmentType = type)) },
            onDismiss = { editing = null },
        )
    }
    deleting?.let { item ->
        ConfirmDialog(
            title = stringResource(R.string.taxonomy_delete_title, item.name),
            message = stringResource(R.string.taxonomy_delete_message),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = { viewModel.delete(item) },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun TaxonomyDialog(
    title: String,
    kind: TaxonomyKind,
    initial: TaxonomyItem?,
    onConfirm: (String, String, GarmentType) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var type by remember { mutableStateOf(initial?.garmentType ?: GarmentType.NONE) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.taxonomy_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.taxonomy_note)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (kind == TaxonomyKind.CATEGORY) {
                    SelectField(
                        label = stringResource(R.string.taxonomy_garment_type),
                        value = type,
                        options = GarmentType.entries.filter { it != GarmentType.AUTO },
                        optionLabel = { it.label },
                        onSelect = { type = it },
                        supportingText = stringResource(R.string.taxonomy_garment_type_hint),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onConfirm(name.trim(), note.trim(), type); onDismiss() }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
