package io.github.nix18.wardrobe.ui.wardrobe

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.ai.AiStylistUiState
import io.github.nix18.wardrobe.data.ai.toFallbackDeckPieces
import io.github.nix18.wardrobe.data.tasks.ImportProgress
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.CategoryTabs
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.GarmentCard
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.localizedCategorySummary
import io.github.nix18.wardrobe.ui.components.localizedLabel
import io.github.nix18.wardrobe.ui.components.localizedName
import io.github.nix18.wardrobe.ui.components.atelier.AtelierBackdrop
import io.github.nix18.wardrobe.ui.components.atelier.BreezeContentSwitch
import io.github.nix18.wardrobe.ui.components.atelier.InteractiveRongrong
import io.github.nix18.wardrobe.ui.components.atelier.LocalRongrongWhisper
import io.github.nix18.wardrobe.ui.components.atelier.LookbookWardrobeView
import io.github.nix18.wardrobe.ui.components.atelier.OutfitDeckSheet
import io.github.nix18.wardrobe.ui.components.atelier.RongrongEvent
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import io.github.nix18.wardrobe.ui.components.atelier.RongrongScene
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.TodayInspirationBanner
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.wardrobeTapGustCanvas
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import io.github.nix18.wardrobe.ui.theme.extraColors

enum class WardrobeViewMode {
    GALLERY,
    LOOKBOOK,
}

/**
 * 衣柜首页（v2.0 法式山茶花水彩穿搭手帐间）：
 * - 顶部山茶花水彩与百叶窗暖阳头图 + 工坊猫咪「绒绒」摸摸头呼噜互动；
 * - 「今日穿搭灵感翻牌」三卡 3D 翻牌与和纸胶带拼贴桌；
 * - 「画廊 ↔ 手帐画册」双视图无缝切换。
 */
@Composable
fun WardrobeScreen(
    onOpenGarment: (String) -> Unit,
    onAddWithImages: (List<String>) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenPiece: (String, String?) -> Unit = { id, _ -> onOpenGarment(id) },
    onOpenTryOn: () -> Unit = {},
    viewModel: WardrobeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val stylistState by viewModel.stylistState.collectAsStateWithLifecycle()
    val importProgress by viewModel.importProgress.collectAsStateWithLifecycle()
    val message by viewModel.messages.collectAsStateWithLifecycle()
    val failedAnalysis by viewModel.failedAnalysis.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val languageTag = LocalConfiguration.current.locales[0]?.toLanguageTag().orEmpty().ifBlank { "zh-CN" }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    WardrobeContent(
        state = state,
        stylistState = stylistState,
        importProgress = importProgress,
        failedAnalysis = failedAnalysis,
        snackbar = snackbar,
        actions = WardrobeActions(
            onOpenGarment = onOpenGarment,
            onOpenPiece = onOpenPiece,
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
            onStylistWishChange = viewModel::setStylistWish,
            onGenerateAiOutfits = { wish -> viewModel.generateAiOutfits(wish, languageTag) },
            onSelectStylistProposal = viewModel::selectStylistProposal,
            onToggleStylistGarment = viewModel::toggleStylistGarment,
            onSelectAllStylistGarments = viewModel::selectAllStylistGarments,
            onTogglePinStylistGarment = viewModel::togglePinStylistGarment,
            onSendToTryOn = { items ->
                viewModel.prefillTryOn(items)
                onOpenTryOn()
            },
        ),
    )
}

internal class WardrobeActions(
    val onOpenGarment: (String) -> Unit = {},
    val onOpenPiece: (String, String?) -> Unit = { id, _ -> onOpenGarment(id) },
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
    val onStylistWishChange: (String) -> Unit = {},
    val onGenerateAiOutfits: (String?) -> Unit = {},
    val onSelectStylistProposal: (Int) -> Unit = {},
    val onToggleStylistGarment: (String) -> Unit = {},
    val onSelectAllStylistGarments: () -> Unit = {},
    val onTogglePinStylistGarment: (String) -> Unit = {},
    val onSendToTryOn: (List<WornGarment>) -> Unit = {},
)

@Composable
internal fun WardrobeContent(
    state: WardrobeUiState,
    importProgress: ImportProgress?,
    failedAnalysis: Int,
    snackbar: SnackbarHostState,
    actions: WardrobeActions,
    stylistState: AiStylistUiState = AiStylistUiState(),
) {
    var showFilters by remember { mutableStateOf(false) }
    var showOutfitDeck by rememberSaveable { mutableStateOf(false) }
    var viewMode by rememberSaveable { mutableStateOf(WardrobeViewMode.GALLERY) }
    val whisper = LocalRongrongWhisper.current
    val singlePickers = rememberImagePickers { uris -> actions.onAddWithImages(uris.map { it.toString() }) }
    val batchPickers = rememberImagePickers(maxItems = 50) { uris -> actions.onBatchImport(uris) }

    val tailorBusy = state.pendingAnalysis > 0 || importProgress != null
    val effectiveDeckPieces = remember(state.deckPieces, state.garments, state.taxonomy) {
        state.deckPieces ?: state.garments.flatMap { it.toFallbackDeckPieces(state.taxonomy) }
    }
    val canOpenDeck = effectiveDeckPieces.size >= 2 || state.garments.size >= 2

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            WardrobeHeader(
                state = state,
                tailorBusy = tailorBusy,
                viewMode = viewMode,
                onToggleViewMode = {
                    viewMode = if (viewMode == WardrobeViewMode.GALLERY) WardrobeViewMode.LOOKBOOK else WardrobeViewMode.GALLERY
                    whisper?.onEvent(RongrongEvent.VIEW_MODE_SWITCH, RongrongScene.WARDROBE)
                },
                onMenu = actions.onOpenDrawer,
                onFilters = { showFilters = true },
                onSearch = actions.onOpenSearch,
                onFavoritesOnly = { only ->
                    actions.onFavoritesOnly(only)
                    if (only) whisper?.onEvent(RongrongEvent.FAVORITE_ON, RongrongScene.WARDROBE)
                },
                onCategory = { catId ->
                    actions.onCategory(catId)
                    if (catId != null) whisper?.onEvent(RongrongEvent.CATEGORY_SWITCH, RongrongScene.WARDROBE)
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            importProgress?.let { progress ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, top = 6.dp)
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
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 6.dp),
                    action = { TextButton(onClick = actions.onOpenTasks) { Text(stringResource(R.string.tasks_view)) } },
                )
            }
            if (failedAnalysis > 0 && state.pendingAnalysis == 0) {
                NoticeCard(
                    text = stringResource(R.string.wardrobe_failed_analysis, failedAnalysis),
                    icon = R.drawable.ic_info,
                    onCanvas = true,
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 6.dp),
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
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(onClick = singlePickers.takePhoto) {
                            AppIcon(R.drawable.ic_photo_camera, null, size = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.action_take_photo), maxLines = 1)
                        }
                        OutlinedButton(onClick = batchPickers.pickMultiple) {
                            AppIcon(R.drawable.ic_photo_library, null, size = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.wardrobe_batch_import), maxLines = 1)
                        }
                    }
                    if (!state.aiConfigured) {
                        Spacer(Modifier.height(10.dp))
                        TextButton(onClick = actions.onOpenAiSettings) {
                            AppIcon(R.drawable.ic_sparkle, null, size = 16.dp, tint = MaterialTheme.extraColors.brand)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.wardrobe_setup_ai))
                        }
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
                else -> Box(
                    Modifier
                        .fillMaxSize()
                        .wardrobeTapGustCanvas(),
                ) {
                    BreezeContentSwitch(
                        targetState = viewMode,
                        directionOf = { initial, target -> if (target.ordinal >= initial.ordinal) 1 else -1 },
                        modifier = Modifier.fillMaxSize(),
                    ) { activeMode ->
                        when (activeMode) {
                            WardrobeViewMode.LOOKBOOK -> LookbookWardrobeView(
                                garments = state.garments,
                                taxonomy = state.taxonomy,
                                selectedCategoryId = state.filters.categoryId,
                                onOpenGarment = actions.onOpenGarment,
                                onToggleFavorite = { g ->
                                    if (!g.favorite) whisper?.onEvent(RongrongEvent.FAVORITE_ON, RongrongScene.WARDROBE)
                                    actions.onToggleFavorite(g)
                                },
                                headerItem = if (canOpenDeck) {
                                    {
                                        TodayInspirationBanner(
                                            onOpenDeck = {
                                                showOutfitDeck = true
                                                whisper?.onEvent(RongrongEvent.INSPIRATION_OPEN, RongrongScene.WARDROBE)
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                            )
                            WardrobeViewMode.GALLERY -> LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
                                contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalItemSpacing = 10.dp,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                if (canOpenDeck) {
                                    item(key = "today_inspiration", span = StaggeredGridItemSpan.FullLine) {
                                        TodayInspirationBanner(
                                            onOpenDeck = {
                                                showOutfitDeck = true
                                                whisper?.onEvent(RongrongEvent.INSPIRATION_OPEN, RongrongScene.WARDROBE)
                                            },
                                        )
                                    }
                                }
                                items(state.garments, key = { it.id }) { garment ->
                                    val subtitle = listOfNotNull(
                                        state.taxonomy.localizedCategorySummary(garment, state.filters.categoryId),
                                        state.taxonomy.localizedName(garment.locationId),
                                    ).joinToString(" · ")
                                    GarmentCard(
                                        garment = garment,
                                        subtitle = subtitle,
                                        onClick = { actions.onOpenGarment(garment.id) },
                                        onToggleFavorite = {
                                            if (!garment.favorite) whisper?.onEvent(RongrongEvent.FAVORITE_ON, RongrongScene.WARDROBE)
                                            actions.onToggleFavorite(garment)
                                        },
                                        showMatchingSubtitle = state.filters.categoryId != null,
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOutfitDeck) {
        OutfitDeckSheet(
            pieces = effectiveDeckPieces,
            taxonomy = state.taxonomy,
            aiConfigured = state.aiConfigured,
            stylistState = stylistState,
            onStylistWishChange = actions.onStylistWishChange,
            onGenerateAiOutfits = actions.onGenerateAiOutfits,
            onSelectProposal = actions.onSelectStylistProposal,
            onToggleStylistGarment = actions.onToggleStylistGarment,
            onSelectAllStylistGarments = actions.onSelectAllStylistGarments,
            onTogglePinGarment = actions.onTogglePinStylistGarment,
            onOpenAiSettings = {
                showOutfitDeck = false
                actions.onOpenAiSettings()
            },
            onDismiss = { showOutfitDeck = false },
            onOpenPiece = { id, partId ->
                showOutfitDeck = false
                actions.onOpenPiece(id, partId)
            },
            onSendToTryOn = { items ->
                showOutfitDeck = false
                actions.onSendToTryOn(items)
            },
        )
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

@Composable
internal fun WardrobeHeader(
    state: WardrobeUiState,
    tailorBusy: Boolean,
    viewMode: WardrobeViewMode,
    onToggleViewMode: () -> Unit,
    onMenu: () -> Unit,
    onFilters: () -> Unit,
    onSearch: () -> Unit,
    onFavoritesOnly: (Boolean) -> Unit,
    onCategory: (String?) -> Unit,
) {
    val canvas = MaterialTheme.colorScheme.background
    val extra = MaterialTheme.extraColors

    AtelierBackdrop(Modifier.fillMaxWidth()) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onMenu) {
                    AppIcon(R.drawable.ic_menu, stringResource(R.string.nav_menu))
                }
                Column(Modifier.weight(1f).padding(start = 4.dp)) {
                    Text(
                        stringResource(R.string.nav_wardrobe),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        if (state.totalCount > 0) {
                            stringResource(R.string.v2_wardrobe_subtitle_count, state.totalCount)
                        } else {
                            stringResource(R.string.v2_wardrobe_subtitle_empty)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // 工坊陪伴小猫「绒绒」：轻触摸摸头呼噜撒娇并展开穿搭小便签
                InteractiveRongrong(
                    mood = if (tailorBusy) RongrongMood.STYLING else null,
                    favoritesMode = state.filters.favoritesOnly,
                    scene = RongrongScene.WARDROBE,
                    spriteSize = 44.dp,
                )

                val favoritesOnly = state.filters.favoritesOnly
                IconToggleButton(checked = favoritesOnly, onCheckedChange = onFavoritesOnly) {
                    AppIcon(
                        if (favoritesOnly) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                        stringResource(R.string.wardrobe_favorites_only),
                        tint = if (favoritesOnly) extra.brand else MaterialTheme.colorScheme.onSurface,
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
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        CategoryTabs(
                            items = listOf(stringResource(R.string.wardrobe_all)) + categories.map { it.localizedName() },
                            selected = selected,
                            onSelect = { index -> onCategory(if (index == 0) null else categories[index - 1].id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Box(
                            Modifier
                                .align(Alignment.CenterEnd)
                                .size(width = 24.dp, height = 38.dp)
                                .background(Brush.horizontalGradient(listOf(canvas.copy(alpha = 0f), canvas.copy(alpha = 0.7f)))),
                        )
                    }

                    // 画廊 ↔ 手帐画册视图切换小胶囊
                    val inLookbook = viewMode == WardrobeViewMode.LOOKBOOK
                    Surface(
                        shape = CircleShape,
                        color = if (inLookbook) MaterialTheme.colorScheme.primaryContainer else extra.card,
                        contentColor = if (inLookbook) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .tactileClickable(
                                preset = TactilePreset.PetalPill,
                                role = Role.Button,
                                clipShape = CircleShape,
                                onClick = onToggleViewMode,
                            )
                            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    ) {
                        Text(
                            text = if (inLookbook) {
                                "📖 " + stringResource(R.string.v2_view_lookbook)
                            } else {
                                "🖼️ " + stringResource(R.string.v2_view_gallery)
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }

                    FilterButton(active = filtered, onClick = onFilters)
                }
            }
        }
    }
}

@Composable
private fun FilterButton(active: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Box {
            AppIcon(
                R.drawable.ic_tune,
                stringResource(R.string.wardrobe_filter_title),
                tint = if (active) MaterialTheme.extraColors.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                size = 21.dp,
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
