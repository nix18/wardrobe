package io.github.nix18.wardrobe.ui.search

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.GarmentCard
import io.github.nix18.wardrobe.ui.components.GarmentPartImage
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.PillSearchField
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.localizedCategorySummary
import io.github.nix18.wardrobe.ui.components.localizedLabel
import io.github.nix18.wardrobe.ui.components.localizedName
import io.github.nix18.wardrobe.ui.components.localizedNames
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import io.github.nix18.wardrobe.ui.components.atelier.AtelierBackdrop
import io.github.nix18.wardrobe.ui.components.atelier.BreezeContentSwitch
import io.github.nix18.wardrobe.ui.components.atelier.BreezePreset
import io.github.nix18.wardrobe.ui.components.atelier.InteractiveRongrong
import io.github.nix18.wardrobe.ui.components.atelier.LocalRongrongWhisper
import io.github.nix18.wardrobe.ui.components.atelier.RongrongCatAvatar
import io.github.nix18.wardrobe.ui.components.atelier.RongrongEvent
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import io.github.nix18.wardrobe.ui.components.atelier.RongrongScene
import io.github.nix18.wardrobe.ui.components.atelier.SafePeriodicMotionEffect
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.breezeCard
import io.github.nix18.wardrobe.ui.components.atelier.drawSparkleMotif
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.tactilePress
import io.github.nix18.wardrobe.ui.components.atelier.tactileSelectable
import io.github.nix18.wardrobe.ui.garment.DuplicateCandidateUi
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.isActive

@Composable
fun SearchScreen(
    onOpenGarment: (String) -> Unit,
    onCreateFromImage: (uri: String, handoffKey: String?) -> Unit,
    onOpenAiSettings: () -> Unit,
    initialTab: Int = 0,
    onOpenPiece: (String, String) -> Unit = { id, _ -> onOpenGarment(id) },
) {
    var tab by rememberSaveable { mutableIntStateOf(initialTab) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AtelierSearchTopBar(
                selected = tab,
                onSelect = { tab = it },
            )
        },
    ) { padding ->
        BreezeContentSwitch(
            targetState = tab,
            directionOf = { from, to -> if (to >= from) 1 else -1 },
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) { page ->
            when (page) {
                0 -> TagSearchContent(onOpenGarment, onOpenPiece)
                else -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    DuplicateCheckContent(onOpenGarment, onCreateFromImage, onOpenAiSettings)
                }
            }
        }
    }
}

/**
 * 搜索页法式织带双模顶栏：
 * - 中央为带手工金线针脚的亚麻胶囊切换器（保持 `search_tab_tags` 与 `search_tab_image` 纯净原文以保障自动化无障碍定位）；
 * - 右侧为悬浮无挤占陪伴小猫「绒绒」。
 */
@Composable
internal fun AtelierSearchTopBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    includeStatusBarPadding: Boolean = true,
) {
    AtelierBackdrop(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (includeStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                AtelierSearchModeTabs(
                    selected = selected,
                    onSelect = onSelect,
                )
            }
            Spacer(Modifier.width(6.dp))
            InteractiveRongrong(
                scene = RongrongScene.SEARCH,
                spriteSize = 38.dp,
            )
        }
    }
}

@Composable
private fun AtelierSearchModeTabs(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val stitchColor = extra.starAmber.copy(alpha = 0.42f)
    val outerShape = RoundedCornerShape(22.dp)

    Surface(
        shape = outerShape,
        color = extra.card.copy(alpha = 0.92f),
        border = BorderStroke(0.85.dp, extra.brand.copy(alpha = 0.28f)),
        modifier = modifier
            .shadow(2.dp, outerShape, ambientColor = extra.paperShadow, spotColor = extra.paperShadow)
            .drawBehind {
                val inset = 2.8.dp.toPx()
                if (size.width > inset * 2 && size.height > inset * 2) {
                    drawRoundRect(
                        color = stitchColor,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(19.dp.toPx(), 19.dp.toPx()),
                        style = Stroke(
                            width = 0.7.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                        ),
                    )
                }
            },
    ) {
        Row(
            modifier = Modifier.padding(3.5.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val items = listOf(
                R.drawable.ic_search to stringResource(R.string.search_tab_tags),
                R.drawable.ic_image_search to stringResource(R.string.search_tab_image),
            )
            items.forEachIndexed { index, (iconRes, label) ->
                val isSelected = selected == index
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    animationSpec = tween(180),
                    label = "search-mode-bg",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else extra.tabInactive,
                    animationSpec = tween(180),
                    label = "search-mode-fg",
                )
                val tabShape = RoundedCornerShape(18.dp)
                val tabSizeMod = if (index == 0) {
                    Modifier.widthIn(max = 132.dp)
                } else {
                    Modifier.weight(1f, fill = false)
                }
                Box(
                    modifier = tabSizeMod
                        .heightIn(min = 34.dp)
                        .tactileSelectable(
                            selected = isSelected,
                            preset = TactilePreset.PetalPill,
                            role = Role.Tab,
                            clipShape = tabShape,
                            onClick = { onSelect(index) },
                        )
                        .background(bg)
                        .then(
                            if (isSelected) {
                                Modifier.border(0.95.dp, extra.brand.copy(alpha = 0.46f), tabShape)
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(
                            id = iconRes,
                            contentDescription = null,
                            tint = if (isSelected) extra.brand else fg,
                            size = 14.dp,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = label,
                            color = fg,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------- 按标签搜索

/** 搜索页常用标签展示的维度 */
private val QUICK_DIMENSIONS = listOf(
    TagDimension.COLOR, TagDimension.SEASON, TagDimension.OCCASION,
    TagDimension.STYLE, TagDimension.MATERIAL, TagDimension.PATTERN,
)

/** 搜索条件（织物卡片区块）与结果（双列瀑布流卡片）放在同一个瀑布流里，一起滚动 */
@Composable
private fun TagSearchContent(
    onOpenGarment: (String) -> Unit,
    onOpenPiece: (String, String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val whisper = LocalRongrongWhisper.current
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() }
    }
    TagSearchBody(
        state = state,
        snackbar = snackbar,
        actions = SearchActions(
            onOpenGarment = onOpenGarment,
            onOpenPiece = onOpenPiece,
            onText = viewModel::setText,
            onInterpret = viewModel::interpretWithAi,
            onSubmit = viewModel::submit,
            onApplySuggestion = viewModel::applySuggestion,
            onDismissSuggestion = viewModel::dismissSuggestion,
            onClear = viewModel::clear,
            onToggleTag = viewModel::toggleTag,
            onToggleCategory = { id ->
                viewModel.toggleCategory(id)
                whisper?.onEvent(RongrongEvent.CATEGORY_SWITCH, RongrongScene.SEARCH)
            },
            onToggleStyle = viewModel::toggleStyle,
            onToggleLocation = viewModel::toggleLocation,
            onToggleFavorites = {
                val turningOn = !state.favoritesOnly
                viewModel.toggleFavorites()
                if (turningOn) whisper?.onEvent(RongrongEvent.FAVORITE_ON, RongrongScene.SEARCH)
            },
        ),
    )
}

/** 按标签搜索的操作；默认空实现便于预览与截图 */
internal class SearchActions(
    val onOpenGarment: (String) -> Unit = {},
    val onOpenPiece: (String, String) -> Unit = { _, _ -> },
    val onText: (String) -> Unit = {},
    val onInterpret: () -> Unit = {},
    val onSubmit: () -> Unit = {},
    val onApplySuggestion: () -> Unit = {},
    val onDismissSuggestion: () -> Unit = {},
    val onClear: () -> Unit = {},
    val onToggleTag: (TagDimension, String) -> Unit = { _, _ -> },
    val onToggleCategory: (String) -> Unit = {},
    val onToggleStyle: (String) -> Unit = {},
    val onToggleLocation: (String) -> Unit = {},
    val onToggleFavorites: () -> Unit = {},
)

@Composable
internal fun TagSearchBody(state: SearchUiState, snackbar: SnackbarHostState, actions: SearchActions) {
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }
    val extra = MaterialTheme.extraColors
    val aiBtnInteraction = remember { MutableInteractionSource() }
    val clearBtnInteraction = remember { MutableInteractionSource() }

    Box(Modifier.fillMaxSize()) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalItemSpacing = 8.dp,
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "query", span = StaggeredGridItemSpan.FullLine) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .bleedHorizontally(8.dp)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp),
                ) {
                    PillSearchField(
                        value = state.text,
                        onValueChange = actions.onText,
                        placeholder = stringResource(if (state.aiConfigured) R.string.search_hint_ai else R.string.search_hint),
                        leading = { AppIcon(R.drawable.ic_search, null, tint = extra.brand.copy(alpha = 0.85f), size = 19.dp) },
                        trailing = {
                            if (state.interpreting) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = extra.brand)
                            }
                            if (state.aiConfigured && state.text.isNotBlank() && !state.interpreting) {
                                IconButton(
                                    onClick = actions.onInterpret,
                                    interactionSource = aiBtnInteraction,
                                    modifier = Modifier.tactilePress(aiBtnInteraction, TactilePreset.RoundButton),
                                ) {
                                    AppIcon(R.drawable.ic_sparkle, stringResource(R.string.search_ai_understand), tint = extra.brand, size = 20.dp)
                                }
                            }
                            if (state.hasCriteria) {
                                IconButton(
                                    onClick = actions.onClear,
                                    interactionSource = clearBtnInteraction,
                                    modifier = Modifier.tactilePress(clearBtnInteraction, TactilePreset.RoundButton),
                                ) {
                                    AppIcon(R.drawable.ic_close, stringResource(R.string.action_clear), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { actions.onSubmit() }),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    state.suggestion?.let { suggestion ->
                        val summary = (listOfNotNull(suggestion.category) + suggestion.styles + suggestion.tags.allValues())
                            .distinct()
                            .joinToString(" · ")
                        AtelierAiWishMemoCard(
                            summary = summary,
                            onApply = actions.onApplySuggestion,
                            onDismiss = actions.onDismissSuggestion,
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
                        )
                    }

                    // 已选标签
                    val selected = TagDimension.entries.flatMap { d -> state.tags[d].map { d to it } }
                    if (selected.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            selected.forEach { (d, v) ->
                                TagPill(
                                    text = "${d.localizedLabel()}: $v",
                                    selected = true,
                                    onClick = { actions.onToggleTag(d, v) },
                                    leading = { AppIcon(R.drawable.ic_close, null, size = 14.dp) },
                                )
                            }
                        }
                    }

                    // 织带束口筛选开关胶囊 + 已选摘要
                    Spacer(Modifier.height(10.dp))
                    val filterCount = state.categoryIds.size + state.styleIds.size + state.locationIds.size + if (state.favoritesOnly) 1 else 0
                    val filterSummary = (
                        state.taxonomy.localizedNames(state.categoryIds.toList()) +
                            state.taxonomy.localizedNames(state.styleIds.toList()) +
                            state.taxonomy.localizedNames(state.locationIds.toList())
                        ).joinToString("、")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        WovenFilterTogglePill(
                            expanded = filtersExpanded,
                            activeCount = filterCount,
                            onClick = { filtersExpanded = !filtersExpanded },
                        )
                        if (filterSummary.isNotBlank()) {
                            Text(
                                text = filterSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = filtersExpanded,
                        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
                    ) {
                        Column(Modifier.padding(top = 4.dp)) {
                            FilterRow(
                                label = stringResource(R.string.edit_category),
                                options = state.taxonomy.categories.map { it.id to it.localizedName() },
                                selected = state.categoryIds,
                                onToggle = actions.onToggleCategory,
                            )
                            FilterRow(
                                label = stringResource(R.string.edit_style),
                                options = state.taxonomy.styles.map { it.id to it.localizedName() },
                                selected = state.styleIds,
                                onToggle = actions.onToggleStyle,
                            )
                            FilterRow(
                                label = stringResource(R.string.edit_location),
                                options = state.taxonomy.locations.map { it.id to it.localizedName() },
                                selected = state.locationIds,
                                onToggle = actions.onToggleLocation,
                            )
                            Spacer(Modifier.height(10.dp))
                            TagPill(
                                text = stringResource(R.string.wardrobe_favorites_only),
                                selected = state.favoritesOnly,
                                onClick = actions.onToggleFavorites,
                                leading = {
                                    AppIcon(
                                        if (state.favoritesOnly) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                                        null,
                                        size = 14.dp,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            if (!state.searched) {
                // 常用标签水彩调色盘卡：颜色与季节标签附带温润水彩颜料点，更多标签采用手工花瓣胶囊开关
                item(key = "quick", span = StaggeredGridItemSpan.FullLine) {
                    var showAllQuick by rememberSaveable { mutableStateOf(false) }
                    val visibleDims = if (showAllQuick) QUICK_DIMENSIONS else QUICK_DIMENSIONS.take(3)
                    val maxPerDim = if (showAllQuick) 12 else 6
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = extra.card,
                        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .atelierFrame(
                                color = extra.starAmber.copy(alpha = 0.28f),
                                inset = 4.5.dp,
                                cornerRadius = 15.dp,
                            ),
                    ) {
                        Column(
                            Modifier.padding(start = 15.dp, end = 15.dp, top = 13.dp, bottom = 15.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(
                                    R.drawable.ic_camellia_blossom,
                                    null,
                                    tint = extra.brand.copy(alpha = 0.85f),
                                    size = 15.dp,
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    stringResource(R.string.search_quick_tags),
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    border = BorderStroke(0.75.dp, extra.brand.copy(alpha = 0.34f)),
                                    modifier = Modifier
                                        .tactileClickable(
                                            preset = TactilePreset.PetalPill,
                                            clipShape = CircleShape,
                                            onClick = { showAllQuick = !showAllQuick },
                                        ),
                                ) {
                                    Text(
                                        text = stringResource(if (showAllQuick) R.string.search_hide_filters else R.string.v2_search_more_tags),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = extra.brand,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            visibleDims.forEach { dimension ->
                                val terms = state.vocabulary[dimension].orEmpty().map { it.value }.ifEmpty { dimension.examples.take(8) }
                                if (terms.isNotEmpty()) {
                                    Text(
                                        dimension.localizedLabel(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 11.dp, bottom = 6.dp),
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        terms.take(maxPerDim).forEach { term ->
                                            val pigment = remember(dimension, term) {
                                                resolveTagPigmentColor(dimension, term)
                                            }
                                            TagPill(
                                                text = term,
                                                selected = term in state.tags[dimension],
                                                onClick = { actions.onToggleTag(dimension, term) },
                                                leading = pigment?.let { swatch ->
                                                    { WatercolorPigmentDot(color = swatch) }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item(key = "count", span = StaggeredGridItemSpan.FullLine) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 7.dp, end = 7.dp, top = 10.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.search_result_count, state.results.size),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.searching) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = extra.brand)
                    }
                }
                if (state.results.isEmpty() && !state.searching) {
                    item(key = "empty", span = StaggeredGridItemSpan.FullLine) {
                        EmptyState(
                            icon = R.drawable.ic_search,
                            title = stringResource(R.string.search_empty_title),
                            message = stringResource(R.string.search_empty_message),
                            modifier = Modifier.height(320.dp),
                        )
                    }
                }
                items(state.results, key = { it.garment.id }) { result ->
                    val subtitle = if (result.matchedParts.isNotEmpty()) {
                        stringResource(R.string.search_matched, result.matchedParts.joinToString(", ") { it.name })
                    } else if (result.matchedTerms.isNotEmpty()) {
                        stringResource(R.string.search_matched, result.matchedTerms.joinToString("、"))
                    } else {
                        val selectedFilterCat = state.categoryIds.singleOrNull()
                        listOfNotNull(
                            state.taxonomy.localizedCategorySummary(result.garment, selectedFilterCat),
                            state.taxonomy.localizedName(result.garment.locationId),
                        ).joinToString(" · ")
                    }
                    Column {
                        GarmentCard(
                            garment = result.garment,
                            subtitle = subtitle,
                            onClick = { actions.onOpenGarment(result.garment.id) },
                            showMatchingSubtitle = result.matchedParts.isNotEmpty() || result.matchedTerms.isNotEmpty(),
                        )
                        result.matchedParts.take(3).forEach { part ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = extra.card,
                                border = BorderStroke(0.65.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .tactileClickable(
                                        preset = TactilePreset.ListRow,
                                        clipShape = RoundedCornerShape(12.dp),
                                        onClick = { actions.onOpenPiece(result.garment.id, part.id) },
                                    ),
                            ) {
                                Row(
                                    Modifier.padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    GarmentPartImage(result.partImages[part.id], part.bbox, part.name, Modifier.size(38.dp))
                                    Text(
                                        part.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(start = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

/** 织带束口风格化筛选开关胶囊 */
@Composable
private fun WovenFilterTogglePill(
    expanded: Boolean,
    activeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val highlighted = expanded || activeCount > 0
    val chevronDeg by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "filter-chevron",
    )
    val bg by animateColorAsState(
        targetValue = if (highlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f) else extra.card,
        animationSpec = tween(180),
        label = "filter-pill-bg",
    )
    val shape = RoundedCornerShape(18.dp)

    Surface(
        shape = shape,
        color = bg,
        border = BorderStroke(
            width = 0.9.dp,
            color = if (highlighted) extra.brand.copy(alpha = 0.48f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .tactileClickable(preset = TactilePreset.PetalPill, clipShape = shape, onClick = onClick)
            .drawBehind {
                val inset = 2.5.dp.toPx()
                if (size.width > inset * 2 && size.height > inset * 2) {
                    drawRoundRect(
                        color = extra.starAmber.copy(alpha = 0.36f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx()),
                        style = Stroke(
                            width = 0.65.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f),
                        ),
                    )
                }
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(
                id = R.drawable.ic_tune,
                contentDescription = null,
                tint = if (highlighted) extra.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                size = 15.dp,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(if (expanded) R.string.search_hide_filters else R.string.search_filters),
                fontSize = 13.sp,
                fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Medium,
                color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            if (activeCount > 0) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(extra.brand)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = activeCount.toString(),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            Box(Modifier.graphicsLayer { rotationZ = chevronDeg }) {
                AppIcon(
                    id = R.drawable.ic_expand_more,
                    contentDescription = null,
                    tint = if (highlighted) extra.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                    size = 16.dp,
                )
            }
        }
    }
}

/** 和纸胶带固定的 AI 心愿便签卡 */
@Composable
private fun AtelierAiWishMemoCard(
    summary: String,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = extra.card,
            border = BorderStroke(0.85.dp, extra.brand.copy(alpha = 0.36f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .atelierFrame(
                    color = extra.starAmber.copy(alpha = 0.36f),
                    inset = 4.dp,
                    cornerRadius = 14.dp,
                ),
        ) {
            Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 11.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(R.drawable.ic_sparkle, null, tint = extra.brand, size = 16.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.v2_search_ai_note, summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AtelierActionChip(
                        text = stringResource(R.string.search_apply_filters),
                        filled = true,
                        onClick = onApply,
                    )
                    AtelierActionChip(
                        text = stringResource(R.string.search_dismiss_filters),
                        filled = false,
                        onClick = onDismiss,
                    )
                }
            }
        }
        AtelierMiniWashiTape(
            color = extra.brand.copy(alpha = 0.34f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = 56.dp, height = 12.dp),
        )
    }
}

@Composable
private fun AtelierActionChip(
    text: String,
    filled: Boolean,
    onClick: () -> Unit,
    iconRes: Int? = null,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val shape = CircleShape
    Surface(
        shape = shape,
        color = if (filled) extra.brand else extra.card,
        contentColor = if (filled) onPrimary else MaterialTheme.colorScheme.onSurface,
        border = if (filled) null else BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .tactileClickable(
                preset = if (filled) TactilePreset.PrimaryButton else TactilePreset.PetalPill,
                clipShape = shape,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (iconRes != null) {
                AppIcon(
                    id = iconRes,
                    contentDescription = null,
                    tint = if (filled) onPrimary else extra.brand,
                    size = 15.dp,
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WatercolorPigmentDot(color: Color) {
    val outline = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.size(11.dp)) {
        drawCircle(color = color, radius = size.minDimension * 0.44f)
        drawCircle(
            color = outline.copy(alpha = 0.7f),
            radius = size.minDimension * 0.44f,
            style = Stroke(width = 0.75.dp.toPx()),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.36f, size.height * 0.34f),
        )
    }
}

private fun resolveTagPigmentColor(dimension: TagDimension, rawTerm: String): Color? {
    val t = rawTerm.trim().lowercase()
    return when (dimension) {
        TagDimension.COLOR -> when {
            t.contains("白") || t.contains("white") || t.contains("blanc") || t.contains("weiß") || t.contains("blanco") || t.contains("branco") -> Color(0xFFFBF8F3)
            t.contains("米") || t.contains("杏") || t.contains("奶") || t.contains("cream") || t.contains("ivory") || t.contains("beige") || t.contains("ecru") -> Color(0xFFF2E5D0)
            t.contains("黑") || t.contains("black") || t.contains("noir") || t.contains("schwarz") || t.contains("negro") || t.contains("preto") -> Color(0xFF353233)
            t.contains("灰") || t.contains("gray") || t.contains("grey") || t.contains("gris") || t.contains("grau") || t.contains("cinza") -> Color(0xFFB3AFAF)
            t.contains("粉") || t.contains("玫瑰") || t.contains("pink") || t.contains("rose") || t.contains("blush") || t.contains("rosa") -> Color(0xFFE9A6B0)
            t.contains("红") || t.contains("red") || t.contains("burgundy") || t.contains("wine") || t.contains("rouge") || t.contains("rot") || t.contains("rojo") -> Color(0xFFC95B63)
            t.contains("蓝") || t.contains("牛仔") || t.contains("blue") || t.contains("navy") || t.contains("denim") || t.contains("bleu") || t.contains("blau") || t.contains("azul") -> Color(0xFF84A6C9)
            t.contains("绿") || t.contains("薄荷") || t.contains("green") || t.contains("sage") || t.contains("mint") || t.contains("olive") || t.contains("vert") || t.contains("grün") || t.contains("verde") -> Color(0xFF8EB59B)
            t.contains("黄") || t.contains("yellow") || t.contains("jaune") || t.contains("gelb") || t.contains("amarillo") || t.contains("amarelo") -> Color(0xFFEEC975)
            t.contains("驼") || t.contains("卡其") || t.contains("棕") || t.contains("咖") || t.contains("camel") || t.contains("khaki") || t.contains("brown") || t.contains("tan") || t.contains("marron") || t.contains("braun") -> Color(0xFFC49A74)
            t.contains("紫") || t.contains("purple") || t.contains("lavender") || t.contains("lilac") || t.contains("violet") || t.contains("lila") -> Color(0xFFB9A2CF)
            t.contains("橙") || t.contains("橘") || t.contains("orange") || t.contains("coral") || t.contains("peach") -> Color(0xFFE99B72)
            else -> null
        }
        TagDimension.SEASON -> when {
            t.contains("春") || t.contains("spring") || t.contains("printemps") || t.contains("frühling") || t.contains("primavera") -> Color(0xFFF2B6C1)
            t.contains("夏") || t.contains("summer") || t.contains("été") || t.contains("sommer") || t.contains("verano") || t.contains("verão") -> Color(0xFF93C9C2)
            t.contains("秋") || t.contains("autumn") || t.contains("fall") || t.contains("automne") || t.contains("herbst") || t.contains("otoño") || t.contains("outono") -> Color(0xFFDDA56C)
            t.contains("冬") || t.contains("winter") || t.contains("hiver") || t.contains("invierno") || t.contains("inverno") -> Color(0xFF9EB4D4)
            else -> null
        }
        else -> null
    }
}

/** 向左右各延伸 [amount]，抵消瀑布流的左右内边距，让顶部区块铺满整行 */
private fun Modifier.bleedHorizontally(amount: Dp) = layout { measurable, constraints ->
    val extra = (amount * 2).roundToPx()
    val width = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

@Composable
private fun FilterRow(label: String, options: List<Pair<String, String>>, selected: Set<String>, onToggle: (String) -> Unit) {
    if (options.isEmpty()) return
    Text(
        label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (id, name) ->
            TagPill(text = name, selected = id in selected, onClick = { onToggle(id) })
        }
    }
}

// ---------------------------------------------------------------------- 以图查重（丝带光束 + 黄铜放大镜寻宝台）

@Composable
private fun DuplicateCheckContent(
    onOpenGarment: (String) -> Unit,
    onCreateFromImage: (uri: String, handoffKey: String?) -> Unit,
    onOpenAiSettings: () -> Unit,
    viewModel: DuplicateCheckViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val whisper = LocalRongrongWhisper.current
    val pickers = rememberImagePickers { uris ->
        uris.firstOrNull()?.let { picked ->
            whisper?.onEvent(RongrongEvent.DEDUPE_CHECK, RongrongScene.SEARCH)
            viewModel.check(picked)
        }
    }

    DuplicateCheckBody(
        state = state,
        onTakePhoto = pickers.takePhoto,
        onPickPhotos = pickers.pickSingle,
        onOpenAiSettings = onOpenAiSettings,
        onRetry = { state.imageUri?.let(viewModel::check) },
        onOpenGarment = onOpenGarment,
        onAddAsNew = {
            state.imageUri?.let { u ->
                onCreateFromImage(u.toString(), viewModel.handoffAnalysis())
            }
        },
        onReset = viewModel::reset,
    )
}

@Composable
internal fun DuplicateCheckBody(
    state: DuplicateCheckUiState,
    onTakePhoto: () -> Unit,
    onPickPhotos: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onRetry: () -> Unit,
    onOpenGarment: (String) -> Unit,
    onAddAsNew: () -> Unit,
    onReset: () -> Unit,
) {
    if (!state.aiConfigured) {
        AtelierDedupeNeedAiStage(onOpenAiSettings = onOpenAiSettings)
        return
    }
    val uri = state.imageUri
    if (uri == null) {
        AtelierDedupeEmptyStage(
            onTakePhoto = onTakePhoto,
            onPickPhotos = onPickPhotos,
        )
        return
    }

    val extra = MaterialTheme.extraColors
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "workbench") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = extra.card,
                border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(22.dp), ambientColor = extra.paperShadow, spotColor = extra.paperShadow)
                    .atelierFrame(
                        color = extra.starAmber.copy(alpha = 0.34f),
                        inset = 4.5.dp,
                        cornerRadius = 17.dp,
                    ),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    DedupePolaroidInspectionCard(
                        uri = uri,
                        running = state.running,
                        finished = state.finished,
                        hasDuplicates = state.duplicates.isNotEmpty(),
                    )
                    Spacer(Modifier.width(14.dp))
                    TreasureQuestStepsCard(
                        steps = state.steps,
                        running = state.running,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        state.error?.let { error ->
            item(key = "error") {
                NoticeCard(
                    text = error,
                    isError = true,
                    icon = R.drawable.ic_error,
                    action = {
                        TextButton(onClick = onRetry) {
                            Text(stringResource(R.string.action_retry))
                        }
                    },
                )
            }
        }

        if (state.finished) {
            item(key = "verdict_banner") {
                val duplicates = state.duplicates
                if (duplicates.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .atelierFrame(
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.38f),
                                inset = 4.dp,
                                cornerRadius = 15.dp,
                            ),
                    ) {
                        Row(
                            Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(
                                    R.drawable.ic_ribbon_bow,
                                    null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    size = 19.dp,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    stringResource(R.string.v2_dedupe_calm_badge),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                                Text(
                                    stringResource(R.string.dedupe_result_duplicate, duplicates.size),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = extra.card,
                        border = BorderStroke(0.85.dp, extra.brand.copy(alpha = 0.34f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .atelierFrame(
                                color = extra.starAmber.copy(alpha = 0.35f),
                                inset = 4.dp,
                                cornerRadius = 15.dp,
                            ),
                    ) {
                        Row(
                            Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(R.drawable.ic_sparkle, null, tint = extra.brand, size = 18.dp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.dedupe_result_unique),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(state.candidates, key = { _, c -> c.garmentId }) { index, candidate ->
            TwinPolaroidCandidateCard(
                candidate = candidate,
                index = index,
                onClick = { onOpenGarment(candidate.garmentId) },
            )
        }

        if (!state.running) {
            item(key = "footer_actions") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    if (state.finished && state.analysis != null) {
                        AtelierActionChip(
                            text = stringResource(R.string.dedupe_add_as_new),
                            filled = true,
                            iconRes = R.drawable.ic_add,
                            onClick = onAddAsNew,
                        )
                    }
                    AtelierActionChip(
                        text = stringResource(R.string.dedupe_check_another),
                        filled = false,
                        iconRes = R.drawable.ic_refresh,
                        onClick = onReset,
                    )
                }
            }
        }
    }
}

/** 未配置 AI 时的水彩钥匙引导台 */
@Composable
private fun AtelierDedupeNeedAiStage(onOpenAiSettings: () -> Unit) {
    val extra = MaterialTheme.extraColors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = extra.card,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = extra.paperShadow, spotColor = extra.paperShadow)
                .atelierFrame(
                    color = extra.starAmber.copy(alpha = 0.36f),
                    inset = 5.dp,
                    cornerRadius = 19.dp,
                ),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.ill_camellia_key),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(0.8.dp, extra.starAmber.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.dedupe_need_ai_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.dedupe_need_ai_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
                AtelierActionChip(
                    text = stringResource(R.string.wardrobe_setup_ai),
                    filled = true,
                    iconRes = R.drawable.ic_sparkle,
                    onClick = onOpenAiSettings,
                )
            }
        }
    }
}

/**
 * 以图查重空态「双叠拍立得寻宝书桌」：
 * - 底层为斜贴水彩针线篮相卡，前层为可随风微晃、内嵌轻摇黄铜放大镜与招手小猫的取景拍立得；
 * - 下方配两张手工缝线触感动作卡（拍照查重 / 选相册截图）。
 */
@Composable
private fun AtelierDedupeEmptyStage(
    onTakePhoto: () -> Unit,
    onPickPhotos: () -> Unit,
) {
    val extra = MaterialTheme.extraColors
    val deskCardInteraction = remember { MutableInteractionSource() }
    var loupeDrift by remember { mutableFloatStateOf(0f) }

    SafePeriodicMotionEffect(key = "dedupe_empty_loupe") {
        var elapsed = 0f
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now
                elapsed += dt
                loupeDrift = sin(elapsed * 1.65f)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // 双叠拍立得寻宝插画台
        Box(
            modifier = Modifier
                .height(206.dp)
                .width(236.dp),
            contentAlignment = Alignment.Center,
        ) {
            // 底层斜贴针线篮水彩拍立得
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extra.card,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .offset(x = (-34).dp, y = 6.dp)
                    .size(width = 122.dp, height = 152.dp)
                    .graphicsLayer { rotationZ = -7.5f }
                    .shadow(4.dp, RoundedCornerShape(14.dp), ambientColor = extra.paperShadow, spotColor = extra.paperShadow),
            ) {
                Column(Modifier.padding(8.dp)) {
                    Image(
                        painter = painterResource(R.drawable.ill_atelier_basket),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp)),
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }

            // 前层可随风轻晃的取景拍立得（点击可直接挑图）
            Box(
                modifier = Modifier
                    .offset(x = 22.dp, y = (-2).dp)
                    .breezeCard(
                        phaseKey = "dedupe_empty_polaroid",
                        interactionSource = deskCardInteraction,
                        preset = BreezePreset.ScrapbookCraft,
                        restingTiltDeg = 3.2f,
                    ),
            ) {
                Surface(
                    onClick = onPickPhotos,
                    interactionSource = deskCardInteraction,
                    shape = RoundedCornerShape(16.dp),
                    color = extra.card,
                    border = BorderStroke(0.95.dp, extra.brand.copy(alpha = 0.36f)),
                    modifier = Modifier
                        .size(width = 142.dp, height = 176.dp)
                        .padding(top = 6.dp)
                        .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = extra.paperShadow, spotColor = extra.paperShadow),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            extra.watercolorBlush.copy(alpha = 0.58f),
                                            extra.watercolorSage.copy(alpha = 0.42f),
                                        ),
                                    ),
                                )
                                .drawBehind {
                                    drawViewfinderCorners(
                                        color = extra.brand.copy(alpha = 0.55f),
                                        inset = 8.dp.toPx(),
                                        arm = 11.dp.toPx(),
                                        stroke = 1.4.dp.toPx(),
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            RongrongCatAvatar(
                                mood = RongrongMood.STYLING,
                                waving = true,
                                size = 56.dp,
                                modifier = Modifier.offset(x = (-6).dp, y = 6.dp),
                            )
                            val rose = extra.brand
                            val brass = extra.starAmber
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationX = loupeDrift * 5.dp.toPx()
                                        translationY = -loupeDrift * 3.dp.toPx()
                                        rotationZ = loupeDrift * 5f
                                    },
                            ) {
                                drawBrassLoupe(
                                    center = Offset(size.width * 0.68f, size.height * 0.40f),
                                    radius = 16.dp.toPx(),
                                    brass = brass,
                                    rose = rose,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("✦", fontSize = 10.sp, color = extra.starAmber)
                            Box(
                                Modifier
                                    .width(42.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(extra.brand.copy(alpha = 0.25f)),
                            )
                            Text("✦", fontSize = 10.sp, color = extra.starAmber)
                        }
                    }
                }
                AtelierMiniWashiTape(
                    color = extra.brand.copy(alpha = 0.38f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(width = 50.dp, height = 12.dp),
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.dedupe_intro_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.dedupe_intro_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
        )
        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DedupeEntryActionCard(
                icon = R.drawable.ic_photo_camera,
                label = stringResource(R.string.action_take_photo),
                primary = true,
                onClick = onTakePhoto,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            DedupeEntryActionCard(
                icon = R.drawable.ic_photo_library,
                label = stringResource(R.string.action_pick_photos),
                primary = false,
                onClick = onPickPhotos,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun DedupeEntryActionCard(
    icon: Int,
    label: String,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val shape = RoundedCornerShape(20.dp)
    val stitch = if (primary) onPrimary.copy(alpha = 0.35f) else extra.starAmber.copy(alpha = 0.38f)

    Surface(
        shape = shape,
        color = if (primary) extra.brand else extra.card,
        contentColor = if (primary) onPrimary else MaterialTheme.colorScheme.onSurface,
        border = if (primary) null else BorderStroke(0.9.dp, extra.brand.copy(alpha = 0.32f)),
        modifier = modifier
            .shadow(3.dp, shape, ambientColor = extra.paperShadow, spotColor = extra.paperShadow)
            .tactileClickable(
                preset = if (primary) TactilePreset.PrimaryButton else TactilePreset.SoftCard,
                clipShape = shape,
                onClick = onClick,
            )
            .drawBehind {
                val inset = 3.5.dp.toPx()
                if (size.width > inset * 2 && size.height > inset * 2) {
                    drawRoundRect(
                        color = stitch,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                        style = Stroke(
                            width = 0.75.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                        ),
                    )
                }
            },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (primary) onPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(
                    id = icon,
                    contentDescription = null,
                    tint = if (primary) onPrimary else extra.brand,
                    size = 20.dp,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 查重过程左侧拍立得巡检台：
 * 扫描中（[running]）在样衣照片上叠加「山茶花丝带柔光横掠 + 8 字轨迹悬浮黄铜放大镜 + 闪烁四芒星尘」，
 * 完成后落定一枚火漆确认小徽章。
 */
@Composable
private fun DedupePolaroidInspectionCard(
    uri: Uri,
    running: Boolean,
    finished: Boolean,
    hasDuplicates: Boolean,
) {
    val extra = MaterialTheme.extraColors
    var scanPhase by remember { mutableFloatStateOf(0.36f) }

    SafePeriodicMotionEffect(key = running) {
        if (!running) return@SafePeriodicMotionEffect
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now
                scanPhase = (scanPhase + dt / 2.35f) % 1f
            }
        }
    }

    Box(modifier = Modifier.width(116.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = extra.card,
            border = BorderStroke(0.9.dp, extra.brand.copy(alpha = 0.34f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp)
                .shadow(3.dp, RoundedCornerShape(14.dp), ambientColor = extra.paperShadow, spotColor = extra.paperShadow),
        ) {
            Column(Modifier.padding(start = 7.dp, end = 7.dp, top = 7.dp, bottom = 11.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    val rose = extra.brand
                    val gold = extra.starAmber
                    val sunbeam = extra.sunbeamHighlight
                    Canvas(Modifier.fillMaxSize()) {
                        drawViewfinderCorners(
                            color = gold.copy(alpha = 0.85f),
                            inset = 6.dp.toPx(),
                            arm = 9.dp.toPx(),
                            stroke = 1.35.dp.toPx(),
                        )
                        if (running) {
                            val angle = scanPhase * 2f * PI.toFloat()
                            val ribbonY = size.height * (0.14f + 0.72f * (0.5f + 0.5f * sin(angle)))
                            val bandHalf = 22.dp.toPx()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        rose.copy(alpha = 0.22f),
                                        sunbeam.copy(alpha = 0.42f),
                                        rose.copy(alpha = 0.22f),
                                        Color.Transparent,
                                    ),
                                    startY = ribbonY - bandHalf,
                                    endY = ribbonY + bandHalf,
                                ),
                                topLeft = Offset(0f, (ribbonY - bandHalf).coerceAtLeast(0f)),
                                size = Size(size.width, bandHalf * 2f),
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.85f),
                                start = Offset(4.dp.toPx(), ribbonY),
                                end = Offset(size.width - 4.dp.toPx(), ribbonY),
                                strokeWidth = 1.4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )

                            // 三颗随丝带闪烁的香槟星尘
                            for (i in 0..2) {
                                val spAngle = angle + i * 2.1f
                                val alpha = (0.35f + 0.55f * (0.5f + 0.5f * sin(spAngle * 2f))).coerceIn(0f, 1f)
                                val sx = size.width * (0.22f + i * 0.28f)
                                val sy = (ribbonY + sin(spAngle) * 14.dp.toPx()).coerceIn(10.dp.toPx(), size.height - 10.dp.toPx())
                                drawSparkleMotif(
                                    center = Offset(sx, sy),
                                    radius = (3.8f + (i % 2) * 1.2f).dp.toPx(),
                                    color = if (i == 1) gold.copy(alpha = alpha) else Color.White.copy(alpha = alpha),
                                )
                            }

                            // 8 字形巡检轨迹黄铜放大镜
                            val loupeCenter = Offset(
                                x = size.width * (0.50f + 0.22f * sin(angle)),
                                y = size.height * (0.48f + 0.22f * sin(angle * 2f)),
                            )
                            drawBrassLoupe(
                                center = loupeCenter,
                                radius = 13.5.dp.toPx(),
                                brass = gold,
                                rose = rose,
                            )
                        }
                    }

                    if (finished && !running) {
                        val sealColor = if (hasDuplicates) MaterialTheme.colorScheme.tertiary else extra.brand
                        val sealOnColor = if (hasDuplicates) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(sealColor)
                                .border(1.dp, sealOnColor.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppIcon(
                                id = if (hasDuplicates) R.drawable.ic_ribbon_bow else R.drawable.ic_check,
                                contentDescription = null,
                                tint = sealOnColor,
                                size = 13.dp,
                            )
                        }
                    }
                }
            }
        }
        AtelierMiniWashiTape(
            color = extra.starAmber.copy(alpha = 0.46f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = 44.dp, height = 10.dp),
        )
    }
}

/**
 * 查重右侧「手帐寻宝三步曲」笔记卡：
 * 带淡彩横线纸底纹、纵向缝线进度轴与四态徽章（闪烁星芒 / 鼠尾草火漆勾 / 珊瑚感叹 / 编号针脚圈）。
 */
@Composable
private fun TreasureQuestStepsCard(
    steps: List<DedupeStep>,
    running: Boolean,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val ruledLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    var pulsePhase by remember { mutableFloatStateOf(0.5f) }

    SafePeriodicMotionEffect(key = running) {
        if (!running) return@SafePeriodicMotionEffect
        var elapsed = 0f
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now
                elapsed += dt
                pulsePhase = 0.5f + 0.5f * sin(elapsed * 4.2f)
            }
        }
    }

    Column(
        modifier = modifier
            .drawBehind {
                val stepPx = 24.dp.toPx()
                var y = stepPx
                while (y < size.height - 6.dp.toPx()) {
                    drawLine(
                        color = ruledLineColor,
                        start = Offset(30.dp.toPx(), y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.6.dp.toPx(),
                    )
                    y += stepPx
                }
            }
            .padding(vertical = 2.dp),
    ) {
        steps.forEachIndexed { index, step ->
            val isLast = index == steps.lastIndex
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                verticalAlignment = Alignment.Top,
            ) {
                // 左侧徽章 + 纵向手工缝线连接轴
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(26.dp).fillMaxHeight(),
                ) {
                    QuestStepBadge(
                        number = index + 1,
                        status = step.status,
                        pulse = pulsePhase,
                    )
                    if (!isLast) {
                        val doneLine = step.status == StepStatus.DONE
                        val lineColor = if (doneLine) extra.brand.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                        Canvas(
                            modifier = Modifier
                                .width(2.dp)
                                .weight(1f)
                                .heightIn(min = 14.dp),
                        ) {
                            drawLine(
                                color = lineColor,
                                start = Offset(size.width / 2f, 2.dp.toPx()),
                                end = Offset(size.width / 2f, size.height - 2.dp.toPx()),
                                strokeWidth = 1.3.dp.toPx(),
                                pathEffect = if (doneLine) null else PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f),
                            )
                        }
                    }
                }
                Spacer(Modifier.width(9.dp))
                Column(
                    modifier = Modifier.padding(bottom = if (isLast) 2.dp else 12.dp),
                ) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = when (step.status) {
                                StepStatus.RUNNING, StepStatus.DONE -> FontWeight.SemiBold
                                else -> FontWeight.Normal
                            },
                        ),
                        color = when (step.status) {
                            StepStatus.WAITING -> MaterialTheme.colorScheme.onSurfaceVariant
                            StepStatus.FAILED -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                    )
                    step.detail?.takeIf { it.isNotBlank() }?.let { detail ->
                        Spacer(Modifier.height(3.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when (step.status) {
                                StepStatus.DONE -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                StepStatus.RUNNING -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                StepStatus.FAILED -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                StepStatus.WAITING -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                        ) {
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestStepBadge(
    number: Int,
    status: StepStatus,
    pulse: Float,
) {
    val extra = MaterialTheme.extraColors
    when (status) {
        StepStatus.RUNNING -> {
            val haloScale = 0.92f + 0.16f * pulse
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            scaleX = haloScale
                            scaleY = haloScale
                        }
                        .clip(CircleShape)
                        .background(extra.brand.copy(alpha = 0.18f + 0.14f * pulse)),
                )
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .clip(CircleShape)
                        .background(extra.brand),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(R.drawable.ic_sparkle, null, tint = MaterialTheme.colorScheme.onPrimary, size = 12.dp)
                }
            }
        }
        StepStatus.DONE -> {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF5D8A6E))
                    .border(0.9.dp, extra.starAmber.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(R.drawable.ic_check, null, tint = Color.White, size = 13.dp)
            }
        }
        StepStatus.FAILED -> {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(R.drawable.ic_error, null, tint = MaterialTheme.colorScheme.error, size = 14.dp)
            }
        }
        StepStatus.WAITING -> {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(extra.card)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$number",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}

/**
 * 姐妹款拍立得候选比对卡：
 * 左侧为带和纸胶带的微倾迷你拍立得相框，右侧为丝带相似度勋章与金线差异旁注，整卡支持微风与按压回弹。
 */
@Composable
private fun TwinPolaroidCandidateCard(
    candidate: DuplicateCandidateUi,
    index: Int,
    onClick: () -> Unit,
) {
    val extra = MaterialTheme.extraColors
    val verdict = candidate.verdict
    val isSame = verdict?.same == true
    val interactionSource = remember { MutableInteractionSource() }
    val photoTilt = if (index % 2 == 0) -2.2f else 2.0f
    val shape = RoundedCornerShape(18.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = if (isSame) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.62f) else extra.card,
        border = BorderStroke(
            width = if (isSame) 1.dp else 0.85.dp,
            color = if (isSame) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.42f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .breezeCard(
                phaseKey = candidate.garmentId,
                interactionSource = interactionSource,
                preset = BreezePreset.GalleryPolaroid,
            )
            .shadow(2.dp, shape, ambientColor = extra.paperShadow, spotColor = extra.paperShadow),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            // 迷你和纸胶带拍立得缩略框
            Box(
                modifier = Modifier
                    .width(82.dp)
                    .graphicsLayer { rotationZ = photoTilt },
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .shadow(2.dp, RoundedCornerShape(10.dp), ambientColor = extra.paperShadow),
                ) {
                    Column(Modifier.padding(start = 5.dp, end = 5.dp, top = 5.dp, bottom = 9.dp)) {
                        LocalImage(
                            relativePath = candidate.thumbName,
                            contentDescription = candidate.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )
                    }
                }
                AtelierMiniWashiTape(
                    color = if (isSame) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.42f) else extra.brand.copy(alpha = 0.36f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(width = 32.dp, height = 8.dp),
                )
            }

            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = candidate.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                when {
                    candidate.error != null -> {
                        Text(
                            text = stringResource(R.string.dedupe_compare_failed, candidate.error),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    verdict == null -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.dedupe_not_compared),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                            if (candidate.tagScore > 0f) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = "${(candidate.tagScore * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        Surface(
                            shape = CircleShape,
                            color = if (verdict.same) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (verdict.same) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            border = BorderStroke(
                                0.75.dp,
                                if (verdict.same) extra.brand.copy(alpha = 0.42f) else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (verdict.same) "✦ " else "• ",
                                    fontSize = 10.sp,
                                    color = if (verdict.same) extra.brand else MaterialTheme.colorScheme.outline,
                                )
                                Text(
                                    text = if (verdict.same) {
                                        stringResource(R.string.v2_dedupe_twin_tag, (verdict.confidence * 100).roundToInt())
                                    } else {
                                        stringResource(R.string.v2_dedupe_distinct_tag)
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                        if (verdict.reason.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = verdict.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (verdict.differences.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            val goldBar = extra.starAmber
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind {
                                        drawLine(
                                            color = goldBar,
                                            start = Offset(1.dp.toPx(), 2.dp.toPx()),
                                            end = Offset(1.dp.toPx(), size.height - 2.dp.toPx()),
                                            strokeWidth = 2.2.dp.toPx(),
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                    .padding(start = 9.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.dedupe_differences, verdict.differences.joinToString("、")),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 迷你锯齿边和纸胶带贴条 */
@Composable
private fun AtelierMiniWashiTape(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val jag = 2.2.dp.toPx()
        val path = Path().apply {
            moveTo(jag, 0f)
            lineTo(w - jag, 0f)
            lineTo(w, h * 0.33f)
            lineTo(w - jag, h * 0.66f)
            lineTo(w, h)
            lineTo(jag, h)
            lineTo(0f, h * 0.66f)
            lineTo(jag, h * 0.33f)
            close()
        }
        drawPath(path, color = color)
        // 细斜纹格织理
        val step = 6.dp.toPx()
        var x = -h
        while (x < w + h) {
            drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(x.coerceIn(0f, w), 0f),
                end = Offset((x + h).coerceIn(0f, w), h),
                strokeWidth = 1.dp.toPx(),
            )
            x += step
        }
    }
}

private fun DrawScope.drawViewfinderCorners(
    color: Color,
    inset: Float,
    arm: Float,
    stroke: Float,
) {
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset
    if (right <= left + arm || bottom <= top + arm) return

    // 左上
    drawLine(color, Offset(left, top), Offset(left + arm, top), stroke, StrokeCap.Round)
    drawLine(color, Offset(left, top), Offset(left, top + arm), stroke, StrokeCap.Round)
    // 右上
    drawLine(color, Offset(right, top), Offset(right - arm, top), stroke, StrokeCap.Round)
    drawLine(color, Offset(right, top), Offset(right, top + arm), stroke, StrokeCap.Round)
    // 左下
    drawLine(color, Offset(left, bottom), Offset(left + arm, bottom), stroke, StrokeCap.Round)
    drawLine(color, Offset(left, bottom), Offset(left, bottom - arm), stroke, StrokeCap.Round)
    // 右下
    drawLine(color, Offset(right, bottom), Offset(right - arm, bottom), stroke, StrokeCap.Round)
    drawLine(color, Offset(right, bottom), Offset(right, bottom - arm), stroke, StrokeCap.Round)
}

private fun DrawScope.drawBrassLoupe(
    center: Offset,
    radius: Float,
    brass: Color,
    rose: Color,
) {
    // 镜片柔光底
    drawCircle(
        color = Color.White.copy(alpha = 0.36f),
        radius = radius,
        center = center,
    )
    // 45° 玫瑰木手柄
    rotate(degrees = 42f, pivot = center) {
        drawLine(
            color = brass,
            start = Offset(center.x, center.y + radius),
            end = Offset(center.x, center.y + radius + 5.dp.toPx()),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = rose,
            start = Offset(center.x, center.y + radius + 4.dp.toPx()),
            end = Offset(center.x, center.y + radius * 1.95f),
            strokeWidth = 4.5.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
    // 双层黄铜外圈
    drawCircle(
        color = brass,
        radius = radius,
        center = center,
        style = Stroke(width = 2.4.dp.toPx()),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = radius - 2.dp.toPx(),
        center = center,
        style = Stroke(width = 0.8.dp.toPx()),
    )
    // 镜面月牙高光弧
    drawArc(
        color = Color.White.copy(alpha = 0.85f),
        startAngle = 205f,
        sweepAngle = 62f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.68f, center.y - radius * 0.68f),
        size = Size(radius * 1.36f, radius * 1.36f),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
    )
}
