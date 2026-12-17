package io.github.nix18.wardrobe.ui.components.atelier

import android.animation.ValueAnimator
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

val LocalMotionEnabled = staticCompositionLocalOf { true }

private fun isSystemMotionAllowed(context: Context): Boolean {
    if (!runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)) return false
    val scale = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    return scale > 0f
}

/**
 * 检测当前环境是否允许播放动效（兼顾无障碍关闭动画、预览模式及自动化测试），
 * 并在 `ON_RESUME` 时自动同步运行期系统「移除动画」设置变更。
 */
@Composable
fun rememberMotionAllowed(): Boolean {
    val context = LocalContext.current
    val baseEnabled = LocalMotionEnabled.current && !LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var systemAllowed by remember(context) { mutableStateOf(isSystemMotionAllowed(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val lifecycle = runCatching { lifecycleOwner.lifecycle }.getOrNull()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                systemAllowed = isSystemMotionAllowed(context)
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    return baseEnabled && systemAllowed
}

/**
 * 安全的周期与持续动效协程（用于猫咪眨眼、微风摆动、传感器监听、以图查重光束巡检等）：
 * - 在 Robolectric / createComposeRule 下检测到 [InfiniteAnimationPolicy] 时第 0 帧立即退出；
 * - 在系统无障碍关闭动画（`animator_duration_scale == 0`）时立即退出；
 * - 跟随 [Lifecycle.State.RESUMED] 自动在退后台时挂起并释放传感器，零后台耗电。
 */
@Composable
fun SafePeriodicMotionEffect(
    key: Any? = Unit,
    block: suspend CoroutineScope.() -> Unit,
) {
    val context = LocalContext.current
    val motionAllowed = rememberMotionAllowed()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(key, motionAllowed, lifecycleOwner) {
        if (!motionAllowed) return@LaunchedEffect
        if (currentCoroutineContext()[InfiniteAnimationPolicy] != null) return@LaunchedEffect
        val lifecycle = runCatching { lifecycleOwner.lifecycle }.getOrNull()
        if (lifecycle != null) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                if (isSystemMotionAllowed(context)) {
                    block()
                }
            }
        } else {
            block()
        }
    }
}

/**
 * 全局共享微风 + 重力传感器物理状态：
 * - 全应用仅注册单个低功耗重力/加速度传感器，带自适应握持零点滤波（侧躺浏览也不会卡死在最大倾角）；
 * - 预计算双谐波正余弦分量，所有卡片仅在 [Modifier.graphicsLayer] 绘制阶段通过和角公式 O(1) 采样，
 *   实现 30+ 卡片同屏随风轻晃时 **0 重组、0 重排、0 对象分配**。
 */
@Stable
class BreezePhysicsState {
    internal var primarySin by mutableFloatStateOf(0f)
    internal var primaryCos by mutableFloatStateOf(1f)
    internal var secondarySin by mutableFloatStateOf(0f)
    internal var secondaryCos by mutableFloatStateOf(1f)
    internal var gustEnvelope by mutableFloatStateOf(0f)
    internal var smoothedTiltNorm by mutableFloatStateOf(0f)

    @Volatile internal var rawGravityX: Float = 0f
    @Volatile internal var hasSensorInput: Boolean = false
    private var baselineGx: Float = 0f
    private var fastGx: Float = 0f
    private var boostGustUntilSec: Float = 0f
    private var clockSec: Float = 0f

    /** 页面切换、视图模式切换或拨动卡片时唤起一缕穿堂清风 */
    fun nudgeWind(strength: Float = 1f) {
        boostGustUntilSec = clockSec + 3.2f * strength.coerceIn(0.4f, 1.6f)
    }

    /** 仅在 graphicsLayer 闭包内调用：计算当前卡片的微风 + 手机倾角合成摆角（度） */
    fun sampleAmbientAngleDeg(
        cosPhase1: Float,
        sinPhase1: Float,
        cosPhase2: Float,
        sinPhase2: Float,
        breezeAmplitudeDeg: Float,
        tiltMaxDeg: Float,
    ): Float {
        val wave1 = primarySin * cosPhase1 + primaryCos * sinPhase1
        val wave2 = secondarySin * cosPhase2 + secondaryCos * sinPhase2
        val breeze = gustEnvelope * breezeAmplitudeDeg * (0.72f * wave1 + 0.28f * wave2)
        val tilt = smoothedTiltNorm * tiltMaxDeg
        return breeze + tilt
    }

    internal fun stepFrame(dtSec: Float) {
        val dt = dtSec.coerceIn(0.001f, 0.05f)
        clockSec += dt

        if (hasSensorInput) {
            val gx = rawGravityX
            baselineGx += (gx - baselineGx) * (dt / (2.8f + dt))
            fastGx += (gx - fastGx) * (dt / (0.14f + dt))
            val effectiveGx = fastGx - baselineGx * 0.65f
            val targetNorm = tanh(effectiveGx / 3.0f)
            smoothedTiltNorm += (targetNorm - smoothedTiltNorm) * (dt / (0.11f + dt))
        }

        val cycle = (clockSec % 10.5f) / 10.5f
        val naturalEnv = when {
            cycle < 0.20f -> smoothStep(cycle / 0.20f)
            cycle < 0.62f -> 1f - 0.22f * sin((cycle - 0.20f) / 0.42f * PI.toFloat())
            cycle < 0.80f -> (1f - smoothStep((cycle - 0.62f) / 0.18f)).coerceAtLeast(0.18f)
            else -> 0.18f
        }
        val boosted = if (clockSec < boostGustUntilSec) 1.08f else naturalEnv
        gustEnvelope += (boosted - gustEnvelope) * (dt / (0.32f + dt))

        val w1 = clockSec * 1.42f
        val w2 = clockSec * 2.38f
        primarySin = sin(w1)
        primaryCos = cos(w1)
        secondarySin = sin(w2)
        secondaryCos = cos(w2)
    }

    private fun smoothStep(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }
}

val LocalBreezePhysics = staticCompositionLocalOf { BreezePhysicsState() }

@Composable
fun rememberBreezePhysicsState(): BreezePhysicsState {
    val context = LocalContext.current
    val state = remember { BreezePhysicsState() }

    SafePeriodicMotionEffect(key = state) {
        val sensorManager = runCatching {
            context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        }.getOrNull()
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.values.isNotEmpty()) {
                    state.rawGravityX = -event.values[0]
                    state.hasSensorInput = true
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensor != null) {
            runCatching {
                sensorManager?.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            }
        }
        try {
            var lastNanos = 0L
            while (isActive) {
                withFrameNanos { now ->
                    val dt = if (lastNanos == 0L) 0.016f else (now - lastNanos) / 1_000_000_000f
                    lastNanos = now
                    state.stepFrame(dt)
                }
            }
        } finally {
            if (sensor != null) {
                runCatching { sensorManager?.unregisterListener(listener) }
            }
        }
    }
    return state
}

/**
 * 悬垂卡贴物理预设（画廊相卡、拼贴画册卡、晾衣绳迷你拍立得、试穿定妆卡）。
 */
enum class BreezePreset(
    val defaultPivot: TransformOrigin,
    val breezeDeg: Float,
    val tiltDeg: Float,
    val pressScale: Float,
    val touchImpulseDeg: Float,
    val swingDamping: Float,
    val swingStiffness: Float,
) {
    GalleryPolaroid(TransformOrigin(0.5f, 0.05f), 0.72f, 1.8f, 0.968f, 2.4f, 0.34f, 250f),
    ScrapbookCraft(TransformOrigin(0.5f, 0.04f), 0.98f, 2.3f, 0.964f, 2.8f, 0.32f, 235f),
    ClotheslineClip(TransformOrigin(0.5f, 0.02f), 1.22f, 2.7f, 0.942f, 3.4f, 0.30f, 270f),
    FittingHangtag(TransformOrigin(0.5f, 0.03f), 0.85f, 2.1f, 0.966f, 2.7f, 0.33f, 245f),
}

/**
 * 赋予卡片「微风轻拂 + 手机倾斜惯性摆动 + 指尖拨动风铃余颤 + Q 弹按压」物理生命力。
 */
@Composable
fun Modifier.breezeCard(
    phaseKey: Any,
    interactionSource: MutableInteractionSource,
    preset: BreezePreset = BreezePreset.GalleryPolaroid,
    pivotOverride: TransformOrigin? = null,
    restingTiltDeg: Float = 0f,
    externalRippleDeg: Float = 0f,
    extraRotationY: Float = 0f,
): Modifier {
    val pivot = pivotOverride ?: preset.defaultPivot
    val motionAllowed = rememberMotionAllowed()
    if (!motionAllowed) {
        return if (restingTiltDeg != 0f || extraRotationY != 0f) {
            this.graphicsLayer {
                transformOrigin = pivot
                rotationZ = restingTiltDeg
                rotationY = extraRotationY
                cameraDistance = 12f * density
            }
        } else {
            this
        }
    }

    val breeze = LocalBreezePhysics.current
    val phases = remember(phaseKey) {
        val hash = phaseKey.hashCode() * -0x61c88647
        val p1 = (hash.ushr(16) % 6283) / 1000f
        val p2 = p1 * 1.73f + 0.91f
        val defaultDir = if ((hash and 1) == 0) 1f else -1f
        floatArrayOf(cos(p1), sin(p1), cos(p2), sin(p2), defaultDir)
    }

    val isPressed by interactionSource.collectIsPressedAsState()
    var lastPressOffsetX by remember { mutableFloatStateOf(0f) }
    var cardWidthPx by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) {
                val normX = ((interaction.pressPosition.x / cardWidthPx.coerceAtLeast(1f)) - 0.5f) * 2f
                lastPressOffsetX = if (abs(normX) < 0.18f) phases[4] * 0.6f else normX.coerceIn(-1f, 1f)
            }
        }
    }

    val scaleAnim by animateFloatAsState(
        targetValue = if (isPressed) preset.pressScale else 1f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = 480f),
        label = "breeze-scale",
    )

    val touchSwing = remember { Animatable(0f) }
    LaunchedEffect(isPressed) {
        if (isPressed) {
            touchSwing.animateTo(
                targetValue = -lastPressOffsetX * preset.touchImpulseDeg,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
            )
        } else if (touchSwing.value != 0f || lastPressOffsetX != 0f) {
            breeze.nudgeWind(0.55f)
            touchSwing.animateTo(
                targetValue = 0f,
                initialVelocity = lastPressOffsetX * preset.touchImpulseDeg * 14f,
                animationSpec = spring(
                    dampingRatio = preset.swingDamping,
                    stiffness = preset.swingStiffness,
                ),
            )
        }
    }

    val rippleAnim by animateFloatAsState(
        targetValue = externalRippleDeg,
        animationSpec = spring(dampingRatio = 0.34f, stiffness = 260f),
        label = "breeze-ripple",
    )

    return this
        .onSizeChanged { cardWidthPx = it.width.toFloat() }
        .graphicsLayer {
            clip = false
            transformOrigin = pivot
            val ambient = breeze.sampleAmbientAngleDeg(
                cosPhase1 = phases[0],
                sinPhase1 = phases[1],
                cosPhase2 = phases[2],
                sinPhase2 = phases[3],
                breezeAmplitudeDeg = preset.breezeDeg,
                tiltMaxDeg = preset.tiltDeg,
            )
            rotationZ = restingTiltDeg + ambient + touchSwing.value + rippleAnim
            rotationY = extraRotationY + (if (isPressed) lastPressOffsetX * 2.0f else 0f)
            scaleX = scaleAnim
            scaleY = scaleAnim
            cameraDistance = 12f * density
        }
}

/**
 * 全域卡片与按钮触感按压预设：让每一颗按钮、标签、列表项都具备温润灵动的按压回弹手感。
 */
enum class TactilePreset(
    val pressedScale: Float,
    val maxTiltDeg: Float,
    val releaseDamping: Float,
    val releaseStiffness: Float,
    val subtleHaptic: Boolean = false,
) {
    SoftCard(0.976f, 0.8f, 0.52f, 420f, subtleHaptic = false),
    ListRow(0.986f, 0.0f, 0.62f, 520f, subtleHaptic = false),
    PetalPill(0.928f, 1.8f, 0.44f, 520f, subtleHaptic = false),
    RoundButton(0.885f, 4.5f, 0.42f, 560f, subtleHaptic = false),
    PrimaryButton(0.952f, 1.0f, 0.46f, 480f, subtleHaptic = true),
    WaxSealFab(0.895f, 6.0f, 0.38f, 440f, subtleHaptic = true),
}

@Composable
fun Modifier.tactilePress(
    interactionSource: MutableInteractionSource,
    preset: TactilePreset = TactilePreset.PrimaryButton,
    enabled: Boolean = true,
): Modifier {
    val motionAllowed = rememberMotionAllowed()
    if (!enabled || !motionAllowed) return this

    val haptic = LocalHapticFeedback.current
    val isPressed by interactionSource.collectIsPressedAsState()
    var widthPx by remember { mutableFloatStateOf(1f) }
    var hitBias by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) {
                hitBias = (((interaction.pressPosition.x / widthPx.coerceAtLeast(1f)) - 0.5f) * 2f)
                    .coerceIn(-1f, 1f)
                if (preset.subtleHaptic) {
                    runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                }
            }
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) preset.pressedScale else 1f,
        animationSpec = if (isPressed) {
            spring(dampingRatio = 0.78f, stiffness = 880f)
        } else {
            spring(dampingRatio = preset.releaseDamping, stiffness = preset.releaseStiffness)
        },
        label = "tactile-scale",
    )
    val tiltZ by animateFloatAsState(
        targetValue = if (isPressed) hitBias * preset.maxTiltDeg else 0f,
        animationSpec = spring(dampingRatio = preset.releaseDamping, stiffness = Spring.StiffnessMedium),
        label = "tactile-tilt",
    )

    return this
        .onSizeChanged { widthPx = it.width.toFloat() }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationZ = tiltZ
        }
}

/**
 * 带 Q 弹按压微倾效果的通用点击修饰符：
 * - [tactilePress] 置于最外层以保证整体圆角与描边弹性缩放不裁切；
 * - 若传入 [clipShape]，在点击层前自动执行裁剪，防止 Material 水波纹溢出为直角矩形。
 */
fun Modifier.tactileClickable(
    preset: TactilePreset = TactilePreset.SoftCard,
    enabled: Boolean = true,
    role: Role? = null,
    indication: Indication? = null,
    useDefaultIndication: Boolean = true,
    clipShape: Shape? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val resolvedIndication = if (useDefaultIndication) LocalIndication.current else indication
    this
        .tactilePress(interactionSource, preset = preset, enabled = enabled)
        .then(if (clipShape != null) Modifier.clip(clipShape) else Modifier)
        .clickable(
            interactionSource = interactionSource,
            indication = resolvedIndication,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
}

/**
 * 带 Q 弹按压微倾效果的通用选择修饰符（用于 Tab、分类胶囊、底栏导航项）。
 */
fun Modifier.tactileSelectable(
    selected: Boolean,
    preset: TactilePreset = TactilePreset.PetalPill,
    enabled: Boolean = true,
    role: Role? = null,
    clipShape: Shape? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    this
        .tactilePress(interactionSource, preset = preset, enabled = enabled)
        .then(if (clipShape != null) Modifier.clip(clipShape) else Modifier)
        .selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
}

val BreezePageEnterEasing = CubicBezierEasing(0.18f, 0.88f, 0.22f, 1.0f)
val BreezePageBlowOutEasing = CubicBezierEasing(0.32f, 0.0f, 0.15f, 1.0f)

/**
 * 页内子视图「微风拂页」过渡容器（适用于 画廊↔画册、标签搜索↔以图查重、灵感搭配↔随心翻牌 等切换）：
 * 旧视图微仰飘离淡出，新视图轻盈舒展落定，并自动唤醒全局卡片一缕轻风。
 */
@Composable
fun <T> BreezeContentSwitch(
    targetState: T,
    modifier: Modifier = Modifier,
    directionOf: (initial: T, target: T) -> Int = { _, _ -> 1 },
    animateSize: Boolean = false,
    content: @Composable (T) -> Unit,
) {
    val motionAllowed = rememberMotionAllowed()
    val breeze = LocalBreezePhysics.current
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            if (!motionAllowed) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                val dir = directionOf(initialState, targetState)
                val enter = slideInHorizontally(tween(245, easing = BreezePageEnterEasing)) { (it * 0.12f * dir).toInt() } +
                    scaleIn(tween(245, easing = BreezePageEnterEasing), initialScale = 0.972f) +
                    fadeIn(tween(210, delayMillis = 20))
                val exit = slideOutHorizontally(tween(195, easing = BreezePageBlowOutEasing)) { (-it * 0.11f * dir).toInt() } +
                    slideOutVertically(tween(195, easing = BreezePageBlowOutEasing)) { -18 } +
                    scaleOut(tween(195, easing = BreezePageBlowOutEasing), targetScale = 0.968f) +
                    fadeOut(tween(165))
                (enter togetherWith exit).using(
                    if (animateSize) SizeTransform(clip = false) { _, _ -> spring(0.8f, 400f) } else null,
                )
            }
        },
        label = "breeze-content-switch",
    ) { state ->
        LaunchedEffect(state) {
            if (motionAllowed) breeze.nudgeWind(0.8f)
        }
        content(state)
    }
}

/**
 * 水彩细金线画框装饰（内缩香槟细实线框 + 四角珍珠小圆点），
 * 赋予卡片精致画册与礼盒签卡质感。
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
