package io.github.nix18.wardrobe.ui.components.atelier

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * 衣柜首页顶部「今日穿搭灵感翻牌」水彩拼贴入口卡。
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
    val selectedIds: List<String>
        get() = listOfNotNull(
            topOrDress?.id,
            bottom?.takeUnless { isOnePieceDress }?.id,
            extraPiece?.id,
        ).distinct()
}

/**
 * 原创「今日穿搭灵感拼贴桌（OOTD Lookbook 3-Card Flip Spread）」底部弹层：
 * - 三张竖版水彩手帐穿搭卡并排铺在亚麻拼贴桌上（上装/裙装 · 下装 · 外搭/点睛）；
 * - 点击「洗牌翻一套 ✨」触发真实 3D 翻牌动画（rotationY 翻转切换新单品）；
 * - 轻触任意卡片顶端的彩色和纸胶带即可「贴住留用」，只翻换其余未贴胶带的卡片；
 * - 满意后一键送入「法式试衣镜（AI 试穿）」预选上身。
 */
@Composable
fun OutfitDeckSheet(
    garments: List<GarmentSummary>,
    taxonomy: TaxonomySnapshot,
    onDismiss: () -> Unit,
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

    // 3D 卡牌翻转角度（0 -> 90 换牌 -> -90 -> 0）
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

    AppBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.v2_deck_title),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. 穿搭氛围心情签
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

            // 2. 亚麻水彩三卡翻牌拼贴桌（横排三张精致手帐穿搭牌 + 和纸胶带贴纸固定）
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
                        onOpen = { current.topOrDress?.let { onOpenGarment(it.id) } },
                        modifier = Modifier.weight(1f),
                    )
                    FlippingLookbookCard(
                        slotLabel = stringResource(R.string.v2_deck_card_bottom),
                        garment = if (current.isOnePieceDress) null else current.bottom,
                        taped = tapeBottom && !current.isOnePieceDress,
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
                        onOpen = {
                            if (!current.isOnePieceDress) current.bottom?.let { onOpenGarment(it.id) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    FlippingLookbookCard(
                        slotLabel = stringResource(R.string.v2_deck_card_extra),
                        garment = current.extraPiece,
                        taped = tapeExtra,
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
                        onOpen = { current.extraPiece?.let { onOpenGarment(it.id) } },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 绒绒猫陪伴小提示行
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

            // 3. 底部双按钮：洗牌翻一套 & 送入试衣镜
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
                        val ids = current.selectedIds
                        if (ids.isNotEmpty()) {
                            onSendToTryOn(ids)
                        }
                    },
                    enabled = current.selectedIds.isNotEmpty(),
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
    }
}

@Composable
private fun FlippingLookbookCard(
    slotLabel: String,
    garment: GarmentSummary?,
    taped: Boolean,
    tapeColor: Color,
    flipDegrees: Float,
    restingTilt: Float,
    emptyText: String,
    isDressCompanion: Boolean = false,
    onToggleTape: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val borderColor = if (taped) extra.brand else MaterialTheme.colorScheme.outlineVariant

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
                .border(if (taped) 1.5.dp else 0.8.dp, borderColor, RoundedCornerShape(14.dp))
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
                LocalImage(
                    relativePath = garment.thumbName,
                    contentDescription = garment.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.80f)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onOpen),
                )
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
            // 卡片底部胶带固定状态小签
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

        // 卡片顶端可点击的和纸胶带条（贴上时实色高亮，未贴时浅半透明虚贴提示）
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
