package io.github.nix18.wardrobe.ui.components

import androidx.annotation.DrawableRes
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
 * 衣物瀑布流卡片（同类应用笔记卡片样式，尺寸按截图量取）：
 * 4dp 圆角，原比例封面 + 两行标题；底部一行是类别图标（对应笔记卡片的作者头像）、说明文字与心形收藏。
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
    @DrawableRes icon: Int? = null,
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
                AnalysisStatus.PENDING, AnalysisStatus.RUNNING, AnalysisStatus.FAILED -> garment.aiStatus.label
                else -> badge
            }
            if (statusText != null) {
                ImageLabel(
                    text = statusText,
                    running = garment.aiStatus == AnalysisStatus.RUNNING,
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                )
            }
        }
        Text(
            garment.name,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 12.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
        ) {
            if (icon != null) {
                Box(
                    Modifier.size(20.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 13.dp)
                }
                Spacer(Modifier.width(6.dp))
            }
            Text(
                subtitle.orEmpty(),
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
                            tint = if (garment.favorite) MaterialTheme.extraColors.brand else MaterialTheme.colorScheme.onSurfaceVariant,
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
