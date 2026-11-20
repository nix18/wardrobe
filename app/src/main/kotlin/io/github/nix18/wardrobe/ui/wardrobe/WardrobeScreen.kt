package io.github.nix18.wardrobe.ui.wardrobe

import io.github.nix18.wardrobe.ui.components.localizedNames
import io.github.nix18.wardrobe.ui.components.localizedName
import io.github.nix18.wardrobe.ui.components.localizedLabel
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.data.tasks.ImportProgress
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.CategoryTabs
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.GarmentCard
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import io.github.nix18.wardrobe.ui.theme.extraColors

/**
 * 衣柜首页：顶栏是菜单、标题、“只看收藏”与搜索，下面一行是类别胶囊和筛选按钮；
 * 衣物以双列瀑布流卡片展示，图片按封面原比例占位。添加衣物在底栏中间的加号。
 */
@Composable
fun WardrobeScreen(
    onOpenGarment: (String) -> Unit,
    onAddWithImages: (List<String>) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenDrawer: () -> Unit,
    viewModel: WardrobeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val importProgress by viewModel.importProgress.collectAsStateWithLifecycle()
    val message by viewModel.messages.collectAsStateWithLifecycle()
    val failedAnalysis by viewModel.failedAnalysis.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    WardrobeContent(
        state = state,
        importProgress = importProgress,
        failedAnalysis = failedAnalysis,
        snackbar = snackbar,
        actions = WardrobeActions(
            onOpenGarment = onOpenGarment,
            onAddWithImages = onAddWithImages,
            onOpenSearch = onOpenSearch,
            onOpenAiSettings = onOpenAiSettings,
            onOpenTasks = onOpenTasks,
            onOpenDrawer = onOpenDrawer,
            onFavoritesOnly = viewModel::setFavoritesOnly,
            onCategory = viewModel::selectCategory,
            onSort = viewModel::setSort,
            onLocation = viewModel::selectLocation,
            onToggleFavorite = viewModel::toggleFavorite,
            onRetryFailed = viewModel::retryFailedAnalysis,
            onBatchImport = viewModel::batchImport,
        ),
    )
}

/** 衣柜首页的操作回调（界面与 ViewModel 分离，便于截图测试） */
internal class WardrobeActions(
    val onOpenGarment: (String) -> Unit = {},
    val onAddWithImages: (List<String>) -> Unit = {},
    val onOpenSearch: () -> Unit = {},
    val onOpenAiSettings: () -> Unit = {},
    val onOpenTasks: () -> Unit = {},
    val onOpenDrawer: () -> Unit = {},
    val onFavoritesOnly: (Boolean) -> Unit = {},
    val onCategory: (String?) -> Unit = {},
    val onSort: (WardrobeSort) -> Unit = {},
    val onLocation: (String?) -> Unit = {},
    val onToggleFavorite: (GarmentSummary) -> Unit = {},
    val onRetryFailed: () -> Unit = {},
    val onBatchImport: (List<Uri>) -> Unit = {},
)

@Composable
internal fun WardrobeContent(
    state: WardrobeUiState,
    importProgress: ImportProgress?,
    failedAnalysis: Int,
    snackbar: SnackbarHostState,
    actions: WardrobeActions,
) {
    var showFilters by remember { mutableStateOf(false) }
    val singlePickers = rememberImagePickers { uris -> actions.onAddWithImages(uris.map { it.toString() }) }
    val batchPickers = rememberImagePickers(maxItems = 50) { uris -> actions.onBatchImport(uris) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            WardrobeHeader(
                state = state,
                onMenu = actions.onOpenDrawer,
                onFilters = { showFilters = true },
                onSearch = actions.onOpenSearch,
                onFavoritesOnly = actions.onFavoritesOnly,
                onCategory = actions.onCategory,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            importProgress?.let { progress ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.extraColors.card)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        stringResource(R.string.wardrobe_importing, progress.done, progress.total),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    LinearProgressIndicator(
                        progress = { if (progress.total == 0) 0f else progress.done.toFloat() / progress.total },
                        color = MaterialTheme.extraColors.brand,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    )
                }
            }
            if (state.pendingAnalysis > 0) {
                NoticeCard(
                    text = stringResource(R.string.wardrobe_pending_analysis, state.pendingAnalysis),
                    icon = R.drawable.ic_sparkle,
                    onCanvas = true,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp),
                    action = { TextButton(onClick = actions.onOpenTasks) { Text(stringResource(R.string.tasks_view)) } },
                )
            }
            if (failedAnalysis > 0 && state.pendingAnalysis == 0) {
                NoticeCard(
                    text = stringResource(R.string.wardrobe_failed_analysis, failedAnalysis),
                    icon = R.drawable.ic_error,
                    onCanvas = true,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp),
                    action = {
                        Row {
                            TextButton(onClick = actions.onOpenTasks) { Text(stringResource(R.string.tasks_view)) }
                            TextButton(onClick = actions.onRetryFailed) { Text(stringResource(R.string.action_retry)) }
                        }
                    },
                )
            }
            when {
                state.loading -> LoadingBox()
                state.totalCount == 0 -> EmptyState(
                    icon = R.drawable.ic_hanger,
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
                        TextButton(onClick = actions.onOpenAiSettings) { Text(stringResource(R.string.wardrobe_setup_ai)) }
                    }
                }
                state.garments.isEmpty() && state.filters.favoritesOnly -> EmptyState(
                    icon = R.drawable.ic_favorite,
                    title = stringResource(R.string.wardrobe_favorites_empty_title),
                    message = stringResource(R.string.wardrobe_favorites_empty_message),
                )
                state.garments.isEmpty() -> EmptyState(
                    icon = R.drawable.ic_filter,
                    title = stringResource(R.string.wardrobe_filtered_empty_title),
                    message = stringResource(R.string.wardrobe_filtered_empty_message),
                )
                else -> LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalItemSpacing = 8.dp,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.garments, key = { it.id }) { garment ->
                        val subtitle = listOfNotNull(
                            state.taxonomy.localizedNames(garment.categoryIds).joinToString("/").ifEmpty { null },
                            state.taxonomy.localizedName(garment.locationId),
                        ).joinToString(" · ")
                        GarmentCard(
                            garment = garment,
                            subtitle = subtitle,
                            onClick = { actions.onOpenGarment(garment.id) },
                            onToggleFavorite = { actions.onToggleFavorite(garment) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }

    if (showFilters) {
        FilterSheet(
            state = state,
            onSort = actions.onSort,
            onLocation = actions.onLocation,
            onDismiss = { showFilters = false },
        )
    }
}

/**
 * 顶栏：左侧菜单打开抽屉，标题“衣柜”，右侧“只看收藏”开关与搜索；
 * 下面一行是横向滚动的类别胶囊，最右侧固定筛选按钮（有筛选条件时为主色并带小圆点）。
 */
@Composable
internal fun WardrobeHeader(
    state: WardrobeUiState,
    onMenu: () -> Unit,
    onFilters: () -> Unit,
    onSearch: () -> Unit,
    onFavoritesOnly: (Boolean) -> Unit,
    onCategory: (String?) -> Unit,
) {
    val canvas = MaterialTheme.colorScheme.background
    Surface(color = canvas) {
        Column(Modifier.statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenu) {
                    AppIcon(R.drawable.ic_menu, stringResource(R.string.nav_menu))
                }
                Text(
                    stringResource(R.string.nav_wardrobe),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).padding(start = 4.dp).semantics { heading() },
                )
                val favoritesOnly = state.filters.favoritesOnly
                IconToggleButton(checked = favoritesOnly, onCheckedChange = onFavoritesOnly) {
                    AppIcon(
                        if (favoritesOnly) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                        stringResource(R.string.wardrobe_favorites_only),
                        tint = if (favoritesOnly) MaterialTheme.extraColors.brand else MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(onClick = onSearch) {
                    AppIcon(R.drawable.ic_search, stringResource(R.string.nav_search))
                }
            }
            if (state.taxonomy.categories.isNotEmpty() && state.totalCount > 0) {
                val categories = state.taxonomy.categories
                val selected = categories.indexOfFirst { it.id == state.filters.categoryId } + 1
                val filtered = state.filters.locationId != null || state.filters.sort != WardrobeSort.NEWEST
                Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        CategoryTabs(
                            items = listOf(stringResource(R.string.wardrobe_all)) + categories.map { it.localizedName() },
                            selected = selected,
                            onSelect = { index -> onCategory(if (index == 0) null else categories[index - 1].id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        // 右侧渐隐，提示还能横向滑动
                        Box(
                            Modifier
                                .align(Alignment.CenterEnd)
                                .size(width = 28.dp, height = 40.dp)
                                .background(Brush.horizontalGradient(listOf(canvas.copy(alpha = 0f), canvas))),
                        )
                    }
                    FilterButton(active = filtered, onClick = onFilters)
                }
            }
        }
    }
}

/** 类别胶囊右侧的筛选按钮：有筛选条件时图标为主色，右上角带小圆点 */
@Composable
private fun FilterButton(active: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Box {
            AppIcon(
                R.drawable.ic_tune,
                stringResource(R.string.wardrobe_filter_title),
                tint = if (active) MaterialTheme.extraColors.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                size = 22.dp,
            )
            if (active) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.extraColors.brand),
                )
            }
        }
    }
}

/** 筛选与排序：排序方式、存放位置 */
@Composable
private fun FilterSheet(
    state: WardrobeUiState,
    onSort: (WardrobeSort) -> Unit,
    onLocation: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.wardrobe_filter_title)) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            Text(
                stringResource(R.string.wardrobe_filter_count, state.totalCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.wardrobe_filter_sort_title), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WardrobeSort.entries.forEach { sort ->
                    TagPill(sort.localizedLabel(), selected = state.filters.sort == sort, onClick = { onSort(sort) })
                }
            }
            if (state.taxonomy.locations.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.wardrobe_filter_location_title), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagPill(
                        stringResource(R.string.wardrobe_all_locations),
                        selected = state.filters.locationId == null,
                        onClick = { onLocation(null) },
                    )
                    state.taxonomy.locations.forEach { location ->
                        TagPill(location.localizedName(), selected = state.filters.locationId == location.id, onClick = { onLocation(location.id) })
                    }
                }
            }
        }
    }
}
