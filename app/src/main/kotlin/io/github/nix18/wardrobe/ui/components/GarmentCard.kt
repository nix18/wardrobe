package io.github.nix18.wardrobe.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.GarmentSummary

/** 衣物网格卡片：3:4 图片 + 名称 + 副标题，右上角收藏，左上角 AI 状态 */
@Composable
fun GarmentCard(
    garment: GarmentSummary,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleFavorite: (() -> Unit)? = null,
    badge: String? = null,
) {
    Column(modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick)) {
        Box {
            LocalImage(
                relativePath = garment.thumbName,
                contentDescription = garment.name,
                modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(MaterialTheme.shapes.medium),
            )
            if (onToggleFavorite != null) {
                IconButton(onClick = onToggleFavorite, modifier = Modifier.align(Alignment.TopEnd).size(40.dp)) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)) {
                        AppIcon(
                            if (garment.favorite) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                            null,
                            modifier = Modifier.padding(5.dp),
                            tint = if (garment.favorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 18.dp,
                        )
                    }
                }
            }
            val statusText = when (garment.aiStatus) {
                AnalysisStatus.PENDING, AnalysisStatus.RUNNING -> garment.aiStatus.label
                AnalysisStatus.FAILED -> garment.aiStatus.label
                else -> badge
            }
            if (statusText != null) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                    shape = MaterialTheme.shapes.small,
                    color = if (garment.aiStatus == AnalysisStatus.FAILED) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f)
                    },
                ) {
                    androidx.compose.foundation.layout.Row(
                        Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (garment.aiStatus == AnalysisStatus.RUNNING) {
                            CircularProgressIndicator(Modifier.size(10.dp).padding(end = 0.dp), strokeWidth = 1.5.dp)
                            androidx.compose.foundation.layout.Spacer(Modifier.size(4.dp))
                        }
                        Text(statusText, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        Text(
            garment.name,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp),
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}
