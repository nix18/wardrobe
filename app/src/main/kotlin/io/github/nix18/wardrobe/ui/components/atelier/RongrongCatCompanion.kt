package io.github.nix18.wardrobe.ui.components.atelier

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.theme.extraColors
import java.util.Calendar
import kotlin.math.abs
import kotlin.random.Random
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay

/**
 * 原创小衣柜陪伴猫咪「绒绒（Rongrong）」：
 * 系着豆沙粉丝带蝴蝶结、窝在尤加利丝绒软垫上的奶油杏色长毛小猫。
 * - 悬浮气泡采用零布局挤占无焦点 [Popup]，顶栏标题与图标按钮实现 0px 位移；
 * - 支持进场主动打招呼（分时段随机问候）、停留定时轻声搭话与操作事件即时回应。
 */
enum class RongrongMood {
    /** 日常慵懒窝垫款 */
    COZY,
    /** 穿搭理衣款：爪边拨弄香槟金小毛线球（后台 AI 识图或生图进行中） */
    STYLING,
    /** 心头好收藏款：飘起水彩小爱心 */
    HEART,
    /** 梳妆台夜灯款（深色模式/深夜） */
    EVENING,
}

enum class RongrongScene {
    WARDROBE,
    SEARCH,
    TRY_ON,
    ME,
}

enum class WhisperPriority(val level: Int) {
    IDLE_CHATTER(1),
    ENTRY_GREETING(2),
    EVENT(3),
    USER_PET(4),
}

enum class RongrongEvent {
    CATEGORY_SWITCH,
    FAVORITE_ON,
    VIEW_MODE_SWITCH,
    INSPIRATION_OPEN,
    TRYON_PICK_GARMENT,
    TRYON_DISPATCH,
    DEDUPE_CHECK,
}

data class WhisperMessage(
    val token: Long,
    val scene: RongrongScene,
    @param:StringRes val resId: Int,
    val priority: WhisperPriority,
    val moodOverride: RongrongMood? = null,
    val waving: Boolean = false,
    val durationMs: Long = 3_800L,
)

@Stable
class RongrongWhisperController {
    var activeWhisper by mutableStateOf<WhisperMessage?>(null)
        private set

    internal var hasRootHost by mutableStateOf(false)
    internal var hostRootBounds by mutableStateOf(IntRect.Zero)
    internal val anchorBounds = mutableStateMapOf<RongrongScene, IntRect>()

    private var nextToken = 1L
    private var lastAnyDismissOrShowMs = 0L
    private var lastEventMs = 0L
    private var lastEventType: RongrongEvent? = null
    private val lastSceneGreetMs = mutableMapOf<RongrongScene, Long>()
    private val recentResIds = ArrayDeque<Int>(4)

    internal fun updateAnchor(scene: RongrongScene, bounds: IntRect) {
        if (anchorBounds[scene] != bounds) {
            anchorBounds[scene] = bounds
        }
    }

    fun dismiss(onlyToken: Long? = null, nowMs: Long = System.currentTimeMillis()) {
        val current = activeWhisper ?: return
        if (onlyToken == null || current.token == onlyToken) {
            activeWhisper = null
            lastAnyDismissOrShowMs = nowMs
        }
    }

    /** 切换顶级 Tab 时收起旧场景气泡，防止跨页残留悬停或高优气泡孤立导致后续页面无法问候 */
    fun onTopLevelChanged(newScene: RongrongScene) {
        val current = activeWhisper ?: return
        if (current.scene != newScene) {
            activeWhisper = null
        }
    }

    /** 进入二级页面时收起当前气泡，防止返回顶级页面时旧气泡“复现” */
    fun onLeaveTopLevel() {
        if (activeWhisper != null) {
            activeWhisper = null
        }
    }

    /** 进场主动问候：按本地时段 + 页面情境随机挑选，带冷却节流不刷屏 */
    fun tryGreetOnEnter(scene: RongrongScene, nowMs: Long = System.currentTimeMillis()) {
        val current = activeWhisper
        if (current != null && current.priority.level >= WhisperPriority.EVENT.level) return
        if (lastAnyDismissOrShowMs > 0L && nowMs - lastAnyDismissOrShowMs < 14_000L) return
        val prevSceneMs = lastSceneGreetMs[scene] ?: 0L
        if (prevSceneMs > 0L && nowMs - prevSceneMs < 75_000L) return

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = when (hour) {
            in 5..10 -> R.string.v2_cat_greet_morning
            in 11..17 -> R.string.v2_cat_greet_afternoon
            in 18..22 -> R.string.v2_cat_greet_evening
            else -> R.string.v2_cat_evening
        }
        val pool = when (scene) {
            RongrongScene.WARDROBE -> listOf(timeGreeting, R.string.v2_cat_purr_1, R.string.v2_cat_purr_2)
            RongrongScene.TRY_ON -> listOf(R.string.v2_cat_greet_tryon, timeGreeting)
            RongrongScene.ME -> listOf(R.string.v2_cat_greet_me, timeGreeting)
            RongrongScene.SEARCH -> listOf(R.string.v2_cat_event_category, timeGreeting)
        }
        lastSceneGreetMs[scene] = nowMs
        publish(
            scene = scene,
            resId = pickFresh(pool),
            priority = WhisperPriority.ENTRY_GREETING,
            waving = true,
            durationMs = 3_900L,
            nowMs = nowMs,
        )
    }

    /** 停留页面每 25~35 秒定时轻声搭话 */
    fun tryEmitIdleChatter(
        scene: RongrongScene,
        isStylingBusy: Boolean = false,
        favoritesMode: Boolean = false,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        if (activeWhisper != null) return
        if (lastAnyDismissOrShowMs > 0L && nowMs - lastAnyDismissOrShowMs < 15_000L) return
        val pool = when {
            isStylingBusy -> listOf(R.string.v2_cat_styling)
            favoritesMode -> listOf(R.string.v2_cat_favorites, R.string.v2_cat_purr_2)
            scene == RongrongScene.TRY_ON -> listOf(
                R.string.v2_cat_greet_tryon,
                R.string.v2_cat_idle_mix,
                R.string.v2_cat_purr_1,
            )
            else -> listOf(
                R.string.v2_cat_purr_1,
                R.string.v2_cat_purr_2,
                R.string.v2_cat_idle_mix,
                R.string.v2_cat_idle_weather,
            )
        }
        publish(
            scene = scene,
            resId = pickFresh(pool),
            priority = WhisperPriority.IDLE_CHATTER,
            moodOverride = if (isStylingBusy) RongrongMood.STYLING else null,
            waving = false,
            durationMs = 3_800L,
            nowMs = nowMs,
        )
    }

    /** 用户操作事件即时回应 */
    fun onEvent(
        event: RongrongEvent,
        scene: RongrongScene = activeWhisper?.scene ?: RongrongScene.WARDROBE,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        if (event == lastEventType && nowMs - lastEventMs < 1_400L) return
        val current = activeWhisper
        if (current != null && current.priority == WhisperPriority.USER_PET && nowMs - lastAnyDismissOrShowMs < 1_000L) {
            return
        }
        lastEventType = event
        lastEventMs = nowMs

        val (pool, mood, wave) = when (event) {
            RongrongEvent.CATEGORY_SWITCH -> Triple(
                listOf(R.string.v2_cat_event_category, R.string.v2_cat_idle_mix),
                null,
                false,
            )
            RongrongEvent.FAVORITE_ON -> Triple(
                listOf(R.string.v2_cat_favorites),
                RongrongMood.HEART,
                true,
            )
            RongrongEvent.VIEW_MODE_SWITCH, RongrongEvent.INSPIRATION_OPEN -> Triple(
                listOf(R.string.v2_cat_event_view_deck, R.string.v2_cat_idle_mix),
                null,
                true,
            )
            RongrongEvent.TRYON_PICK_GARMENT -> Triple(
                listOf(R.string.v2_cat_event_tryon_pick, R.string.v2_cat_greet_tryon),
                null,
                false,
            )
            RongrongEvent.TRYON_DISPATCH -> Triple(
                listOf(R.string.v2_cat_styling),
                RongrongMood.STYLING,
                true,
            )
            RongrongEvent.DEDUPE_CHECK -> Triple(
                listOf(R.string.v2_cat_event_dedupe),
                RongrongMood.STYLING,
                true,
            )
        }
        publish(
            scene = scene,
            resId = pickFresh(pool),
            priority = WhisperPriority.EVENT,
            moodOverride = mood,
            waving = wave,
            durationMs = 3_600L,
            nowMs = nowMs,
        )
    }

    /** 用户主动摸摸头：0 冷却即刻换一句俏皮回应 */
    fun onUserPet(
        scene: RongrongScene,
        effectiveMood: RongrongMood,
        favoritesMode: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        val pool = when {
            effectiveMood == RongrongMood.STYLING -> listOf(R.string.v2_cat_styling, R.string.v2_cat_purr_1)
            favoritesMode || effectiveMood == RongrongMood.HEART -> listOf(
                R.string.v2_cat_favorites,
                R.string.v2_cat_purr_2,
            )
            effectiveMood == RongrongMood.EVENING -> listOf(
                R.string.v2_cat_evening,
                R.string.v2_cat_purr_1,
                R.string.v2_cat_greet_evening,
            )
            scene == RongrongScene.TRY_ON -> listOf(
                R.string.v2_cat_greet_tryon,
                R.string.v2_cat_event_tryon_pick,
                R.string.v2_cat_purr_1,
                R.string.v2_cat_idle_mix,
            )
            scene == RongrongScene.ME -> listOf(
                R.string.v2_cat_greet_me,
                R.string.v2_cat_purr_2,
                R.string.v2_cat_idle_weather,
            )
            scene == RongrongScene.SEARCH -> listOf(
                R.string.v2_cat_event_dedupe,
                R.string.v2_cat_event_category,
                R.string.v2_cat_idle_mix,
            )
            else -> listOf(
                R.string.v2_cat_purr_1,
                R.string.v2_cat_purr_2,
                R.string.v2_cat_idle_mix,
                R.string.v2_cat_idle_weather,
                R.string.v2_cat_greet_afternoon,
            )
        }
        publish(
            scene = scene,
            resId = pickFresh(pool),
            priority = WhisperPriority.USER_PET,
            moodOverride = if (favoritesMode) RongrongMood.HEART else null,
            waving = true,
            durationMs = 4_000L,
            nowMs = nowMs,
        )
    }

    private fun pickFresh(pool: List<Int>): Int {
        if (pool.size <= 1) return pool.first()
        val candidates = pool.filterNot { it in recentResIds }.ifEmpty { pool.filterNot { it == recentResIds.lastOrNull() } }
        val chosen = candidates.ifEmpty { pool }.random()
        if (recentResIds.size >= 3) recentResIds.removeFirst()
        recentResIds.addLast(chosen)
        return chosen
    }

    private fun publish(
        scene: RongrongScene,
        @StringRes resId: Int,
        priority: WhisperPriority,
        moodOverride: RongrongMood? = null,
        waving: Boolean = false,
        durationMs: Long = 3_800L,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        lastAnyDismissOrShowMs = nowMs
        activeWhisper = WhisperMessage(
            token = nextToken++,
            scene = scene,
            resId = resId,
            priority = priority,
            moodOverride = moodOverride,
            waving = waving,
            durationMs = durationMs,
        )
    }
}

val LocalRongrongWhisper = staticCompositionLocalOf<RongrongWhisperController?> { null }

/**
 * 根级无拦截悬浮气泡宿主（置于 [ModalNavigationDrawer] 内容层）：
 * - 统一托管气泡自动收起计时器，切换顶级 Tab 或进入二级页时绝不遗留僵尸状态；
 * - 气泡采用同窗口纯展示型 Compose 浮层（零 `Popup` 子窗口、零指针修饰符），顶栏 `0px` 挤占，
 *   且气泡正下方的按钮点击与列表滑动手势 100% 原生穿透。
 */
@Composable
fun RongrongWhisperHost(
    controller: RongrongWhisperController,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    DisposableEffect(controller) {
        controller.hasRootHost = true
        onDispose { controller.hasRootHost = false }
    }

    // 根级有限时长自动收起（用常规 LaunchedEffect 确保无障碍关闭动画时气泡也能按时消失）
    LaunchedEffect(controller.activeWhisper?.token) {
        val current = controller.activeWhisper ?: return@LaunchedEffect
        delay(current.durationMs)
        controller.dismiss(current.token)
    }

    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            controller.hostRootBounds = coords.boundsInRoot().roundToIntRect()
        },
    ) {
        content()
        RongrongWhisperOverlay(controller = controller)
    }
}

@Composable
private fun RongrongWhisperOverlay(controller: RongrongWhisperController) {
    val active = controller.activeWhisper
    val bubbleVisibleState = remember { MutableTransitionState(false) }
    bubbleVisibleState.targetState = active != null
    var lastMessage by remember { mutableStateOf<WhisperMessage?>(null) }
    if (active != null) lastMessage = active

    val displayMsg = active ?: lastMessage ?: return
    if (!bubbleVisibleState.currentState && !bubbleVisibleState.targetState) return
    val anchorRoot = controller.anchorBounds[displayMsg.scene] ?: return
    val hostRoot = controller.hostRootBounds

    val density = LocalDensity.current
    val marginPx = with(density) { 10.dp.roundToPx() }
    val gapPx = with(density) { 3.dp.roundToPx() }
    val tailPadPx = with(density) { 18.dp.toPx() }
    var tailCenterXPx by remember { mutableFloatStateOf(with(density) { 160.dp.toPx() }) }
    val positionProvider = remember(marginPx, gapPx, tailPadPx) {
        CatWhisperPopupPositionProvider(
            horizontalMarginPx = marginPx,
            verticalGapPx = gapPx,
            tailEdgePaddingPx = tailPadPx,
            onTailOffsetMeasured = { measured ->
                if (abs(measured - tailCenterXPx) > 0.75f) {
                    tailCenterXPx = measured
                }
            },
        )
    }

    Layout(
        modifier = Modifier.fillMaxSize().clearAndSetSemantics {},
        content = {
            AnimatedVisibility(
                visibleState = bubbleVisibleState,
                enter = fadeIn(tween(170)) + scaleIn(
                    tween(210),
                    initialScale = 0.88f,
                    transformOrigin = TransformOrigin(0.85f, 0f),
                ),
                exit = fadeOut(tween(180)) + scaleOut(
                    tween(180),
                    targetScale = 0.92f,
                    transformOrigin = TransformOrigin(0.85f, 0f),
                ),
            ) {
                FloatingWhisperBubble(
                    text = stringResource(displayMsg.resId),
                    tailCenterXPx = tailCenterXPx,
                )
            }
        },
    ) { measurables, constraints ->
        val measurable = measurables.firstOrNull()
        if (measurable == null || anchorRoot.width <= 0) {
            return@Layout layout(0, 0) {}
        }
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val placeable = measurable.measure(loose)
        val relAnchor = IntRect(
            left = anchorRoot.left - hostRoot.left,
            top = anchorRoot.top - hostRoot.top,
            right = anchorRoot.right - hostRoot.left,
            bottom = anchorRoot.bottom - hostRoot.top,
        )
        val pos = positionProvider.calculatePosition(
            anchorBounds = relAnchor,
            windowSize = IntSize(constraints.maxWidth, constraints.maxHeight),
            layoutDirection = layoutDirection,
            popupContentSize = IntSize(placeable.width, placeable.height),
        )
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.place(pos.x, pos.y)
        }
    }
}

@Composable
fun InteractiveRongrong(
    modifier: Modifier = Modifier,
    mood: RongrongMood? = null,
    favoritesMode: Boolean = false,
    scene: RongrongScene = RongrongScene.WARDROBE,
    spriteSize: Dp = 48.dp,
) {
    val controller = LocalRongrongWhisper.current ?: remember { RongrongWhisperController() }
    val active = controller.activeWhisper?.takeIf { it.scene == scene }
    val speaking = active != null

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val effectiveMood = when {
        active?.moodOverride != null -> active.moodOverride
        mood != null -> mood
        favoritesMode -> RongrongMood.HEART
        isDark -> RongrongMood.EVENING
        else -> RongrongMood.COZY
    }
    val haptic = LocalHapticFeedback.current
    val latestMood by rememberUpdatedState(mood)
    val latestFavoritesMode by rememberUpdatedState(favoritesMode)

    // 进场主动打招呼 + 停留页面每 25~35 秒定时轻声搭话（受 SafePeriodicMotionEffect 保护，单测与关动画模式零阻塞）
    SafePeriodicMotionEffect(key = scene) {
        delay(550L)
        controller.tryGreetOnEnter(scene)
        while (true) {
            val waitMs = 25_000L + Random.nextLong(10_001L)
            delay(waitMs)
            controller.tryEmitIdleChatter(
                scene = scene,
                isStylingBusy = latestMood == RongrongMood.STYLING,
                favoritesMode = latestFavoritesMode,
            )
        }
    }

    // 独立预览或未挂载根级 RongrongWhisperHost 时的兜底自动收起计时器
    if (!controller.hasRootHost) {
        LaunchedEffect(active?.token) {
            val current = active ?: return@LaunchedEffect
            delay(current.durationMs)
            controller.dismiss(current.token)
        }
    }

    val affectionateTilt by animateFloatAsState(
        targetValue = if (speaking) -7f else 0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "cat-purr-tilt",
    )
    val bounceScale by animateFloatAsState(
        targetValue = if (speaking) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMedium),
        label = "cat-purr-scale",
    )

    // 固定 spriteSize 占位容器：仅同步锚点坐标，气泡由根级无触摸拦截浮层绘制，顶栏 0px 位移且不挡任何按钮！
    Box(
        modifier = modifier
            .size(spriteSize)
            .onGloballyPositioned { coords ->
                controller.updateAnchor(scene, coords.boundsInRoot().roundToIntRect())
            }
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        val catLayerModifier = if (affectionateTilt != 0f || bounceScale != 1f) {
            Modifier.graphicsLayer {
                rotationZ = affectionateTilt
                scaleX = bounceScale
                scaleY = bounceScale
            }
        } else {
            Modifier
        }

        RongrongCatAvatar(
            mood = effectiveMood,
            purring = speaking,
            waving = active?.waving == true,
            size = spriteSize,
            modifier = catLayerModifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                controller.onUserPet(
                    scene = scene,
                    effectiveMood = effectiveMood,
                    favoritesMode = favoritesMode,
                )
            },
        )
    }
}

@Stable
internal class CatWhisperPopupPositionProvider(
    private val horizontalMarginPx: Int,
    private val verticalGapPx: Int,
    private val tailEdgePaddingPx: Float,
    private val onTailOffsetMeasured: (Float) -> Unit,
) {
    fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val preferredX = if (layoutDirection == LayoutDirection.Ltr) {
            anchorBounds.right - popupContentSize.width + (anchorBounds.width / 4)
        } else {
            anchorBounds.left - (anchorBounds.width / 4)
        }
        val maxX = (windowSize.width - popupContentSize.width - horizontalMarginPx)
            .coerceAtLeast(horizontalMarginPx)
        val popupX = preferredX.coerceIn(horizontalMarginPx, maxX)

        val belowY = anchorBounds.bottom + verticalGapPx
        val popupY = if (belowY + popupContentSize.height <= windowSize.height - horizontalMarginPx) {
            belowY
        } else {
            (anchorBounds.top - popupContentSize.height - verticalGapPx).coerceAtLeast(horizontalMarginPx)
        }

        if (popupContentSize.width > 0) {
            val rawTailX = (anchorBounds.center.x - popupX).toFloat()
            val safeMax = (popupContentSize.width.toFloat() - tailEdgePaddingPx).coerceAtLeast(tailEdgePaddingPx)
            onTailOffsetMeasured(rawTailX.coerceIn(tailEdgePaddingPx, safeMax))
        }
        return IntOffset(popupX, popupY)
    }
}

private class PointedWhisperShape(
    private val tailCenterXPx: Float,
    private val tailHeight: Dp = 6.dp,
    private val tailHalfWidth: Dp = 6.dp,
    private val cornerRadius: Dp = 14.dp,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(buildWhisperPath(size, density, tailCenterXPx, tailHeight, tailHalfWidth, cornerRadius))
}

private fun buildWhisperPath(
    size: Size,
    density: Density,
    tailCenterXPx: Float,
    tailHeight: Dp,
    tailHalfWidth: Dp,
    cornerRadius: Dp,
): Path = with(density) {
    val th = tailHeight.toPx()
    val tw = tailHalfWidth.toPx()
    val r = cornerRadius.toPx()
    val clampedX = tailCenterXPx.coerceIn(r + tw + 2f, (size.width - r - tw - 2f).coerceAtLeast(r + tw + 2f))

    val body = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(0f, th, size.width, size.height),
                cornerRadius = CornerRadius(r, r),
            ),
        )
    }
    val tail = Path().apply {
        moveTo(clampedX - tw, th + 1f)
        quadraticTo(clampedX, -0.5f, clampedX + tw, th + 1f)
        close()
    }
    Path().apply {
        op(body, tail, androidx.compose.ui.graphics.PathOperation.Union)
    }
}

@Composable
private fun FloatingWhisperBubble(
    text: String,
    tailCenterXPx: Float,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val density = LocalDensity.current
    val shape = remember(tailCenterXPx) { PointedWhisperShape(tailCenterXPx = tailCenterXPx) }
    val fill = extra.card
    val strokeColor = extra.brand.copy(alpha = 0.42f)
    val innerGold = extra.starAmber.copy(alpha = 0.34f)

    Box(
        modifier = modifier
            .clearAndSetSemantics {}
            .widthIn(max = 220.dp)
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = extra.paperShadow,
                spotColor = extra.paperShadow,
            )
            .drawBehind {
                val p = buildWhisperPath(size, density, tailCenterXPx, 6.dp, 6.dp, 14.dp)
                drawPath(p, color = fill)
                drawPath(p, color = strokeColor, style = Stroke(width = 0.9.dp.toPx()))
                val inset = 3.2.dp.toPx()
                val topY = 6.dp.toPx() + inset
                if (size.width > inset * 2 && size.height > topY + inset) {
                    drawRoundRect(
                        color = innerGold,
                        topLeft = Offset(inset, topY),
                        size = Size(size.width - inset * 2, size.height - topY - inset),
                        cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx()),
                        style = Stroke(width = 0.65.dp.toPx()),
                    )
                }
            }
            .padding(start = 11.dp, end = 11.dp, top = 12.dp, bottom = 7.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "🐾",
                fontSize = 9.5.sp,
            )
        }
    }
}

/**
 * 纯矢量水彩风小猫「绒绒」：
 * 支持日常眨眼、摸摸头呼噜眯眼、小爱心与主动打招呼抬起小粉肉垫招手（[waving]）。
 */
@Composable
fun RongrongCatAvatar(
    modifier: Modifier = Modifier,
    mood: RongrongMood = RongrongMood.COZY,
    purring: Boolean = false,
    waving: Boolean = false,
    size: Dp = 48.dp,
) {
    val extra = MaterialTheme.extraColors
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    val motionAllowed = rememberMotionAllowed()
    val eyeOpen = remember { Animatable(1f) }
    SafePeriodicMotionEffect(key = purring) {
        eyeOpen.snapTo(1f)
        if (purring) return@SafePeriodicMotionEffect
        val rng = Random(19)
        try {
            while (true) {
                delay(4200L + rng.nextLong(2200L))
                eyeOpen.animateTo(0.10f, tween(90))
                eyeOpen.animateTo(1f, tween(130))
            }
        } finally {
            eyeOpen.snapTo(1f)
        }
    }

    val waveAnim = remember { Animatable(0f) }
    LaunchedEffect(waving, purring, motionAllowed) {
        if (!waving || !motionAllowed || currentCoroutineContext()[InfiniteAnimationPolicy] != null) {
            waveAnim.snapTo(0f)
            return@LaunchedEffect
        }
        try {
            repeat(3) {
                waveAnim.animateTo(1f, tween(180))
                waveAnim.animateTo(-0.4f, tween(160))
            }
            waveAnim.animateTo(0f, tween(160))
        } finally {
            waveAnim.snapTo(0f)
        }
    }

    val breath = if (purring) 0.35f else 0f

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val u = this.size.width / 64f
            val furCream = Color(0xFFFFF7ED)
            val furApricot = Color(0xFFF3D5B5)
            val furSoftApricot = Color(0xFFFAE6CF)
            val furOutline = if (isDark) Color(0xFFD6B499) else Color(0xFF9C765C)
            val earPink = Color(0xFFF4B8C0)
            val cushionColor = if (isDark) Color(0xFF344C3F) else Color(0xFFCDE0D3)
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
            val tailWag = (breath + waveAnim.value * 0.45f) * 3.2f * u
            val tailPath = Path().apply {
                moveTo(45f * u, 47f * u)
                cubicTo(56f * u, 45f * u, 60f * u + tailWag, 32f * u, 52f * u + tailWag * 0.6f, 29f * u)
                cubicTo(47f * u, 27.5f * u, 45f * u, 35f * u, 43f * u, 43f * u)
                close()
            }
            drawPath(tailPath, color = furSoftApricot)
            drawPath(tailPath, color = furOutline, style = Stroke(width = 1.3f * u))

            // 3. 圆滚滚的糯米团子身体
            drawOval(
                color = furSoftApricot,
                topLeft = Offset(16f * u, 35f * u),
                size = Size(32f * u, 18.5f * u),
            )
            drawOval(
                color = furCream,
                topLeft = Offset(19f * u, 36f * u),
                size = Size(26f * u, 14f * u),
            )
            drawOval(
                color = furOutline,
                topLeft = Offset(16f * u, 35f * u),
                size = Size(32f * u, 18.5f * u),
                style = Stroke(width = 1.3f * u),
            )

            // 4. 两只尖尖软萌猫耳朵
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
                color = furSoftApricot,
                topLeft = Offset(14.5f * u, 14.5f * u),
                size = Size(35f * u, 27f * u),
            )
            drawOval(
                color = furCream,
                topLeft = Offset(16.5f * u, 16f * u),
                size = Size(31f * u, 23f * u),
            )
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

            drawCircle(Color(0xFFE58A98), radius = 1.35f * u, center = Offset(32f * u, 30.2f * u))
            val mouth = Path().apply {
                moveTo(28.6f * u, 32.0f * u)
                quadraticTo(30.3f * u, 34.0f * u, 32f * u, 31.8f * u)
                quadraticTo(33.7f * u, 34.0f * u, 35.4f * u, 32.0f * u)
            }
            drawPath(mouth, eyeDark, style = Stroke(width = 1.35f * u, cap = StrokeCap.Round))

            val whiskerColor = furOutline.copy(alpha = 0.65f)
            drawLine(whiskerColor, Offset(12.5f * u, 28.5f * u), Offset(18.2f * u, 29.5f * u), strokeWidth = 0.95f * u, cap = StrokeCap.Round)
            drawLine(whiskerColor, Offset(12.8f * u, 32.0f * u), Offset(18.2f * u, 31.6f * u), strokeWidth = 0.95f * u, cap = StrokeCap.Round)
            drawLine(whiskerColor, Offset(51.5f * u, 28.5f * u), Offset(45.8f * u, 29.5f * u), strokeWidth = 0.95f * u, cap = StrokeCap.Round)
            drawLine(whiskerColor, Offset(51.2f * u, 32.0f * u), Offset(45.8f * u, 31.6f * u), strokeWidth = 0.95f * u, cap = StrokeCap.Round)

            // 7. 颈间丝带蝴蝶结 + 前爪（waving 时左前爪高高抬起露出粉肉垫打招呼！）
            drawSilkBow(u, extra.brand, extra.starAmber)
            if (waving) {
                val wx = (14.5f + waveAnim.value * 2.2f) * u
                val wy = (35.5f - waveAnim.value * 1.8f) * u
                drawOval(furCream, Offset(wx, wy), Size(6.8f * u, 7.6f * u))
                drawOval(furOutline, Offset(wx, wy), Size(6.8f * u, 7.6f * u), style = Stroke(width = 1.15f * u))
                drawCircle(earPink, radius = 1.5f * u, center = Offset(wx + 3.4f * u, wy + 4.3f * u))
            } else {
                drawOval(furCream, Offset(23.5f * u, 48.2f * u), Size(6.5f * u, 4.6f * u))
                drawOval(furOutline, Offset(23.5f * u, 48.2f * u), Size(6.5f * u, 4.6f * u), style = Stroke(width = 1.1f * u))
            }
            drawOval(furCream, Offset(34.0f * u, 48.2f * u), Size(6.5f * u, 4.6f * u))
            drawOval(furOutline, Offset(34.0f * u, 48.2f * u), Size(6.5f * u, 4.6f * u), style = Stroke(width = 1.1f * u))

            // 8. 情境小物件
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
