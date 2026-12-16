package io.github.nix18.wardrobe.ui.search

import io.github.nix18.wardrobe.ui.components.localizedCategorySummary
import io.github.nix18.wardrobe.ui.components.localizedNames
import io.github.nix18.wardrobe.ui.components.localizedName
import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.ui.components.GarmentPartImage
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.GarmentCard
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.PillSearchField
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.TextTabs
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import io.github.nix18.wardrobe.ui.garment.DuplicateCandidateUi
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import io.github.nix18.wardrobe.ui.components.atelier.AtelierBackdrop
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlin.math.roundToInt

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
            AtelierBackdrop(Modifier.fillMaxWidth()) {
                TextTabs(
                    titles = listOf(stringResource(R.string.search_tab_tags), stringResource(R.string.search_tab_image)),
                    selected = tab,
                    onSelect = { tab = it },
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().height(54.dp),
                )
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> TagSearchContent(onOpenGarment, onOpenPiece)
                else -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                    DuplicateCheckContent(onOpenGarment, onCreateFromImage, onOpenAiSettings)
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

/** 搜索条件（白色区块）与结果（双列瀑布流卡片）放在同一个瀑布流里，一起滚动 */
@Composable
private fun TagSearchContent(onOpenGarment: (String) -> Unit, onOpenPiece: (String, String) -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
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
            onToggleCategory = viewModel::toggleCategory,
            onToggleStyle = viewModel::toggleStyle,
            onToggleLocation = viewModel::toggleLocation,
            onToggleFavorites = viewModel::toggleFavorites,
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
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
                ) {
                    PillSearchField(
                        value = state.text,
                        onValueChange = actions.onText,
                        placeholder = stringResource(if (state.aiConfigured) R.string.search_hint_ai else R.string.search_hint),
                        leading = { AppIcon(R.drawable.ic_search, null, tint = MaterialTheme.colorScheme.outline, size = 20.dp) },
                        trailing = {
                            if (state.interpreting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            if (state.aiConfigured && state.text.isNotBlank() && !state.interpreting) {
                                IconButton(onClick = actions.onInterpret) {
                                    AppIcon(R.drawable.ic_sparkle, stringResource(R.string.search_ai_understand), tint = MaterialTheme.extraColors.brand, size = 20.dp)
                                }
                            }
                            if (state.hasCriteria) {
                                IconButton(onClick = actions.onClear) {
                                    AppIcon(R.drawable.ic_close, stringResource(R.string.action_clear), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { actions.onSubmit() }),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    state.suggestion?.let { suggestion ->
                        val summary = (listOfNotNull(suggestion.category) + suggestion.styles + suggestion.tags.allValues()).distinct().joinToString(" · ")
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        ) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(stringResource(R.string.v2_search_ai_note, summary), style = MaterialTheme.typography.bodySmall)
                                Row {
                                    TextButton(onClick = actions.onApplySuggestion) { Text(stringResource(R.string.search_apply_filters)) }
                                    TextButton(onClick = actions.onDismissSuggestion) { Text(stringResource(R.string.search_dismiss_filters)) }
                                }
                            }
                        }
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

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        val count = state.categoryIds.size + state.styleIds.size + state.locationIds.size + if (state.favoritesOnly) 1 else 0
                        TextButton(onClick = { filtersExpanded = !filtersExpanded }) { Text(if (filtersExpanded) stringResource(R.string.search_hide_filters) else stringResource(R.string.search_filters) + if (count > 0) stringResource(R.string.search_filter_count, count) else "") }
                        if (count > 0) Text((state.taxonomy.localizedNames(state.categoryIds.toList()) + state.taxonomy.localizedNames(state.styleIds.toList()) + state.taxonomy.localizedNames(state.locationIds.toList())).joinToString("、"), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                    if (filtersExpanded) {
                    // 结构化筛选
                    FilterRow(stringResource(R.string.edit_category), state.taxonomy.categories.map { it.id to it.localizedName() }, state.categoryIds, actions.onToggleCategory)
                    FilterRow(stringResource(R.string.edit_style), state.taxonomy.styles.map { it.id to it.localizedName() }, state.styleIds, actions.onToggleStyle)
                    FilterRow(stringResource(R.string.edit_location), state.taxonomy.locations.map { it.id to it.localizedName() }, state.locationIds, actions.onToggleLocation)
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

            if (!state.searched) {
                // 常用标签：默认仅展示 3 个核心维度（每维最多 6 个高频词），拒绝满屏标签轰炸，按需展开全部
                item(key = "quick", span = StaggeredGridItemSpan.FullLine) {
                    var showAllQuick by rememberSaveable { mutableStateOf(false) }
                    val visibleDims = if (showAllQuick) QUICK_DIMENSIONS else QUICK_DIMENSIONS.take(3)
                    val maxPerDim = if (showAllQuick) 12 else 6
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.extraColors.card)
                            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
                            .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(
                                R.drawable.ic_camellia_blossom,
                                null,
                                tint = MaterialTheme.extraColors.brand.copy(alpha = 0.8f),
                                size = 14.dp,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                stringResource(R.string.search_quick_tags),
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = { showAllQuick = !showAllQuick },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    stringResource(if (showAllQuick) R.string.search_hide_filters else R.string.v2_search_more_tags),
                                    fontSize = 12.sp,
                                )
                            }
                        }
                        visibleDims.forEach { dimension ->
                            val terms = state.vocabulary[dimension].orEmpty().map { it.value }.ifEmpty { dimension.examples.take(8) }
                            if (terms.isNotEmpty()) {
                                Text(
                                    dimension.localizedLabel(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    terms.take(maxPerDim).forEach { term ->
                                        TagPill(
                                            text = term,
                                            selected = term in state.tags[dimension],
                                            onClick = { actions.onToggleTag(dimension, term) },
                                        )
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
                        if (state.searching) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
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
                        GarmentCard(garment = result.garment, subtitle = subtitle, onClick = { actions.onOpenGarment(result.garment.id) },
                            showMatchingSubtitle = result.matchedParts.isNotEmpty() || result.matchedTerms.isNotEmpty())
                        result.matchedParts.take(3).forEach { part ->
                            Row(Modifier.fillMaxWidth().clickable { actions.onOpenPiece(result.garment.id, part.id) }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                GarmentPartImage(result.partImages[part.id], part.bbox, part.name, Modifier.size(40.dp))
                                Text(part.name, style = MaterialTheme.typography.labelSmall, maxLines = 2, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

/** 向左右各延伸 [amount]，抵消瀑布流的左右内边距，让顶部白色区块铺满整行 */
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

// ---------------------------------------------------------------------- 以图查重

@Composable
private fun DuplicateCheckContent(
    onOpenGarment: (String) -> Unit,
    onCreateFromImage: (uri: String, handoffKey: String?) -> Unit,
    onOpenAiSettings: () -> Unit,
    viewModel: DuplicateCheckViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pickers = rememberImagePickers { uris -> uris.firstOrNull()?.let(viewModel::check) }

    if (!state.aiConfigured) {
        EmptyState(
            icon = R.drawable.ic_image_search,
            title = stringResource(R.string.dedupe_need_ai_title),
            message = stringResource(R.string.dedupe_need_ai_message),
        ) {
            Button(onClick = onOpenAiSettings) { Text(stringResource(R.string.wardrobe_setup_ai)) }
        }
        return
    }
    val uri = state.imageUri
    if (uri == null) {
        EmptyState(
            icon = R.drawable.ic_image_search,
            title = stringResource(R.string.dedupe_intro_title),
            message = stringResource(R.string.dedupe_intro_message),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = pickers.takePhoto) { Text(stringResource(R.string.action_take_photo)) }
                OutlinedButton(onClick = pickers.pickSingle) { Text(stringResource(R.string.action_pick_photos)) }
            }
        }
        return
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.Top) {
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(108.dp, 144.dp).clip(MaterialTheme.shapes.medium),
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    state.steps.forEachIndexed { index, step ->
                        StepRow(index + 1, step)
                    }
                }
            }
        }
        state.error?.let { error ->
            item {
                NoticeCard(text = error, isError = true, icon = R.drawable.ic_error, action = {
                    TextButton(onClick = { viewModel.check(uri) }) { Text(stringResource(R.string.action_retry)) }
                })
            }
        }
        if (state.finished) {
            item {
                val duplicates = state.duplicates
                if (duplicates.isNotEmpty()) {
                    // 去说教正向庆祝卡：发现已有姐妹款是省钱唤醒旧爱的小确幸（鼠尾草绿勋章卡，告别刺眼报错红）
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .atelierFrame(
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                                inset = 4.dp,
                                cornerRadius = 14.dp,
                            ),
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                stringResource(R.string.v2_dedupe_calm_badge),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                            Text(
                                stringResource(R.string.dedupe_result_duplicate, duplicates.size),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                } else {
                    NoticeCard(
                        text = stringResource(R.string.dedupe_result_unique),
                        icon = R.drawable.ic_sparkle,
                        onCanvas = true,
                    )
                }
            }
        }
        items(state.candidates, key = { it.garmentId }) { candidate ->
            CandidateCard(candidate, onClick = { onOpenGarment(candidate.garmentId) })
        }
        if (!state.running) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
                    if (state.finished && state.analysis != null) {
                        Button(onClick = { onCreateFromImage(uri.toString(), viewModel.handoffAnalysis()) }) {
                            Text(stringResource(R.string.dedupe_add_as_new))
                        }
                    }
                    OutlinedButton(onClick = { viewModel.reset() }) { Text(stringResource(R.string.dedupe_check_another)) }
                }
            }
        }
    }
}

@Composable
private fun StepRow(number: Int, step: DedupeStep) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
            when (step.status) {
                StepStatus.RUNNING -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                StepStatus.DONE -> AppIcon(R.drawable.ic_check, null, tint = MaterialTheme.colorScheme.primary, size = 20.dp)
                StepStatus.FAILED -> AppIcon(R.drawable.ic_error, null, tint = MaterialTheme.colorScheme.error, size = 20.dp)
                StepStatus.WAITING -> Text("$number", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(step.title, style = MaterialTheme.typography.bodyMedium)
            step.detail?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
        }
    }
}

@Composable
private fun CandidateCard(candidate: DuplicateCandidateUi, onClick: () -> Unit) {
    val verdict = candidate.verdict
    val isSame = verdict?.same == true
    Card(
        onClick = onClick,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = if (isSame) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f) else MaterialTheme.extraColors.card,
        ),
    ) {
        Row(Modifier.padding(12.dp)) {
            LocalImage(candidate.thumbName, candidate.name, Modifier.size(72.dp, 96.dp).clip(MaterialTheme.shapes.small))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(candidate.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                when {
                    candidate.error != null -> Text(stringResource(R.string.dedupe_compare_failed, candidate.error), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    verdict == null -> Text(stringResource(R.string.dedupe_not_compared), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                    else -> {
                        Surface(
                            shape = CircleShape,
                            color = if (verdict.same) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (verdict.same) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        ) {
                            Text(
                                text = if (verdict.same) {
                                    stringResource(R.string.v2_dedupe_twin_tag, (verdict.confidence * 100).roundToInt())
                                } else {
                                    stringResource(R.string.v2_dedupe_distinct_tag)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        if (verdict.reason.isNotBlank()) Text(verdict.reason, style = MaterialTheme.typography.bodySmall)
                        if (verdict.differences.isNotEmpty()) {
                            Text(
                                stringResource(R.string.dedupe_differences, verdict.differences.joinToString("、")),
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
