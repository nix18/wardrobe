package io.github.nix18.wardrobe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
 * 衣物瀑布流卡片：圆角卡片，原比例封面 + 两行名称；底部一行是类别与位置说明，右侧心形收藏。
 * 识别状态以半透明标签叠在图片左上角。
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
    Column(
        modifier
            .clip(FeedCardShape)
            .background(MaterialTheme.extraColors.card)
            .clickable(onClick = onClick),
    ) {
        Box {
            LocalImage(
                relativePath = garment.thumbName,
                contentDescription = garment.name,
                modifier = Modifier.fillMaxWidth().aspectRatio(feedAspectRatio(garment.coverAspect)),
            )
            val statusText = when (garment.aiStatus) {
                AnalysisStatus.PENDING, AnalysisStatus.RUNNING, AnalysisStatus.FAILED -> garment.aiStatus.localizedLabel()
                else -> badge ?: garment.parts.takeIf { it.size > 1 }?.let { stringResource(R.string.garment_outfit_badge, it.size) }
            }
            if (statusText != null) {
                ImageLabel(
                    text = statusText,
                    running = garment.aiStatus == AnalysisStatus.RUNNING,
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                )
            }
        }
        Text(
            garment.name,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 9.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = 2.dp, bottom = 2.dp),
        ) {
            Text(
                if (garment.parts.size > 1 && !showMatchingSubtitle) garment.parts.map { it.type.localizedLabel() }.distinct().joinToString(" · ") else subtitle.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (onToggleFavorite != null) {
                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 40.dp) {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(40.dp)) {
                        AppIcon(
                            if (garment.favorite) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                            stringResource(if (garment.favorite) R.string.card_unfavorite else R.string.card_favorite),
                            tint = if (garment.favorite) MaterialTheme.extraColors.brand else MaterialTheme.colorScheme.outline,
                            size = 18.dp,
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

/** 叠在图片上的半透明小标签（识别状态、视角数等） */
@Composable
fun ImageLabel(text: String, modifier: Modifier = Modifier, running: Boolean = false) {
    Surface(modifier = modifier, shape = CircleShape, color = MaterialTheme.extraColors.imageLabel, contentColor = Color.White) {
        Row(Modifier.padding(horizontal = 7.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            if (running) {
                CircularProgressIndicator(Modifier.size(9.dp), strokeWidth = 1.5.dp, color = Color.White)
                Spacer(Modifier.width(4.dp))
            }
            Text(text, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
