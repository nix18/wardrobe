package io.github.nix18.wardrobe.ui.tryon

import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import io.github.nix18.wardrobe.ui.components.atelier.AtelierBackdrop
import io.github.nix18.wardrobe.ui.components.atelier.BreezePreset
import io.github.nix18.wardrobe.ui.components.atelier.InteractiveRongrong
import io.github.nix18.wardrobe.ui.components.atelier.LocalRongrongWhisper
import io.github.nix18.wardrobe.ui.components.atelier.OutfitDeckSheet
import io.github.nix18.wardrobe.ui.components.atelier.RongrongCatAvatar
import io.github.nix18.wardrobe.ui.components.atelier.RongrongEvent
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import io.github.nix18.wardrobe.ui.components.atelier.RongrongScene
import io.github.nix18.wardrobe.ui.components.atelier.SafePeriodicMotionEffect
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.breezeCard
import io.github.nix18.wardrobe.ui.components.atelier.rememberMotionAllowed
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.tactilePress
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
import androidx.compose.material3.ButtonDefaults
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
import io.github.nix18.wardrobe.core.model.LookOverride
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.PoseGuide
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.ai.AiStylistUiState
import io.github.nix18.wardrobe.data.ai.StylistDeckPiece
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
import io.github.nix18.wardrobe.ui.components.PillSearchField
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
    onOpenPiece: (String, String?) -> Unit = { id, _ -> onOpenGarment(id) },
    viewModel: TryOnViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val stylistState by viewModel.stylistState.collectAsStateWithLifecycle()
    val showHistory by viewModel.showHistory.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val languageTag = LocalConfiguration.current.locales[0]?.toLanguageTag().orEmpty().ifBlank { "zh-CN" }
    var dispatchedEvent by remember { mutableStateOf<TryOnDispatchedEvent?>(null) }
    var dispatchToken by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbar.showSnackbar(context.getString(it)) } }
    LaunchedEffect(Unit) {
        viewModel.dispatched.collect { event ->
            dispatchedEvent = event
            dispatchToken++
        }
    }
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
            onOpenPiece = onOpenPiece,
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
            onHistoryQuery = viewModel::setHistoryQuery,
            onHistoryPage = viewModel::setHistoryPage,
        ),
        scrollToHistory = showHistory,
        dispatchedEvent = dispatchedEvent,
        dispatchToken = dispatchToken,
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
    val onOpenPiece: (String, String?) -> Unit = { _, _ -> },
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
    val onApplyInspiredGarments: (List<WornGarment>) -> Unit = {},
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
    val onHistoryQuery: (String) -> Unit = {},
    val onHistoryPage: (Int) -> Unit = {},
)

/** [scrollToHistory] 为 true 时滚到试穿记录，完成后调用 [TryOnActions.onHistoryShown] */
@Composable
internal fun TryOnContent(
    state: TryOnUiState,
    snackbar: SnackbarHostState,
    actions: TryOnActions,
    scrollToHistory: Boolean = false,
    stylistState: AiStylistUiState = AiStylistUiState(),
    dispatchedEvent: TryOnDispatchedEvent? = null,
    dispatchToken: Int = 0,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val whisper = LocalRongrongWhisper.current
    var buttonSent by remember(dispatchToken) { mutableStateOf(dispatchToken > 0 && dispatchedEvent != null) }
    var bannerVisible by remember(dispatchToken) { mutableStateOf(dispatchToken > 0 && dispatchedEvent != null) }

    LaunchedEffect(dispatchToken) {
        if (dispatchToken <= 0 || dispatchedEvent == null) return@LaunchedEffect
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        whisper?.onEvent(RongrongEvent.TRYON_DISPATCH, RongrongScene.TRY_ON)
        delay(2600)
        buttonSent = false
        delay(1600)
        bannerVisible = false
    }
    LaunchedEffect(dispatchToken, state.job?.id) {
        if (dispatchToken <= 0 || dispatchedEvent == null || state.job == null) return@LaunchedEffect
        withFrameNanos { }
        val jobVisible = listState.layoutInfo.visibleItemsInfo.any { it.key == "job" }
        if (!jobVisible) {
            val jobIndex = (if (!state.hasImageProvider) 1 else 0) + 5
            if (jobIndex in 0 until listState.layoutInfo.totalItemsCount) {
                listState.animateScrollToItem(jobIndex)
            }
        }
    }
    var editingLook by rememberSaveable { mutableStateOf(false) }
    var showStylistDeck by rememberSaveable { mutableStateOf(false) }
    val lookBase = state.model?.look
    if (editingLook && lookBase != null) {
        LookOverrideSheet(base = lookBase, override = state.look, onChange = actions.onLook, onDismiss = { editingLook = false })
    }
    val filteredHistory = remember(
        state.history,
        state.historyQuery,
        state.garments,
        state.models,
        state.poses,
        state.backgrounds,
    ) {
        state.filterHistory()
    }
    val historyPageCount = ((filteredHistory.size + TryOnUiState.HISTORY_PAGE_SIZE - 1) / TryOnUiState.HISTORY_PAGE_SIZE)
        .coerceAtLeast(1)
    val currentHistoryPage = state.historyPage.coerceIn(0, historyPageCount - 1)
    val pagedHistory = remember(filteredHistory, currentHistoryPage) {
        filteredHistory
            .drop(currentHistoryPage * TryOnUiState.HISTORY_PAGE_SIZE)
            .take(TryOnUiState.HISTORY_PAGE_SIZE)
    }
    val pagedHistoryRows = remember(pagedHistory) { pagedHistory.chunked(HISTORY_COLUMNS) }
    val showHistoryPager = state.history.isNotEmpty() && pagedHistory.isNotEmpty() && historyPageCount > 1

    // 试穿记录在列表最后：表头（含搜索框）之后是当前页记录行（空记录或无匹配时为 1 行卡片）+ 可选分页条
    val bodyItemCount = if (state.history.isEmpty() || pagedHistory.isEmpty()) 1 else pagedHistoryRows.size
    val pagerItemCount = if (showHistoryPager) 1 else 0
    val historyItems by rememberUpdatedState(1 + bodyItemCount + pagerItemCount)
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
                            scene = RongrongScene.TRY_ON,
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
        Box(Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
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
                                painter = painterResource(R.drawable.ill_camellia_mannequin),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(58.dp, 58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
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
                val canOpenStylist = state.deckPieces.size >= 2 || state.garments.size >= 2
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
                                        .tactileClickable(preset = TactilePreset.PetalPill, clipShape = CircleShape) {
                                            showStylistDeck = true
                                            whisper?.onEvent(RongrongEvent.INSPIRATION_OPEN, RongrongScene.TRY_ON)
                                        },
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
                        onToggle = { g ->
                            val wasSelected = g.id in state.selection[g.slot].orEmpty()
                            actions.onToggle(g)
                            if (!wasSelected) whisper?.onEvent(RongrongEvent.TRYON_PICK_GARMENT, RongrongScene.TRY_ON)
                        },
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
                    TryOnBiuGenerateButton(
                        enabled = state.canGenerate,
                        sent = buttonSent,
                        queued = dispatchedEvent?.queued == true,
                        dispatchToken = dispatchToken,
                        onClick = actions.onGenerate,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    )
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

            item(key = "history_header") {
                Column {
                    SectionHeader(
                        text = stringResource(R.string.tryon_history),
                        action = {
                            if (state.history.isNotEmpty()) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                    contentColor = MaterialTheme.extraColors.brand,
                                    modifier = Modifier.padding(end = 8.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.v2_history_count_badge, filteredHistory.size),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        },
                    )
                    if (state.history.isNotEmpty()) {
                        PillSearchField(
                            value = state.historyQuery,
                            onValueChange = actions.onHistoryQuery,
                            placeholder = stringResource(R.string.v2_history_search_hint),
                            leading = {
                                AppIcon(
                                    R.drawable.ic_search,
                                    null,
                                    tint = MaterialTheme.extraColors.brand,
                                    size = 18.dp,
                                )
                            },
                            trailing = {
                                if (state.historyQuery.isNotBlank()) {
                                    IconButton(
                                        onClick = { actions.onHistoryQuery("") },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        AppIcon(
                                            R.drawable.ic_close,
                                            stringResource(R.string.action_clear),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            size = 16.dp,
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 2.dp),
                        )
                    }
                }
            }
            if (state.history.isEmpty()) {
                item(key = "history_empty") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.extraColors.card,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ill_camellia_mannequin),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                stringResource(R.string.tryon_history_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            } else if (pagedHistory.isEmpty()) {
                item(key = "history_search_empty") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.extraColors.card,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppIcon(
                                R.drawable.ic_camellia_blossom,
                                null,
                                tint = MaterialTheme.extraColors.brand,
                                size = 20.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.v2_history_search_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { actions.onHistoryQuery("") }) {
                                Text(stringResource(R.string.action_clear))
                            }
                        }
                    }
                }
            } else {
                items(pagedHistoryRows, key = { row -> row.first().id }) { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        row.forEachIndexed { colIdx, outfit ->
                            HistoryTile(
                                outfit = outfit,
                                colIdx = colIdx,
                                onClick = { actions.onOpenOutfit(outfit.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(HISTORY_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (showHistoryPager) {
                    item(key = "history_pager") {
                        CamelliaHistoryPager(
                            currentPage = currentHistoryPage,
                            pageCount = historyPageCount,
                            onSelectPage = actions.onHistoryPage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = bannerVisible && dispatchedEvent != null,
            enter = slideInVertically { -it } + fadeIn(tween(220)),
            exit = slideOutVertically { -it } + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            dispatchedEvent?.let { evt ->
                TryOnDispatchedBanner(
                    event = evt,
                    onViewProgress = {
                        bannerVisible = false
                        val jobIndex = (if (!state.hasImageProvider) 1 else 0) + 5
                        if (state.job != null && jobIndex in 0 until listState.layoutInfo.totalItemsCount) {
                            coroutineScope.launch { listState.animateScrollToItem(jobIndex) }
                        } else {
                            actions.onOpenTasks()
                        }
                    },
                    onDismiss = { bannerVisible = false },
                )
            }
        }
        }
    }

    if (showStylistDeck) {
        val deckPieces = if (state.deckPieces.isNotEmpty()) {
            state.deckPieces
        } else {
            state.garments.filter { it.slot != TryOnSlot.NONE }.map { w ->
                StylistDeckPiece(
                    key = w.id,
                    worn = w.worn,
                    garmentId = w.garmentId,
                    partId = w.partId,
                    name = w.name,
                    thumbName = w.thumbName,
                    bbox = w.bbox,
                    slot = w.slot,
                    categoryIds = emptyList(),
                )
            }
        }
        OutfitDeckSheet(
            pieces = deckPieces,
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
            onOpenPiece = { id, partId ->
                showStylistDeck = false
                actions.onOpenPiece(id, partId)
            },
            onSendToTryOn = { items ->
                showStylistDeck = false
                actions.onApplyInspiredGarments(items)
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
private fun CamelliaHistoryPager(
    currentPage: Int,
    pageCount: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val windowSize = 5
    val half = windowSize / 2
    val startPage = (currentPage - half).coerceAtLeast(0).coerceAtMost((pageCount - windowSize).coerceAtLeast(0))
    val endPage = (startPage + windowSize - 1).coerceAtMost(pageCount - 1)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Surface(
            shape = CircleShape,
            color = extra.card,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val canPrev = currentPage > 0
                Surface(
                    shape = CircleShape,
                    color = if (canPrev) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier
                        .size(32.dp)
                        .tactileClickable(
                            preset = TactilePreset.RoundButton,
                            enabled = canPrev,
                            clipShape = CircleShape,
                        ) { onSelectPage(currentPage - 1) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            R.drawable.ic_chevron_left,
                            stringResource(R.string.v2_history_prev),
                            tint = if (canPrev) extra.brand else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            size = 18.dp,
                        )
                    }
                }

                for (p in startPage..endPage) {
                    val active = p == currentPage
                    Surface(
                        shape = CircleShape,
                        color = if (active) extra.brand else androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .height(30.dp)
                            .width(if (p >= 9) 34.dp else 30.dp)
                            .tactileClickable(
                                preset = TactilePreset.RoundButton,
                                clipShape = CircleShape,
                            ) { onSelectPage(p) },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = (p + 1).toString(),
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }

                val canNext = currentPage < pageCount - 1
                Surface(
                    shape = CircleShape,
                    color = if (canNext) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier
                        .size(32.dp)
                        .tactileClickable(
                            preset = TactilePreset.RoundButton,
                            enabled = canNext,
                            clipShape = CircleShape,
                        ) { onSelectPage(currentPage + 1) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            R.drawable.ic_chevron_right,
                            stringResource(R.string.v2_history_next),
                            tint = if (canNext) extra.brand else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            size = 18.dp,
                        )
                    }
                }
            }
        }
    }
}

private enum class FittingCardOrnament(val pivot: TransformOrigin) {
    /** 款式 A：迷你复古黄铜小衣架挂钩 */
    MINI_BRASS_HANGER(TransformOrigin(0.50f, 0.02f)),
    /** 款式 B：丝带蝴蝶结金别针 */
    RIBBON_BROOCH_PIN(TransformOrigin(0.42f, 0.04f)),
    /** 款式 C：成衣折边织唛挂耳（带双十字红线缝扣） */
    WOVEN_LOOP_TAB(TransformOrigin(0.50f, 0.03f)),
}

/**
 * 衣帽间穿搭定妆卡（个性化试穿记录卡片）：
 * - 顶端按记录稳定散列呈现黄铜小衣架、蝴蝶结金别针或成衣织唛挂耳；
 * - 接入微风 + 重力传感器 + 手指点按钟摆轻颤物理效果，绕顶部挂点自然摆动。
 */
@Composable
private fun HistoryTile(
    outfit: Outfit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colIdx: Int = 0,
) {
    val extra = MaterialTheme.extraColors
    val scheme = MaterialTheme.colorScheme
    val format = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }
    val ornaments = FittingCardOrnament.entries
    val ornament = remember(outfit.id) {
        ornaments[(outfit.id.hashCode().ushr(1)) % ornaments.size]
    }
    val restingTilt = if (colIdx % 2 == 0) -0.65f else 0.65f
    val interactionSource = remember(outfit.id) { MutableInteractionSource() }

    Box(
        modifier = modifier.breezeCard(
            phaseKey = "outfit_${outfit.id}",
            interactionSource = interactionSource,
            preset = BreezePreset.FittingHangtag,
            pivotOverride = ornament.pivot,
            restingTiltDeg = restingTilt,
        ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .padding(top = 11.dp)
                .shadow(2.5.dp, FeedCardShape, ambientColor = extra.paperShadow, spotColor = extra.paperShadow)
                .clip(FeedCardShape)
                .background(extra.card)
                .border(0.75.dp, scheme.outlineVariant, FeedCardShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick,
                ),
        ) {
            Box(Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp)) {
                GeneratedImage(
                    path = outfit.views.firstOrNull()?.let(outfit::image),
                    modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(12.dp)),
                    aiGenerated = true,
                )
                // 四角极淡取景器对焦微角线
                Canvas(Modifier.matchParentSize().padding(5.dp)) {
                    val tick = 6.dp.toPx()
                    val tickColor = Color.White.copy(alpha = 0.42f)
                    val sw = 0.9.dp.toPx()
                    drawLine(tickColor, Offset(0f, 0f), Offset(tick, 0f), sw)
                    drawLine(tickColor, Offset(0f, 0f), Offset(0f, tick), sw)
                    drawLine(tickColor, Offset(size.width, 0f), Offset(size.width - tick, 0f), sw)
                    drawLine(tickColor, Offset(size.width, 0f), Offset(size.width, tick), sw)
                }
                if (outfit.views.size > 1) {
                    ViewAngleMiniHangtag(
                        text = outfit.views.map { stringResource(it.labelRes()).take(1) }.joinToString("·"),
                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                    )
                }
            }
            Text(
                outfit.name,
                fontSize = 13.8.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp),
            )
            // 缝纫虚线分割线 + 复古日期戳与单品计数章
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .height(1.dp),
            ) {
                drawLine(
                    color = scheme.outlineVariant,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 0.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.5.dp.toPx(), 2.8.dp.toPx())),
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "✦ " + format.format(Date(outfit.createdAt)),
                    fontSize = 11.sp,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                val pieceCount = outfit.worn.size
                if (pieceCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = scheme.primaryContainer.copy(alpha = 0.65f),
                        contentColor = extra.brand,
                    ) {
                        Text(
                            text = stringResource(R.string.v2_history_piece_count, pieceCount),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
                        )
                    }
                }
            }
        }

        // 顶端衣帽间立体挂件
        FittingCardTopOrnament(ornament = ornament)
    }
}

@Composable
private fun FittingCardTopOrnament(ornament: FittingCardOrnament) {
    val extra = MaterialTheme.extraColors
    when (ornament) {
        FittingCardOrnament.MINI_BRASS_HANGER -> Canvas(Modifier.size(32.dp, 15.dp)) {
            val cx = size.width / 2f
            val gold = extra.starAmber
            drawArc(
                color = gold,
                startAngle = 180f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(cx - 3.dp.toPx(), 0.8.dp.toPx()),
                size = Size(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
            )
            val shoulder = Path().apply {
                moveTo(cx, 6.8.dp.toPx())
                lineTo(3.dp.toPx(), 13.dp.toPx())
                lineTo(size.width - 3.dp.toPx(), 13.dp.toPx())
                close()
            }
            drawPath(shoulder, gold, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(gold, radius = 1.8.dp.toPx(), center = Offset(cx, 13.dp.toPx()))
        }
        FittingCardOrnament.RIBBON_BROOCH_PIN -> Canvas(
            Modifier
                .size(30.dp, 14.dp)
                .offset(x = (-8).dp, y = 2.dp),
        ) {
            val cx = size.width / 2f
            val cy = 8.dp.toPx()
            drawLine(
                color = extra.starAmber,
                start = Offset(2.dp.toPx(), cy),
                end = Offset(size.width - 2.dp.toPx(), cy),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round,
            )
            val left = Path().apply {
                moveTo(cx, cy)
                cubicTo(cx - 6.dp.toPx(), cy - 4.dp.toPx(), cx - 6.5.dp.toPx(), cy + 3.5.dp.toPx(), cx, cy + 1.dp.toPx())
                close()
            }
            val right = Path().apply {
                moveTo(cx, cy)
                cubicTo(cx + 6.dp.toPx(), cy - 4.dp.toPx(), cx + 6.5.dp.toPx(), cy + 3.5.dp.toPx(), cx, cy + 1.dp.toPx())
                close()
            }
            drawPath(left, extra.brand)
            drawPath(right, extra.brand)
            drawCircle(Color(0xFFFFF8F0), radius = 1.5.dp.toPx(), center = Offset(cx, cy + 0.3.dp.toPx()))
        }
        FittingCardOrnament.WOVEN_LOOP_TAB -> Canvas(Modifier.size(18.dp, 14.dp)) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = extra.starAmberSoft,
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
            drawRoundRect(
                color = extra.starAmber.copy(alpha = 0.65f),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 0.85.dp.toPx()),
            )
            // 双十字手工锁线针脚 × ×
            listOf(w * 0.34f, w * 0.66f).forEach { sx ->
                val sy = h - 3.dp.toPx()
                val d = 1.6.dp.toPx()
                drawLine(extra.brand, Offset(sx - d, sy - d), Offset(sx + d, sy + d), 1.05.dp.toPx(), StrokeCap.Round)
                drawLine(extra.brand, Offset(sx + d, sy - d), Offset(sx - d, sy + d), 1.05.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}

/** 迷你穿孔吊牌式视角角标（正·侧·背） */
@Composable
private fun ViewAngleMiniHangtag(
    text: String,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp),
        color = extra.imageLabel,
        contentColor = Color.White,
        border = BorderStroke(0.6.dp, extra.starAmber.copy(alpha = 0.55f)),
    ) {
        Row(
            Modifier.padding(start = 6.dp, end = 8.dp, top = 2.5.dp, bottom = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(extra.starAmber),
            )
            Spacer(Modifier.width(4.dp))
            Text(text, fontSize = 10.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private val SentSageColor = Color(0xFF5D8A6E)

/**
 * 试穿发射主按钮（「Biu~」纸飞机星芒飞跃 + 莫兰迪鼠尾草绿已发送胶囊变身）：
 * - 点击提交成功后立即触发弹性微跃、纸飞机弧线飞星尾迹与花瓣绽放；
 * - 按钮短时切换为「Biu~ 已发往试衣镜 ✨」，消除用户不知任务已发出的迟疑感。
 */
@Composable
internal fun TryOnBiuGenerateButton(
    enabled: Boolean,
    sent: Boolean,
    queued: Boolean,
    dispatchToken: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val motionAllowed = rememberMotionAllowed()
    val containerColor by animateColorAsState(
        targetValue = if (sent) SentSageColor else extra.brand,
        animationSpec = tween(240),
        label = "biu-btn-color",
    )
    val contentColor by animateColorAsState(
        targetValue = if (sent) Color.White else MaterialTheme.colorScheme.onPrimary,
        animationSpec = tween(240),
        label = "biu-btn-content-color",
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (sent) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "biu-btn-scale",
    )
    val flightAnim = remember { Animatable(0f) }
    var lastFlownToken by remember { mutableIntStateOf(dispatchToken) }
    LaunchedEffect(dispatchToken) {
        if (dispatchToken <= 0 || dispatchToken == lastFlownToken) return@LaunchedEffect
        lastFlownToken = dispatchToken
        if (!motionAllowed || currentCoroutineContext()[InfiniteAnimationPolicy] != null) return@LaunchedEffect
        try {
            flightAnim.snapTo(0.01f)
            flightAnim.animateTo(1f, tween(durationMillis = 780, easing = FastOutSlowInEasing))
        } finally {
            flightAnim.snapTo(0f)
        }
    }
    val flight = flightAnim.value

    val btnInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            interactionSource = btnInteraction,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .tactilePress(btnInteraction, TactilePreset.PrimaryButton, enabled = enabled)
                .graphicsLayer {
                    scaleX = buttonScale
                    scaleY = buttonScale
                },
        ) {
            AnimatedContent(
                targetState = sent to queued,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "biu-btn-content",
            ) { (isSent, isQueued) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(
                        id = if (isSent) R.drawable.ic_paper_plane_biu else R.drawable.ic_camellia_blossom,
                        contentDescription = null,
                        size = 18.dp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            isSent && isQueued -> stringResource(R.string.v2_tryon_biu_btn_queued)
                            isSent -> stringResource(R.string.v2_tryon_biu_btn_sent)
                            else -> stringResource(R.string.tryon_generate)
                        },
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (flight in 0.01f..0.99f) {
            val rose = extra.brand
            val gold = extra.starAmber
            val blush = extra.spriteBlush
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { clip = false },
            ) {
                val start = Offset(size.width * 0.34f, size.height * 0.50f)
                val control = Offset(size.width * 0.62f, -size.height * 0.95f)
                val end = Offset(size.width * 0.94f, -size.height * 0.72f)

                fun quadAt(t: Float): Offset {
                    val u = 1f - t
                    return Offset(
                        x = u * u * start.x + 2f * u * t * control.x + t * t * end.x,
                        y = u * u * start.y + 2f * u * t * control.y + t * t * end.y,
                    )
                }

                // 渐隐香槟金星尘飞行尾迹
                val trailStart = (flight - 0.36f).coerceAtLeast(0f)
                val trailPath = Path()
                val steps = 14
                for (i in 0..steps) {
                    val t = trailStart + (flight - trailStart) * (i / steps.toFloat())
                    val pt = quadAt(t)
                    if (i == 0) trailPath.moveTo(pt.x, pt.y) else trailPath.lineTo(pt.x, pt.y)
                }
                val fade = (1f - flight * 0.72f).coerceIn(0f, 1f)
                drawPath(
                    path = trailPath,
                    color = gold.copy(alpha = 0.78f * fade),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                )

                // 四散绽放的山茶粉与暖金星芒粒子
                val palette = listOf(rose, gold, SentSageColor, blush)
                for (i in 0 until 8) {
                    val angle = (i * 45.0 + 18.0) * PI / 180.0
                    val radius = (12.dp.toPx() + (i % 3) * 9.dp.toPx()) * flight
                    val origin = quadAt((flight * 0.7f).coerceAtMost(1f))
                    val sx = origin.x + cos(angle).toFloat() * radius
                    val sy = origin.y + sin(angle).toFloat() * radius * 0.72f
                    val starAlpha = (1f - flight).coerceIn(0f, 1f)
                    val c = palette[i % palette.size].copy(alpha = 0.88f * starAlpha)
                    val r = (3.6f - (i % 2) * 0.9f).dp.toPx() * (0.65f + 0.35f * (1f - flight))
                    if (i % 2 == 0) {
                        val star = Path().apply {
                            moveTo(sx, sy - r)
                            lineTo(sx + r * 0.32f, sy - r * 0.32f)
                            lineTo(sx + r, sy)
                            lineTo(sx + r * 0.32f, sy + r * 0.32f)
                            lineTo(sx, sy + r)
                            lineTo(sx - r * 0.32f, sy + r * 0.32f)
                            lineTo(sx - r, sy)
                            lineTo(sx - r * 0.32f, sy - r * 0.32f)
                            close()
                        }
                        drawPath(star, c)
                    } else {
                        drawCircle(c, radius = r * 0.65f, center = Offset(sx, sy))
                    }
                }

                // 弧线前端领航的折纸小飞机
                val head = quadAt(flight)
                val prev = quadAt((flight - 0.04f).coerceAtLeast(0f))
                val angleDeg = (atan2(head.y - prev.y, head.x - prev.x) * 180f / PI.toFloat())
                val planeLen = 11.dp.toPx()
                rotate(degrees = angleDeg, pivot = head) {
                    val plane = Path().apply {
                        moveTo(head.x + planeLen * 0.7f, head.y)
                        lineTo(head.x - planeLen * 0.6f, head.y - planeLen * 0.45f)
                        lineTo(head.x - planeLen * 0.3f, head.y)
                        lineTo(head.x - planeLen * 0.6f, head.y + planeLen * 0.45f)
                        close()
                    }
                    drawPath(plane, rose.copy(alpha = (1.15f - flight).coerceIn(0f, 1f)))
                }
            }
        }
    }
}

/**
 * 试穿任务发出后的顶部法式山茶花快捷反馈浮层胶囊：
 * 即刻告知用户「Biu~ 试穿任务已发出」及所选单品/视角数，并提供一键「看进度」跳转。
 */
@Composable
internal fun TryOnDispatchedBanner(
    event: TryOnDispatchedEvent,
    onViewProgress: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = extra.card,
        border = BorderStroke(0.9.dp, extra.brand.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = extra.paperShadow, spotColor = extra.paperShadow)
            .atelierFrame(
                color = extra.starAmber.copy(alpha = 0.38f),
                inset = 4.dp,
                cornerRadius = 18.dp,
            ),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RongrongCatAvatar(
                mood = RongrongMood.STYLING,
                purring = true,
                size = 36.dp,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        if (event.queued) R.string.v2_tryon_biu_toast_queued_title else R.string.v2_tryon_biu_toast_title,
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.v2_tryon_biu_toast_sub, event.title, event.viewCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .tactileClickable(preset = TactilePreset.PetalPill, clipShape = CircleShape, onClick = onViewProgress),
            ) {
                Text(
                    text = stringResource(R.string.v2_tryon_biu_view_progress),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(30.dp),
            ) {
                AppIcon(
                    R.drawable.ic_close,
                    stringResource(R.string.action_close),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    size = 15.dp,
                )
            }
        }
    }
}
