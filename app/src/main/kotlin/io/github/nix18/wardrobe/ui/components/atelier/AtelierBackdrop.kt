package io.github.nix18.wardrobe.ui.components.atelier

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
 * - 日间模式：水彩画纸上柔和晕染的山茶花粉与尤加利叶绿淡彩水痕 + 法式百叶窗斜洒进来的暖阳柔光束
 *   + 微风中轻盈浮动的山茶花瓣与香槟细金拱线装饰。
 * - 夜间模式：巴黎梳妆台暖琥珀台灯柔光晕 + 丝绒暮色呼吸光斑（Bokeh 微尘）。
 */
@Composable
fun AtelierBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extra = MaterialTheme.extraColors
    val isDark = scheme.background.luminance() < 0.35f

    val transition = rememberInfiniteTransition(label = "atelier-backdrop")
    val breeze by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "atelier-breeze",
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "atelier-glow",
    )

    val topWash = if (isDark) Color(0xFF211A22) else Color(0xFFFCF6F3)
    val bottomCanvas = scheme.background

    Box(modifier = modifier) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // 1. 棉浆水彩纸底色柔焦渐变
            drawRect(brush = Brush.verticalGradient(listOf(topWash, bottomCanvas)))

            if (isDark) {
                drawBoudoirLampEvening(
                    amberColor = extra.starAmber,
                    roseColor = extra.brand,
                    pulsePhase = glowPulse,
                )
            } else {
                drawDaytimeWatercolorAtelier(
                    blushWash = extra.watercolorBlush,
                    sageWash = extra.watercolorSage,
                    sunGold = extra.starAmberSoft,
                    sunbeam = extra.sunbeamHighlight,
                    brassAccent = extra.starAmber,
                    petalColor = extra.brand,
                    breezeT = breeze,
                )
            }

            // 底部与页面主画布自然羽化衔接
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, bottomCanvas),
                    startY = h * 0.78f,
                    endY = h,
                ),
            )
        }
        content()
    }
}

private fun DrawScope.drawDaytimeWatercolorAtelier(
    blushWash: Color,
    sageWash: Color,
    sunGold: Color,
    sunbeam: Color,
    brassAccent: Color,
    petalColor: Color,
    breezeT: Float,
) {
    val w = size.width
    val h = size.height
    val drift = (breezeT - 0.5f) * 10.dp.toPx()

    // 1. 左上山茶花粉水彩晕染水痕
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(blushWash.copy(alpha = 0.82f), blushWash.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(w * 0.16f + drift * 0.5f, h * 0.24f),
            radius = w * 0.48f,
        ),
        radius = w * 0.48f,
        center = Offset(w * 0.16f + drift * 0.5f, h * 0.24f),
    )

    // 2. 右侧尤加利叶淡绿与暖阳香槟水彩交融晕染
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(sageWash.copy(alpha = 0.72f), Color.Transparent),
            center = Offset(w * 0.84f - drift * 0.4f, h * 0.42f),
            radius = w * 0.42f,
        ),
        radius = w * 0.42f,
        center = Offset(w * 0.84f - drift * 0.4f, h * 0.42f),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(sunGold.copy(alpha = 0.78f), Color.Transparent),
            center = Offset(w * 0.76f, h * 0.12f),
            radius = w * 0.36f,
        ),
        radius = w * 0.36f,
        center = Offset(w * 0.76f, h * 0.12f),
    )

    // 3. 法式木窗斜洒暖阳柔光束（两条平行透光斜影）
    listOf(0.46f to 0.13f, 0.65f to 0.09f).forEach { (startRatio, widthRatio) ->
        val x0 = w * startRatio + drift * 0.6f
        val bw = w * widthRatio
        val beam = Path().apply {
            moveTo(x0, 0f)
            lineTo(x0 + bw, 0f)
            lineTo(x0 + bw - w * 0.18f, h * 0.92f)
            lineTo(x0 - w * 0.18f, h * 0.92f)
            close()
        }
        drawPath(
            path = beam,
            brush = Brush.verticalGradient(
                colors = listOf(sunbeam.copy(alpha = 0.42f), sunbeam.copy(alpha = 0.0f)),
                startY = 0f,
                endY = h * 0.92f,
            ),
        )
    }

    // 4. 优雅法式拱镜细金装饰弧线（若隐若现的手帐压纹线条）
    drawArc(
        color = brassAccent.copy(alpha = 0.18f),
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.56f, h * 0.08f),
        size = Size(w * 0.40f, h * 1.15f),
        style = Stroke(width = 1.dp.toPx()),
    )

    // 5. 微风中轻飘的 3 瓣淡彩山茶花瓣与尤加利小叶
    drawWatercolorPetal(
        center = Offset(w * 0.28f + drift, h * 0.22f),
        rx = 5.5.dp.toPx(),
        ry = 3.2.dp.toPx(),
        angleDeg = -22f + breezeT * 10f,
        color = petalColor.copy(alpha = 0.22f),
    )
    drawWatercolorPetal(
        center = Offset(w * 0.68f - drift * 0.7f, h * 0.30f),
        rx = 6.2.dp.toPx(),
        ry = 3.4.dp.toPx(),
        angleDeg = 34f - breezeT * 12f,
        color = Color(0xFF5B7D6A).copy(alpha = 0.20f),
    )
    drawWatercolorPetal(
        center = Offset(w * 0.89f + drift * 0.4f, h * 0.19f),
        rx = 4.6.dp.toPx(),
        ry = 2.8.dp.toPx(),
        angleDeg = 15f + breezeT * 8f,
        color = petalColor.copy(alpha = 0.20f),
    )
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

private fun DrawScope.drawBoudoirLampEvening(
    amberColor: Color,
    roseColor: Color,
    pulsePhase: Float,
) {
    val w = size.width
    val h = size.height

    // 右上角梳妆台暖琥珀台灯柔光晕（无月亮、无流星，纯粹室内温馨夜灯感）
    val lampOrigin = Offset(w * 0.82f, h * 0.12f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(amberColor.copy(alpha = 0.22f), roseColor.copy(alpha = 0.08f), Color.Transparent),
            center = lampOrigin,
            radius = w * 0.52f,
        ),
        radius = w * 0.52f,
        center = lampOrigin,
    )

    // 柔和浮动的暖金与山茶粉柔焦散景光斑（Bokeh）
    EveningBokeh.forEach { orb ->
        val breath = 0.5f + 0.5f * sin((pulsePhase * 2.0 * PI + orb.phase)).toFloat()
        val alpha = 0.07f + 0.11f * breath
        val base = if (orb.isRose) roseColor else amberColor
        val center = Offset(w * orb.nx, h * orb.ny)
        val r = orb.radiusDp.dp.toPx() * (0.92f + 0.14f * breath)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(base.copy(alpha = alpha), Color.Transparent),
                center = center,
                radius = r,
            ),
            radius = r,
            center = center,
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
