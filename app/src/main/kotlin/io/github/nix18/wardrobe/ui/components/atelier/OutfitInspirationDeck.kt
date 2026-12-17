package io.github.nix18.wardrobe.ui.components.atelier

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.ai.AiStylistUiState
import io.github.nix18.wardrobe.data.ai.StylistDeckPiece
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.GarmentPartImage
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.localizedNames
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class OutfitDeckMode {
    AI_STYLIST,
    CARD_FLIP,
}

/**
 * 衣柜首页顶部「AI 灵感搭配 & 随心翻牌」水彩拼贴入口卡。
 */
@Composable
fun TodayInspirationBanner(
    onOpenDeck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val bannerShape = RoundedCornerShape(19.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .tactileClickable(
                preset = TactilePreset.SoftCard,
                role = Role.Button,
                clipShape = bannerShape,
                onClick = onOpenDeck,
            )
            .atelierFrame(
                color = extra.starAmber.copy(alpha = 0.36f),
                inset = 4.5.dp,
                cornerRadius = 15.dp,
                strokeWidth = 0.85.dp,
            ),
        shape = bannerShape,
        color = extra.card,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ill_ootd_moodboard),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp, 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.v2_today_banner_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.v2_today_banner_sub),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = extra.brand,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(R.drawable.ic_sparkle, null, size = 14.dp)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.v2_today_banner_cta),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

private data class DealtOutfitSpread(
    val topOrDress: StylistDeckPiece?,
    val isOnePieceDress: Boolean,
    val bottom: StylistDeckPiece?,
    val extraPiece: StylistDeckPiece?,
) {
    fun checkedWorn(includeTop: Boolean, includeBottom: Boolean, includeExtra: Boolean): List<WornGarment> =
        listOfNotNull(
            topOrDress?.takeIf { includeTop }?.worn,
            bottom?.takeIf { includeBottom && !isOnePieceDress }?.worn,
            extraPiece?.takeIf { includeExtra }?.worn,
        ).distinctBy { it.key }
}

/**
 * 原创「AI 穿搭灵感手帐桌（AI Outfit Stylist + 3D Lookbook Card Flip）」底部弹层：
 * - [pieces] 与试穿页严格同源（由 `TryOnResolver.resolveParts` 生成），保留多件穿搭照中各单品的独立 [WornGarment] 与 [StylistDeckPiece.bbox]，
 *   并排除所有已禁用或非试穿单品。
 */
@Composable
fun OutfitDeckSheet(
    pieces: List<StylistDeckPiece>,
    taxonomy: TaxonomySnapshot,
    aiConfigured: Boolean = false,
    stylistState: AiStylistUiState = AiStylistUiState(),
    onStylistWishChange: (String) -> Unit = {},
    onGenerateAiOutfits: (String?) -> Unit = {},
    onSelectProposal: (Int) -> Unit = {},
    onToggleStylistGarment: (String) -> Unit = {},
    onSelectAllStylistGarments: () -> Unit = {},
    onTogglePinGarment: (String) -> Unit = {},
    onOpenAiSettings: () -> Unit = {},
    onDismiss: () -> Unit,
    onOpenPiece: (garmentId: String, partId: String?) -> Unit,
    onSendToTryOn: (List<WornGarment>) -> Unit,
) {
    val pieceByKey = remember(pieces) { pieces.associateBy { it.key } }
    var mode by rememberSaveable { mutableStateOf(OutfitDeckMode.AI_STYLIST) }

    AppBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.v2_deck_title),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DeckModeTabs(
                mode = mode,
                onSelect = { mode = it },
            )

            BreezeContentSwitch(
                targetState = mode,
                directionOf = { initial, target -> if (target.ordinal >= initial.ordinal) 1 else -1 },
                animateSize = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds(),
            ) { targetMode ->
                when (targetMode) {
                    OutfitDeckMode.AI_STYLIST -> AiStylistDeckBody(
                        aiConfigured = aiConfigured,
                        stylistState = stylistState,
                        pieceByKey = pieceByKey,
                        taxonomy = taxonomy,
                        onWishChange = onStylistWishChange,
                        onGenerate = onGenerateAiOutfits,
                        onSelectProposal = onSelectProposal,
                        onToggleGarment = onToggleStylistGarment,
                        onSelectAllGarments = onSelectAllStylistGarments,
                        onTogglePin = onTogglePinGarment,
                        onOpenAiSettings = onOpenAiSettings,
                        onSwitchToFlip = { mode = OutfitDeckMode.CARD_FLIP },
                        onOpenPiece = onOpenPiece,
                        onSendToTryOn = onSendToTryOn,
                    )
                    OutfitDeckMode.CARD_FLIP -> CardFlipDeckBody(
                        pieces = pieces,
                        onOpenPiece = onOpenPiece,
                        onSendToTryOn = onSendToTryOn,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeckModeTabs(
    mode: OutfitDeckMode,
    onSelect: (OutfitDeckMode) -> Unit,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val items = listOf(
                OutfitDeckMode.AI_STYLIST to stringResource(R.string.v2_stylist_tab_ai),
                OutfitDeckMode.CARD_FLIP to stringResource(R.string.v2_stylist_tab_flip),
            )
            items.forEach { (itemMode, label) ->
                val selected = mode == itemMode
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = if (selected) extra.card else Color.Transparent,
                    shadowElevation = if (selected) 1.5.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .tactileClickable(
                            preset = TactilePreset.PetalPill,
                            role = Role.Tab,
                            clipShape = RoundedCornerShape(11.dp),
                        ) { onSelect(itemMode) },
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) extra.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AiStylistDeckBody(
    aiConfigured: Boolean,
    stylistState: AiStylistUiState,
    pieceByKey: Map<String, StylistDeckPiece>,
    taxonomy: TaxonomySnapshot,
    onWishChange: (String) -> Unit,
    onGenerate: (String?) -> Unit,
    onSelectProposal: (Int) -> Unit,
    onToggleGarment: (String) -> Unit,
    onSelectAllGarments: () -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenAiSettings: () -> Unit,
    onSwitchToFlip: () -> Unit,
    onOpenPiece: (garmentId: String, partId: String?) -> Unit,
    onSendToTryOn: (List<WornGarment>) -> Unit,
) {
    val extra = MaterialTheme.extraColors
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!aiConfigured) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = extra.card,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .atelierFrame(
                        color = extra.starAmber.copy(alpha = 0.36f),
                        inset = 4.5.dp,
                        cornerRadius = 15.dp,
                    ),
            ) {
                Column(
                    Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ill_ootd_moodboard),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp, 52.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.v2_stylist_no_ai_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = stringResource(R.string.v2_stylist_no_ai_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    val setupBtnInteraction = remember { MutableInteractionSource() }
                    val flipLinkInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onOpenAiSettings,
                        interactionSource = setupBtnInteraction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extra.brand,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .tactilePress(setupBtnInteraction, TactilePreset.PrimaryButton),
                    ) {
                        AppIcon(R.drawable.ic_sparkle, null, size = 16.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.v2_tryon_magic_card_btn), fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(
                        onClick = onSwitchToFlip,
                        interactionSource = flipLinkInteraction,
                        modifier = Modifier.tactilePress(flipLinkInteraction, TactilePreset.PetalPill),
                    ) {
                        Text(stringResource(R.string.v2_stylist_no_ai_flip_btn), fontSize = 12.5.sp)
                    }
                }
            }
            return@Column
        }

    val scenes = listOf(
        "🌸" to stringResource(R.string.v2_stylist_scene_date),
        "💼" to stringResource(R.string.v2_stylist_scene_work),
        "🎨" to stringResource(R.string.v2_stylist_scene_art),
        "🍃" to stringResource(R.string.v2_stylist_scene_layer),
        "☀️" to stringResource(R.string.v2_stylist_scene_weekend),
    )
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        scenes.forEach { (emoji, label) ->
            val selected = stylistState.wish.trim() == label
            TagPill(
                text = "$emoji $label",
                selected = selected,
                onClick = {
                    val nextWish = if (selected) "" else label
                    onWishChange(nextWish)
                },
            )
        }
    }

    AppTextField(
        value = stylistState.wish,
        onValueChange = onWishChange,
        label = { Text(stringResource(R.string.v2_stylist_wish_label)) },
        placeholder = { Text(stringResource(R.string.v2_stylist_wish_placeholder)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    val pinnedPieces = stylistState.pinnedIds.mapNotNull { pieceByKey[it] }
    if (pinnedPieces.isNotEmpty()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "📌 " + stringResource(R.string.v2_stylist_pinned_prefix),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            pinnedPieces.forEach { p ->
                TagPill(
                    text = "${p.name} ×",
                    selected = true,
                    onClick = { onTogglePin(p.key) },
                )
            }
        }
    }

    when {
        stylistState.generating -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .atelierFrame(
                        color = extra.starAmber.copy(alpha = 0.34f),
                        inset = 4.dp,
                        cornerRadius = 14.dp,
                    ),
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RongrongCatAvatar(mood = RongrongMood.STYLING, purring = true, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.v2_stylist_loading),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.2.dp,
                        color = extra.brand,
                    )
                }
            }
        }

        stylistState.error != null -> {
            val errMsg = when (stylistState.error) {
                "EMPTY_WEARABLE" -> stringResource(R.string.v2_stylist_err_few_items)
                "NO_PROPOSALS" -> stringResource(R.string.v2_stylist_err_empty_result)
                else -> stylistState.error
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = errMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    val retryInteraction = remember { MutableInteractionSource() }
                    FilledTonalButton(
                        onClick = { onGenerate(null) },
                        interactionSource = retryInteraction,
                        modifier = Modifier.tactilePress(retryInteraction, TactilePreset.PetalPill),
                    ) {
                        Text(stringResource(R.string.action_retry), fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (stylistState.proposals.isEmpty() && !stylistState.generating) {
        val genInteraction = remember { MutableInteractionSource() }
        Button(
            onClick = { onGenerate(null) },
            interactionSource = genInteraction,
            colors = ButtonDefaults.buttonColors(
                containerColor = extra.brand,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .tactilePress(genInteraction, TactilePreset.PrimaryButton),
        ) {
            AppIcon(R.drawable.ic_sparkle, null, size = 17.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.v2_stylist_generate_cta),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }

    val activeProposal = stylistState.activeProposal
    if (activeProposal != null && !stylistState.generating) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                stylistState.proposals.forEachIndexed { idx, p ->
                    val tabTitle = stringResource(R.string.v2_stylist_look_tab, idx + 1) +
                        if (p.title.isNotBlank()) " · ${p.title.take(8)}" else ""
                    TagPill(
                        text = tabTitle,
                        selected = idx == stylistState.activeIndex,
                        onClick = { onSelectProposal(idx) },
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            TextButton(onClick = { onGenerate(null) }) {
                AppIcon(R.drawable.ic_refresh, null, size = 15.dp)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.v2_stylist_regenerate_cta), fontSize = 12.sp)
            }
        }

        val resolvedItems = activeProposal.garmentIds.mapNotNull { pieceByKey[it] }
        val checkedSet = stylistState.activeCheckedIds.toSet()
        val selectedWornList = resolvedItems.filter { it.key in checkedSet }.map { it.worn }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .atelierFrame(
                    color = extra.starAmber.copy(alpha = 0.42f),
                    inset = 5.dp,
                    cornerRadius = 18.dp,
                    strokeWidth = 0.9.dp,
                ),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "✨ " + activeProposal.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (activeProposal.vibe.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = activeProposal.vibe,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                if (activeProposal.reason.isNotBlank()) {
                    Text(
                        text = activeProposal.reason,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            R.string.v2_stylist_pick_hint,
                            selectedWornList.size,
                            resolvedItems.size,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.brand,
                        modifier = Modifier.weight(1f),
                    )
                    if (selectedWornList.size < resolvedItems.size) {
                        Text(
                            text = stringResource(R.string.v2_stylist_select_all),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = extra.brand,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onSelectAllGarments)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    resolvedItems.forEach { item ->
                        val checked = item.key in checkedSet
                        val pinned = item.key in stylistState.pinnedIds
                        val catName = taxonomy.localizedNames(item.categoryIds).firstOrNull().orEmpty()
                        AiStylistGarmentCard(
                            piece = item,
                            categoryLabel = catName,
                            checked = checked,
                            pinned = pinned,
                            onToggleCheck = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleGarment(item.key)
                            },
                            onTogglePin = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePin(item.key)
                            },
                            onOpenDetail = { onOpenPiece(item.garmentId, item.partId) },
                        )
                    }
                }
            }
        }

        val sendInteraction = remember { MutableInteractionSource() }
        Button(
            onClick = {
                if (selectedWornList.isNotEmpty()) {
                    onSendToTryOn(selectedWornList)
                }
            },
            enabled = selectedWornList.isNotEmpty(),
            interactionSource = sendInteraction,
            colors = ButtonDefaults.buttonColors(
                containerColor = extra.brand,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .tactilePress(sendInteraction, TactilePreset.PrimaryButton, enabled = selectedWornList.isNotEmpty()),
        ) {
            AppIcon(R.drawable.ic_sparkle, null, size = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.v2_stylist_tryon_cta, selectedWornList.size),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    }
}

@Composable
private fun AiStylistGarmentCard(
    piece: StylistDeckPiece,
    categoryLabel: String,
    checked: Boolean,
    pinned: Boolean,
    onToggleCheck: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenDetail: () -> Unit,
) {
    val extra = MaterialTheme.extraColors
    val borderColor = if (checked) extra.brand else MaterialTheme.colorScheme.outlineVariant

    Column(
        Modifier
            .width(106.dp)
            .shadow(if (checked) 3.dp else 1.dp, RoundedCornerShape(14.dp), ambientColor = extra.paperShadow)
            .tactileClickable(
                preset = TactilePreset.SoftCard,
                role = Role.Checkbox,
                clipShape = RoundedCornerShape(14.dp),
                onClick = onToggleCheck,
            )
            .background(extra.card)
            .border(if (checked) 1.6.dp else 0.8.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.78f)
                .clip(RoundedCornerShape(10.dp)),
        ) {
            GarmentPartImage(
                path = piece.thumbName,
                bbox = piece.bbox,
                name = piece.name,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (checked) 1f else 0.48f),
            )

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .size(22.dp)
                    .tactileClickable(
                        preset = TactilePreset.RoundButton,
                        clipShape = CircleShape,
                        onClick = onOpenDetail,
                    ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AppIcon(
                        R.drawable.ic_visibility,
                        null,
                        size = 13.dp,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (checked) extra.brand else MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                border = if (checked) null else BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(22.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (checked) {
                        AppIcon(
                            R.drawable.ic_check,
                            null,
                            size = 14.dp,
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(5.dp))
        Text(
            text = piece.name,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (checked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        if (categoryLabel.isNotBlank()) {
            Text(
                text = categoryLabel,
                fontSize = 9.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(4.dp))
        Surface(
            shape = CircleShape,
            color = if (pinned) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onTogglePin),
        ) {
            Text(
                text = if (pinned) {
                    "📌 " + stringResource(R.string.v2_stylist_pinned_piece)
                } else {
                    stringResource(R.string.v2_stylist_pin_piece)
                },
                fontSize = 9.5.sp,
                fontWeight = if (pinned) FontWeight.SemiBold else FontWeight.Normal,
                color = if (pinned) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun CardFlipDeckBody(
    pieces: List<StylistDeckPiece>,
    onOpenPiece: (garmentId: String, partId: String?) -> Unit,
    onSendToTryOn: (List<WornGarment>) -> Unit,
) {
    val extra = MaterialTheme.extraColors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var moodIndex by remember { mutableIntStateOf(0) }
    var tapeTop by remember { mutableStateOf(false) }
    var tapeBottom by remember { mutableStateOf(false) }
    var tapeExtra by remember { mutableStateOf(false) }
    var includeTop by remember { mutableStateOf(true) }
    var includeBottom by remember { mutableStateOf(true) }
    var includeExtra by remember { mutableStateOf(true) }
    var dealRound by remember { mutableIntStateOf(0) }

    // 严格只从经 TryOnResolver.resolveParts 过滤后的启用可试穿单品分桶，绝不混入已禁用单品或类别回退
    val buckets = remember(pieces) {
        val topsAndDresses = mutableListOf<Pair<StylistDeckPiece, Boolean>>()
        val bottoms = mutableListOf<StylistDeckPiece>()
        val extras = mutableListOf<StylistDeckPiece>()

        for (p in pieces) {
            when (p.slot) {
                TryOnSlot.DRESS -> topsAndDresses += p to true
                TryOnSlot.TOP -> topsAndDresses += p to false
                TryOnSlot.BOTTOM -> bottoms += p
                TryOnSlot.OUTER, TryOnSlot.SHOES, TryOnSlot.HAT, TryOnSlot.ACCESSORY -> extras += p
                TryOnSlot.NONE -> Unit
            }
        }
        Triple(
            topsAndDresses.distinctBy { it.first.key },
            bottoms.distinctBy { it.key },
            extras.distinctBy { it.key },
        )
    }

    var current by remember(buckets) {
        mutableStateOf(
            dealSpread(
                buckets = buckets,
                previous = null,
                tapeTop = false,
                tapeBottom = false,
                tapeExtra = false,
                seed = 7,
            ),
        )
    }

    val flipAngle = remember { Animatable(0f) }

    val shuffleAndFlip: () -> Unit = {
        scope.launch {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            flipAngle.animateTo(88f, tween(140, easing = FastOutSlowInEasing))
            dealRound += 1
            current = dealSpread(
                buckets = buckets,
                previous = current,
                tapeTop = tapeTop,
                tapeBottom = tapeBottom,
                tapeExtra = tapeExtra,
                seed = System.nanoTime().toInt() xor dealRound,
            )
            if (!tapeTop) includeTop = true
            if (!tapeBottom) includeBottom = true
            if (!tapeExtra) includeExtra = true
            flipAngle.snapTo(-88f)
            flipAngle.animateTo(0f, tween(190, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(moodIndex) {
        if (moodIndex > 0) {
            dealRound += 1
            current = dealSpread(buckets, current, tapeTop, tapeBottom, tapeExtra, moodIndex * 131 + dealRound)
        }
    }

    val moods = listOf(
        "✨ " + stringResource(R.string.v2_deck_mood_any),
        "💼 " + stringResource(R.string.v2_deck_mood_work),
        "🌸 " + stringResource(R.string.v2_deck_mood_date),
        "🍵 " + stringResource(R.string.v2_deck_mood_cozy),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            moods.forEachIndexed { idx, label ->
                TagPill(
                    text = label,
                    selected = moodIndex == idx,
                    onClick = { moodIndex = idx },
                )
            }
        }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .atelierFrame(
                color = extra.starAmber.copy(alpha = 0.40f),
                inset = 5.dp,
                cornerRadius = 18.dp,
                strokeWidth = 0.9.dp,
            ),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FlippingLookbookCard(
                slotLabel = stringResource(R.string.v2_deck_card_top),
                piece = current.topOrDress,
                taped = tapeTop,
                includedInTryOn = includeTop && current.topOrDress != null,
                tapeColor = WashiPalette[0],
                flipDegrees = if (tapeTop) 0f else flipAngle.value,
                restingTilt = -1.6f,
                emptyText = stringResource(R.string.v2_deck_empty_card),
                onToggleTape = {
                    if (current.topOrDress != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        tapeTop = !tapeTop
                    }
                },
                onToggleInclude = {
                    if (current.topOrDress != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        includeTop = !includeTop
                    }
                },
                onOpen = { current.topOrDress?.let { onOpenPiece(it.garmentId, it.partId) } },
                modifier = Modifier.weight(1f),
            )
            FlippingLookbookCard(
                slotLabel = stringResource(R.string.v2_deck_card_bottom),
                piece = if (current.isOnePieceDress) null else current.bottom,
                taped = tapeBottom && !current.isOnePieceDress,
                includedInTryOn = includeBottom && !current.isOnePieceDress && current.bottom != null,
                tapeColor = WashiPalette[1],
                flipDegrees = if (tapeBottom || current.isOnePieceDress) 0f else flipAngle.value,
                restingTilt = 0.8f,
                emptyText = if (current.isOnePieceDress) {
                    stringResource(R.string.v2_deck_one_piece)
                } else {
                    stringResource(R.string.v2_deck_empty_card)
                },
                isDressCompanion = current.isOnePieceDress,
                onToggleTape = {
                    if (!current.isOnePieceDress && current.bottom != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        tapeBottom = !tapeBottom
                    }
                },
                onToggleInclude = {
                    if (!current.isOnePieceDress && current.bottom != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        includeBottom = !includeBottom
                    }
                },
                onOpen = {
                    if (!current.isOnePieceDress) current.bottom?.let { onOpenPiece(it.garmentId, it.partId) }
                },
                modifier = Modifier.weight(1f),
            )
            FlippingLookbookCard(
                slotLabel = stringResource(R.string.v2_deck_card_extra),
                piece = current.extraPiece,
                taped = tapeExtra,
                includedInTryOn = includeExtra && current.extraPiece != null,
                tapeColor = WashiPalette[2],
                flipDegrees = if (tapeExtra) 0f else flipAngle.value,
                restingTilt = 1.5f,
                emptyText = stringResource(R.string.v2_deck_empty_card),
                onToggleTape = {
                    if (current.extraPiece != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        tapeExtra = !tapeExtra
                    }
                },
                onToggleInclude = {
                    if (current.extraPiece != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        includeExtra = !includeExtra
                    }
                },
                onOpen = { current.extraPiece?.let { onOpenPiece(it.garmentId, it.partId) } },
                modifier = Modifier.weight(1f),
            )
        }
    }

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RongrongCatAvatar(mood = RongrongMood.COZY, purring = dealRound > 0, size = 34.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.v2_deck_tape_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }

    val chosenFlipWorn = current.checkedWorn(includeTop, includeBottom, includeExtra)
    val flipBtnInteraction = remember { MutableInteractionSource() }
    val tryOnBtnInteraction = remember { MutableInteractionSource() }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = shuffleAndFlip,
            interactionSource = flipBtnInteraction,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 46.dp)
                .tactilePress(flipBtnInteraction, TactilePreset.PrimaryButton),
        ) {
            Text(stringResource(R.string.v2_deck_flip_cta), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Button(
            onClick = {
                if (chosenFlipWorn.isNotEmpty()) {
                    onSendToTryOn(chosenFlipWorn)
                }
            },
            enabled = chosenFlipWorn.isNotEmpty(),
            interactionSource = tryOnBtnInteraction,
            colors = ButtonDefaults.buttonColors(
                containerColor = extra.brand,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .weight(1.15f)
                .heightIn(min = 46.dp)
                .tactilePress(tryOnBtnInteraction, TactilePreset.PrimaryButton, enabled = chosenFlipWorn.isNotEmpty()),
        ) {
            Text(
                stringResource(R.string.v2_deck_tryon_cta),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    }
}

@Composable
private fun FlippingLookbookCard(
    slotLabel: String,
    piece: StylistDeckPiece?,
    taped: Boolean,
    includedInTryOn: Boolean,
    tapeColor: Color,
    flipDegrees: Float,
    restingTilt: Float,
    emptyText: String,
    isDressCompanion: Boolean = false,
    onToggleTape: () -> Unit,
    onToggleInclude: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val borderColor = when {
        taped -> extra.brand
        includedInTryOn -> extra.brand.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val cardInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier.breezeCard(
            phaseKey = slotLabel,
            interactionSource = cardInteraction,
            preset = BreezePreset.ScrapbookCraft,
            restingTiltDeg = restingTilt,
            extraRotationY = flipDegrees,
        ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 7.dp)
                .shadow(3.dp, RoundedCornerShape(14.dp), ambientColor = extra.paperShadow)
                .clip(RoundedCornerShape(14.dp))
                .background(extra.card)
                .border(if (taped) 1.5.dp else 0.9.dp, borderColor, RoundedCornerShape(14.dp))
                .padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = slotLabel,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = extra.brand,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(5.dp))

            if (piece != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.80f)
                        .clip(RoundedCornerShape(9.dp)),
                ) {
                    GarmentPartImage(
                        path = piece.thumbName,
                        bbox = piece.bbox,
                        name = piece.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (includedInTryOn) 1f else 0.45f)
                            .clickable(
                                interactionSource = cardInteraction,
                                indication = null,
                                onClick = onOpen,
                            ),
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (includedInTryOn) extra.brand else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        border = if (includedInTryOn) null else BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(20.dp)
                            .tactileClickable(
                                preset = TactilePreset.RoundButton,
                                clipShape = CircleShape,
                                onClick = onToggleInclude,
                            ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (includedInTryOn) {
                                AppIcon(
                                    R.drawable.ic_check,
                                    null,
                                    size = 12.dp,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = piece.name,
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            } else {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.80f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (isDressCompanion) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                        )
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emptyText,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        color = if (isDressCompanion) extra.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "—",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline,
                )
            }

            Spacer(Modifier.height(4.dp))
            Surface(
                shape = CircleShape,
                color = if (taped) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = piece != null && !isDressCompanion, onClick = onToggleTape),
            ) {
                Text(
                    text = if (taped) {
                        "🌸 " + stringResource(R.string.v2_deck_tape_pinned)
                    } else {
                        stringResource(R.string.v2_deck_tape_pin)
                    },
                    fontSize = 9.5.sp,
                    fontWeight = if (taped) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (taped) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
        }

        Box(
            Modifier.clickable(enabled = piece != null && !isDressCompanion, onClick = onToggleTape),
        ) {
            WashiTapeStrip(
                color = if (taped) extra.brand.copy(alpha = 0.88f) else tapeColor.copy(alpha = 0.42f),
                angleDeg = if (taped) -3f else 2f,
                width = 42.dp,
                height = 12.dp,
            )
        }
    }
}

private fun dealSpread(
    buckets: Triple<List<Pair<StylistDeckPiece, Boolean>>, List<StylistDeckPiece>, List<StylistDeckPiece>>,
    previous: DealtOutfitSpread?,
    tapeTop: Boolean,
    tapeBottom: Boolean,
    tapeExtra: Boolean,
    seed: Int,
): DealtOutfitSpread {
    val rng = Random(seed)
    val (topsAndDresses, bottoms, extras) = buckets

    fun <T> pickDifferent(list: List<T>, prev: T?, idOf: (T) -> String): T? {
        if (list.isEmpty()) return null
        if (list.size == 1 || prev == null) return list[rng.nextInt(list.size)]
        val candidates = list.filter { idOf(it) != idOf(prev) }
        return if (candidates.isNotEmpty()) candidates[rng.nextInt(candidates.size)] else list.first()
    }

    val chosenTopPair = if (tapeTop && previous?.topOrDress != null && topsAndDresses.any { it.first.key == previous.topOrDress.key }) {
        previous.topOrDress to previous.isOnePieceDress
    } else {
        pickDifferent(
            topsAndDresses,
            previous?.topOrDress?.let { it to previous.isOnePieceDress },
        ) { it.first.key }
    }

    val isDress = chosenTopPair?.second == true
    val chosenBottom = when {
        isDress -> null
        tapeBottom && previous?.bottom != null && bottoms.any { it.key == previous.bottom.key } -> previous.bottom
        else -> pickDifferent(bottoms, previous?.bottom) { it.key }
    }
    val chosenExtra = if (tapeExtra && previous?.extraPiece != null && extras.any { it.key == previous.extraPiece.key }) {
        previous.extraPiece
    } else {
        pickDifferent(extras, previous?.extraPiece) { it.key }
    }

    return DealtOutfitSpread(
        topOrDress = chosenTopPair?.first,
        isOnePieceDress = isDress,
        bottom = chosenBottom,
        extraPiece = chosenExtra,
    )
}
