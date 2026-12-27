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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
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
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.tanh
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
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

    // 空白区域点击触发的径向微风/水波冲击状态（仅在波纹存活的 ~1.5s 内激活，闲置零绘制开销）
    internal var waveActive by mutableStateOf(false)
    internal var waveOriginX by mutableFloatStateOf(Float.NaN)
    internal var waveOriginY by mutableFloatStateOf(Float.NaN)
    internal var waveElapsedSec by mutableFloatStateOf(0f)
    internal var waveStrength by mutableFloatStateOf(1f)

    @Volatile internal var rawGravityX: Float = 0f
    @Volatile internal var hasSensorInput: Boolean = false
    @Volatile private var gustActive: Boolean = false
    @Volatile private var tiltActive: Boolean = false
    @Volatile private var settledGravityX: Float = 0f
    private val wakeSignal = Channel<Unit>(Channel.CONFLATED)
    private var baselineGx: Float = 0f
    private var fastGx: Float = 0f
    private var internalTiltNorm: Float = 0f
    private var tiltStillSec: Float = 0f
    private var tiltActiveSec: Float = 0f
    private var boostGustUntilSec: Float = 0f
    private var clockSec: Float = 0f

    internal fun isMotionActive(): Boolean = waveActive || gustActive || tiltActive

    internal suspend fun awaitWake() {
        wakeSignal.receive()
    }

    private fun wake() {
        wakeSignal.trySend(Unit)
    }

    internal fun onSensorGravityX(gx: Float) {
        rawGravityX = gx
        if (!hasSensorInput) {
            hasSensorInput = true
            baselineGx = gx
            fastGx = gx
            settledGravityX = gx
            return
        }
        if (!tiltActive && abs(gx - settledGravityX) > TILT_WAKE_THRESHOLD_MS2) {
            tiltActive = true
            wake()
        }
    }

    /** 页面切换、视图模式切换或拨动卡片时唤起一缕穿堂清风，吹拂数秒后自然静息至 0 FPS */
    fun nudgeWind(strength: Float = 1f) {
        boostGustUntilSec = clockSec + 2.6f * strength.coerceIn(0.4f, 1.4f)
        gustActive = true
        wake()
    }

    /**
     * 在衣柜空白处轻触时，以点击坐标 [rootOrigin]（根窗口坐标系）为圆心荡开一阵水波/清风涟漪，
     * 沿径向由近及远依次拂动可见卡片。
     */
    fun triggerTapGustWave(rootOrigin: Offset, strength: Float = 1f) {
        waveOriginX = rootOrigin.x
        waveOriginY = rootOrigin.y
        waveElapsedSec = 0.001f
        waveStrength = strength.coerceIn(0.4f, 1.5f)
        waveActive = true
        nudgeWind(1.05f)
    }

    /**
     * 仅在 graphicsLayer 闭包内调用（零堆分配）：根据卡片中心与点击圆心的距离计算水波/阵风响应。
     * 输出写入预分配的 4 元素 [out]：`[rotationZDeg, shiftXPx, shiftYPx, scaleBoost]`。
     */
    fun sampleTapWave(
        cardCenterX: Float,
        cardCenterY: Float,
        density: Float,
        out: FloatArray,
    ) {
        if (!waveActive || waveOriginX.isNaN() || cardCenterX.isNaN()) {
            out[0] = 0f; out[1] = 0f; out[2] = 0f; out[3] = 0f
            return
        }
        val safeDensity = density.coerceAtLeast(0.5f)
        val dx = cardCenterX - waveOriginX
        val dy = cardCenterY - waveOriginY
        val distPx = hypot(dx, dy)
        val distDp = distPx / safeDensity
        val arrivalSec = distDp / TAP_WAVE_SPEED_DP_PER_SEC
        val localT = waveElapsedSec - arrivalSec
        if (localT <= 0f || localT > TAP_WAVE_CARD_DURATION_SEC) {
            out[0] = 0f; out[1] = 0f; out[2] = 0f; out[3] = 0f
            return
        }
        val distDecay = exp(-distDp / 520f)
        val osc = exp(-localT * 4.3f) * sin(localT * 15.2f)
        val env = osc * distDecay * waveStrength
        val invDist = 1f / distPx.coerceAtLeast(18f * safeDensity)
        val nx = dx * invDist
        val ny = dy * invDist
        val dirSign = when {
            abs(dx) > 10f * safeDensity -> if (dx > 0f) 1f else -1f
            dy >= 0f -> 1f
            else -> -1f
        }
        out[0] = dirSign * env * 7.2f
        out[1] = nx * env * 8.5f * safeDensity
        out[2] = ny * env * 6.0f * safeDensity
        out[3] = abs(env) * 0.032f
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
            baselineGx += (gx - baselineGx) * (dt / (TILT_BASELINE_TAU_SEC + dt))
            fastGx += (gx - fastGx) * (dt / (TILT_FAST_TAU_SEC + dt))
            val effectiveGx = fastGx - baselineGx * 0.65f
            val targetNorm = tanh(effectiveGx / 3.0f)
            val diff = targetNorm - internalTiltNorm
            internalTiltNorm = if (abs(diff) < TILT_SNAP_EPSILON) {
                targetNorm
            } else {
                internalTiltNorm + diff * (dt / (TILT_SMOOTH_TAU_SEC + dt))
            }
            // 仅当倾角变化达到肉眼可感知阈值（或对齐终点）时才写入 Compose Snapshot，避免 60/120Hz 亚像素空绘
            if (abs(internalTiltNorm - smoothedTiltNorm) >= TILT_STATE_WRITE_EPSILON ||
                (internalTiltNorm == targetNorm && smoothedTiltNorm != targetNorm)
            ) {
                smoothedTiltNorm = internalTiltNorm
            }
            if (tiltActive) {
                val gravityDelta = abs(gx - fastGx)
                if (gravityDelta >= TILT_WAKE_THRESHOLD_MS2) {
                    // 持续大幅倾斜时刷新活跃计时，保持跟手顺滑
                    tiltActiveSec = 0f
                    tiltStillSec = 0f
                } else {
                    tiltActiveSec += dt
                    val inputSteady = gravityDelta < TILT_STEADY_GRAVITY_MS2
                    val visualSteady = abs(targetNorm - internalTiltNorm) < TILT_STEADY_NORM_EPSILON
                    if (inputSteady && visualSteady) {
                        tiltStillSec += dt
                    } else {
                        tiltStillSec = 0f
                    }
                    // 手持读屏存在 ±0.15 m/s² 微颤（低于唤醒阈值），超过稳定保持期或 2.2s 上限后对齐并休眠至 0 FPS
                    if (tiltStillSec >= TILT_STILL_HOLD_SEC || (inputSteady && tiltActiveSec >= TILT_MAX_ACTIVE_SEC)) {
                        internalTiltNorm = targetNorm
                        if (smoothedTiltNorm != targetNorm) {
                            smoothedTiltNorm = targetNorm
                        }
                        settledGravityX = fastGx
                        tiltStillSec = 0f
                        tiltActiveSec = 0f
                        tiltActive = false
                    }
                }
            }
        }

        if (clockSec < boostGustUntilSec) {
            val remaining = boostGustUntilSec - clockSec
            val target = if (remaining < 0.7f) smoothStep(remaining / 0.7f) else 1f
            gustEnvelope += (target - gustEnvelope) * (dt / (0.22f + dt))
            gustActive = true
        } else if (gustEnvelope > 0f) {
            val decayed = gustEnvelope * exp(-dt * 4.2f)
            if (decayed < 0.004f) {
                gustEnvelope = 0f
                gustActive = false
            } else {
                gustEnvelope = decayed
            }
        } else {
            gustActive = false
        }

        if (gustActive) {
            val w1 = clockSec * 1.42f
            val w2 = clockSec * 2.38f
            primarySin = sin(w1)
            primaryCos = cos(w1)
            secondarySin = sin(w2)
            secondaryCos = cos(w2)
        }

        if (waveActive) {
            waveElapsedSec += dt
            if (waveElapsedSec > TAP_WAVE_LIFETIME_SEC) {
                waveActive = false
                waveElapsedSec = 0f
            }
        }
    }

    private fun smoothStep(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    companion object {
        internal const val TAP_WAVE_SPEED_DP_PER_SEC = 760f
        internal const val TAP_WAVE_RING_DURATION_SEC = 0.88f
        private const val TAP_WAVE_CARD_DURATION_SEC = 1.05f
        private const val TAP_WAVE_LIFETIME_SEC = 1.65f
        private const val TILT_WAKE_THRESHOLD_MS2 = 0.55f
        private const val TILT_STEADY_GRAVITY_MS2 = 0.28f
        private const val TILT_BASELINE_TAU_SEC = 1.2f
        private const val TILT_FAST_TAU_SEC = 0.12f
        private const val TILT_SMOOTH_TAU_SEC = 0.11f
        private const val TILT_SNAP_EPSILON = 0.0015f
        private const val TILT_STATE_WRITE_EPSILON = 0.002f
        private const val TILT_STEADY_NORM_EPSILON = 0.004f
        private const val TILT_STILL_HOLD_SEC = 0.35f
        private const val TILT_MAX_ACTIVE_SEC = 2.2f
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
                    state.onSensorGravityX(-event.values[0])
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensor != null) {
            runCatching {
                sensorManager?.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            }
        }
        try {
            // 首次进入页面时轻拂一缕短风，随后进入事件唤醒式休眠（静止界面零帧循环、零 GPU 空转）
            state.nudgeWind(0.8f)
            while (isActive) {
                if (!state.isMotionActive()) {
                    state.awaitWake()
                }
                var lastNanos = 0L
                while (isActive && state.isMotionActive()) {
                    withFrameNanos { now ->
                        val dt = if (lastNanos == 0L) 0.016f else (now - lastNanos) / 1_000_000_000f
                        lastNanos = now
                        state.stepFrame(dt)
                    }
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
    var cardCenterX by remember { mutableFloatStateOf(Float.NaN) }
    var cardCenterY by remember { mutableFloatStateOf(Float.NaN) }
    val waveSample = remember { FloatArray(4) }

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
        .onGloballyPositioned { coords ->
            val pos = coords.positionInRoot()
            cardCenterX = pos.x + coords.size.width * 0.5f
            cardCenterY = pos.y + coords.size.height * 0.5f
        }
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
            breeze.sampleTapWave(cardCenterX, cardCenterY, density, waveSample)
            val waveScale = 1f + waveSample[3]
            rotationZ = restingTiltDeg + ambient + touchSwing.value + rippleAnim + waveSample[0]
            rotationY = extraRotationY + (if (isPressed) lastPressOffsetX * 2.0f else 0f)
            translationX = waveSample[1]
            translationY = waveSample[2]
            scaleX = scaleAnim * waveScale
            scaleY = scaleAnim * waveScale
            cameraDistance = 12f * density
        }
}

/**
 * 衣柜空白区域点击水波/清风涟漪容器：
 * - 在 [PointerEventPass.Final] 监听未被子卡片、按钮或滚动消费的纯空白轻点，零拦截列表点击与滑动；
 * - 触发瞬间在点击处绽开双圈山茶花水彩涟漪与拂风弧线，并经 [BreezePhysicsState.triggerTapGustWave]
 *   由近及远依次拂动视野中的衣物卡片。
 */
fun Modifier.wardrobeTapGustCanvas(): Modifier = composed {
    val motionAllowed = rememberMotionAllowed()
    if (!motionAllowed) return@composed this

    val breeze = LocalBreezePhysics.current
    val haptic = LocalHapticFeedback.current
    val extra = MaterialTheme.extraColors
    var rootOffset by remember { mutableStateOf(Offset.Zero) }

    this
        .onGloballyPositioned { coords -> rootOffset = coords.positionInRoot() }
        .pointerInput(breeze) {
            val slopPx = 18.dp.toPx()
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                val downPos = down.position
                val downTime = down.uptimeMillis
                var anyConsumed = down.isConsumed
                var movedTooFar = false
                var upPos: Offset? = null
                var upTime = downTime

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    if (event.changes.size > 1) anyConsumed = true
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.isConsumed) anyConsumed = true
                    if ((change.position - downPos).getDistance() > slopPx) movedTooFar = true
                    if (!change.pressed) {
                        upPos = change.position
                        upTime = change.uptimeMillis
                        break
                    }
                }
                val release = upPos
                if (release != null && !anyConsumed && !movedTooFar && (upTime - downTime) <= 340L) {
                    breeze.triggerTapGustWave(rootOffset + release)
                    runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                }
            }
        }
        .drawWithContent {
            drawContent()
            if (size.width <= 0f || size.height <= 0f) return@drawWithContent
            if (!breeze.waveActive || breeze.waveOriginX.isNaN()) return@drawWithContent
            val t = breeze.waveElapsedSec
            val dur = BreezePhysicsState.TAP_WAVE_RING_DURATION_SEC
            if (t <= 0f || t >= dur) return@drawWithContent

            val localCenter = Offset(
                x = breeze.waveOriginX - rootOffset.x,
                y = breeze.waveOriginY - rootOffset.y,
            )
            val progress = (t / dur).coerceIn(0f, 1f)
            val fade = (1f - progress) * (1f - progress)
            val maxRadius = (BreezePhysicsState.TAP_WAVE_SPEED_DP_PER_SEC * dur * 0.42f).dp.toPx()
            val outerR = maxRadius * (0.10f + 0.90f * (1f - (1f - progress) * (1f - progress)))
            val innerR = (outerR - 22.dp.toPx()).coerceAtLeast(4.dp.toPx())
            val arcRadius = outerR + 7.dp.toPx()
            val arcTopLeft = Offset(localCenter.x - arcRadius, localCenter.y - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
            val arcStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)

            clipRect {
                drawCircle(
                    color = extra.brand.copy(alpha = 0.28f * fade),
                    radius = outerR,
                    center = localCenter,
                    style = Stroke(width = (2.2f - 1.2f * progress).dp.toPx()),
                )
                if (outerR > 18.dp.toPx()) {
                    drawCircle(
                        color = extra.starAmber.copy(alpha = 0.26f * fade),
                        radius = innerR,
                        center = localCenter,
                        style = Stroke(width = (1.5f - 0.7f * progress).dp.toPx()),
                    )
                }
                // 三段随波外扩的柔和拂风弧线
                for (k in 0 until 3) {
                    val startAngle = k * 120f + progress * 34f - 28f
                    drawArc(
                        color = extra.brand.copy(alpha = 0.22f * fade),
                        startAngle = startAngle,
                        sweepAngle = 36f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = arcStroke,
                    )
                }
            }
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

val BreezePageEnterEasing = CubicBezierEasing(0.22f, 0.90f, 0.24f, 1.0f)

/**
 * 页内子视图「干脆推入推出」过渡容器（适用于 画廊↔画册、标签搜索↔以图查重、灵感搭配↔随心翻牌 等切换）：
 * 无淡入淡出，整页按方向顺滑推入推出，并在落定瞬间轻拂全局卡片微风。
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
        modifier = modifier.clipToBounds(),
        transitionSpec = {
            if (!motionAllowed) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                val dir = directionOf(initialState, targetState)
                val enter = slideInHorizontally(tween(260, easing = BreezePageEnterEasing)) { fullWidth -> fullWidth * dir }
                val exit = slideOutHorizontally(tween(260, easing = BreezePageEnterEasing)) { fullWidth -> -fullWidth * dir }
                (enter togetherWith exit).using(
                    if (animateSize) SizeTransform(clip = true) { _, _ -> spring(0.85f, 420f) } else null,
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
