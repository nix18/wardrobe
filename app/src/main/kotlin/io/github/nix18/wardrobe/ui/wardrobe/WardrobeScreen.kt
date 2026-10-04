package io.github.nix18.wardrobe.ui.wardrobe

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.GarmentCard
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.rememberImagePickers

@Composable
fun WardrobeScreen(
    onOpenGarment: (String) -> Unit,
    onAddWithImages: (List<String>) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenTasks: () -> Unit,
    viewModel: WardrobeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val importProgress by viewModel.importProgress.collectAsStateWithLifecycle()
    val message by viewModel.messages.collectAsStateWithLifecycle()
    val failedAnalysis by viewModel.failedAnalysis.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    val singlePickers = rememberImagePickers { uris -> onAddWithImages(uris.map { it.toString() }) }
    val batchPickers = rememberImagePickers(maxItems = 50) { uris -> viewModel.batchImport(uris) }

    Scaffold(
        topBar = {
            WardrobeTopBar(
                state = state,
                onSearch = onOpenSearch,
                onToggleFavorites = viewModel::toggleFavoritesOnly,
                onSort = viewModel::setSort,
                onLocation = viewModel::selectLocation,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { AppIcon(R.drawable.ic_add, null) },
                text = { Text(stringResource(R.string.wardrobe_add)) },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (state.taxonomy.categories.isNotEmpty() && state.totalCount > 0) {
                CategoryChips(state, onSelect = viewModel::selectCategory)
            }
            importProgress?.let { progress ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Text(
                        stringResource(R.string.wardrobe_importing, progress.done, progress.total),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    LinearProgressIndicator(
                        progress = { if (progress.total == 0) 0f else progress.done.toFloat() / progress.total },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    )
                }
            }
            if (state.pendingAnalysis > 0) {
                NoticeCard(
                    text = stringResource(R.string.wardrobe_pending_analysis, state.pendingAnalysis),
                    icon = R.drawable.ic_auto_awesome,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    action = { TextButton(onClick = onOpenTasks) { Text(stringResource(R.string.tasks_view)) } },
                )
            }
            if (failedAnalysis > 0 && state.pendingAnalysis == 0) {
                NoticeCard(
                    text = stringResource(R.string.wardrobe_failed_analysis, failedAnalysis),
                    icon = R.drawable.ic_error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    action = {
                        Row {
                            TextButton(onClick = onOpenTasks) { Text(stringResource(R.string.tasks_view)) }
                            TextButton(onClick = viewModel::retryFailedAnalysis) { Text(stringResource(R.string.action_retry)) }
                        }
                    },
                )
            }
            when {
                state.loading -> LoadingBox()
                state.totalCount == 0 -> EmptyState(
                    icon = R.drawable.ic_checkroom,
                    title = stringResource(R.string.wardrobe_empty_title),
                    message = stringResource(
                        if (state.aiConfigured) R.string.wardrobe_empty_message else R.string.wardrobe_empty_message_no_ai,
                    ),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = singlePickers.takePhoto) {
                            AppIcon(R.drawable.ic_photo_camera, null, size = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.action_take_photo))
                        }
                        OutlinedButton(onClick = batchPickers.pickMultiple) {
                            AppIcon(R.drawable.ic_photo_library, null, size = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.wardrobe_batch_import))
                        }
                    }
                    if (!state.aiConfigured) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = onOpenAiSettings) { Text(stringResource(R.string.wardrobe_setup_ai)) }
                    }
                }
                state.garments.isEmpty() -> EmptyState(
                    icon = R.drawable.ic_filter_alt,
                    title = stringResource(R.string.wardrobe_filtered_empty_title),
                    message = stringResource(R.string.wardrobe_filtered_empty_message),
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.garments, key = { it.id }) { garment ->
                        val subtitle = listOfNotNull(
                            state.taxonomy.names(garment.categoryIds).joinToString("/").ifEmpty { null },
                            state.taxonomy.name(garment.locationId),
                        ).joinToString(" · ")
                        GarmentCard(
                            garment = garment,
                            subtitle = subtitle,
                            onClick = { onOpenGarment(garment.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(garment) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(onDismissRequest = { showAddSheet = false }) {
            Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
                Text(
                    stringResource(R.string.wardrobe_add_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
                AddOption(R.drawable.ic_photo_camera, R.string.wardrobe_add_camera, R.string.wardrobe_add_camera_desc) {
                    showAddSheet = false
                    singlePickers.takePhoto()
                }
                AddOption(R.drawable.ic_photo_library, R.string.wardrobe_add_gallery, R.string.wardrobe_add_gallery_desc) {
                    showAddSheet = false
                    singlePickers.pickMultiple()
                }
                AddOption(R.drawable.ic_add_photo_alternate, R.string.wardrobe_batch_import, R.string.wardrobe_batch_import_desc) {
                    showAddSheet = false
                    batchPickers.pickMultiple()
                }
            }
        }
    }
}

@Composable
private fun AddOption(icon: Int, title: Int, desc: Int, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(title)) },
        supportingContent = { Text(stringResource(desc)) },
        leadingContent = { AppIcon(icon, null) },
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp),
    )
}

@Composable
private fun WardrobeTopBar(
    state: WardrobeUiState,
    onSearch: () -> Unit,
    onToggleFavorites: () -> Unit,
    onSort: (WardrobeSort) -> Unit,
    onLocation: (String?) -> Unit,
) {
    var sortMenu by remember { mutableStateOf(false) }
    var locationMenu by remember { mutableStateOf(false) }
    TopAppBar(
        title = {
            Column {
                Text(stringResource(R.string.nav_wardrobe))
                if (state.totalCount > 0) {
                    Text(
                        stringResource(R.string.wardrobe_count, state.totalCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onSearch) { AppIcon(R.drawable.ic_search, stringResource(R.string.nav_search)) }
            IconButton(onClick = onToggleFavorites) {
                AppIcon(
                    if (state.filters.favoritesOnly) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                    stringResource(R.string.wardrobe_favorites_only),
                    tint = if (state.filters.favoritesOnly) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { locationMenu = true }) {
                AppIcon(
                    R.drawable.ic_location_on,
                    stringResource(R.string.wardrobe_filter_location),
                    tint = if (state.filters.locationId != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DropdownMenu(expanded = locationMenu, onDismissRequest = { locationMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.wardrobe_all_locations)) },
                        onClick = { onLocation(null); locationMenu = false },
                        trailingIcon = { if (state.filters.locationId == null) AppIcon(R.drawable.ic_check, null) },
                    )
                    state.taxonomy.locations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc.name) },
                            onClick = { onLocation(loc.id); locationMenu = false },
                            trailingIcon = { if (state.filters.locationId == loc.id) AppIcon(R.drawable.ic_check, null) },
                        )
                    }
                }
            }
            IconButton(onClick = { sortMenu = true }) {
                AppIcon(R.drawable.ic_sort, stringResource(R.string.wardrobe_sort))
                DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                    WardrobeSort.entries.forEach { sort ->
                        DropdownMenuItem(
                            text = { Text(sort.label) },
                            onClick = { onSort(sort); sortMenu = false },
                            trailingIcon = { if (state.filters.sort == sort) AppIcon(R.drawable.ic_check, null) },
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun CategoryChips(state: WardrobeUiState, onSelect: (String?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item {
            FilterChip(
                selected = state.filters.categoryId == null,
                onClick = { onSelect(null) },
                label = { Text(stringResource(R.string.wardrobe_all)) },
            )
        }
        items(state.taxonomy.categories, key = { it.id }) { category ->
            FilterChip(
                selected = state.filters.categoryId == category.id,
                onClick = { onSelect(if (state.filters.categoryId == category.id) null else category.id) },
                label = { Text(category.name) },
            )
        }
    }
}
