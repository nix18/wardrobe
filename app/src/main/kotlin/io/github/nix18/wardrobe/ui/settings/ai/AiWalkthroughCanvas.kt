package io.github.nix18.wardrobe.ui.settings.ai

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.ui.components.atelier.SafePeriodicMotionEffect
import io.github.nix18.wardrobe.ui.components.atelier.drawSparkleMotif
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlinx.coroutines.isActive

internal enum class WalkthroughAnimKind {
    /** 关闭宣传弹窗 × → 点击「+ 创建 API Key」 */
    DISMISS_POPUP_CREATE,
    /** 依次点亮 Vision 与 Seedream 模型开关 */
    TOGGLE_ACTIVATE,
    /** 手机浏览器点 ⋮ → 勾选「桌面版网站」 */
    DESKTOP_MODE,
    /** 点击新建密钥 → 弹出钥匙条 → 点复制后钥匙飞出 */
    COPY_KEY_ONCE,
    /** 划掉二维码 → 切到「手机号短信登录」 */
    SWITCH_LOGIN_TAB,
    /** 保持左侧「标准 API Key」标签并点击新建 */
    SWITCH_KEY_TAB_STANDARD,
    /** 切到右侧「Coding Plan」标签并点击新建 */
    SWITCH_KEY_TAB_CODING,
    /** 选中 Lite/Pro 订阅档位 → 跳转到专属 API Key */
    PLAN_SUBSCRIBE_KEY,
}

/**
 * 纯 Compose Canvas 绘制的迷你控制台动态演示舞台（类 SVG 关键帧路径动画）：
 * - 通过 [SafePeriodicMotionEffect] 驱动，在真机上平滑循环演示光标轨迹、点击涟漪、开关切换与钥匙复制；
 * - 在系统关闭动画或自动化截图测试中稳定停驻在关键演示帧（`0.62f`），保证零闪烁与高可读性。
 */
@Composable
internal fun AnimatedConsoleWalkthrough(
    kind: WalkthroughAnimKind,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val brand = extra.brand
    val amber = extra.starAmber
    val blush = extra.watercolorBlush
    val surface = MaterialTheme.colorScheme.surface
    val card = extra.card
    val outline = MaterialTheme.colorScheme.outlineVariant
    val muted = MaterialTheme.colorScheme.outline
    val emerald = Color(0xFF4F9A73)

    val phase = remember(kind) { Animatable(0.62f) }
    val cursorPath = remember { Path() }
    var replayToken by remember(kind) { mutableIntStateOf(0) }
    // 展开后播放 4 轮完整演示并停驻在关键演示帧（轻点画布可随时重播），避免长时间停留页面时常驻 GPU 空转
    SafePeriodicMotionEffect(key = kind to replayToken) {
        repeat(4) {
            if (!isActive) return@SafePeriodicMotionEffect
            phase.snapTo(0f)
            phase.animateTo(1f, tween(3400, easing = LinearEasing))
        }
        phase.snapTo(0.62f)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { replayToken++ },
    ) {
        val w = size.width
        val h = size.height
        if (w < 96.dp.toPx() || h < 32.dp.toPx()) return@Canvas
        // 仅在绘制阶段读取 phase.value，零重组开销驱动 60/120fps 动效
        val t = phase.value
        val pad = 4.dp.toPx()

        // 柔和底板画布
        drawRoundRect(
            color = surface.copy(alpha = 0.82f),
            topLeft = Offset(0f, 0f),
            size = size,
            cornerRadius = CornerRadius(8.dp.toPx()),
        )

        when (kind) {
            WalkthroughAnimKind.DISMISS_POPUP_CREATE -> drawDismissPopupCreate(
                t = t, w = w, h = h, pad = pad, cursorPath = cursorPath,
                brand = brand, amber = amber, blush = blush, card = card, outline = outline, muted = muted,
            )
            WalkthroughAnimKind.TOGGLE_ACTIVATE -> drawToggleActivate(
                t = t, w = w, h = h, pad = pad, cursorPath = cursorPath,
                brand = brand, amber = amber, blush = blush, card = card, outline = outline, emerald = emerald,
            )
            WalkthroughAnimKind.DESKTOP_MODE -> drawDesktopMode(
                t = t, w = w, h = h, pad = pad, cursorPath = cursorPath,
                brand = brand, amber = amber, blush = blush, card = card, outline = outline, muted = muted, emerald = emerald,
            )
            WalkthroughAnimKind.COPY_KEY_ONCE -> drawCopyKeyOnce(
                t = t, w = w, h = h, pad = pad, cursorPath = cursorPath,
                brand = brand, amber = amber, blush = blush, card = card, outline = outline, muted = muted, emerald = emerald,
            )
            WalkthroughAnimKind.SWITCH_LOGIN_TAB -> drawSwitchLoginTab(
                t = t, w = w, h = h, pad = pad, cursorPath = cursorPath,
                brand = brand, amber = amber, blush = blush, card = card, outline = outline, muted = muted,
            )
            WalkthroughAnimKind.SWITCH_KEY_TAB_STANDARD -> drawSwitchKeyTab(
                t = t, targetCoding = false, w = w, h = h, pad = pad, cursorPath = cursorPath,
                brand = brand, amber = amber, blush = blush, card = card, outline = outline, muted = muted,
            )
            WalkthroughAnimKind.SWITCH_KEY_TAB_CODING -> drawSwitchKeyTab(
                t = t, targetCoding = true, w = w, h = h, pad = pad, cursorPath = cursorPath,
                brand = brand, amber = amber, blush = blush, card = card, outline = outline, muted = muted,
            )
            WalkthroughAnimKind.PLAN_SUBSCRIBE_KEY -> drawPlanSubscribeKey(
                t = t, w = w, h = h, pad = pad, cursorPath = cursorPath,
                brand = brand, amber = amber, blush = blush, card = card, outline = outline, muted = muted, emerald = emerald,
            )
        }
    }
}

private fun DrawScope.drawSafeBar(
    color: Color,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    radius: Float,
) {
    if (width <= 0.5f || height <= 0.5f) return
    drawRoundRect(color, Offset(left, top), Size(width, height), CornerRadius(radius))
}

private fun DrawScope.drawDismissPopupCreate(
    t: Float,
    w: Float,
    h: Float,
    pad: Float,
    cursorPath: Path,
    brand: Color,
    amber: Color,
    blush: Color,
    card: Color,
    outline: Color,
    muted: Color,
) {
    // 左侧侧栏 + 主区按钮骨架
    val sideW = (w * 0.22f).coerceAtLeast(14.dp.toPx())
    val sideH = (h - pad * 2).coerceAtLeast(0f)
    drawSafeBar(card, pad, pad, sideW, sideH, 5.dp.toPx())
    val sideBarW = (sideW - 12.dp.toPx()).coerceAtLeast(0f)
    drawSafeBar(outline.copy(alpha = 0.55f), pad + 6.dp.toPx(), h * 0.28f, sideBarW, 4.dp.toPx(), 2.dp.toPx())
    drawSafeBar(brand.copy(alpha = 0.45f), pad + 6.dp.toPx(), h * 0.52f, sideBarW, 5.dp.toPx(), 2.5.dp.toPx())

    // 「+ 创建 API Key」目标按钮
    val btnX = sideW + pad * 2.5f
    val btnY = h * 0.24f
    val btnW = (w * 0.34f).coerceAtLeast(18.dp.toPx())
    val btnH = h * 0.30f
    val btnClicked = t >= 0.62f
    drawRoundRect(
        color = if (btnClicked) brand else blush.copy(alpha = 0.85f),
        topLeft = Offset(btnX, btnY),
        size = Size(btnW, btnH),
        cornerRadius = CornerRadius(6.dp.toPx()),
    )
    drawRoundRect(
        color = brand,
        topLeft = Offset(btnX, btnY),
        size = Size(btnW, btnH),
        cornerRadius = CornerRadius(6.dp.toPx()),
        style = Stroke(1.1.dp.toPx()),
    )
    val plusCx = btnX + 9.dp.toPx()
    val plusCy = btnY + btnH * 0.5f
    val fg = if (btnClicked) Color.White else brand
    drawLine(fg, Offset(plusCx - 3.dp.toPx(), plusCy), Offset(plusCx + 3.dp.toPx(), plusCy), 1.4.dp.toPx(), StrokeCap.Round)
    drawLine(fg, Offset(plusCx, plusCy - 3.dp.toPx()), Offset(plusCx, plusCy + 3.dp.toPx()), 1.4.dp.toPx(), StrokeCap.Round)
    drawSafeBar(fg.copy(alpha = 0.85f), plusCx + 6.dp.toPx(), plusCy - 2.dp.toPx(), (btnW - 22.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())

    // 生成后的密钥行
    val keyAlpha = smoothRange(t, 0.68f, 0.82f)
    val keyRowW = (w - btnX - pad * 2).coerceAtLeast(0f)
    if (keyAlpha > 0.01f && keyRowW > 12.dp.toPx()) {
        drawSafeBar(amber.copy(alpha = 0.22f * keyAlpha), btnX, h * 0.63f, keyRowW, h * 0.24f, 5.dp.toPx())
        drawSafeBar(amber.copy(alpha = 0.85f * keyAlpha), btnX + 8.dp.toPx(), h * 0.72f, (keyRowW * 0.48f).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())
        drawSparkleMotif(Offset(w - pad * 4, h * 0.74f), 4.dp.toPx(), brand.copy(alpha = keyAlpha))
    }

    // 右上角宣传弹窗（t < 0.38 时展示，点击 × 后缩小消失）
    val popupScale = 1f - smoothRange(t, 0.30f, 0.42f)
    val closeCenter = Offset(w - pad * 3.2f, pad + 8.dp.toPx())
    if (popupScale > 0.02f) {
        val popW = (w * 0.36f * popupScale).coerceAtLeast(0f)
        val popH = (h * 0.62f * popupScale).coerceAtLeast(0f)
        val popLeft = w - pad * 2 - popW
        val popTop = pad + 2.dp.toPx()
        if (popW > 2f && popH > 2f) {
            drawRoundRect(card.copy(alpha = 0.96f * popupScale), Offset(popLeft, popTop), Size(popW, popH), CornerRadius(6.dp.toPx()))
            drawRoundRect(muted.copy(alpha = 0.55f * popupScale), Offset(popLeft, popTop), Size(popW, popH), CornerRadius(6.dp.toPx()), style = Stroke(0.9.dp.toPx()))
            drawSafeBar(outline.copy(alpha = 0.6f * popupScale), popLeft + 6.dp.toPx(), popTop + popH * 0.45f, (popW - 12.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())
        }
        val r = 2.6.dp.toPx() * popupScale
        drawLine(brand.copy(alpha = popupScale), closeCenter - Offset(r, r), closeCenter + Offset(r, r), 1.3.dp.toPx(), StrokeCap.Round)
        drawLine(brand.copy(alpha = popupScale), closeCenter + Offset(r, -r), closeCenter + Offset(-r, r), 1.3.dp.toPx(), StrokeCap.Round)
    }

    val btnCenter = Offset(btnX + btnW * 0.58f, btnY + btnH * 0.55f)
    val cursor = when {
        t < 0.24f -> lerpOffset(Offset(w * 0.52f, h * 0.75f), closeCenter, smoothRange(t, 0.04f, 0.24f))
        t < 0.36f -> closeCenter
        t < 0.58f -> lerpOffset(closeCenter, btnCenter, smoothRange(t, 0.36f, 0.58f))
        else -> btnCenter
    }
    drawClickRipple(closeCenter, smoothRange(t, 0.24f, 0.38f), brand)
    drawClickRipple(btnCenter, smoothRange(t, 0.58f, 0.78f), brand)
    drawCursorPointer(cursor, brand, cursorPath)
}

private fun DrawScope.drawToggleActivate(
    t: Float,
    w: Float,
    h: Float,
    pad: Float,
    cursorPath: Path,
    brand: Color,
    amber: Color,
    blush: Color,
    card: Color,
    outline: Color,
    emerald: Color,
) {
    val rowW = (w - pad * 2).coerceAtLeast(0f)
    val rowH = ((h - pad * 3) / 2f).coerceAtLeast(0f)
    if (rowW <= 0f || rowH <= 0f) return
    val row1Y = pad
    val row2Y = pad * 2 + rowH
    val toggleW = 24.dp.toPx()
    val toggleH = 12.dp.toPx().coerceAtMost(rowH * 0.85f)
    val toggleX = (w - pad * 2.5f - toggleW).coerceAtLeast(pad)

    val sw1 = smoothRange(t, 0.28f, 0.42f)
    val sw2 = smoothRange(t, 0.62f, 0.76f)

    listOf(row1Y to sw1, row2Y to sw2).forEachIndexed { idx, (ry, sw) ->
        drawRoundRect(card, Offset(pad, ry), Size(rowW, rowH), CornerRadius(6.dp.toPx()))
        drawRoundRect(
            color = if (sw > 0.5f) emerald.copy(alpha = 0.45f) else outline.copy(alpha = 0.7f),
            topLeft = Offset(pad, ry),
            size = Size(rowW, rowH),
            cornerRadius = CornerRadius(6.dp.toPx()),
            style = Stroke(0.8.dp.toPx()),
        )
        val dotC = if (idx == 0) brand else amber
        drawCircle(dotC.copy(alpha = 0.85f), 3.4.dp.toPx(), Offset(pad + 10.dp.toPx(), ry + rowH * 0.5f))
        val labelMaxW = (toggleX - (pad + 22.dp.toPx())).coerceAtLeast(0f)
        drawSafeBar(
            outline.copy(alpha = 0.8f),
            pad + 18.dp.toPx(),
            ry + rowH * 0.5f - 2.2.dp.toPx(),
            (w * (if (idx == 0) 0.40f else 0.48f)).coerceAtMost(labelMaxW),
            4.4.dp.toPx(),
            2.2.dp.toPx(),
        )
        val ty = ry + (rowH - toggleH) * 0.5f
        val trackColor = lerpColor(blush.copy(alpha = 0.55f), emerald, sw)
        drawRoundRect(trackColor, Offset(toggleX, ty), Size(toggleW, toggleH), CornerRadius(toggleH / 2f))
        val knobR = toggleH * 0.36f
        val knobX = toggleX + toggleH * 0.5f + (toggleW - toggleH) * sw
        drawCircle(Color.White, knobR, Offset(knobX, ty + toggleH * 0.5f))
    }

    val p1 = Offset(toggleX + toggleW * 0.5f, row1Y + rowH * 0.5f)
    val p2 = Offset(toggleX + toggleW * 0.5f, row2Y + rowH * 0.5f)
    val cursor = when {
        t < 0.24f -> lerpOffset(Offset(w * 0.35f, h * 0.8f), p1, smoothRange(t, 0.04f, 0.24f))
        t < 0.42f -> p1
        t < 0.58f -> lerpOffset(p1, p2, smoothRange(t, 0.42f, 0.58f))
        else -> p2
    }
    drawClickRipple(p1, smoothRange(t, 0.24f, 0.42f), emerald)
    drawClickRipple(p2, smoothRange(t, 0.58f, 0.78f), emerald)
    if (sw2 > 0.85f) {
        drawSparkleMotif(Offset(toggleX - 10.dp.toPx(), row2Y + rowH * 0.5f), 4.dp.toPx(), amber)
    }
    drawCursorPointer(cursor, brand, cursorPath)
}

private fun DrawScope.drawDesktopMode(
    t: Float,
    w: Float,
    h: Float,
    pad: Float,
    cursorPath: Path,
    brand: Color,
    amber: Color,
    blush: Color,
    card: Color,
    outline: Color,
    muted: Color,
    emerald: Color,
) {
    val barH = 14.dp.toPx()
    val barW = (w - pad * 2).coerceAtLeast(0f)
    drawSafeBar(card, pad, pad, barW, barH, 4.dp.toPx())
    drawSafeBar(outline.copy(alpha = 0.5f), pad + 8.dp.toPx(), pad + 5.dp.toPx(), (w * 0.46f).coerceAtMost((barW - 24.dp.toPx()).coerceAtLeast(0f)), 4.dp.toPx(), 2.dp.toPx())
    val dotsX = w - pad - 10.dp.toPx()
    val dotsCenter = Offset(dotsX, pad + barH * 0.5f)
    for (dy in listOf(-3.2f, 0f, 3.2f)) {
        drawCircle(brand, 1.2.dp.toPx(), Offset(dotsX, dotsCenter.y + dy.dp.toPx()))
    }

    val deskExpanded = smoothRange(t, 0.66f, 0.86f)
    val contentTop = pad + barH + 4.dp.toPx()
    val contentH = (h - contentTop - pad).coerceAtLeast(0f)
    if (deskExpanded > 0.02f && contentH > 0f) {
        val sideW = (w * 0.25f * deskExpanded).coerceAtLeast(0f)
        drawSafeBar(blush.copy(alpha = 0.55f * deskExpanded), pad, contentTop, sideW, contentH, 5.dp.toPx())
        drawSafeBar(brand.copy(alpha = 0.75f * deskExpanded), pad + 5.dp.toPx(), contentTop + contentH * 0.35f, (sideW - 10.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())
    }
    val mainX = pad + w * 0.28f * deskExpanded
    drawSafeBar(card, mainX, contentTop, (w * 0.42f).coerceAtMost((w - mainX - pad).coerceAtLeast(0f)), contentH, 5.dp.toPx())

    val menuOpen = smoothRange(t, 0.26f, 0.38f)
    val checkPt = Offset(w - pad - 24.dp.toPx(), contentTop + contentH * 0.55f)
    if (menuOpen > 0.02f && contentH > 0f) {
        val mW = (w * 0.36f).coerceAtLeast(32.dp.toPx())
        val mH = (contentH * 0.92f * menuOpen).coerceAtLeast(0f)
        val mLeft = (w - pad - mW).coerceAtLeast(pad)
        if (mH > 2f) {
            drawRoundRect(card, Offset(mLeft, contentTop), Size(mW, mH), CornerRadius(6.dp.toPx()))
            drawRoundRect(brand.copy(alpha = 0.45f), Offset(mLeft, contentTop), Size(mW, mH), CornerRadius(6.dp.toPx()), style = Stroke(0.9.dp.toPx()))
            val checked = t >= 0.62f
            clipRect(left = mLeft, top = contentTop, right = mLeft + mW, bottom = contentTop + mH) {
                drawSafeBar(muted.copy(alpha = 0.4f), mLeft + 7.dp.toPx(), contentTop + mH * 0.25f, (mW * 0.55f).coerceAtLeast(0f), 3.2.dp.toPx(), 1.6.dp.toPx())
                val boxS = 8.dp.toPx()
                val boxTopLeft = Offset(mLeft + 7.dp.toPx(), checkPt.y - boxS * 0.5f)
                drawRoundRect(
                    color = if (checked) emerald else blush.copy(alpha = 0.6f),
                    topLeft = boxTopLeft,
                    size = Size(boxS, boxS),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                )
                drawSafeBar(
                    if (checked) brand else muted.copy(alpha = 0.6f),
                    boxTopLeft.x + boxS + 5.dp.toPx(),
                    checkPt.y - 2.dp.toPx(),
                    (mW - boxS - 18.dp.toPx()).coerceAtLeast(0f),
                    4.dp.toPx(),
                    2.dp.toPx(),
                )
            }
            if (checked) {
                drawSparkleMotif(Offset(mLeft - 6.dp.toPx(), checkPt.y), 3.6.dp.toPx(), amber)
            }
        }
    }

    val cursor = when {
        t < 0.22f -> lerpOffset(Offset(w * 0.45f, h * 0.78f), dotsCenter, smoothRange(t, 0.04f, 0.22f))
        t < 0.36f -> dotsCenter
        t < 0.58f -> lerpOffset(dotsCenter, checkPt, smoothRange(t, 0.36f, 0.58f))
        else -> checkPt
    }
    drawClickRipple(dotsCenter, smoothRange(t, 0.22f, 0.36f), brand)
    drawClickRipple(checkPt, smoothRange(t, 0.58f, 0.78f), emerald)
    drawCursorPointer(cursor, brand, cursorPath)
}

private fun DrawScope.drawCopyKeyOnce(
    t: Float,
    w: Float,
    h: Float,
    pad: Float,
    cursorPath: Path,
    brand: Color,
    amber: Color,
    blush: Color,
    card: Color,
    outline: Color,
    muted: Color,
    emerald: Color,
) {
    val createLeft = pad * 1.5f
    val createTop = h * 0.30f
    val createW = (w * 0.24f).coerceAtLeast(16.dp.toPx())
    val createH = h * 0.40f
    val created = t >= 0.26f
    drawRoundRect(
        color = if (created) blush.copy(alpha = 0.75f) else brand.copy(alpha = 0.88f),
        topLeft = Offset(createLeft, createTop),
        size = Size(createW, createH),
        cornerRadius = CornerRadius(6.dp.toPx()),
    )
    val plusX = createLeft + createW * 0.5f
    val plusY = createTop + createH * 0.5f
    val pFg = if (created) brand else Color.White
    drawLine(pFg, Offset(plusX - 4.dp.toPx(), plusY), Offset(plusX + 4.dp.toPx(), plusY), 1.6.dp.toPx(), StrokeCap.Round)
    drawLine(pFg, Offset(plusX, plusY - 4.dp.toPx()), Offset(plusX, plusY + 4.dp.toPx()), 1.6.dp.toPx(), StrokeCap.Round)

    val reveal = smoothRange(t, 0.26f, 0.40f)
    val copyW = 28.dp.toPx()
    val copyH = 16.dp.toPx()
    val copyCenter = Offset((w - pad * 5.2f).coerceAtLeast(createLeft + createW + copyW * 0.5f), h * 0.50f)
    if (reveal > 0.02f) {
        val modalX = w * 0.31f
        val modalW = (w - modalX - pad * 1.5f).coerceAtLeast(0f)
        val modalH = h * 0.54f
        val modalY = (h - modalH) * 0.5f
        if (modalW > 4f) {
            drawRoundRect(card.copy(alpha = reveal), Offset(modalX, modalY), Size(modalW, modalH), CornerRadius(7.dp.toPx()))
            drawRoundRect(amber.copy(alpha = 0.75f * reveal), Offset(modalX, modalY), Size(modalW, modalH), CornerRadius(7.dp.toPx()), style = Stroke(1.dp.toPx()))

            val dotStartX = modalX + 10.dp.toPx()
            val dotMaxX = copyCenter.x - copyW * 0.5f - 6.dp.toPx()
            for (i in 0 until 6) {
                val dx = dotStartX + i * 6.5.dp.toPx()
                if (dx <= dotMaxX) {
                    drawCircle(
                        color = muted.copy(alpha = 0.7f * reveal),
                        radius = 2.dp.toPx(),
                        center = Offset(dx, h * 0.50f),
                    )
                }
            }

            val copied = t >= 0.62f
            drawRoundRect(
                color = (if (copied) emerald else brand).copy(alpha = reveal),
                topLeft = Offset(copyCenter.x - copyW * 0.5f, copyCenter.y - copyH * 0.5f),
                size = Size(copyW, copyH),
                cornerRadius = CornerRadius(5.dp.toPx()),
            )
            val icX = copyCenter.x - 3.dp.toPx()
            val icY = copyCenter.y - 3.dp.toPx()
            drawRoundRect(Color.White.copy(alpha = reveal), Offset(icX, icY), Size(6.dp.toPx(), 6.dp.toPx()), CornerRadius(1.2.dp.toPx()), style = Stroke(1.1.dp.toPx()))
            drawRoundRect(Color.White.copy(alpha = 0.75f * reveal), Offset(icX + 2.2.dp.toPx(), icY + 2.2.dp.toPx()), Size(5.dp.toPx(), 5.dp.toPx()), CornerRadius(1.dp.toPx()), style = Stroke(1.dp.toPx()))
        }
    }

    val floatT = smoothRange(t, 0.64f, 0.94f)
    if (floatT > 0.01f) {
        val alpha = if (floatT < 0.7f) 1f else (1f - (floatT - 0.7f) / 0.3f)
        val ky = h * 0.42f - floatT * 18.dp.toPx()
        val kx = copyCenter.x - 16.dp.toPx() + floatT * 10.dp.toPx()
        drawCircle(amber.copy(alpha = alpha), 3.8.dp.toPx(), Offset(kx, ky), style = Stroke(1.4.dp.toPx()))
        drawLine(amber.copy(alpha = alpha), Offset(kx + 3.8.dp.toPx(), ky), Offset(kx + 11.dp.toPx(), ky), 1.4.dp.toPx(), StrokeCap.Round)
        drawSparkleMotif(Offset(kx + 14.dp.toPx(), ky - 3.dp.toPx()), 3.4.dp.toPx(), brand.copy(alpha = alpha))
    }

    val createCenter = Offset(plusX, plusY)
    val cursor = when {
        t < 0.22f -> lerpOffset(Offset(w * 0.50f, h * 0.85f), createCenter, smoothRange(t, 0.03f, 0.22f))
        t < 0.34f -> createCenter
        t < 0.58f -> lerpOffset(createCenter, copyCenter, smoothRange(t, 0.34f, 0.58f))
        else -> copyCenter
    }
    drawClickRipple(createCenter, smoothRange(t, 0.22f, 0.36f), brand)
    drawClickRipple(copyCenter, smoothRange(t, 0.58f, 0.78f), emerald)
    drawCursorPointer(cursor, brand, cursorPath)
}

private fun DrawScope.drawSwitchLoginTab(
    t: Float,
    w: Float,
    h: Float,
    pad: Float,
    cursorPath: Path,
    brand: Color,
    amber: Color,
    blush: Color,
    card: Color,
    outline: Color,
    muted: Color,
) {
    val qrSize = (h - pad * 3.2f).coerceAtMost(w * 0.32f).coerceAtLeast(0f)
    val qrLeft = pad * 2.5f
    val qrTop = (h - qrSize) * 0.5f
    if (qrSize > 4f) {
        drawRoundRect(card.copy(alpha = 0.7f), Offset(qrLeft, qrTop), Size(qrSize, qrSize), CornerRadius(5.dp.toPx()))
        drawRoundRect(outline, Offset(qrLeft, qrTop), Size(qrSize, qrSize), CornerRadius(5.dp.toPx()), style = Stroke(0.8.dp.toPx()))
        val cell = qrSize * 0.22f
        drawRect(muted.copy(alpha = 0.35f), Offset(qrLeft + cell * 0.6f, qrTop + cell * 0.6f), Size(cell, cell))
        drawRect(muted.copy(alpha = 0.35f), Offset(qrLeft + qrSize - cell * 1.6f, qrTop + cell * 0.6f), Size(cell, cell))
        drawRect(muted.copy(alpha = 0.35f), Offset(qrLeft + cell * 0.6f, qrTop + qrSize - cell * 1.6f), Size(cell, cell))
        val strike = smoothRange(t, 0.10f, 0.28f)
        if (strike > 0.01f) {
            drawLine(
                color = muted.copy(alpha = 0.65f),
                start = Offset(qrLeft + 3.dp.toPx(), qrTop + 3.dp.toPx()),
                end = lerpOffset(
                    Offset(qrLeft + 3.dp.toPx(), qrTop + 3.dp.toPx()),
                    Offset(qrLeft + qrSize - 3.dp.toPx(), qrTop + qrSize - 3.dp.toPx()),
                    strike,
                ),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }

    val rightX = qrLeft + qrSize + 12.dp.toPx()
    val rightW = (w - rightX - pad * 2.5f).coerceAtLeast(0f)
    if (rightW <= 4f) return
    val tabH = 16.dp.toPx()
    val tabY = pad * 1.6f
    val active = t >= 0.48f
    drawRoundRect(
        color = if (active) brand else blush.copy(alpha = 0.85f),
        topLeft = Offset(rightX, tabY),
        size = Size(rightW, tabH),
        cornerRadius = CornerRadius(8.dp.toPx()),
    )
    drawSafeBar(if (active) Color.White else brand, rightX + 10.dp.toPx(), tabY + tabH * 0.5f - 2.dp.toPx(), (rightW * 0.58f).coerceAtMost((rightW - 14.dp.toPx()).coerceAtLeast(0f)), 4.dp.toPx(), 2.dp.toPx())

    val inputGlow = smoothRange(t, 0.50f, 0.70f)
    val inY = tabY + tabH + 7.dp.toPx()
    val inH = 16.dp.toPx().coerceAtMost((h - inY - pad).coerceAtLeast(0f))
    if (inH > 2f) {
        drawRoundRect(card, Offset(rightX, inY), Size(rightW, inH), CornerRadius(5.dp.toPx()))
        drawRoundRect(
            color = lerpColor(outline, amber, inputGlow),
            topLeft = Offset(rightX, inY),
            size = Size(rightW, inH),
            cornerRadius = CornerRadius(5.dp.toPx()),
            style = Stroke((0.8f + 0.6f * inputGlow).dp.toPx()),
        )
        drawSafeBar(
            lerpColor(outline.copy(alpha = 0.6f), brand.copy(alpha = 0.8f), inputGlow),
            rightX + 8.dp.toPx(),
            inY + inH * 0.5f - 2.dp.toPx(),
            (rightW * (0.28f + 0.36f * inputGlow)).coerceAtMost((rightW - 14.dp.toPx()).coerceAtLeast(0f)),
            4.dp.toPx(),
            2.dp.toPx(),
        )
    }

    val tabCenter = Offset(rightX + rightW * 0.55f, tabY + tabH * 0.5f)
    val cursor = when {
        t < 0.44f -> lerpOffset(Offset(qrLeft + qrSize * 0.5f, qrTop + qrSize * 0.5f), tabCenter, smoothRange(t, 0.16f, 0.44f))
        else -> tabCenter
    }
    drawClickRipple(tabCenter, smoothRange(t, 0.44f, 0.66f), brand)
    drawCursorPointer(cursor, brand, cursorPath)
}

private fun DrawScope.drawSwitchKeyTab(
    t: Float,
    targetCoding: Boolean,
    w: Float,
    h: Float,
    pad: Float,
    cursorPath: Path,
    brand: Color,
    amber: Color,
    blush: Color,
    card: Color,
    outline: Color,
    muted: Color,
) {
    val tabW = ((w - pad * 4) * 0.48f).coerceAtLeast(0f)
    if (tabW <= 4f) return
    val tabH = 16.dp.toPx()
    val leftTab = Offset(pad * 1.5f, pad * 1.4f)
    val rightTab = Offset(w - pad * 1.5f - tabW, pad * 1.4f)
    val switched = t >= 0.36f

    val leftActive = if (targetCoding) !switched else true
    val rightActive = if (targetCoding) switched else false

    listOf(Triple(leftTab, leftActive, false), Triple(rightTab, rightActive, true)).forEach { (pos, active, isRight) ->
        drawRoundRect(
            color = if (active) blush.copy(alpha = 0.9f) else card.copy(alpha = 0.65f),
            topLeft = pos,
            size = Size(tabW, tabH),
            cornerRadius = CornerRadius(6.dp.toPx()),
        )
        drawRoundRect(
            color = if (active) brand else outline,
            topLeft = pos,
            size = Size(tabW, tabH),
            cornerRadius = CornerRadius(6.dp.toPx()),
            style = Stroke(if (active) 1.1.dp.toPx() else 0.7.dp.toPx()),
        )
        drawSafeBar(if (active) brand else muted.copy(alpha = 0.5f), pos.x + 8.dp.toPx(), pos.y + tabH * 0.5f - 2.dp.toPx(), (tabW - 16.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())
        if ((targetCoding && !isRight && switched) || (!targetCoding && isRight)) {
            if (tabW > 14.dp.toPx()) {
                drawLine(
                    muted.copy(alpha = 0.55f),
                    Offset(pos.x + 6.dp.toPx(), pos.y + tabH * 0.5f),
                    Offset(pos.x + tabW - 6.dp.toPx(), pos.y + tabH * 0.5f),
                    1.2.dp.toPx(),
                    StrokeCap.Round,
                )
            }
        }
    }

    val addY = pad * 2.2f + tabH + 4.dp.toPx()
    val addH = 18.dp.toPx().coerceAtMost((h - addY - pad).coerceAtLeast(0f))
    val addW = (w * 0.42f).coerceAtLeast(0f)
    val addX = pad * 1.5f
    val added = t >= 0.70f
    if (addH > 2f && addW > 4f) {
        drawRoundRect(
            color = if (added) brand else blush.copy(alpha = 0.85f),
            topLeft = Offset(addX, addY),
            size = Size(addW, addH),
            cornerRadius = CornerRadius(6.dp.toPx()),
        )
        val aFg = if (added) Color.White else brand
        drawSafeBar(aFg, addX + 10.dp.toPx(), addY + addH * 0.5f - 2.dp.toPx(), (addW - 20.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())

        val keyShow = smoothRange(t, 0.72f, 0.88f)
        val kx = addX + addW + 8.dp.toPx()
        val kw = (w - kx - pad * 1.5f).coerceAtLeast(0f)
        if (keyShow > 0.02f && kw > 10.dp.toPx()) {
            drawSafeBar(amber.copy(alpha = 0.25f * keyShow), kx, addY, kw, addH, 6.dp.toPx())
            drawSparkleMotif(Offset(kx + kw - 9.dp.toPx(), addY + addH * 0.5f), 3.6.dp.toPx(), brand.copy(alpha = keyShow))
        }
    }

    val targetTabPos = if (targetCoding) rightTab else leftTab
    val tabCenter = Offset(targetTabPos.x + tabW * 0.5f, targetTabPos.y + tabH * 0.5f)
    val addCenter = Offset(addX + addW * 0.55f, addY + addH * 0.5f)
    val cursor = when {
        t < 0.30f -> lerpOffset(Offset(w * 0.5f, h * 0.82f), tabCenter, smoothRange(t, 0.04f, 0.30f))
        t < 0.44f -> tabCenter
        t < 0.66f -> lerpOffset(tabCenter, addCenter, smoothRange(t, 0.44f, 0.66f))
        else -> addCenter
    }
    drawClickRipple(tabCenter, smoothRange(t, 0.30f, 0.46f), brand)
    drawClickRipple(addCenter, smoothRange(t, 0.66f, 0.84f), brand)
    drawCursorPointer(cursor, brand, cursorPath)
}

private fun DrawScope.drawPlanSubscribeKey(
    t: Float,
    w: Float,
    h: Float,
    pad: Float,
    cursorPath: Path,
    brand: Color,
    amber: Color,
    blush: Color,
    card: Color,
    outline: Color,
    muted: Color,
    emerald: Color,
) {
    val cardW = (w * 0.24f).coerceAtLeast(0f)
    val cardH = (h - pad * 2.4f).coerceAtLeast(0f)
    if (cardW <= 4f || cardH <= 4f) return
    val c1X = pad * 1.5f
    val c2X = c1X + cardW + 6.dp.toPx()
    val cY = pad * 1.2f
    val selected = t >= 0.34f

    drawRoundRect(card, Offset(c1X, cY), Size(cardW, cardH), CornerRadius(6.dp.toPx()))
    drawRoundRect(outline, Offset(c1X, cY), Size(cardW, cardH), CornerRadius(6.dp.toPx()), style = Stroke(0.7.dp.toPx()))
    drawSafeBar(muted.copy(alpha = 0.45f), c1X + 6.dp.toPx(), cY + 8.dp.toPx(), (cardW - 12.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())

    drawRoundRect(
        color = if (selected) blush.copy(alpha = 0.9f) else card,
        topLeft = Offset(c2X, cY),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(6.dp.toPx()),
    )
    drawRoundRect(
        color = if (selected) brand else amber.copy(alpha = 0.7f),
        topLeft = Offset(c2X, cY),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(6.dp.toPx()),
        style = Stroke(if (selected) 1.2.dp.toPx() else 0.8.dp.toPx()),
    )
    drawSafeBar(brand.copy(alpha = 0.85f), c2X + 6.dp.toPx(), cY + 8.dp.toPx(), (cardW - 12.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())
    if (selected) {
        drawCircle(emerald, 4.5.dp.toPx(), Offset(c2X + cardW - 8.dp.toPx(), cY + cardH - 8.dp.toPx()))
    }

    val keyX = c2X + cardW + 10.dp.toPx()
    val keyW = (w - keyX - pad * 1.5f).coerceAtLeast(0f)
    val keyH = 22.dp.toPx().coerceAtMost(cardH)
    val keyY = (h - keyH) * 0.5f
    val keyHit = t >= 0.70f
    if (keyW > 4f) {
        drawRoundRect(
            color = if (keyHit) brand else amber.copy(alpha = 0.28f),
            topLeft = Offset(keyX, keyY),
            size = Size(keyW, keyH),
            cornerRadius = CornerRadius(7.dp.toPx()),
        )
        drawRoundRect(
            color = if (keyHit) brand else amber,
            topLeft = Offset(keyX, keyY),
            size = Size(keyW, keyH),
            cornerRadius = CornerRadius(7.dp.toPx()),
            style = Stroke(1.dp.toPx()),
        )
        val kFg = if (keyHit) Color.White else brand
        drawCircle(kFg, 3.dp.toPx(), Offset(keyX + 10.dp.toPx(), keyY + keyH * 0.5f), style = Stroke(1.3.dp.toPx()))
        drawSafeBar(kFg.copy(alpha = 0.9f), keyX + 16.dp.toPx(), keyY + keyH * 0.5f - 2.dp.toPx(), (keyW - 24.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx(), 2.dp.toPx())
        if (keyHit) {
            drawSparkleMotif(Offset(keyX + keyW - 6.dp.toPx(), keyY - 3.dp.toPx()), 3.8.dp.toPx(), amber)
        }
    }

    val planCenter = Offset(c2X + cardW * 0.5f, cY + cardH * 0.55f)
    val keyCenter = Offset(keyX + keyW * 0.55f, keyY + keyH * 0.5f)
    val cursor = when {
        t < 0.30f -> lerpOffset(Offset(c1X + cardW * 0.4f, h * 0.75f), planCenter, smoothRange(t, 0.04f, 0.30f))
        t < 0.44f -> planCenter
        t < 0.66f -> lerpOffset(planCenter, keyCenter, smoothRange(t, 0.44f, 0.66f))
        else -> keyCenter
    }
    drawClickRipple(planCenter, smoothRange(t, 0.30f, 0.46f), emerald)
    drawClickRipple(keyCenter, smoothRange(t, 0.66f, 0.86f), brand)
    drawCursorPointer(cursor, brand, cursorPath)
}

private fun DrawScope.drawClickRipple(center: Offset, progress: Float, color: Color) {
    if (progress <= 0.001f || progress >= 0.999f) return
    val alpha = (1f - progress) * 0.72f
    val r = 4.dp.toPx() + progress * 14.dp.toPx()
    drawCircle(
        color = color.copy(alpha = alpha),
        radius = r,
        center = center,
        style = Stroke(width = (1.6f * (1f - progress * 0.5f)).dp.toPx()),
    )
}

private fun DrawScope.drawCursorPointer(tip: Offset, color: Color, path: Path) {
    val s = 9.5.dp.toPx()
    path.reset()
    path.moveTo(tip.x, tip.y)
    path.lineTo(tip.x + s * 0.16f, tip.y + s * 1.04f)
    path.lineTo(tip.x + s * 0.44f, tip.y + s * 0.76f)
    path.lineTo(tip.x + s * 0.88f, tip.y + s * 0.72f)
    path.close()
    drawPath(path, color = Color.White)
    drawPath(path, color = color, style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
}

private fun smoothRange(t: Float, start: Float, end: Float): Float {
    if (end <= start) return if (t >= start) 1f else 0f
    val x = ((t - start) / (end - start)).coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
    Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val f = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * f,
        green = a.green + (b.green - a.green) * f,
        blue = a.blue + (b.blue - a.blue) * f,
        alpha = a.alpha + (b.alpha - a.alpha) * f,
    )
}
