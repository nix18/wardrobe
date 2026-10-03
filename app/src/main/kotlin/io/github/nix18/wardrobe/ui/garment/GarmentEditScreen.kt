package io.github.nix18.wardrobe.ui.garment

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.domain.TagVocabulary
import io.github.nix18.wardrobe.core.model.FitLevel
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.SleeveLength
import io.github.nix18.wardrobe.data.repo.DraftImage
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.TagEditor
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import kotlin.math.roundToInt

@Composable
fun GarmentEditScreen(
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    onOpenGarment: (String) -> Unit,
    onOpenAiSettings: () -> Unit,
    viewModel: GarmentEditViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmDiscard by remember { mutableStateOf(false) }
    var confirmReanalyze by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GarmentEditEvent.Saved -> onSaved(event.id)
                GarmentEditEvent.Discarded -> onBack()
            }
        }
    }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    val handleBack = {
        if (state.dirty) confirmDiscard = true else if (state.isNew) viewModel.discard() else onBack()
    }
    BackHandler(onBack = handleBack)

    val pickers = rememberImagePickers { viewModel.addImages(it) }

    Scaffold(
        topBar = {
            SubPageTopBar(
                title = stringResource(if (state.isNew) R.string.edit_title_new else R.string.edit_title_edit),
                onBack = handleBack,
                actions = {
                    TextButton(onClick = viewModel::save, enabled = !state.saving && !state.loading) {
                        Text(stringResource(R.string.action_save))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox(Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            PhotoStrip(
                images = state.draft.images,
                importing = state.importing,
                onRemove = viewModel::removeImage,
                onMakeCover = viewModel::makeCover,
                onCamera = pickers.takePhoto,
                onGallery = pickers.pickMultiple,
            )

            AiCard(
                state = state,
                onAnalyze = {
                    if (!state.draft.tags.isEmpty()) confirmReanalyze = true else viewModel.analyze(overwrite = true)
                },
                onOpenAiSettings = onOpenAiSettings,
            )

            DuplicateCard(
                hint = state.duplicate,
                onVerify = viewModel::verifyDuplicates,
                onDismiss = viewModel::dismissDuplicates,
                onOpenGarment = onOpenGarment,
            )

            Column(Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = state.draft.name,
                    onValueChange = viewModel::setName,
                    label = { Text(stringResource(R.string.edit_name)) },
                    placeholder = { Text(stringResource(R.string.edit_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    trailingIcon = {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            AppIcon(
                                if (state.draft.favorite) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                                stringResource(R.string.detail_favorite),
                                tint = if (state.draft.favorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                )

                FieldLabel(stringResource(R.string.edit_category))
                ChoiceChips(
                    options = state.taxonomy.categories.map { it.id to it.name },
                    selected = setOfNotNull(state.draft.categoryId),
                    onToggle = viewModel::setCategory,
                )

                FieldLabel(stringResource(R.string.edit_style))
                ChoiceChips(
                    options = state.taxonomy.styles.map { it.id to it.name },
                    selected = state.draft.styleIds.toSet(),
                    onToggle = viewModel::toggleStyle,
                )

                FieldLabel(stringResource(R.string.edit_location))
                ChoiceChips(
                    options = state.taxonomy.locations.map { it.id to it.name },
                    selected = setOfNotNull(state.draft.locationId),
                    onToggle = viewModel::setLocation,
                )

                OutlinedTextField(
                    value = state.draft.notes,
                    onValueChange = viewModel::setNotes,
                    label = { Text(stringResource(R.string.edit_notes)) },
                    placeholder = { Text(stringResource(R.string.edit_notes_hint)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )

                FieldLabel(stringResource(R.string.edit_tags))
                TagEditor(
                    tags = state.draft.tags,
                    suggestions = { TagVocabulary.suggestions(it, state.vocabulary) },
                    onAdd = viewModel::addTag,
                    onRemove = viewModel::removeTag,
                )
                OutlinedTextField(
                    value = state.draft.tags.description,
                    onValueChange = viewModel::setDescription,
                    label = { Text(stringResource(R.string.edit_description)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )

                ExpandableSection(stringResource(R.string.edit_more_info)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = state.draft.brand,
                            onValueChange = viewModel::setBrand,
                            label = { Text(stringResource(R.string.edit_brand)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = state.draft.size,
                            onValueChange = viewModel::setSize,
                            label = { Text(stringResource(R.string.edit_size)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    var priceText by rememberSaveable { mutableStateOf(state.draft.price?.toBigDecimal()?.stripTrailingZeros()?.toPlainString().orEmpty()) }
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it; viewModel.setPrice(it) },
                        label = { Text(stringResource(R.string.edit_price)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }

                ExpandableSection(stringResource(R.string.edit_try_on_settings)) {
                    Text(
                        stringResource(R.string.edit_try_on_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FieldLabel(stringResource(R.string.edit_try_on_type))
                    ChoiceChips(
                        options = GarmentType.entries.map { it.name to it.label },
                        selected = setOf(state.draft.tryOn.type.name),
                        onToggle = { viewModel.setTryOnType(GarmentType.valueOf(it)) },
                    )
                    FieldLabel(stringResource(R.string.edit_try_on_sleeve))
                    ChoiceChips(
                        options = listOf("" to stringResource(R.string.edit_auto)) + SleeveLength.entries.map { it.name to it.label },
                        selected = setOf(state.draft.tryOn.sleeve?.name.orEmpty()),
                        onToggle = { viewModel.setSleeve(it.takeIf { v -> v.isNotEmpty() }?.let(SleeveLength::valueOf)) },
                    )
                    FieldLabel(stringResource(R.string.edit_try_on_fit))
                    ChoiceChips(
                        options = listOf("" to stringResource(R.string.edit_auto)) + FitLevel.entries.map { it.name to it.label },
                        selected = setOf(state.draft.tryOn.fit?.name.orEmpty()),
                        onToggle = { viewModel.setFit(it.takeIf { v -> v.isNotEmpty() }?.let(FitLevel::valueOf)) },
                    )
                }
            }
        }
    }

    if (confirmDiscard) {
        ConfirmDialog(
            title = stringResource(R.string.edit_discard_title),
            message = stringResource(R.string.edit_discard_message),
            confirmText = stringResource(R.string.action_discard),
            destructive = true,
            onConfirm = { if (state.isNew) viewModel.discard() else onBack() },
            onDismiss = { confirmDiscard = false },
        )
    }
    if (confirmReanalyze) {
        ConfirmDialog(
            title = stringResource(R.string.edit_reanalyze_title),
            message = stringResource(R.string.edit_reanalyze_message),
            confirmText = stringResource(R.string.edit_reanalyze_overwrite),
            onConfirm = { viewModel.analyze(overwrite = true) },
            onDismiss = { confirmReanalyze = false },
        )
    }
}

@Composable
private fun PhotoStrip(
    images: List<DraftImage>,
    importing: Boolean,
    onRemove: (String) -> Unit,
    onMakeCover: (String) -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(images, key = { it.key }) { image ->
            val isCover = image == images.first()
            Box(
                Modifier
                    .size(width = 108.dp, height = 144.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .then(
                        if (isCover) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium) else Modifier,
                    )
                    .clickable { onMakeCover(image.key) },
            ) {
                LocalImage(image.thumbName, null, Modifier.fillMaxSize())
                if (isCover) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
                    ) {
                        Text(
                            stringResource(R.string.edit_cover),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(26.dp).clickable { onRemove(image.key) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(R.drawable.ic_close, stringResource(R.string.action_delete), size = 16.dp)
                    }
                }
            }
        }
        item(key = "add") {
            Box {
                Surface(
                    onClick = { menu = true },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(width = 108.dp, height = 144.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        if (importing) {
                            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            AppIcon(R.drawable.ic_add_photo_alternate, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                stringResource(if (images.isEmpty()) R.string.edit_add_photo else R.string.edit_add_more),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_take_photo)) },
                        leadingIcon = { AppIcon(R.drawable.ic_photo_camera, null) },
                        onClick = { menu = false; onCamera() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_pick_photos)) },
                        leadingIcon = { AppIcon(R.drawable.ic_photo_library, null) },
                        onClick = { menu = false; onGallery() },
                    )
                }
            }
        }
    }
}

@Composable
private fun AiCard(state: GarmentEditUiState, onAnalyze: () -> Unit, onOpenAiSettings: () -> Unit) {
    if (!state.aiConfigured) {
        NoticeCard(
            text = stringResource(R.string.edit_ai_not_configured),
            icon = R.drawable.ic_auto_awesome,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            action = { TextButton(onClick = onOpenAiSettings) { Text(stringResource(R.string.edit_ai_setup)) } },
        )
        return
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            when (state.analysis) {
                AnalysisUiState.Running -> CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                is AnalysisUiState.Failed -> AppIcon(R.drawable.ic_error, null, tint = MaterialTheme.colorScheme.error, size = 20.dp)
                else -> AppIcon(R.drawable.ic_auto_awesome, null, size = 20.dp)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = when (val analysis = state.analysis) {
                    AnalysisUiState.Idle -> stringResource(R.string.edit_ai_idle)
                    AnalysisUiState.Running -> stringResource(R.string.edit_ai_running)
                    is AnalysisUiState.Done -> stringResource(R.string.edit_ai_done, analysis.model ?: "AI")
                    is AnalysisUiState.Failed -> analysis.message
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            if (state.analysis != AnalysisUiState.Running) {
                FilledTonalButton(onClick = onAnalyze, enabled = state.draft.images.isNotEmpty()) {
                    Text(
                        stringResource(
                            when (state.analysis) {
                                AnalysisUiState.Idle -> R.string.edit_ai_start
                                is AnalysisUiState.Failed -> R.string.action_retry
                                else -> R.string.edit_ai_again
                            },
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun DuplicateCard(
    hint: DuplicateHint,
    onVerify: () -> Unit,
    onDismiss: () -> Unit,
    onOpenGarment: (String) -> Unit,
) {
    AnimatedVisibility(visible = hint != DuplicateHint.None) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(R.drawable.ic_image_search, null, size = 20.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        when (hint) {
                            is DuplicateHint.Checking -> hint.message
                            is DuplicateHint.Failed -> hint.message
                            is DuplicateHint.Candidates -> {
                                val same = hint.items.count { it.verdict?.same == true }
                                when {
                                    !hint.verified -> stringResource(R.string.edit_dup_found, hint.items.size)
                                    same > 0 -> stringResource(R.string.edit_dup_confirmed, same)
                                    else -> stringResource(R.string.edit_dup_none_same)
                                }
                            }
                            DuplicateHint.None -> ""
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (hint is DuplicateHint.Checking) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    IconButton(onClick = onDismiss) { AppIcon(R.drawable.ic_close, stringResource(R.string.action_close), size = 18.dp) }
                }
                if (hint is DuplicateHint.Candidates) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
                        items(hint.items, key = { it.garmentId }) { item ->
                            Column(Modifier.width(96.dp).clickable { onOpenGarment(item.garmentId) }) {
                                LocalImage(item.thumbName, item.name, Modifier.size(96.dp, 128.dp).clip(MaterialTheme.shapes.small))
                                Text(item.name, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                val verdict = item.verdict
                                Text(
                                    when {
                                        item.error != null -> stringResource(R.string.edit_dup_error)
                                        verdict == null -> stringResource(R.string.edit_dup_similarity, (item.tagScore * 100).roundToInt())
                                        verdict.same -> stringResource(R.string.edit_dup_same, (verdict.confidence * 100).roundToInt())
                                        else -> stringResource(R.string.edit_dup_different)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (verdict?.same == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                    }
                    if (!hint.verified) {
                        FilledTonalButton(onClick = onVerify, modifier = Modifier.padding(top = 8.dp)) {
                            Text(stringResource(R.string.edit_dup_verify))
                        }
                    } else {
                        hint.items.firstOrNull { it.verdict?.same == true }?.verdict?.reason?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
}

/** 选项芯片：单选/多选由调用方的 onToggle 决定 */
@Composable
fun ChoiceChips(options: List<Pair<String, String>>, selected: Set<String>, onToggle: (String) -> Unit) {
    if (options.isEmpty()) {
        Text(stringResource(R.string.edit_no_options), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (id, label) ->
            FilterChip(selected = id in selected, onClick = { onToggle(id) }, label = { Text(label) })
        }
    }
}

@Composable
private fun ExpandableSection(title: String, content: @Composable () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        AppIcon(if (expanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more, null)
    }
    AnimatedVisibility(visible = expanded) { Column { content() } }
}
