package io.github.nix18.wardrobe.ui.search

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import io.github.nix18.wardrobe.ui.garment.DuplicateCandidateUi
import kotlin.math.roundToInt

@Composable
fun SearchScreen(
    onOpenGarment: (String) -> Unit,
    onCreateFromImage: (uri: String, handoffKey: String?) -> Unit,
    onOpenAiSettings: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = { Text(stringResource(R.string.nav_search)) })
                PrimaryTabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.search_tab_tags)) })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.search_tab_image)) })
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> TagSearchContent(onOpenGarment)
                else -> DuplicateCheckContent(onOpenGarment, onCreateFromImage, onOpenAiSettings)
            }
        }
    }
}

// ---------------------------------------------------------------------- 按标签搜索

/** 搜索页常用标签展示的维度 */
private val QUICK_DIMENSIONS = listOf(
    TagDimension.CATEGORY, TagDimension.COLOR, TagDimension.SEASON, TagDimension.OCCASION,
    TagDimension.STYLE, TagDimension.MATERIAL, TagDimension.PATTERN,
)

@Composable
private fun TagSearchContent(onOpenGarment: (String) -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp), modifier = Modifier.fillMaxSize()) {
            item {
                OutlinedTextField(
                    value = state.text,
                    onValueChange = viewModel::setText,
                    placeholder = { Text(stringResource(if (state.aiConfigured) R.string.search_hint_ai else R.string.search_hint)) },
                    leadingIcon = { AppIcon(R.drawable.ic_search, null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.interpreting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            if (state.aiConfigured && state.text.isNotBlank() && !state.interpreting) {
                                IconButton(onClick = viewModel::interpretWithAi) {
                                    AppIcon(R.drawable.ic_auto_awesome, stringResource(R.string.search_ai_understand), tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (state.hasCriteria) {
                                IconButton(onClick = viewModel::clear) { AppIcon(R.drawable.ic_close, stringResource(R.string.action_clear)) }
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { if (state.aiConfigured) viewModel.interpretWithAi() }),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            }

            // 已选标签
            val selected = TagDimension.entries.flatMap { d -> state.tags[d].map { d to it } }
            if (selected.isNotEmpty()) {
                item {
                    FlowRow(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        selected.forEach { (d, v) ->
                            InputChip(
                                selected = true,
                                onClick = { viewModel.toggleTag(d, v) },
                                label = { Text("${d.label}：$v") },
                                trailingIcon = { AppIcon(R.drawable.ic_close, null, size = 16.dp) },
                            )
                        }
                    }
                }
            }

            // 结构化筛选
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    FilterRow(stringResource(R.string.edit_category), state.taxonomy.categories.map { it.id to it.name }, state.categoryIds, viewModel::toggleCategory)
                    FilterRow(stringResource(R.string.edit_style), state.taxonomy.styles.map { it.id to it.name }, state.styleIds, viewModel::toggleStyle)
                    FilterRow(stringResource(R.string.edit_location), state.taxonomy.locations.map { it.id to it.name }, state.locationIds, viewModel::toggleLocation)
                    Row(Modifier.padding(top = 4.dp)) {
                        FilterChip(
                            selected = state.favoritesOnly,
                            onClick = viewModel::toggleFavorites,
                            label = { Text(stringResource(R.string.wardrobe_favorites_only)) },
                            leadingIcon = { AppIcon(R.drawable.ic_favorite, null, size = 16.dp) },
                        )
                    }
                }
            }

            if (!state.searched) {
                // 常用标签
                QUICK_DIMENSIONS.forEach { dimension ->
                    val terms = state.vocabulary[dimension].orEmpty().map { it.value }.ifEmpty { dimension.examples.take(10) }
                    if (terms.isNotEmpty()) {
                        item(key = "quick-${dimension.key}") {
                            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                Text(dimension.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    terms.take(16).forEach { term ->
                                        FilterChip(
                                            selected = term in state.tags[dimension],
                                            onClick = { viewModel.toggleTag(dimension, term) },
                                            label = { Text(term) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.search_result_count, state.results.size),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.searching) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    }
                }
                if (state.results.isEmpty() && !state.searching) {
                    item {
                        EmptyState(
                            icon = R.drawable.ic_search,
                            title = stringResource(R.string.search_empty_title),
                            message = stringResource(R.string.search_empty_message),
                            modifier = Modifier.height(320.dp),
                        )
                    }
                }
                items(state.results, key = { it.garment.id }) { result ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenGarment(result.garment.id) }.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LocalImage(result.garment.thumbName, result.garment.name, Modifier.size(64.dp, 84.dp).clip(MaterialTheme.shapes.small))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(result.garment.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                            Text(
                                listOfNotNull(
                                    state.taxonomy.names(result.garment.categoryIds).joinToString("/").ifEmpty { null },
                                    state.taxonomy.name(result.garment.locationId),
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (result.matchedTerms.isNotEmpty()) {
                                Text(
                                    stringResource(R.string.search_matched, result.matchedTerms.joinToString("、")),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { result.score.coerceIn(0f, 1f) },
                                modifier = Modifier.padding(top = 6.dp).width(120.dp),
                            )
                        }
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun FilterRow(label: String, options: List<Pair<String, String>>, selected: Set<String>, onToggle: (String) -> Unit) {
    if (options.isEmpty()) return
    Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (id, name) ->
            FilterChip(selected = id in selected, onClick = { onToggle(id) }, label = { Text(name) })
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
                NoticeCard(
                    text = if (duplicates.isNotEmpty()) {
                        stringResource(R.string.dedupe_result_duplicate, duplicates.size)
                    } else {
                        stringResource(R.string.dedupe_result_unique)
                    },
                    icon = if (duplicates.isNotEmpty()) R.drawable.ic_warning else R.drawable.ic_done_all,
                    isError = duplicates.isNotEmpty(),
                )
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
        colors = CardDefaults.cardColors(
            containerColor = if (isSame) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(Modifier.padding(12.dp)) {
            LocalImage(candidate.thumbName, candidate.name, Modifier.size(72.dp, 96.dp).clip(MaterialTheme.shapes.small))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(candidate.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(
                    buildString {
                        append(stringResource(R.string.dedupe_tag_similarity, (candidate.tagScore * 100).roundToInt()))
                        candidate.imageScore?.let { append("  ·  ").append(stringResource(R.string.dedupe_image_similarity, (it * 100).roundToInt())) }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                when {
                    candidate.error != null -> Text(stringResource(R.string.dedupe_compare_failed, candidate.error), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    verdict == null -> Text(stringResource(R.string.dedupe_not_compared), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                    else -> {
                        Text(
                            if (verdict.same) stringResource(R.string.dedupe_same, (verdict.confidence * 100).roundToInt())
                            else stringResource(R.string.dedupe_different, (verdict.confidence * 100).roundToInt()),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (verdict.same) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        )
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
