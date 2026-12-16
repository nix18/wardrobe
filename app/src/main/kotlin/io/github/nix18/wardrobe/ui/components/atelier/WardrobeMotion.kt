package io.github.nix18.wardrobe.ui.components.atelier

import android.animation.ValueAnimator
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext

val LocalMotionEnabled = staticCompositionLocalOf { true }

/**
 * 安全的间歇动效协程（用于猫咪自然眨眼、摸摸头呼噜气泡自动收起等）：
 * - 在 Robolectric / createComposeRule 下检测到 [InfiniteAnimationPolicy] 时立即退出；
 * - 在系统无障碍或自动化测试关闭动画（`animator_duration_scale == 0`）时立即退出，不启动任何帧回调。
 */
@Composable
fun SafePeriodicMotionEffect(
    key: Any? = Unit,
    block: suspend CoroutineScope.() -> Unit,
) {
    val context = LocalContext.current
    val enabled = LocalMotionEnabled.current && !LocalInspectionMode.current
    LaunchedEffect(key, enabled) {
        if (!enabled) return@LaunchedEffect
        if (currentCoroutineContext()[InfiniteAnimationPolicy] != null) return@LaunchedEffect
        if (!runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)) return@LaunchedEffect
        val scale = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
        if (scale <= 0f) return@LaunchedEffect
        block()
    }
}

/**
 * 法式水彩手帐细金线画框装饰（内缩香槟细实线框 + 四角珍珠小圆点），
 * 赋予卡片精致杂志画册与香氛礼盒签卡质感。
 */
fun Modifier.atelierFrame(
    color: Color,
    inset: Dp = 5.dp,
    cornerRadius: Dp = 14.dp,
    strokeWidth: Dp = 0.85.dp,
): Modifier = drawWithCache {
    val insetPx = inset.toPx()
    val strokePx = strokeWidth.toPx()
    val radiusPx = cornerRadius.toPx()
    val dotR = 1.6.dp.toPx()
    onDrawWithContent {
        drawContent()
        if (size.width > insetPx * 2 && size.height > insetPx * 2) {
            drawRoundRect(
                color = color,
                topLeft = Offset(insetPx, insetPx),
                size = Size(size.width - insetPx * 2, size.height - insetPx * 2),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = strokePx),
            )
            val dOff = insetPx + radiusPx * 0.42f
            listOf(
                Offset(dOff, dOff),
                Offset(size.width - dOff, dOff),
                Offset(dOff, size.height - dOff),
                Offset(size.width - dOff, size.height - dOff),
            ).forEach { pt ->
                drawCircle(color = color.copy(alpha = (color.alpha * 1.35f).coerceAtMost(0.85f)), radius = dotR, center = pt)
            }
        }
    }
}
