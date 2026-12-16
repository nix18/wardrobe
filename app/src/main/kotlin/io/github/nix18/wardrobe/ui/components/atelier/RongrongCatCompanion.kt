package io.github.nix18.wardrobe.ui.components.atelier

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * 原创衣帽间陪伴猫咪「绒绒（Rongrong）」：
 * 一只系着干枯山茶粉丝带蝴蝶结、窝在尤加利丝绒软垫上的奶油杏色长毛小猫。
 * 轻触「摸摸头」时不会躲闪，而是舒服地歪头眯起笑眼呼噜噜，飘起小爱心并展开一张和纸胶带穿搭手记便签。
 */
enum class RongrongMood {
    /** 日常慵懒窝垫款：系着山茶玫瑰丝带结安静眨眼摇尾巴 */
    COZY,
    /** 穿搭理衣款：爪边拨弄一颗香槟金小毛线球（后台 AI 识图或生图进行中） */
    STYLING,
    /** 心头好收藏款：怀抱一朵山茶小花 */
    HEART,
    /** 梳妆台夜灯款：依偎在暖琥珀微光旁犯困打呼（深色模式） */
    EVENING,
}

@Composable
fun InteractiveRongrong(
    modifier: Modifier = Modifier,
    mood: RongrongMood? = null,
    favoritesMode: Boolean = false,
    spriteSize: Dp = 48.dp,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val effectiveMood = when {
        mood != null -> mood
        favoritesMode -> RongrongMood.HEART
        isDark -> RongrongMood.EVENING
        else -> RongrongMood.COZY
    }
    val haptic = LocalHapticFeedback.current

    var purring by remember { mutableStateOf(false) }
    var petCounter by remember { mutableIntStateOf(0) }

    // 摸摸头时亲昵地微歪脑袋蹭手心（原地撒娇，不做躲避位移）
    val affectionateTilt by animateFloatAsState(
        targetValue = if (purring) -7f else 0f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow),
        label = "cat-purr-tilt",
    )
    val bounceScale by animateFloatAsState(
        targetValue = if (purring) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "cat-purr-scale",
    )

    SafePeriodicMotionEffect(key = petCounter) {
        if (purring) {
            delay(3000)
            purring = false
        }
    }

    val cozyLines = listOf(
        stringResource(R.string.v2_cat_purr_1),
        stringResource(R.string.v2_cat_purr_2),
    )
    val stylingLine = stringResource(R.string.v2_cat_styling)
    val favLine = stringResource(R.string.v2_cat_favorites)
    val eveningLine = stringResource(R.string.v2_cat_evening)

    val noteText = when {
        effectiveMood == RongrongMood.STYLING -> stylingLine
        favoritesMode || effectiveMood == RongrongMood.HEART -> favLine
        effectiveMood == RongrongMood.EVENING && petCounter % 2 == 1 -> eveningLine
        else -> cozyLines[petCounter % cozyLines.size]
    }

    Row(
        modifier = modifier.clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
    ) {
        AnimatedVisibility(
            visible = purring,
            enter = fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.88f, transformOrigin = TransformOrigin(1f, 0.5f)),
            exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.9f, transformOrigin = TransformOrigin(1f, 0.5f)),
        ) {
            WashiWhisperNote(
                text = noteText,
                modifier = Modifier.padding(end = 6.dp).widthIn(max = 200.dp),
            )
        }

        RongrongCatAvatar(
            mood = effectiveMood,
            purring = purring,
            size = spriteSize,
            modifier = Modifier
                .graphicsLayer {
                    rotationZ = affectionateTilt
                    scaleX = bounceScale
                    scaleY = bounceScale
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    petCounter += 1
                    purring = true
                },
        )
    }
}

@Composable
private fun WashiWhisperNote(
    text: String,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier.atelierFrame(
                color = extra.starAmber.copy(alpha = 0.38f),
                inset = 3.5.dp,
                cornerRadius = 10.dp,
                strokeWidth = 0.75.dp,
            ),
            shape = RoundedCornerShape(13.dp),
            color = extra.card,
            shadowElevation = 3.dp,
        ) {
            Text(
                text = text,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            )
        }
    }
}

/**
 * 纯矢量水彩风工坊小猫「绒绒」：
 * 圆润奶杏色绒毛脸蛋、粉嫩猫耳、山茶粉丝带蝴蝶结、尤加利丝绒软垫、轻轻摇晃的蓬松尾巴与摸摸头呼噜小爱心。
 */
@Composable
fun RongrongCatAvatar(
    modifier: Modifier = Modifier,
    mood: RongrongMood = RongrongMood.COZY,
    purring: Boolean = false,
    size: Dp = 48.dp,
) {
    val extra = MaterialTheme.extraColors
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    val transition = rememberInfiniteTransition(label = "rongrong-cat")
    val swayPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rongrong-sway",
    )

    val eyeOpen = remember { Animatable(1f) }
    SafePeriodicMotionEffect(key = Unit) {
        val rng = Random(19)
        while (true) {
            delay(3300L + rng.nextLong(2100L))
            eyeOpen.animateTo(0.10f, tween(90))
            eyeOpen.animateTo(1f, tween(130))
        }
    }

    val breath = sin(swayPhase * 2.0 * PI).toFloat()

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleY = 1f + 0.025f * breath
                    scaleX = 1f - 0.018f * breath
                    transformOrigin = TransformOrigin(0.5f, 0.88f)
                },
        ) {
            val u = this.size.width / 64f
            val furCream = Color(0xFFFFF7ED)
            val furApricot = Color(0xFFF3D5B5)
            val furOutline = if (isDark) Color(0xFFD6B499) else Color(0xFF9C765C)
            val earPink = Color(0xFFF4B8C0)
            val cushionColor = if (isDark) Color(0xFF344C3F) else Color(0xFFC7DECFC4).let { Color(0xFFCDE0D3) }
            val cushionTrim = extra.starAmber
            val eyeDark = Color(0xFF3E2A24)

            // 1. 尤加利绿丝绒椭圆小坐垫
            drawOval(
                color = extra.paperShadow,
                topLeft = Offset(9f * u, 51.5f * u),
                size = Size(46f * u, 8.5f * u),
            )
            drawRoundRect(
                color = cushionColor,
                topLeft = Offset(10f * u, 47.5f * u),
                size = Size(44f * u, 10f * u),
                cornerRadius = CornerRadius(6f * u, 6f * u),
            )
            drawRoundRect(
                color = cushionTrim.copy(alpha = 0.55f),
                topLeft = Offset(10f * u, 47.5f * u),
                size = Size(44f * u, 10f * u),
                cornerRadius = CornerRadius(6f * u, 6f * u),
                style = Stroke(width = 1.1f * u),
            )

            // 2. 右侧蓬松轻轻摇摆的奶油小猫尾
            val tailWag = breath * 3.2f * u
            val tailPath = Path().apply {
                moveTo(45f * u, 47f * u)
                cubicTo(56f * u, 45f * u, 60f * u + tailWag, 32f * u, 52f * u + tailWag * 0.6f, 29f * u)
                cubicTo(47f * u, 27.5f * u, 45f * u, 35f * u, 43f * u, 43f * u)
                close()
            }
            drawPath(tailPath, brush = Brush.linearGradient(listOf(furCream, furApricot)))
            drawPath(tailPath, color = furOutline, style = Stroke(width = 1.3f * u))

            // 3. 圆滚滚的糯米团子身体
            drawOval(
                brush = Brush.verticalGradient(listOf(furCream, furApricot), startY = 34f * u, endY = 54f * u),
                topLeft = Offset(16f * u, 35f * u),
                size = Size(32f * u, 18.5f * u),
            )
            drawOval(
                color = furOutline,
                topLeft = Offset(16f * u, 35f * u),
                size = Size(32f * u, 18.5f * u),
                style = Stroke(width = 1.3f * u),
            )

            // 4. 两只尖尖软萌猫耳朵（左耳与右耳 + 樱花粉内耳廓）
            val leftEar = Path().apply {
                moveTo(16.5f * u, 24f * u)
                lineTo(13.5f * u, 10.5f * u)
                lineTo(26.5f * u, 16.5f * u)
                close()
            }
            val rightEar = Path().apply {
                moveTo(47.5f * u, 24f * u)
                lineTo(50.5f * u, 10.5f * u)
                lineTo(37.5f * u, 16.5f * u)
                close()
            }
            drawPath(leftEar, furApricot)
            drawPath(rightEar, furApricot)
            drawPath(leftEar, furOutline, style = Stroke(width = 1.35f * u))
            drawPath(rightEar, furOutline, style = Stroke(width = 1.35f * u))

            val leftInner = Path().apply {
                moveTo(18f * u, 22f * u)
                lineTo(16f * u, 13.8f * u)
                lineTo(24f * u, 17.8f * u)
                close()
            }
            val rightInner = Path().apply {
                moveTo(46f * u, 22f * u)
                lineTo(48f * u, 13.8f * u)
                lineTo(40f * u, 17.8f * u)
                close()
            }
            drawPath(leftInner, earPink.copy(alpha = 0.78f))
            drawPath(rightInner, earPink.copy(alpha = 0.78f))

            // 5. 蓬松圆润小猫脑袋 + 额头浅杏色虎斑纹
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(furCream, furCream, furApricot),
                    center = Offset(31f * u, 25f * u),
                    radius = 20f * u,
                ),
                topLeft = Offset(14.5f * u, 14.5f * u),
                size = Size(35f * u, 27f * u),
            )
            // 额头三条温柔浅杏纹
            listOf(29f, 32f, 35f).forEachIndexed { idx, tx ->
                val len = if (idx == 1) 5.2f else 3.8f
                drawLine(
                    color = furApricot.copy(alpha = 0.9f),
                    start = Offset(tx * u, 16.2f * u),
                    end = Offset(tx * u, (16.2f + len) * u),
                    strokeWidth = 1.5f * u,
                    cap = StrokeCap.Round,
                )
            }
            drawOval(
                color = furOutline,
                topLeft = Offset(14.5f * u, 14.5f * u),
                size = Size(35f * u, 27f * u),
                style = Stroke(width = 1.35f * u),
            )

            // 6. 腮红、眼睛、粉鼻头与 ω 猫咪小嘴 + 胡须
            val blushAlpha = if (purring) 0.85f else 0.48f
            drawOval(extra.spriteBlush.copy(alpha = blushAlpha), Offset(18.5f * u, 30.2f * u), Size(6.4f * u, 3.6f * u))
            drawOval(extra.spriteBlush.copy(alpha = blushAlpha), Offset(39.1f * u, 30.2f * u), Size(6.4f * u, 3.6f * u))

            val open = eyeOpen.value
            if (purring || open < 0.32f) {
                // 摸摸头享受呼噜笑眼 ^ ^
                listOf(24.8f * u, 39.2f * u).forEach { ex ->
                    drawArc(
                        color = eyeDark,
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(ex - 2.8f * u, 25.5f * u),
                        size = Size(5.6f * u, 4.8f * u),
                        style = Stroke(width = 1.7f * u, cap = StrokeCap.Round),
                    )
                }
            } else {
                listOf(24.8f * u, 39.2f * u).forEach { ex ->
                    val ey = 27.6f * u
                    drawOval(
                        color = eyeDark,
                        topLeft = Offset(ex - 2.5f * u, ey - 2.6f * u * open),
                        size = Size(5.0f * u, 5.2f * u * open),
                    )
                    drawCircle(Color(0xFFB67D4E), radius = 1.2f * u * open, center = Offset(ex + 0.4f * u, ey + 0.6f * u))
                    drawCircle(Color.White, radius = 0.95f * u, center = Offset(ex - 0.8f * u, ey - 0.9f * u))
                }
            }

            // 小粉鼻 + ω 小猫嘴
            drawCircle(Color(0xFFE58A98), radius = 1.35f * u, center = Offset(32f * u, 30.2f * u))
            val mouth = Path().apply {
                moveTo(28.6f * u, 32.0f * u)
                quadraticTo(30.3f * u, 34.0f * u, 32f * u, 31.8f * u)
                quadraticTo(33.7f * u, 34.0f * u, 35.4f * u, 32.0f * u)
            }
            drawPath(mouth, eyeDark, style = Stroke(width = 1.35f * u, cap = StrokeCap.Round))

            // 细细小胡须
            val whiskerColor = furOutline.copy(alpha = 0.65f)
            drawLine(whiskerColor, Offset(12.5f * u, 28.5f * u), Offset(18.2f * u, 29.5f * u), strokeWidth = 0.95f * u, cap = StrokeCap.Round)
            drawLine(whiskerColor, Offset(12.8f * u, 32.0f * u), Offset(18.2f * u, 31.6f * u), strokeWidth = 0.95f * u, cap = StrokeCap.Round)
            drawLine(whiskerColor, Offset(51.5f * u, 28.5f * u), Offset(45.8f * u, 29.5f * u), strokeWidth = 0.95f * u, cap = StrokeCap.Round)
            drawLine(whiskerColor, Offset(51.2f * u, 32.0f * u), Offset(45.8f * u, 31.6f * u), strokeWidth = 0.95f * u, cap = StrokeCap.Round)

            // 7. 颈间干枯山茶粉丝带蝴蝶结 + 两只白色小肉垫前爪
            drawSilkBow(u, extra.brand, extra.starAmber)
            drawOval(furCream, Offset(23.5f * u, 48.2f * u), Size(6.5f * u, 4.6f * u))
            drawOval(furOutline, Offset(23.5f * u, 48.2f * u), Size(6.5f * u, 4.6f * u), style = Stroke(width = 1.1f * u))
            drawOval(furCream, Offset(34.0f * u, 48.2f * u), Size(6.5f * u, 4.6f * u))
            drawOval(furOutline, Offset(34.0f * u, 48.2f * u), Size(6.5f * u, 4.6f * u), style = Stroke(width = 1.1f * u))

            // 8. 情境小物件（STYLING：金色毛线球 | HEART/purring：漂浮水彩小爱心 | EVENING：梳妆台暖灯微芒）
            when {
                mood == RongrongMood.STYLING -> {
                    val ballCenter = Offset(44.5f * u, 50.2f * u)
                    drawCircle(Color(0xFFE7B25C), radius = 4.6f * u, center = ballCenter)
                    drawCircle(Color(0xFFA87424), radius = 4.6f * u, center = ballCenter, style = Stroke(width = 1.0f * u))
                    drawArc(
                        Color(0xFFFFE5AF),
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(ballCenter.x - 3f * u, ballCenter.y - 3f * u),
                        size = Size(6f * u, 6f * u),
                        style = Stroke(width = 0.9f * u),
                    )
                }
                mood == RongrongMood.EVENING -> {
                    drawSparkleMotif(Offset(51f * u, 13f * u), 3.4f * u, extra.starAmber)
                }
            }

            if (purring || mood == RongrongMood.HEART) {
                drawTinyHeart(Offset(49.5f * u, 13.5f * u), 4.2f * u, extra.brand)
                if (purring) {
                    drawSparkleMotif(Offset(11.5f * u, 14f * u), 3.2f * u, extra.starAmber)
                }
            }
        }
    }
}

private fun DrawScope.drawSilkBow(u: Float, color: Color, pearlGold: Color) {
    val cx = 32f * u
    val cy = 40.8f * u
    val left = Path().apply {
        moveTo(cx, cy)
        cubicTo(cx - 7.2f * u, cy - 4.5f * u, cx - 8.5f * u, cy + 3.5f * u, cx, cy + 1.3f * u)
        close()
    }
    val right = Path().apply {
        moveTo(cx, cy)
        cubicTo(cx + 7.2f * u, cy - 4.5f * u, cx + 8.5f * u, cy + 3.5f * u, cx, cy + 1.3f * u)
        close()
    }
    drawPath(left, color)
    drawPath(right, color)
    drawLine(color, Offset(cx - 1f * u, cy + 1f * u), Offset(cx - 4.5f * u, cy + 5.6f * u), strokeWidth = 1.9f * u, cap = StrokeCap.Round)
    drawLine(color, Offset(cx + 1f * u, cy + 1f * u), Offset(cx + 4.5f * u, cy + 5.6f * u), strokeWidth = 1.9f * u, cap = StrokeCap.Round)
    drawCircle(pearlGold, radius = 1.9f * u, center = Offset(cx, cy + 0.5f * u))
}

private fun DrawScope.drawTinyHeart(center: Offset, sizePx: Float, color: Color) {
    val s = sizePx
    val p = Path().apply {
        moveTo(center.x, center.y + s * 0.55f)
        cubicTo(center.x - s, center.y - s * 0.1f, center.x - s * 0.55f, center.y - s * 0.85f, center.x, center.y - s * 0.30f)
        cubicTo(center.x + s * 0.55f, center.y - s * 0.85f, center.x + s, center.y - s * 0.1f, center.x, center.y + s * 0.55f)
        close()
    }
    drawPath(p, color)
}
