package io.github.nix18.wardrobe.ui.components.atelier

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlin.math.PI
import kotlin.math.sin

private data class BokehOrb(
    val nx: Float,
    val ny: Float,
    val radiusDp: Float,
    val phase: Float,
    val isRose: Boolean,
)

private val EveningBokeh = listOf(
    BokehOrb(0.14f, 0.28f, 18f, 0.3f, true),
    BokehOrb(0.32f, 0.18f, 11f, 1.4f, false),
    BokehOrb(0.54f, 0.34f, 22f, 2.2f, false),
    BokehOrb(0.74f, 0.20f, 28f, 0.8f, false),
    BokehOrb(0.88f, 0.38f, 15f, 1.9f, true),
    BokehOrb(0.42f, 0.56f, 13f, 2.9f, true),
)

/**
 * 法式水彩衣帽间氛围头图（Atelier Watercolor & Sunlit Window Backdrop）：
 * - 使用 [drawWithCache] 缓存渐变画刷与窗影路径，零常驻帧循环、低功耗、瞬时进入系统 UI Idle；
 * - 日间模式：水彩画纸上柔和晕染的山茶花粉与尤加利叶绿淡彩水痕 + 法式百叶窗斜洒暖阳柔光束 + 山茶花瓣与细金拱线；
 * - 夜间模式：巴黎梳妆台暖琥珀台灯柔光晕 + 丝绒暮色散景光斑（Bokeh）。
 */
@Composable
fun AtelierBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extra = MaterialTheme.extraColors
    val isDark = scheme.background.luminance() < 0.35f

    val topWash = if (isDark) Color(0xFF211A22) else Color(0xFFFCF6F3)
    val bottomCanvas = scheme.background
    val blushWash = extra.watercolorBlush
    val sageWash = extra.watercolorSage
    val sunGold = extra.starAmberSoft
    val sunbeam = extra.sunbeamHighlight
    val brassAccent = extra.starAmber
    val petalColor = extra.brand

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val baseBrush = Brush.verticalGradient(listOf(topWash, bottomCanvas))
            val featherBrush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, bottomCanvas),
                startY = h * 0.78f,
                endY = h.coerceAtLeast(1f),
            )
            // 预先在缓存阶段构建水彩画刷与窗影路径，避免每次绘制重复创建 NativeShader
            val blushCenter = Offset(w * 0.16f, h * 0.24f)
            val blushRadius = (w * 0.48f).coerceAtLeast(1f)
            val blushBrush = Brush.radialGradient(
                colors = listOf(blushWash.copy(alpha = 0.82f), blushWash.copy(alpha = 0.25f), Color.Transparent),
                center = blushCenter,
                radius = blushRadius,
            )
            val sageCenter = Offset(w * 0.84f, h * 0.42f)
            val sageRadius = (w * 0.42f).coerceAtLeast(1f)
            val sageBrush = Brush.radialGradient(
                colors = listOf(sageWash.copy(alpha = 0.72f), Color.Transparent),
                center = sageCenter,
                radius = sageRadius,
            )
            val sunCenter = Offset(w * 0.76f, h * 0.12f)
            val sunRadius = (w * 0.36f).coerceAtLeast(1f)
            val sunBrush = Brush.radialGradient(
                colors = listOf(sunGold.copy(alpha = 0.78f), Color.Transparent),
                center = sunCenter,
                radius = sunRadius,
            )
            val sunbeamBrush = Brush.verticalGradient(
                colors = listOf(sunbeam.copy(alpha = 0.42f), sunbeam.copy(alpha = 0.0f)),
                startY = 0f,
                endY = (h * 0.92f).coerceAtLeast(1f),
            )
            val sunbeamsPath = Path().apply {
                listOf(0.46f to 0.13f, 0.65f to 0.09f).forEach { (startRatio, widthRatio) ->
                    val x0 = w * startRatio
                    val bw = w * widthRatio
                    moveTo(x0, 0f)
                    lineTo(x0 + bw, 0f)
                    lineTo(x0 + bw - w * 0.18f, h * 0.92f)
                    lineTo(x0 - w * 0.18f, h * 0.92f)
                    close()
                }
            }
            val arcStroke = Stroke(width = 1.dp.toPx())
            val lampCenter = Offset(w * 0.82f, h * 0.12f)
            val lampRadius = (w * 0.52f).coerceAtLeast(1f)
            val lampBrush = Brush.radialGradient(
                colors = listOf(brassAccent.copy(alpha = 0.22f), petalColor.copy(alpha = 0.08f), Color.Transparent),
                center = lampCenter,
                radius = lampRadius,
            )
            val bokehSpecs = EveningBokeh.map { orb ->
                val breath = 0.5f + 0.5f * sin((PI + orb.phase)).toFloat()
                val alpha = 0.07f + 0.11f * breath
                val base = if (orb.isRose) petalColor else brassAccent
                val c = Offset(w * orb.nx, h * orb.ny)
                val r = (orb.radiusDp.dp.toPx() * (0.92f + 0.14f * breath)).coerceAtLeast(1f)
                Triple(c, r, Brush.radialGradient(listOf(base.copy(alpha = alpha), Color.Transparent), center = c, radius = r))
            }

            onDrawBehind {
                if (w <= 0f || h <= 0f) return@onDrawBehind
                drawRect(brush = baseBrush)
                if (isDark) {
                    drawCircle(brush = lampBrush, radius = lampRadius, center = lampCenter)
                    bokehSpecs.forEach { (c, r, b) -> drawCircle(brush = b, radius = r, center = c) }
                } else {
                    drawCircle(brush = blushBrush, radius = blushRadius, center = blushCenter)
                    drawCircle(brush = sageBrush, radius = sageRadius, center = sageCenter)
                    drawCircle(brush = sunBrush, radius = sunRadius, center = sunCenter)
                    drawPath(path = sunbeamsPath, brush = sunbeamBrush)
                    drawArc(
                        color = brassAccent.copy(alpha = 0.18f),
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(w * 0.56f, h * 0.08f),
                        size = Size(w * 0.40f, h * 1.15f),
                        style = arcStroke,
                    )
                    drawWatercolorPetal(Offset(w * 0.28f, h * 0.22f), 5.5.dp.toPx(), 3.2.dp.toPx(), -17f, petalColor.copy(alpha = 0.22f))
                    drawWatercolorPetal(Offset(w * 0.68f, h * 0.30f), 6.2.dp.toPx(), 3.4.dp.toPx(), 28f, Color(0xFF5B7D6A).copy(alpha = 0.20f))
                    drawWatercolorPetal(Offset(w * 0.89f, h * 0.19f), 4.6.dp.toPx(), 2.8.dp.toPx(), 19f, petalColor.copy(alpha = 0.20f))
                }
                drawRect(brush = featherBrush)
            }
        },
    ) {
        content()
    }
}

private fun DrawScope.drawWatercolorPetal(
    center: Offset,
    rx: Float,
    ry: Float,
    angleDeg: Float,
    color: Color,
) {
    rotate(degrees = angleDeg, pivot = center) {
        drawOval(
            color = color,
            topLeft = Offset(center.x - rx, center.y - ry),
            size = Size(rx * 2f, ry * 2f),
        )
    }
}

internal fun DrawScope.drawSparkleMotif(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.26f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner, center.y - inner, center.x + radius, center.y)
        quadraticTo(center.x + inner, center.y + inner, center.x, center.y + radius)
        quadraticTo(center.x - inner, center.y + inner, center.x - radius, center.y)
        quadraticTo(center.x - inner, center.y - inner, center.x, center.y - radius)
        close()
    }
    drawPath(path, color)
}
