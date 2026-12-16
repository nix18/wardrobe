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
            // 单趟线性水彩底晕画刷（避免多层径向渐变叠加在软件光栅化器上的逐像素开销）
            val washBrush = if (isDark) {
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF281F26),
                        Color(0xFF221D21),
                        bottomCanvas,
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.45f, h.coerceAtLeast(1f)),
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        blushWash.copy(alpha = 0.62f),
                        topWash,
                        sageWash.copy(alpha = 0.36f),
                        bottomCanvas,
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.72f, h.coerceAtLeast(1f)),
                )
            }
            val sunbeamColor = sunbeam.copy(alpha = 0.24f)
            val sunbeamsPath = Path().apply {
                listOf(0.48f to 0.11f, 0.66f to 0.08f).forEach { (startRatio, widthRatio) ->
                    val x0 = w * startRatio
                    val bw = w * widthRatio
                    moveTo(x0, 0f)
                    lineTo(x0 + bw, 0f)
                    lineTo(x0 + bw - w * 0.16f, h * 0.85f)
                    lineTo(x0 - w * 0.16f, h * 0.85f)
                    close()
                }
            }
            val arcStroke = Stroke(width = 1.dp.toPx())

            onDrawBehind {
                if (w <= 0f || h <= 0f) return@onDrawBehind
                drawRect(brush = washBrush)
                if (isDark) {
                    EveningBokeh.forEach { orb ->
                        val base = if (orb.isRose) petalColor else brassAccent
                        drawCircle(
                            color = base.copy(alpha = 0.10f),
                            radius = orb.radiusDp.dp.toPx(),
                            center = Offset(w * orb.nx, h * orb.ny),
                        )
                    }
                } else {
                    drawCircle(
                        color = sunGold.copy(alpha = 0.32f),
                        radius = w * 0.22f,
                        center = Offset(w * 0.76f, h * 0.14f),
                    )
                    drawPath(path = sunbeamsPath, color = sunbeamColor)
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
