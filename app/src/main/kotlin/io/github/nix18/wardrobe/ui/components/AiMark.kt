package io.github.nix18.wardrobe.ui.components

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.data.image.AiImageInfo
import io.github.nix18.wardrobe.data.image.AiMarkSpec
import io.github.nix18.wardrobe.data.image.readAiImageInfo
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.Shadow as TextShadow
import com.kyant.backdrop.shadow.Shadow as GlassShadow

/**
 * 带“AI生成”显式标识的图片。标识贴在图片本身的右下角，而不是外面容器的角上：
 * [contentScale] 为 Fit 时，图片按自身宽高比在容器内居中，标识随之落在图片内；为 Crop 等铺满容器时，标识在容器右下角。
 * 标识大小按图片显示尺寸的比例计算，小图、详情页、全屏中的相对位置与大小都相同；
 * 要缩放、拖动图片时，把变换加在 [modifier] 上，标识跟着图片一起变换。
 *
 * @param path 用来读取宽高比与右下角亮度的文件（相对 filesDir），通常就是显示的文件
 * @param labelled 为 false 时只显示图片（如用户自己上传的照片）
 */
@Composable
fun AiLabelledImage(
    path: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    contentDescription: String? = null,
    labelled: Boolean = true,
) {
    if (!labelled || path == null) {
        LocalImage(path, contentDescription, modifier, contentScale)
        return
    }
    val info = rememberAiImageInfo(path)
    val backdrop = rememberLayerBackdrop()
    val fit = contentScale == ContentScale.Fit
    Box(modifier, contentAlignment = Alignment.Center) {
        // 宽高比读出来之前先按 Fit 铺满显示；读出来后容器收缩到图片大小，图片位置不变
        Box(if (fit && info != null) Modifier.aspectRatio(info.aspect) else Modifier.fillMaxSize()) {
            LocalImage(path, contentDescription, Modifier.fillMaxSize().layerBackdrop(backdrop), contentScale)
            if (!fit || info != null) AiGeneratedMark(backdrop, lightCorner = info?.lightCorner ?: false)
        }
    }
}

/** 图片的宽高比与右下角亮度，在 IO 线程读取；读取完成前为 null */
@Composable
fun rememberAiImageInfo(path: String?): AiImageInfo? {
    val context = LocalContext.current
    val info by produceState<AiImageInfo?>(initialValue = null, path) {
        value = path?.let { withContext(Dispatchers.IO) { runCatching { readAiImageInfo(File(context.filesDir, it)) }.getOrNull() } }
    }
    return info
}

/**
 * “AI生成”标识：流体玻璃胶囊。玻璃取下面的图片做模糊、增强饱和度，边缘有折射与高光（Android 13 起），
 * 再叠一层浅色或深色的半透明底，保证文字在任何背景上都清楚：右下角偏亮时用浅色玻璃、深色字，偏暗时用深色玻璃、白字。
 * Android 12 以下没有实时模糊，改用更不透明的底。
 * 放在与图片同样大小的 Box 里，[backdrop] 记录的是这张图片（见 [AiLabelledImage]）。
 */
@Composable
fun BoxScope.AiGeneratedMark(backdrop: Backdrop, lightCorner: Boolean) {
    BoxWithConstraints(Modifier.matchParentSize()) {
        val short = min(maxWidth, maxHeight)
        val text = max(short * AiMarkSpec.TEXT, 7.dp)
        val fontSize = with(LocalDensity.current) { text.toSp() }
        val glass = if (lightCorner) LightGlass else DarkGlass
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(short * AiMarkSpec.MARGIN)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { CircleShape },
                    effects = {
                        vibrancy()
                        blur(text.toPx() * 0.5f)
                        lens(refractionHeight = text.toPx() * 0.35f, refractionAmount = text.toPx() * 0.7f)
                    },
                    highlight = { Highlight(width = max(text * 0.05f, 0.5.dp), alpha = glass.highlight) },
                    shadow = { GlassShadow(radius = text * 0.6f, color = Color.Black.copy(alpha = 0.12f)) },
                    onDrawSurface = { drawRect(if (BlurSupported) glass.tint else glass.fallbackTint) },
                )
                .padding(horizontal = text * AiMarkSpec.PAD_H, vertical = text * AiMarkSpec.PAD_V),
        ) {
            Text(
                stringResource(R.string.ai_generated_mark),
                color = glass.text,
                fontSize = fontSize,
                lineHeight = fontSize * AiMarkSpec.LINE_HEIGHT,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = TextStyle(
                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
                    shadow = glass.textShadow,
                ),
            )
        }
    }
}

/** 玻璃的配色：半透明底（有模糊 / 无模糊时）、文字颜色与阴影、边缘高光强度 */
private class GlassColors(
    val tint: Color,
    val fallbackTint: Color,
    val text: Color,
    val textShadow: TextShadow?,
    val highlight: Float,
)

private val LightGlass = GlassColors(
    tint = Color.White.copy(alpha = 0.3f),
    fallbackTint = Color.White.copy(alpha = 0.72f),
    text = Color(0xFF1F1F22),
    textShadow = null,
    highlight = 1f,
)

private val DarkGlass = GlassColors(
    tint = Color.Black.copy(alpha = 0.2f),
    fallbackTint = Color.Black.copy(alpha = 0.45f),
    text = Color.White,
    textShadow = TextShadow(Color.Black.copy(alpha = 0.3f), Offset(0f, 1f), blurRadius = 3f),
    highlight = 0.7f,
)

/** 实时模糊（RenderEffect）需要 Android 12 */
private val BlurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
