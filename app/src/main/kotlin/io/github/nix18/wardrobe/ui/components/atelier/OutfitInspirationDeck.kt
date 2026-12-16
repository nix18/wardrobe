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
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.data.ai.AiStylistUiState
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.LocalImage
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
    garments: List<GarmentSummary>,
    onOpenDeck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .atelierFrame(
                color = extra.starAmber.copy(alpha = 0.36f),
                inset = 4.5.dp,
                cornerRadius = 15.dp,
                strokeWidth = 0.85.dp,
            )
            .clickable(role = Role.Button, onClick = onOpenDeck),
        shape = RoundedCornerShape(19.dp),
        color = extra.card,
        shadowElevation = 2.dp,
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
    val topOrDress: GarmentSummary?,
    val isOnePieceDress: Boolean,
    val bottom: GarmentSummary?,
    val extraPiece: GarmentSummary?,
) {
    fun checkedIds(includeTop: Boolean, includeBottom: Boolean, includeExtra: Boolean): List<String> =
        listOfNotNull(
            topOrDress?.takeIf { includeTop }?.id,
            bottom?.takeIf { includeBottom && !isOnePieceDress }?.id,
            extraPiece?.takeIf { includeExtra }?.id,
        ).distinct()
}

/**
 * 原创「AI 穿搭灵感手帐桌（AI Outfit Stylist + 3D Lookbook Card Flip）」底部弹层：
 * 1. 「✨ AI 灵感搭配」：AI 结合衣柜真实单品的颜色、材质、季节与场合，推荐 2～3 套有穿搭理由的灵感方案；
 *    用户可在任意方案中自由勾选/取消单件衣服（或锁定必穿主角），再一键将选中的衣服组合送进 AI 试穿；
 * 2. 「🎴 随心翻牌」：离线零等待的三卡 3D 翻牌拼贴桌，支持和纸胶带固定单品与单卡勾选试穿。
 */
@Composable
fun OutfitDeckSheet(
    garments: List<GarmentSummary>,
    allGarments: List<GarmentSummary> = garments,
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
    onOpenGarment: (String) -> Unit,
    onSendToTryOn: (List<String>) -> Unit,
) {
    val catalogSource = if (allGarments.isNotEmpty()) allGarments else garments
    val garmentById = remember(catalogSource) { catalogSource.associateBy { it.id } }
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

            when (mode) {
                OutfitDeckMode.AI_STYLIST -> AiStylistDeckBody(
                    aiConfigured = aiConfigured,
                    stylistState = stylistState,
                    garmentById = garmentById,
                    taxonomy = taxonomy,
                    onWishChange = onStylistWishChange,
                    onGenerate = onGenerateAiOutfits,
                    onSelectProposal = onSelectProposal,
                    onToggleGarment = onToggleStylistGarment,
                    onSelectAllGarments = onSelectAllStylistGarments,
                    onTogglePin = onTogglePinGarment,
                    onOpenAiSettings = onOpenAiSettings,
                    onSwitchToFlip = { mode = OutfitDeckMode.CARD_FLIP },
                    onOpenGarment = onOpenGarment,
                    onSendToTryOn = onSendToTryOn,
                )
                OutfitDeckMode.CARD_FLIP -> CardFlipDeckBody(
                    garments = catalogSource,
                    taxonomy = taxonomy,
                    onOpenGarment = onOpenGarment,
                    onSendToTryOn = onSendToTryOn,
                )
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
                        .clip(RoundedCornerShape(11.dp))
                        .clickable(role = Role.Tab) { onSelect(itemMode) },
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
    garmentById: Map<String, GarmentSummary>,
    taxonomy: TaxonomySnapshot,
    onWishChange: (String) -> Unit,
    onGenerate: (String?) -> Unit,
    onSelectProposal: (Int) -> Unit,
    onToggleGarment: (String) -> Unit,
    onSelectAllGarments: () -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenAiSettings: () -> Unit,
    onSwitchToFlip: () -> Unit,
    onOpenGarment: (String) -> Unit,
    onSendToTryOn: (List<String>) -> Unit,
) {
    val extra = MaterialTheme.extraColors
    val haptic = LocalHapticFeedback.current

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
                Button(
                    onClick = onOpenAiSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                ) {
                    AppIcon(R.drawable.ic_sparkle, null, size = 16.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.v2_tryon_magic_card_btn), fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onSwitchToFlip) {
                    Text(stringResource(R.string.v2_stylist_no_ai_flip_btn), fontSize = 12.5.sp)
                }
            }
        }
        return
    }

    // 1. 灵感场景快捷签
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

    // 2. 自定义场合 / 天气 / 穿搭心愿输入
    AppTextField(
        value = stylistState.wish,
        onValueChange = onWishChange,
        label = { Text(stringResource(R.string.v2_stylist_wish_label)) },
        placeholder = { Text(stringResource(R.string.v2_stylist_wish_placeholder)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    // 已锁定的必穿主角单品提示条
    val pinnedGarments = stylistState.pinnedIds.mapNotNull { garmentById[it] }
    if (pinnedGarments.isNotEmpty()) {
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
            pinnedGarments.forEach { g ->
                TagPill(
                    text = "${g.name} ×",
                    selected = true,
                    onClick = { onTogglePin(g.id) },
                )
            }
        }
    }

    // 3. 生成状态 / 错误提示 / 初始生成按钮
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
                    FilledTonalButton(onClick = { onGenerate(null) }) {
                        Text(stringResource(R.string.action_retry), fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (stylistState.proposals.isEmpty() && !stylistState.generating) {
        Button(
            onClick = { onGenerate(null) },
            colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp),
        ) {
            AppIcon(R.drawable.ic_sparkle, null, size = 17.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.v2_stylist_generate_cta),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }

    // 4. 展示 AI 推荐套系 + 用户自由勾选组合中的单品一键去 AI 试穿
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

        val resolvedItems = activeProposal.garmentIds.mapNotNull { garmentById[it] }
        val checkedSet = stylistState.activeCheckedIds.toSet()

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
                // 方案标题与风格氛围签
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

                // AI 穿搭师解说（色彩呼应与比例建议）
                if (activeProposal.reason.isNotBlank()) {
                    Text(
                        text = activeProposal.reason,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // 自由勾选提示行
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            R.string.v2_stylist_pick_hint,
                            checkedSet.size,
                            resolvedItems.size,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.brand,
                        modifier = Modifier.weight(1f),
                    )
                    if (checkedSet.size < resolvedItems.size) {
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

                // 可勾选试穿组合的衣服卡片列
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    resolvedItems.forEach { item ->
                        val checked = item.id in checkedSet
                        val pinned = item.id in stylistState.pinnedIds
                        val catName = taxonomy.localizedNames(item.categoryIds).firstOrNull().orEmpty()
                        AiStylistGarmentCard(
                            garment = item,
                            categoryLabel = catName,
                            checked = checked,
                            pinned = pinned,
                            onToggleCheck = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleGarment(item.id)
                            },
                            onTogglePin = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePin(item.id)
                            },
                            onOpenDetail = { onOpenGarment(item.id) },
                        )
                    }
                }
            }
        }

        // 一键将勾选好的灵感衣服组合送入 AI 试穿
        Button(
            onClick = {
                val chosen = stylistState.activeCheckedIds
                if (chosen.isNotEmpty()) {
                    onSendToTryOn(chosen)
                }
            },
            enabled = stylistState.activeCheckedIds.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            AppIcon(R.drawable.ic_sparkle, null, size = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.v2_stylist_tryon_cta, stylistState.activeCheckedIds.size),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AiStylistGarmentCard(
    garment: GarmentSummary,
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
            .clip(RoundedCornerShape(14.dp))
            .background(extra.card)
            .border(if (checked) 1.6.dp else 0.8.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(role = Role.Checkbox, onClick = onToggleCheck)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.78f)
                .clip(RoundedCornerShape(10.dp)),
        ) {
            LocalImage(
                relativePath = garment.thumbName,
                contentDescription = garment.name,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (checked) 1f else 0.48f),
            )

            // 左上角查看衣物详情小按钮
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenDetail),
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

            // 右上角试穿勾选状态徽章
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
            text = garment.name,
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
        // 设为必穿主角（换一批灵感时围绕这件衣服重新搭配）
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
    garments: List<GarmentSummary>,
    taxonomy: TaxonomySnapshot,
    onOpenGarment: (String) -> Unit,
    onSendToTryOn: (List<String>) -> Unit,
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

    val buckets = remember(garments, taxonomy) {
        val topsAndDresses = mutableListOf<Pair<GarmentSummary, Boolean>>()
        val bottoms = mutableListOf<GarmentSummary>()
        val extras = mutableListOf<GarmentSummary>()

        for (g in garments) {
            val partTypes = g.parts.map { it.type }.filter { it != GarmentType.NONE && it != GarmentType.AUTO }
            val catTypes = taxonomy.garmentTypesOf(g.categoryIds)
            val resolvedTypes = (partTypes + catTypes).distinct()

            if (resolvedTypes.isEmpty()) {
                topsAndDresses += g to false
                continue
            }
            var placed = false
            for (t in resolvedTypes) {
                when (t.slot) {
                    TryOnSlot.DRESS -> {
                        topsAndDresses += g to true
                        placed = true
                    }
                    TryOnSlot.TOP -> {
                        topsAndDresses += g to false
                        placed = true
                    }
                    TryOnSlot.BOTTOM -> {
                        bottoms += g
                        placed = true
                    }
                    TryOnSlot.OUTER, TryOnSlot.SHOES, TryOnSlot.HAT, TryOnSlot.ACCESSORY -> {
                        extras += g
                        placed = true
                    }
                    TryOnSlot.NONE -> Unit
                }
            }
            if (!placed) topsAndDresses += g to false
        }
        Triple(topsAndDresses.distinctBy { it.first.id }, bottoms.distinctBy { it.id }, extras.distinctBy { it.id })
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
                garment = current.topOrDress,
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
                onOpen = { current.topOrDress?.let { onOpenGarment(it.id) } },
                modifier = Modifier.weight(1f),
            )
            FlippingLookbookCard(
                slotLabel = stringResource(R.string.v2_deck_card_bottom),
                garment = if (current.isOnePieceDress) null else current.bottom,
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
                    if (!current.isOnePieceDress) current.bottom?.let { onOpenGarment(it.id) }
                },
                modifier = Modifier.weight(1f),
            )
            FlippingLookbookCard(
                slotLabel = stringResource(R.string.v2_deck_card_extra),
                garment = current.extraPiece,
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
                onOpen = { current.extraPiece?.let { onOpenGarment(it.id) } },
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

    val chosenFlipIds = current.checkedIds(includeTop, includeBottom, includeExtra)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = shuffleAndFlip,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 46.dp),
        ) {
            Text(stringResource(R.string.v2_deck_flip_cta), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Button(
            onClick = {
                if (chosenFlipIds.isNotEmpty()) {
                    onSendToTryOn(chosenFlipIds)
                }
            },
            enabled = chosenFlipIds.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
            modifier = Modifier
                .weight(1.15f)
                .heightIn(min = 46.dp),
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

@Composable
private fun FlippingLookbookCard(
    slotLabel: String,
    garment: GarmentSummary?,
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

    Box(
        modifier = modifier.graphicsLayer {
            rotationZ = restingTilt
            rotationY = flipDegrees
            cameraDistance = 12f * density
        },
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

            if (garment != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.80f)
                        .clip(RoundedCornerShape(9.dp)),
                ) {
                    LocalImage(
                        relativePath = garment.thumbName,
                        contentDescription = garment.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (includedInTryOn) 1f else 0.45f)
                            .clickable(onClick = onOpen),
                    )
                    // 右上角勾选带去 AI 试穿开关
                    Surface(
                        shape = CircleShape,
                        color = if (includedInTryOn) extra.brand else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        border = if (includedInTryOn) null else BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleInclude),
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
                    text = garment.name,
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
                    .clickable(enabled = garment != null && !isDressCompanion, onClick = onToggleTape),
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
            Modifier.clickable(enabled = garment != null && !isDressCompanion, onClick = onToggleTape),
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
    buckets: Triple<List<Pair<GarmentSummary, Boolean>>, List<GarmentSummary>, List<GarmentSummary>>,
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

    val chosenTopPair = if (tapeTop && previous?.topOrDress != null) {
        previous.topOrDress to previous.isOnePieceDress
    } else {
        pickDifferent(
            topsAndDresses,
            previous?.topOrDress?.let { it to previous.isOnePieceDress },
        ) { it.first.id }
    }

    val isDress = chosenTopPair?.second == true
    val chosenBottom = when {
        isDress -> null
        tapeBottom && previous?.bottom != null -> previous.bottom
        else -> pickDifferent(bottoms, previous?.bottom) { it.id }
    }
    val chosenExtra = if (tapeExtra && previous?.extraPiece != null) {
        previous.extraPiece
    } else {
        pickDifferent(extras, previous?.extraPiece) { it.id }
    }

    return DealtOutfitSpread(
        topOrDress = chosenTopPair?.first,
        isOnePieceDress = isDress,
        bottom = chosenBottom,
        extraPiece = chosenExtra,
    )
}
