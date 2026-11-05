package io.github.nix18.wardrobe.ui.garment

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.domain.TagVocabulary
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TryOnSpec
import io.github.nix18.wardrobe.data.repo.DraftImage
import io.github.nix18.wardrobe.ui.components.ActionSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.FormBlock
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.FormDivider
import io.github.nix18.wardrobe.ui.components.ImageLabel
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.SheetAction
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.TagEditor
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.rememberImagePickers
import io.github.nix18.wardrobe.ui.theme.extraColors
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
    // 只在需要确认（有改动）或要清理新建草稿时拦截返回；否则交给导航，侧滑返回有推出动画
    BackHandler(enabled = state.dirty || state.isNew, onBack = handleBack)

    val pickers = rememberImagePickers { viewModel.addImages(it) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SubPageTopBar(
                title = if (state.draft.tryOn.detected.size > 1) "编辑穿搭" else stringResource(if (state.isNew) R.string.edit_title_new else R.string.edit_title_edit),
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
                .padding(top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FormCard {
                PhotoStrip(
                    images = state.draft.images,
                    importing = state.importing,
                    onRemove = viewModel::removeImage,
                    onMakeCover = viewModel::makeCover,
                    onCamera = pickers.takePhoto,
                    onGallery = pickers.pickMultiple,
                )
                AiRow(
                    state = state,
                    onAnalyze = {
                        if (!state.draft.tags.isEmpty()) confirmReanalyze = true else viewModel.analyze(overwrite = true)
                    },
                    onOpenAiSettings = onOpenAiSettings,
                )
            }

            GarmentPartsEditor(
                parts = state.draft.partsForEditing(state.taxonomy),
                sources = state.draft.images.mapIndexed { i, image ->
                    val aspect = when (image) {
                        is DraftImage.New -> image.stored.width.toFloat() / image.stored.height
                        is DraftImage.Existing -> image.image.width.toFloat() / image.image.height
                    }
                    PartImageSource(image.key, image.fileName, aspect, "照片 ${i + 1}")
                },
                onSave = viewModel::savePart,
                onRemove = viewModel::removePart,
                onMove = viewModel::movePart,
            )

            DuplicateCard(
                hint = state.duplicate,
                onVerify = viewModel::verifyDuplicates,
                onDismiss = viewModel::dismissDuplicates,
                onOpenGarment = onOpenGarment,
            )

            FormCard(title = stringResource(R.string.edit_section_basic)) {
                AppTextField(
                    value = state.draft.name,
                    onValueChange = viewModel::setName,
                    label = { Text(stringResource(R.string.edit_name)) },
                    placeholder = { Text(stringResource(R.string.edit_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            AppIcon(
                                if (state.draft.favorite) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                                stringResource(R.string.detail_favorite),
                                tint = if (state.draft.favorite) MaterialTheme.extraColors.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                                size = 20.dp,
                            )
                        }
                    },
                )
                FormBlock(label = stringResource(R.string.edit_category)) {
                    ChoiceChips(
                        options = state.taxonomy.categories.map { it.id to it.name },
                        selected = state.draft.categoryIds.toSet(),
                        onToggle = viewModel::toggleCategory,
                    )
                }
                FormBlock(label = stringResource(R.string.edit_style)) {
                    ChoiceChips(
                        options = state.taxonomy.styles.map { it.id to it.name },
                        selected = state.draft.styleIds.toSet(),
                        onToggle = viewModel::toggleStyle,
                    )
                }
                FormBlock(label = stringResource(R.string.edit_location)) {
                    ChoiceChips(
                        options = state.taxonomy.locations.map { it.id to it.name },
                        selected = setOfNotNull(state.draft.locationId),
                        onToggle = viewModel::setLocation,
                    )
                }
                AppTextField(
                    value = state.draft.notes,
                    onValueChange = viewModel::setNotes,
                    label = { Text(stringResource(R.string.edit_notes)) },
                    placeholder = { Text(stringResource(R.string.edit_notes_hint)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            FormCard(title = stringResource(R.string.edit_tags)) {
                FormBlock {
                    TagEditor(
                        tags = state.draft.tags,
                        suggestions = { TagVocabulary.suggestions(it, state.vocabulary) },
                        onAdd = viewModel::addTag,
                        onRemove = viewModel::removeTag,
                    )
                }
                AppTextField(
                    value = state.draft.tags.description,
                    onValueChange = viewModel::setDescription,
                    label = { Text(stringResource(R.string.edit_description)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            FormCard {
                ExpandableSection(stringResource(R.string.edit_more_info)) {
                    AppTextField(
                        value = state.draft.brand,
                        onValueChange = viewModel::setBrand,
                        label = { Text(stringResource(R.string.edit_brand)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AppTextField(
                        value = state.draft.size,
                        onValueChange = viewModel::setSize,
                        label = { Text(stringResource(R.string.edit_size)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    var priceText by rememberSaveable { mutableStateOf(state.draft.price?.toBigDecimal()?.stripTrailingZeros()?.toPlainString().orEmpty()) }
                    AppTextField(
                        value = priceText,
                        onValueChange = { priceText = it; viewModel.setPrice(it) },
                        label = { Text(stringResource(R.string.edit_price)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (state.draft.tryOn.detected.isEmpty() && !state.draft.tryOn.partsEdited) ExpandableSection(stringResource(R.string.edit_try_on_settings)) {
                    TryOnTypeField(state.draft.tryOn, state.draft.autoTryOnTypes(state.taxonomy), viewModel::toggleTryOnType)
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(images, key = { it.key }) { image ->
            val isCover = image == images.first()
            Box(
                Modifier
                    .size(width = 96.dp, height = 128.dp)
                    .clip(MaterialTheme.shapes.small)
                    .then(
                        if (isCover) Modifier.border(2.dp, MaterialTheme.extraColors.brand, MaterialTheme.shapes.small) else Modifier,
                    )
                    .clickable { onMakeCover(image.key) },
            ) {
                LocalImage(image.thumbName, null, Modifier.fillMaxSize())
                if (isCover) {
                    ImageLabel(stringResource(R.string.edit_cover), Modifier.align(Alignment.BottomStart).padding(6.dp))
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
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(width = 96.dp, height = 128.dp),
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
                if (menu) {
                    ActionSheet(
                        onDismissRequest = { menu = false },
                        actions = listOf(
                            SheetAction(stringResource(R.string.action_take_photo), onCamera),
                            SheetAction(stringResource(R.string.action_pick_photos), onGallery),
                        ),
                    )
                }
            }
        }
    }
}

/** 照片下方的 AI 识别状态行（在照片卡片里，细线分隔） */
@Composable
private fun AiRow(state: GarmentEditUiState, onAnalyze: () -> Unit, onOpenAiSettings: () -> Unit) {
    HorizontalDivider(Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(start = 16.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        when {
            !state.aiConfigured -> AppIcon(R.drawable.ic_sparkle, null, tint = MaterialTheme.extraColors.brand, size = 18.dp)
            state.analysis == AnalysisUiState.Running -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.extraColors.brand)
            state.analysis is AnalysisUiState.Failed -> AppIcon(R.drawable.ic_error, null, tint = MaterialTheme.colorScheme.error, size = 18.dp)
            else -> AppIcon(R.drawable.ic_sparkle, null, tint = MaterialTheme.extraColors.brand, size = 18.dp)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = if (!state.aiConfigured) {
                stringResource(R.string.edit_ai_not_configured)
            } else {
                when (val analysis = state.analysis) {
                    AnalysisUiState.Idle -> stringResource(R.string.edit_ai_idle)
                    AnalysisUiState.Running -> stringResource(R.string.edit_ai_running)
                    is AnalysisUiState.Done -> stringResource(R.string.edit_ai_done, analysis.model ?: "AI")
                    is AnalysisUiState.Failed -> analysis.message
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (state.analysis is AnalysisUiState.Failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
        )
        if (!state.aiConfigured) {
            TextButton(onClick = onOpenAiSettings) { Text(stringResource(R.string.edit_ai_setup)) }
        } else if (state.analysis != AnalysisUiState.Running) {
            TagPill(
                text = stringResource(
                    when (state.analysis) {
                        AnalysisUiState.Idle -> R.string.edit_ai_start
                        is AnalysisUiState.Failed -> R.string.action_retry
                        else -> R.string.edit_ai_again
                    },
                ),
                selected = true,
                onClick = if (state.draft.images.isNotEmpty()) onAnalyze else null,
            )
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
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.extraColors.card),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(R.drawable.ic_image_search, null, tint = MaterialTheme.extraColors.brand, size = 20.dp)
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
                                    color = if (verdict?.same == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    if (!hint.verified) {
                        OutlinedButton(onClick = onVerify, modifier = Modifier.padding(top = 10.dp)) {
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

/** 选项芯片：单选/多选由调用方的 onToggle 决定 */
@Composable
fun ChoiceChips(options: List<Pair<String, String>>, selected: Set<String>, onToggle: (String) -> Unit) {
    if (options.isEmpty()) {
        Text(stringResource(R.string.edit_no_options), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (id, label) ->
            TagPill(label, selected = id in selected, onClick = { onToggle(id) })
        }
    }
}

/**
 * 试穿类别：“自动”“不参与试穿”单选，其余可以多选（照片里有几类衣物时）。
 * [auto] 是“自动”识别出的几类：与“自动”一起显示为已勾选；手动选择时，AI 在照片里识别到、还没选上的类别提示可以一并选上
 */
@Composable
internal fun TryOnTypeField(tryOn: TryOnSpec, auto: List<GarmentType>, onToggle: (GarmentType) -> Unit) {
    FormBlock(label = stringResource(R.string.edit_try_on_type)) {
        Text(
            stringResource(R.string.edit_try_on_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        ChoiceChips(
            options = GarmentType.entries.map { it.name to it.label },
            selected = when {
                tryOn.multiPart -> tryOn.parts.map { it.name }.toSet()
                else -> setOf(tryOn.type.name) + auto.map { it.name }
            },
            onToggle = { onToggle(GarmentType.valueOf(it)) },
        )
        val others = tryOn.detected.map { it.type }.filter { it.wearable && it !in tryOn.chosenTypes }.distinct()
        if (auto.isNotEmpty()) {
            Text(
                stringResource(R.string.edit_try_on_auto, auto.joinToString("、") { it.label }),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp),
            )
        } else if (tryOn.type != GarmentType.AUTO && tryOn.detected.size >= 2 && others.isNotEmpty()) {
            Text(
                stringResource(R.string.edit_try_on_detected, others.joinToString("、") { it.label }),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
    }
}

/** 卡片里可展开的一组：标题行（右侧箭头）+ 展开后的内容 */
@Composable
private fun ExpandableSection(title: String, content: @Composable () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clickable { expanded = !expanded }.heightIn(min = 54.dp).padding(start = 16.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
        AppIcon(if (expanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more, null, tint = MaterialTheme.colorScheme.outline, size = 18.dp)
    }
    FormDivider()
    AnimatedVisibility(visible = expanded) { Column { content() } }
}
