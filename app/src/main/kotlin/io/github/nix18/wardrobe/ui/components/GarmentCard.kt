package io.github.nix18.wardrobe.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import io.github.nix18.wardrobe.ui.components.atelier.BreezePreset
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.breezeCard
import io.github.nix18.wardrobe.ui.components.atelier.tactilePress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.ui.theme.FeedCardShape
import io.github.nix18.wardrobe.ui.theme.extraColors

/** 瀑布流卡片图片的宽高比：按原图比例，限制在 3:4（竖）到 4:3（横）之间，避免过高或过扁 */
fun feedAspectRatio(aspect: Float?): Float = (aspect ?: 0.75f).coerceIn(0.75f, 4f / 3f)

/**
 * 拍立得相纸风衣物卡片：
 * 温润柔白卡纸留出 5.dp 相纸白边，配极细卡纸切边与暖棕接触投影；
 * 底部展示衣物名称与织唛副标，右侧心形收藏带微弹缩放反馈。
 */
@Composable
fun GarmentCard(
    garment: GarmentSummary,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleFavorite: (() -> Unit)? = null,
    badge: String? = null,
    showMatchingSubtitle: Boolean = false,
) {
    val extra = MaterialTheme.extraColors
    val cardInteraction = remember { MutableInteractionSource() }
    val heartInteraction = remember { MutableInteractionSource() }
    val heartScale by animateFloatAsState(
        targetValue = if (garment.favorite) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
        label = "heart-scale",
    )

    Column(
        modifier
            .breezeCard(
                phaseKey = garment.id,
                interactionSource = cardInteraction,
                preset = BreezePreset.GalleryPolaroid,
            )
            .shadow(
                elevation = 2.5.dp,
                shape = FeedCardShape,
                ambientColor = extra.paperShadow,
                spotColor = extra.paperShadow,
            )
            .clip(FeedCardShape)
            .background(extra.card)
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, FeedCardShape)
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
    ) {
        Box(Modifier.padding(start = 5.dp, end = 5.dp, top = 5.dp)) {
            LocalImage(
                relativePath = garment.thumbName,
                contentDescription = garment.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(feedAspectRatio(garment.coverAspect))
                    .clip(RoundedCornerShape(12.dp)),
            )
            val activeParts = garment.parts.filter { it.enabled }.ifEmpty { garment.parts }
            val statusText = when (garment.aiStatus) {
                AnalysisStatus.PENDING, AnalysisStatus.RUNNING, AnalysisStatus.FAILED -> garment.aiStatus.localizedLabel()
                else -> badge ?: activeParts.takeIf { it.size > 1 }?.let { stringResource(R.string.garment_outfit_badge, it.size) }
            }
            if (statusText != null) {
                ImageLabel(
                    text = statusText,
                    running = garment.aiStatus == AnalysisStatus.RUNNING,
                    modifier = Modifier.align(Alignment.TopStart).padding(7.dp),
                )
            }
        }
        Text(
            garment.name,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = 2.dp, bottom = 3.dp),
        ) {
            val activeParts = garment.parts.filter { it.enabled }.ifEmpty { garment.parts }
            Text(
                if (activeParts.size > 1 && !showMatchingSubtitle) {
                    activeParts.map { it.type.localizedLabel() }.distinct().joinToString(" · ")
                } else {
                    subtitle.orEmpty()
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (onToggleFavorite != null) {
                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 40.dp) {
                    IconButton(
                        onClick = onToggleFavorite,
                        interactionSource = heartInteraction,
                        modifier = Modifier
                            .size(38.dp)
                            .tactilePress(heartInteraction, TactilePreset.RoundButton),
                    ) {
                        AppIcon(
                            if (garment.favorite) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                            stringResource(if (garment.favorite) R.string.card_unfavorite else R.string.card_favorite),
                            tint = if (garment.favorite) extra.brand else MaterialTheme.colorScheme.outline,
                            size = 18.dp,
                            modifier = Modifier.graphicsLayer {
                                scaleX = heartScale
                                scaleY = heartScale
                            },
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(38.dp))
            }
        }
    }
}

/** 叠在图片上的半透明暖棕小标签（识别状态、视角数等） */
@Composable
fun ImageLabel(text: String, modifier: Modifier = Modifier, running: Boolean = false) {
    Surface(modifier = modifier, shape = CircleShape, color = MaterialTheme.extraColors.imageLabel, contentColor = Color.White) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp), verticalAlignment = Alignment.CenterVertically) {
            if (running) {
                CircularProgressIndicator(Modifier.size(9.dp), strokeWidth = 1.5.dp, color = Color.White)
                Spacer(Modifier.width(4.dp))
            }
            Text(text, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
