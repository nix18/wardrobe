package io.github.nix18.wardrobe.ui.tryon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.image.isAiGeneratedImage
import io.github.nix18.wardrobe.data.image.thumbPathOf
import io.github.nix18.wardrobe.data.tryon.StepState
import io.github.nix18.wardrobe.data.tryon.ViewsProgress
import io.github.nix18.wardrobe.ui.components.AiLabelledImage
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.theme.extraColors
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 生成的图片：优先显示缩略图，缩略图还没生成（如刚同步下来）时显示原图。
 * 检查文件是否存在属于磁盘操作，放在 IO 线程，不在组合（主线程）中进行。
 * [aiGenerated] 时图片右下角显示“AI生成”标识（默认按文件名判断，用户上传的照片不显示），见 [AiLabelledImage]。
 */
@Composable
fun GeneratedImage(
    path: String?,
    modifier: Modifier = Modifier,
    thumbnail: Boolean = true,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = null,
    aiGenerated: Boolean = isAiGeneratedImage(path),
) {
    val context = LocalContext.current
    val shown by produceState<String?>(initialValue = null, path, thumbnail) {
        value = path?.let { p ->
            if (!thumbnail) return@let p
            val thumb = thumbPathOf(p)
            withContext(Dispatchers.IO) { thumb.takeIf { File(context.filesDir, it).isFile } } ?: p
        }
    }
    AiLabelledImage(shown, modifier, contentScale, contentDescription, labelled = aiGenerated && path != null)
}

@Composable
fun selectionBorder(selected: Boolean) = if (selected) {
    BorderStroke(2.dp, MaterialTheme.extraColors.brand)
} else {
    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
}

/** 模特缩略卡片（3:4），未生成形象时显示占位，生成中叠加进度 */
@Composable
fun ModelTile(
    profile: BodyProfile,
    generating: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    width: Dp = 84.dp,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(width)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .tactileClickable(
                    preset = TactilePreset.SoftCard,
                    clipShape = MaterialTheme.shapes.medium,
                    onClick = onClick,
                )
                .border(selectionBorder(selected), MaterialTheme.shapes.medium),
        ) {
            ModelImageOrPlaceholder(profile.frontImage, Modifier.fillMaxSize())
            if (generating) GeneratingOverlay()
        }
        Text(
            profile.name,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
fun ModelImageOrPlaceholder(path: String?, modifier: Modifier = Modifier) {
    if (path != null) {
        GeneratedImage(path, modifier)
    } else {
        Column(
            modifier.background(MaterialTheme.colorScheme.surfaceVariant).padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AppIcon(R.drawable.ic_mannequin, null, tint = MaterialTheme.colorScheme.outline, size = 28.dp)
            Text(
                stringResource(R.string.body_no_image),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun GeneratingOverlay() {
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp, color = MaterialTheme.colorScheme.inverseOnSurface)
    }
}

/** 各视角的进度列表 */
@Composable
fun ViewProgressRows(progress: ViewsProgress) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        progress.views.forEach { (view, step) ->
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(view.labelRes()), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    StepIndicator(step)
                }
                if (step is StepState.Failed) {
                    Text(
                        step.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        progress.error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun StepIndicator(step: StepState) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        when (step) {
            StepState.Pending -> Text(stringResource(R.string.tryon_step_pending), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            StepState.Running -> {
                CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                Text(stringResource(R.string.tryon_step_running), style = MaterialTheme.typography.labelMedium)
            }
            StepState.Done -> AppIcon(R.drawable.ic_check, stringResource(R.string.tryon_step_done), tint = MaterialTheme.colorScheme.primary, size = 18.dp)
            is StepState.Failed -> AppIcon(R.drawable.ic_error, null, tint = MaterialTheme.colorScheme.error, size = 18.dp)
        }
    }
}

/** 视角的字符串资源 */
fun TryOnView.labelRes(): Int = when (this) {
    TryOnView.FRONT -> R.string.tryon_view_front
    TryOnView.SIDE -> R.string.tryon_view_side
    TryOnView.BACK -> R.string.tryon_view_back
}
