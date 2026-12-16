package io.github.nix18.wardrobe.ui.tryon

import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import io.github.nix18.wardrobe.ui.components.atelier.AtelierBackdrop
import io.github.nix18.wardrobe.ui.components.atelier.InteractiveRongrong
import io.github.nix18.wardrobe.ui.components.atelier.OutfitDeckSheet
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.LookOverride
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.PoseGuide
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.data.ai.AiStylistUiState
import io.github.nix18.wardrobe.ui.components.GarmentPartImage
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.tryon.StepState
import io.github.nix18.wardrobe.data.tryon.TryOnJob
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.CardAction
import io.github.nix18.wardrobe.ui.components.FormSwitchRow
import io.github.nix18.wardrobe.ui.components.ImageLabel
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SectionCard
import io.github.nix18.wardrobe.ui.components.SectionHeader
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.settings.rememberPortraitConsent
import io.github.nix18.wardrobe.ui.theme.FeedCardShape
import io.github.nix18.wardrobe.ui.theme.extraColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.first

@Composable
fun TryOnScreen(
    onManageModels: () -> Unit,
    onEditModel: (String) -> Unit,
    onOpenOutfit: (String) -> Unit,
    onOpenWardrobe: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenGarment: (String) -> Unit = {},
    viewModel: TryOnViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val stylistState by viewModel.stylistState.collectAsStateWithLifecycle()
    val showHistory by viewModel.showHistory.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val languageTag = LocalConfiguration.current.locales[0]?.toLanguageTag().orEmpty().ifBlank { "zh-CN" }
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbar.showSnackbar(context.getString(it)) } }
    val posePhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::createPoseFrom)
    }
    var backgroundPhoto by remember { mutableStateOf<android.net.Uri?>(null) }
    val backgroundPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { backgroundPhoto = it }
    var editingBackgrounds by rememberSaveable { mutableStateOf(false) }
    var previewPoseId by rememberSaveable { mutableStateOf<String?>(null) }
    // 试穿会把模特图（可能是本人照片）发给 AI：第一次使用前单独征得同意
    val withPortraitConsent = rememberPortraitConsent()
    if (editingBackgrounds) BackgroundPickerSheet(
        templates = state.backgrounds, selectedId = state.backgroundId, jobs = state.backgroundJobs,
        onSelect = { viewModel.selectBackground(it); editingBackgrounds = false },
        onImport = { backgroundPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onRename = viewModel::renameBackground, onDelete = viewModel::deleteBackground,
        onCancelJob = viewModel::cancelBackground, onRetryJob = viewModel::retryBackground,
        onDismiss = { editingBackgrounds = false },
    )
    backgroundPhoto?.let { uri -> BackgroundImportDialog(uri,
        onCreate = { name, extract -> withPortraitConsent { viewModel.createBackground(uri, name, extract); backgroundPhoto = null } },
        onDismiss = { backgroundPhoto = null }) }
    state.poses.firstOrNull { it.id == previewPoseId }?.let { pose ->
        PosePreviewDialog(
            pose = pose,
            selected = pose.id == state.poseId,
            onUse = { viewModel.selectPose(pose.id); previewPoseId = null },
            onSave = { name, description -> viewModel.updatePose(pose.id, name, description); previewPoseId = null },
            onMirror = { viewModel.mirrorPose(pose.id) },
            onDelete = { viewModel.deletePose(pose.id); previewPoseId = null },
            onDismiss = { previewPoseId = null },
        )
    }
    state.poseCreation?.let { creation ->
        PoseCreateDialog(
            creation = creation,
            onEdit = viewModel::editPoseDraft,
            onMirror = viewModel::mirrorPoseDraft,
            onSave = viewModel::savePoseDraft,
            onDismiss = viewModel::dismissPoseCreation,
        )
    }

    TryOnContent(
        state = state,
        stylistState = stylistState,
        snackbar = snackbar,
        actions = TryOnActions(
            onManageModels = onManageModels,
            onEditModel = onEditModel,
            onOpenOutfit = onOpenOutfit,
            onOpenWardrobe = onOpenWardrobe,
            onOpenAiSettings = onOpenAiSettings,
            onOpenTasks = onOpenTasks,
            onOpenGarment = onOpenGarment,
            onSelectModel = viewModel::selectModel,
            onSlot = viewModel::selectSlot,
            onToggle = viewModel::toggle,
            onMoveLayer = viewModel::moveLayer,
            onTakeOff = viewModel::takeOff,
            onTakeOffAll = viewModel::takeOffAll,
            onStylistWishChange = viewModel::setStylistWish,
            onGenerateAiOutfits = { wish -> viewModel.generateAiOutfits(wish, languageTag) },
            onSelectStylistProposal = viewModel::selectStylistProposal,
            onToggleStylistGarment = viewModel::toggleStylistGarment,
            onSelectAllStylistGarments = viewModel::selectAllStylistGarments,
            onTogglePinStylistGarment = viewModel::togglePinStylistGarment,
            onApplyInspiredGarments = viewModel::applyInspiredGarments,
            onSelectPose = viewModel::selectPose,
            onBackground = { editingBackgrounds = true },
            onPreviewPose = { previewPoseId = it.id },
            onCreatePose = { posePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            onToggleView = viewModel::toggleView,
            onNote = viewModel::setNote,
            onLook = viewModel::setLook,
            onTogether = viewModel::setTogether,
            onGenerate = { withPortraitConsent(viewModel::generate) },
            onCancelJob = viewModel::cancelJob,
            onDismissJob = viewModel::dismissJob,
            onRetryJob = viewModel::retryFailedViews,
            onHistoryShown = viewModel::historyShown,
        ),
        scrollToHistory = showHistory,
    )
}

/** 试穿页的操作；默认空实现便于预览与截图 */
internal class TryOnActions(
    val onManageModels: () -> Unit = {},
    val onEditModel: (String) -> Unit = {},
    val onOpenOutfit: (String) -> Unit = {},
    val onOpenWardrobe: () -> Unit = {},
    val onOpenAiSettings: () -> Unit = {},
    val onOpenTasks: () -> Unit = {},
    val onOpenGarment: (String) -> Unit = {},
    val onSelectModel: (String) -> Unit = {},
    val onSlot: (TryOnSlot) -> Unit = {},
    val onToggle: (WearableGarment) -> Unit = {},
    val onMoveLayer: (WearableGarment, Int) -> Unit = { _, _ -> },
    val onTakeOff: (TryOnSlot) -> Unit = {},
    val onTakeOffAll: () -> Unit = {},
    val onStylistWishChange: (String) -> Unit = {},
    val onGenerateAiOutfits: (String?) -> Unit = {},
    val onSelectStylistProposal: (Int) -> Unit = {},
    val onToggleStylistGarment: (String) -> Unit = {},
    val onSelectAllStylistGarments: () -> Unit = {},
    val onTogglePinStylistGarment: (String) -> Unit = {},
    val onApplyInspiredGarments: (List<String>) -> Unit = {},
    val onSelectPose: (String?) -> Unit = {},
    val onBackground: () -> Unit = {},
    val onPreviewPose: (PoseGuide) -> Unit = {},
    val onCreatePose: () -> Unit = {},
    val onToggleView: (TryOnView) -> Unit = {},
    val onNote: (String) -> Unit = {},
    val onLook: (LookOverride) -> Unit = {},
    val onTogether: (Boolean) -> Unit = {},
    val onGenerate: () -> Unit = {},
    val onCancelJob: (String) -> Unit = {},
    val onDismissJob: (String) -> Unit = {},
    val onRetryJob: (String) -> Unit = {},
    val onHistoryShown: () -> Unit = {},
)

/** [scrollToHistory] 为 true 时滚到试穿记录，完成后调用 [TryOnActions.onHistoryShown] */
@Composable
internal fun TryOnContent(
    state: TryOnUiState,
    snackbar: SnackbarHostState,
    actions: TryOnActions,
    scrollToHistory: Boolean = false,
    stylistState: AiStylistUiState = AiStylistUiState(),
) {
    val listState = rememberLazyListState()
    var editingLook by rememberSaveable { mutableStateOf(false) }
    var showStylistDeck by rememberSaveable { mutableStateOf(false) }
    val lookBase = state.model?.look
    if (editingLook && lookBase != null) {
        LookOverrideSheet(base = lookBase, override = state.look, onChange = actions.onLook, onDismiss = { editingLook = false })
    }
    // 试穿记录在列表最后：表头之后是记录行（没有记录时是一行提示）
    val historyRows = if (state.history.isEmpty()) 1 else (state.history.size + HISTORY_COLUMNS - 1) / HISTORY_COLUMNS
    val historyItems by rememberUpdatedState(1 + historyRows)
    LaunchedEffect(scrollToHistory, state.ready) {
        if (!scrollToHistory || !state.ready) return@LaunchedEffect
        // 等数据都读出再滚：服务商、衣物陆续读出时上方会插入卡片（没有图像服务的提示），先算好的位置会落到别的卡片上
        // （发布 v1.0.11 时模拟器冒烟测试停在了“生成视角”卡片）。再等一帧，让排版跟上这次的数据，按最新的排版找试穿记录
        withFrameNanos { }
        val header = snapshotFlow { listState.layoutInfo.totalItemsCount - historyItems }.first { it > 0 }
        listState.animateScrollToItem(header)
        actions.onHistoryShown()
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AtelierBackdrop(Modifier.fillMaxWidth()) {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.tryon_title)) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        scrolledContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                    ),
                    actions = {
                        InteractiveRongrong(
                            mood = if (state.job?.running == true) RongrongMood.STYLING else null,
                            spriteSize = 42.dp,
                        )
                        IconButton(onClick = actions.onManageModels) {
                            AppIcon(R.drawable.ic_mannequin, stringResource(R.string.tryon_manage_models))
                        }
                    },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            if (!state.hasImageProvider) {
                item(key = "provider") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.extraColors.card,
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .atelierFrame(
                                color = MaterialTheme.extraColors.starAmber.copy(alpha = 0.34f),
                                inset = 4.5.dp,
                                cornerRadius = 15.dp,
                            ),
                    ) {
                        Row(
                            Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ill_cat_star),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(62.dp, 54.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    stringResource(R.string.v2_tryon_magic_card_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    stringResource(R.string.v2_tryon_magic_card_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(8.dp))
                                FilledTonalButton(
                                    onClick = actions.onOpenAiSettings,
                                    modifier = Modifier.heightIn(min = 36.dp),
                                ) {
                                    AppIcon(R.drawable.ic_sparkle, null, size = 15.dp)
                                    Spacer(Modifier.width(5.dp))
                                    Text(stringResource(R.string.v2_tryon_magic_card_btn), fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "models") {
                SectionCard(
                    title = stringResource(R.string.tryon_model),
                    action = { CardAction(stringResource(R.string.tryon_manage_models), actions.onManageModels) },
                ) {
                    ModelRow(state = state, onSelect = actions.onSelectModel, onManage = actions.onManageModels)
                    val model = state.model
                    if (model != null && model.frontImage == null && state.modelJobs[model.id]?.running != true) {
                        NoticeCard(
                            text = stringResource(R.string.tryon_need_model_image),
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                            action = { TextButton(onClick = { actions.onEditModel(model.id) }) { Text(stringResource(R.string.tryon_model_generate)) } },
                        )
                    }
                }
            }

            item(key = "garments") {
                val canOpenStylist = state.closetSummaries.size >= 2 || state.garments.size >= 2
                SectionCard(
                    title = stringResource(R.string.tryon_garments) +
                        if (state.worn.isNotEmpty()) " · " + stringResource(R.string.tryon_wearing, state.worn.size) else "",
                    action = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (canOpenStylist) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showStylistDeck = true },
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        AppIcon(R.drawable.ic_sparkle, null, size = 13.dp)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            stringResource(R.string.v2_tryon_ai_stylist_btn),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                            if (state.worn.isNotEmpty()) {
                                CardAction(stringResource(R.string.action_clear), actions.onTakeOffAll)
                            }
                        }
                    },
                ) {
                    GarmentPicker(
                        state = state,
                        onSlot = actions.onSlot,
                        onToggle = actions.onToggle,
                        onMoveLayer = actions.onMoveLayer,
                        onTakeOff = actions.onTakeOff,
                        onOpenWardrobe = actions.onOpenWardrobe,
                    )
                }
            }

            item(key = "background") {
                BackgroundSelectionRow(state.background, state.backgroundId != null, state.backgroundJobs.size, actions.onBackground)
            }
            item(key = "pose") {
                SectionCard(title = stringResource(R.string.pose_section)) {
                    PoseRow(
                        poses = state.poses,
                        selectedId = state.pose?.id,
                        onSelect = actions.onSelectPose,
                        onPreview = actions.onPreviewPose,
                        onCreate = actions.onCreatePose,
                    )
                    PoseHint(state.pose)
                }
            }

            item(key = "options") {
                SectionCard(title = stringResource(R.string.tryon_views)) {
                    Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TryOnView.entries.forEach { view ->
                            TagPill(
                                text = stringResource(view.labelRes()),
                                selected = view in state.views,
                                onClick = { actions.onToggleView(view) },
                            )
                        }
                    }
                    if (state.views.size >= 2) {
                        if (state.imageSets) {
                            Text(
                                stringResource(R.string.tryon_together_sets),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp),
                            )
                        } else {
                            FormSwitchRow(
                                label = stringResource(R.string.tryon_together),
                                checked = state.together,
                                onCheckedChange = actions.onTogether,
                                description = stringResource(R.string.tryon_together_desc),
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                    if (lookBase != null) {
                        LookOverrideRow(
                            base = lookBase,
                            override = state.look,
                            onClick = { editingLook = true },
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    AppTextField(
                        value = state.note,
                        onValueChange = actions.onNote,
                        label = { Text(stringResource(R.string.tryon_note)) },
                        placeholder = { Text(stringResource(R.string.tryon_note_placeholder)) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                    if (state.exceedsReferenceLimit) {
                        NoticeCard(
                            text = stringResource(R.string.tryon_reference_limit, state.maxReferences, state.requiredReferences),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    Button(
                        onClick = actions.onGenerate,
                        enabled = state.canGenerate,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = 46.dp),
                    ) {
                        AppIcon(R.drawable.ic_sparkle, null, size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.tryon_generate))
                    }
                    if (state.views.isNotEmpty()) {
                        Text(
                            if (state.generatesTogether && state.imageSets) {
                                stringResource(R.string.tryon_generate_cost_set, state.views.size, state.rounds * 20, state.rounds * 80)
                            } else {
                                stringResource(R.string.tryon_generate_cost, state.imageCalls, state.rounds * 20, state.rounds * 80)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
                        )
                    }
                }
            }

            state.job?.let { job ->
                item(key = "job") {
                    JobCard(
                        job = job,
                        position = state.jobPosition,
                        otherTasks = state.otherImageTasks,
                        onCancel = { actions.onCancelJob(job.id) },
                        onDismiss = { actions.onDismissJob(job.id) },
                        onRetry = { actions.onRetryJob(job.id) },
                        onOpen = { job.outfitId?.let(actions.onOpenOutfit) },
                        onOpenTasks = actions.onOpenTasks,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                }
            }

            item(key = "history_header") { SectionHeader(stringResource(R.string.tryon_history)) }
            if (state.history.isEmpty()) {
                item(key = "history_empty") {
                    Text(
                        stringResource(R.string.tryon_history_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                items(state.history.chunked(HISTORY_COLUMNS), key = { row -> row.first().id }) { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        row.forEach { outfit ->
                            HistoryTile(outfit, onClick = { actions.onOpenOutfit(outfit.id) }, modifier = Modifier.weight(1f))
                        }
                        repeat(HISTORY_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    if (showStylistDeck) {
        val deckGarments = if (state.closetSummaries.isNotEmpty()) {
            state.closetSummaries
        } else {
            state.garments.distinctBy { it.garmentId }.map { w ->
                GarmentSummary(
                    id = w.garmentId,
                    name = w.name,
                    categoryIds = emptyList(),
                    locationId = null,
                    thumbName = w.thumbName,
                    favorite = false,
                    primaryColor = null,
                    aiStatus = AnalysisStatus.DONE,
                    createdAt = 0L,
                    updatedAt = 0L,
                )
            }
        }
        OutfitDeckSheet(
            garments = deckGarments,
            allGarments = deckGarments,
            taxonomy = state.taxonomy,
            aiConfigured = state.hasChatProvider,
            stylistState = stylistState,
            onStylistWishChange = actions.onStylistWishChange,
            onGenerateAiOutfits = actions.onGenerateAiOutfits,
            onSelectProposal = actions.onSelectStylistProposal,
            onToggleStylistGarment = actions.onToggleStylistGarment,
            onSelectAllStylistGarments = actions.onSelectAllStylistGarments,
            onTogglePinGarment = actions.onTogglePinStylistGarment,
            onOpenAiSettings = {
                showStylistDeck = false
                actions.onOpenAiSettings()
            },
            onDismiss = { showStylistDeck = false },
            onOpenGarment = { id ->
                showStylistDeck = false
                actions.onOpenGarment(id)
            },
            onSendToTryOn = { ids ->
                showStylistDeck = false
                actions.onApplyInspiredGarments(ids)
            },
        )
    }
}

private const val HISTORY_COLUMNS = 2

@Composable
private fun ModelRow(state: TryOnUiState, onSelect: (String) -> Unit, onManage: () -> Unit) {
    val selectedId = state.model?.id
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(state.models, key = { it.id }) { profile ->
            ModelTile(
                profile = profile,
                generating = state.modelJobs[profile.id]?.running == true,
                selected = profile.id == selectedId,
                onClick = { onSelect(profile.id) },
            )
        }
        item(key = "manage") {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(84.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(MaterialTheme.shapes.medium)
                        .border(selectionBorder(false), MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onManage),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(R.drawable.ic_person_add, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    stringResource(R.string.tryon_manage_models),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun GarmentPicker(
    state: TryOnUiState,
    onSlot: (TryOnSlot) -> Unit,
    onToggle: (WearableGarment) -> Unit,
    onMoveLayer: (WearableGarment, Int) -> Unit,
    onTakeOff: (TryOnSlot) -> Unit,
    onOpenWardrobe: () -> Unit,
) {
    if (!state.loading && state.garments.isEmpty()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.tryon_no_garments_title), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.tryon_no_garments_message),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            FilledTonalButton(onClick = onOpenWardrobe) { Text(stringResource(R.string.tryon_go_wardrobe)) }
        }
        return
    }
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(TryOnUiState.SLOTS, key = { it.name }) { slot ->
            val count = state.garmentsFor(slot).size
            TagPill(
                text = if (count > 0) "${slot.localizedLabel()} $count" else slot.localizedLabel(),
                selected = slot == state.slot,
                onClick = { onSlot(slot) },
                leading = if (!state.selection[slot].isNullOrEmpty()) {
                    { AppIcon(R.drawable.ic_check, null, size = 14.dp) }
                } else {
                    null
                },
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    val items = state.garmentsFor(state.slot)
    if (items.isEmpty()) {
        Text(
            stringResource(R.string.tryon_slot_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 30.dp),
        )
        return
    }
    val selected = state.selection[state.slot].orEmpty()
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item(key = "none") {
            TakeOffTile(selected = selected.isEmpty(), onClick = { onTakeOff(state.slot) })
        }
        items(items, key = { it.id }) { garment ->
            GarmentTile(
                garment = garment,
                layer = state.layerOf(state.slot, garment.id),
                // 同一位置选了多件时才显示层次编号
                showLayer = selected.size > 1 && state.slot != TryOnSlot.ACCESSORY,
                onClick = { onToggle(garment) },
            )
        }
    }
    if (selected.size > 1 && state.slot != TryOnSlot.ACCESSORY) Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.tryon_slot_layer_order, state.slot.localizedLabel()), style = MaterialTheme.typography.labelMedium)
        selected.forEachIndexed { i, id ->
            val item = items.firstOrNull { it.id == id } ?: return@forEachIndexed
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}. ${item.name}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                IconButton(onClick = { onMoveLayer(item, -1) }, enabled = i > 0, modifier = Modifier.size(40.dp)) { AppIcon(R.drawable.ic_arrow_upward, stringResource(R.string.parts_move_in, item.name), size = 18.dp) }
                IconButton(onClick = { onMoveLayer(item, 1) }, enabled = i < selected.lastIndex, modifier = Modifier.size(40.dp)) { AppIcon(R.drawable.ic_arrow_downward, stringResource(R.string.parts_move_out, item.name), size = 18.dp) }
            }
        }
    }
    Text(
        stringResource(R.string.tryon_layer_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp),
    )
}

private val TileSize = 76.dp

@Composable
private fun TakeOffTile(selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(TileSize)) {
        Box(
            Modifier
                .size(TileSize)
                .clip(MaterialTheme.shapes.medium)
                .border(selectionBorder(selected), MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(R.drawable.ic_close, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            stringResource(R.string.tryon_take_off),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** 衣物缩略块：[layer] 为选中后的层次（0 为未选中），[showLayer] 时在右上角显示层次编号 */
@Composable
private fun GarmentTile(garment: WearableGarment, layer: Int, showLayer: Boolean, onClick: () -> Unit) {
    val selected = layer > 0
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(TileSize)) {
        Box {
            GarmentPartImage(
                path = garment.thumbName,
                bbox = garment.bbox,
                name = garment.name,
                modifier = Modifier
                    .size(TileSize)
                    .clip(MaterialTheme.shapes.medium)
                    .border(selectionBorder(selected), MaterialTheme.shapes.medium)
                    .clickable(onClick = onClick),
            )
            if (selected && showLayer) {
                val layerText = stringResource(R.string.tryon_layer, layer)
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.extraColors.brand)
                        .semantics { contentDescription = layerText },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        layer.toString(),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Text(
            garment.name,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/**
 * 最近提交的试穿任务。
 * @param position 排队位置（1 起），已开始时为 null
 * @param otherTasks 其他生图任务的数量，大于 0 时显示“后台任务”入口
 */
@Composable
private fun JobCard(
    job: TryOnJob,
    position: Int?,
    otherTasks: Int,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onOpen: () -> Unit,
    onOpenTasks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val done = job.views.values.count { it == StepState.Done }
    val queued = job.running && job.queued
    val title = when {
        queued && position != null -> stringResource(R.string.tryon_progress_queued_at, position)
        queued -> stringResource(R.string.tryon_progress_queued)
        job.running -> stringResource(R.string.tryon_progress_running)
        job.error != null || done == 0 -> stringResource(R.string.tryon_progress_failed)
        job.failedCount > 0 -> stringResource(R.string.tryon_progress_partial)
        else -> stringResource(R.string.tryon_progress_done)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (queued) {
                    AppIcon(R.drawable.ic_hourglass, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 18.dp)
                    Spacer(Modifier.width(10.dp))
                } else if (job.running) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            if (job.title.isNotBlank()) {
                Text(
                    job.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ViewProgressRows(job)
            if (otherTasks > 0) {
                Text(
                    stringResource(R.string.tryon_other_tasks, otherTasks),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clip(MaterialTheme.shapes.small).clickable(onClick = onOpenTasks).padding(vertical = 4.dp),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.align(Alignment.End)) {
                if (job.running) {
                    TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
                } else {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
                    if (job.retryableViews.isNotEmpty()) {
                        TextButton(onClick = onRetry) { Text(stringResource(R.string.tryon_retry_failed, job.retryableViews.size)) }
                    }
                }
                if (job.outfitId != null) {
                    FilledTonalButton(onClick = onOpen) { Text(stringResource(R.string.tryon_view_result)) }
                }
            }
        }
    }
}

@Composable
private fun HistoryTile(outfit: Outfit, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val format = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }
    Column(
        modifier
            .clip(FeedCardShape)
            .background(MaterialTheme.extraColors.card)
            .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, FeedCardShape)
            .clickable(onClick = onClick),
    ) {
        Box(Modifier.padding(start = 5.dp, end = 5.dp, top = 5.dp)) {
            GeneratedImage(
                path = outfit.views.firstOrNull()?.let(outfit::image),
                modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(12.dp)),
                aiGenerated = true,
            )
            if (outfit.views.size > 1) {
                ImageLabel(
                    outfit.views.map { stringResource(it.labelRes()).take(1) }.joinToString("·"),
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                )
            }
        }
        Text(
            outfit.name,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp),
        )
        Text(
            format.format(Date(outfit.createdAt)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 10.dp),
        )
    }
}
