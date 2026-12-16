package io.github.nix18.wardrobe.ui.settings

import io.github.nix18.wardrobe.ui.components.localizedName
import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import io.github.nix18.wardrobe.ui.components.ActionSheet
import io.github.nix18.wardrobe.ui.components.AppDialog
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.BottomActionBar
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.SelectField
import io.github.nix18.wardrobe.ui.components.SheetAction
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.cardGroupItem
import io.github.nix18.wardrobe.ui.components.categoryIcon
import io.github.nix18.wardrobe.ui.navigation.TaxonomyRoute
import io.github.nix18.wardrobe.ui.theme.extraColors
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TaxonomyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TaxonomyRepository,
) : ViewModel() {
    val kind: TaxonomyKind = TaxonomyKind.valueOf(savedStateHandle.toRoute<TaxonomyRoute>().kind)

    val items: StateFlow<List<TaxonomyItem>> = repository.snapshot.map { it.of(kind) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(name: String, note: String, parentId: String?) {
        viewModelScope.launch { repository.add(kind, name, note = note, parentId = parentId) }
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

    var menuFor by remember { mutableStateOf<TaxonomyItem?>(null) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { SubPageTopBar(kind.localizedLabel(), onBack) },
        bottomBar = { BottomActionBar(stringResource(R.string.taxonomy_add, kind.localizedLabel()), onClick = { adding = true }) },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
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
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
                )
            }
            itemsIndexed(items, key = { _, it -> it.id }) { index, item ->
                Column(Modifier.animateItem().cardGroupItem(index, items.size)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { editing = item }
                            .heightIn(min = 60.dp)
                            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppIcon(
                                when (kind) {
                                    TaxonomyKind.CATEGORY -> categoryIcon(item)
                                    TaxonomyKind.STYLE -> R.drawable.ic_palette
                                    TaxonomyKind.LOCATION -> R.drawable.ic_wardrobe
                                },
                                null,
                                tint = MaterialTheme.extraColors.brand,
                                size = 19.dp,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.localizedName(), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp))
                            val parts = listOfNotNull(
                                item.parentId?.let { id -> items.firstOrNull { it.id == id }?.localizedName() },
                                item.note.takeIf { it.isNotBlank() },
                            )
                            if (parts.isNotEmpty()) {
                                Text(
                                    parts.joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        IconButton(onClick = { menuFor = item }) {
                            AppIcon(R.drawable.ic_more_horiz, stringResource(R.string.action_more), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
                        }
                    }
                    if (index < items.lastIndex) {
                        HorizontalDivider(Modifier.padding(start = 64.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }

    menuFor?.let { item ->
        val index = items.indexOfFirst { it.id == item.id }
        ActionSheet(
            onDismissRequest = { menuFor = null },
            title = item.localizedName(),
            actions = listOfNotNull(
                if (index > 0) SheetAction(stringResource(R.string.action_move_up), { viewModel.move(item, -1) }) else null,
                if (index in 0 until items.lastIndex) SheetAction(stringResource(R.string.action_move_down), { viewModel.move(item, 1) }) else null,
                SheetAction(stringResource(R.string.action_edit), { editing = item }),
                SheetAction(stringResource(R.string.action_delete), { deleting = item }, destructive = true),
            ),
        )
    }

    if (adding) {
        TaxonomyDialog(
            title = stringResource(R.string.taxonomy_add, kind.localizedLabel()),
            kind = kind,
            initial = null,
            categories = items,
            onConfirm = { name, note, parent -> viewModel.add(name, note, parent) },
            onDismiss = { adding = false },
        )
    }
    editing?.let { item ->
        TaxonomyDialog(
            title = stringResource(R.string.action_edit),
            kind = kind,
            initial = item,
            categories = items,
            onConfirm = { name, note, parent -> viewModel.update(item.copy(name = name, note = note, parentId = parent)) },
            onDismiss = { editing = null },
        )
    }
    deleting?.let { item ->
        ConfirmDialog(
            title = stringResource(R.string.taxonomy_delete_title, item.localizedName()),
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
    onConfirm: (String, String, String?) -> Unit,
    categories: List<TaxonomyItem>,
    onDismiss: () -> Unit,
) {
    val displayName = initial?.localizedName().orEmpty()
    var name by remember(initial, displayName) { mutableStateOf(displayName) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var parent by remember { mutableStateOf(initial?.parentId) }
    AppDialog(
        onDismissRequest = onDismiss,
        title = title,
        confirmText = stringResource(R.string.action_ok),
        confirmEnabled = name.isNotBlank(),
        onConfirm = {
            val edited = name.trim()
            val savedName = if (edited == displayName && initial != null) initial.name else edited
            onConfirm(savedName, note.trim(), parent)
            onDismiss()
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.taxonomy_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            AppTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.taxonomy_note)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (kind == TaxonomyKind.CATEGORY) {
                SelectField(
                    label = stringResource(R.string.taxonomy_parent),
                    value = parent,
                    options = listOf<String?>(null) + categories.filter { candidate ->
                        val catalog = io.github.nix18.wardrobe.core.model.CategoryCatalog(categories)
                        candidate.id != initial?.id && catalog.lineage(candidate.id).none { it.id == initial?.id }
                    }.map { it.id },
                    optionLabel = { id -> categories.firstOrNull { it.id == id }?.localizedName() ?: stringResource(R.string.taxonomy_top_level) },
                    onSelect = { parent = it },
                    supportingText = stringResource(R.string.taxonomy_parent_notice),
                )
            }
        }
    }
}
