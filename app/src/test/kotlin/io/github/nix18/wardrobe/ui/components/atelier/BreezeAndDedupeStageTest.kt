package io.github.nix18.wardrobe.ui.components.atelier

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.core.model.ComparisonVerdict
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.ui.garment.DuplicateCandidateUi
import io.github.nix18.wardrobe.ui.search.AtelierSearchTopBar
import io.github.nix18.wardrobe.ui.search.DedupeStep
import io.github.nix18.wardrobe.ui.search.DuplicateCheckBody
import io.github.nix18.wardrobe.ui.search.DuplicateCheckUiState
import io.github.nix18.wardrobe.ui.search.StepStatus
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.math.sin

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "zh-rCN-w390dp-h844dp-xhdpi", application = Application::class)
class BreezeAndDedupeStageTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `breeze physics produces bounded organic sway and high-pass adapts to sustained phone tilt`() {
        val physics = BreezePhysicsState()
        physics.nudgeWind(1.0f)
        repeat(60) { physics.stepFrame(0.016f) }

        val gustAngle = physics.sampleAmbientAngleDeg(
            cosPhase1 = 0.7f,
            sinPhase1 = 0.7f,
            cosPhase2 = -0.5f,
            sinPhase2 = 0.86f,
            breezeAmplitudeDeg = 1.0f,
            tiltMaxDeg = 2.0f,
        )
        assertTrue("Gust angle must be finite and non-zero, got $gustAngle", gustAngle.isFinite() && abs(gustAngle) > 0.05f)
        assertTrue("Gust angle must stay softly bounded, got $gustAngle", abs(gustAngle) <= 3.5f)

        // 模拟用户侧躺握持（持续重力偏移），验证高通零点滤波平滑回落而不会永久锁死极端倾角
        physics.hasSensorInput = true
        physics.rawGravityX = 6.5f
        repeat(20) { physics.stepFrame(0.016f) }
        val peakTilt = abs(physics.smoothedTiltNorm)
        repeat(400) { physics.stepFrame(0.025f) }
        val settledTilt = abs(physics.smoothedTiltNorm)
        assertTrue("Sustained side-lying tilt should partially relax via baseline adaptation ($settledTilt < $peakTilt)", settledTilt < peakTilt)
        assertTrue("Tilt norm stays bounded within [-1, 1]", settledTilt <= 1.0f)
    }

    @Test
    fun `breeze physics sleeps to zero idle motion after gust settles and ignores tiny table jitter`() {
        val physics = BreezePhysicsState()
        // 首次传感器采样只做零点校准，不唤醒帧循环
        physics.onSensorGravityX(0.3f)
        assertTrue("First gravity sample should calibrate baseline without waking frame loop", !physics.isMotionActive())

        // 桌面静止微抖动（< 0.55 m/s²）不应唤醒帧循环
        physics.onSensorGravityX(0.5f)
        assertTrue("Sub-threshold sensor noise should keep idle loop asleep", !physics.isMotionActive())

        // 主动阵风在吹拂数秒后应平滑衰减至 0 并进入完全休眠（0 FPS）
        physics.nudgeWind(1.0f)
        assertTrue("Nudge wind must wake physics loop", physics.isMotionActive())
        repeat(240) { physics.stepFrame(0.02f) }
        assertTrue("Physics loop must settle back to idle sleep after gust completes", !physics.isMotionActive())
        assertEquals(0f, physics.gustEnvelope, 0.0001f)

        // 明显倾斜在 60Hz / 90Hz / 120Hz 常见刷新率下唤醒物理动画，即使伴随手持 ±0.15 m/s² 微颤也必须在 3 秒内自动休眠至 0 FPS
        for (hz in listOf(60, 90, 120)) {
            val ratePhysics = BreezePhysicsState()
            ratePhysics.onSensorGravityX(0.0f)
            ratePhysics.onSensorGravityX(4.9f)
            assertTrue("Deliberate phone tilt at ${hz}Hz must wake physics loop", ratePhysics.isMotionActive())
            val dt = 1f / hz.toFloat()
            val settleSteps = hz * 3 // 3 seconds of handheld reading with ±0.15 m/s² MEMS tremor
            for (step in 1..settleSteps) {
                val t = step * dt
                val tremorGx = 4.9f + 0.15f * sin(t * 7.3f)
                ratePhysics.onSensorGravityX(tremorGx)
                ratePhysics.stepFrame(dt)
            }
            assertTrue(
                "Handheld reading with ±0.15 m/s² tremor at ${hz}Hz must return physics loop to 0 FPS sleep within 3s",
                !ratePhysics.isMotionActive(),
            )
            // 休眠后持续的手持微颤不得重新唤醒帧循环
            for (step in 1..100) {
                val t = (settleSteps + step) * dt
                ratePhysics.onSensorGravityX(4.9f + 0.15f * sin(t * 7.3f))
            }
            assertTrue(
                "Continued handheld tremor at ${hz}Hz must keep idle loop asleep at 0 FPS",
                !ratePhysics.isMotionActive(),
            )
        }
    }

    @Test
    fun `tap gust wave propagates radially with distance delay, decays smoothly, and never swallows card clicks`() {
        val physics = BreezePhysicsState()
        val density = 2f
        val nearOut = FloatArray(4)
        val farOut = FloatArray(4)

        physics.triggerTapGustWave(rootOrigin = Offset(100f, 100f), strength = 1f)
        // 波前刚发出 0.08s：近处卡片已收到涟漪摆动，远处卡片（~450dp）波前尚未抵达
        repeat(5) { physics.stepFrame(0.016f) }
        physics.sampleTapWave(cardCenterX = 180f, cardCenterY = 120f, density = density, out = nearOut)
        physics.sampleTapWave(cardCenterX = 1000f, cardCenterY = 100f, density = density, out = farOut)
        assertTrue("Near card should sway when tap wave reaches it, got rot=${nearOut[0]}", abs(nearOut[0]) > 0.2f)
        assertEquals("Far card should still be calm before wavefront arrives", 0f, farOut[0], 0.001f)

        // 再推进 0.65s：远处卡片波前已抵达并受距离衰减，随后 1.8s 整个波次干净结束
        repeat(41) { physics.stepFrame(0.016f) }
        physics.sampleTapWave(cardCenterX = 1000f, cardCenterY = 100f, density = density, out = farOut)
        assertTrue("Far card should respond once wavefront arrives, got rot=${farOut[0]}", abs(farOut[0]) > 0.02f)

        repeat(100) { physics.stepFrame(0.02f) }
        assertTrue("Tap wave should auto-expire cleanly", !physics.waveActive)

        // 验证空白处点击触发波纹，但点击卡片自身时不会触发背景波纹且不拦截卡片点击
        val uiPhysics = BreezePhysicsState()
        var cardClicks = 0
        compose.setContent {
            WardrobeTheme {
                CompositionLocalProvider(LocalBreezePhysics provides uiPhysics) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .testTag("wardrobe_canvas")
                            .wardrobeTapGustCanvas(),
                    ) {
                        Box(
                            Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                                .size(96.dp)
                                .testTag("garment_card")
                                .clickable { cardClicks++ },
                        ) {
                            Text("Card")
                        }
                    }
                }
            }
        }
        compose.waitForIdle()

        // 1. 点击卡片区域：只触发卡片点击，不误触空白波纹
        compose.onNodeWithTag("garment_card").performClick()
        compose.waitForIdle()
        assertEquals(1, cardClicks)
        assertTrue("Clicking a card should not trigger blank-space tap wave", !uiPhysics.waveActive)

        // 2. 点击右下角空白区域：立即触发径向水波/微风
        compose.onNodeWithTag("wardrobe_canvas").performTouchInput {
            click(Offset(right - 24f, bottom - 24f))
        }
        compose.waitForIdle()
        assertTrue("Tapping blank wardrobe space must trigger radial tap gust wave", uiPhysics.waveActive)
    }

    @Test
    fun `search top bar preserves exact smoke-test tab labels and dedupe stage renders empty, scanning and twin states cleanly`() {
        var selectedTab by mutableIntStateOf(0)
        var dedupeState by mutableStateOf(DuplicateCheckUiState(aiConfigured = true))

        compose.setContent {
            WardrobeTheme {
                androidx.compose.foundation.layout.Column {
                    AtelierSearchTopBar(
                        selected = selectedTab,
                        onSelect = { selectedTab = it },
                        includeStatusBarPadding = false,
                    )
                    DuplicateCheckBody(
                        state = dedupeState,
                        onTakePhoto = {},
                        onPickPhotos = {},
                        onOpenAiSettings = {},
                        onRetry = {},
                        onOpenGarment = {},
                        onAddAsNew = {},
                        onReset = {},
                    )
                }
            }
        }
        compose.waitForIdle()

        // 验证冒烟测试依赖的精确文本「以图查重」无任何前缀污染且可正常点击切换
        compose.onNodeWithText("以图查重").assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertEquals(1, selectedTab)

        // 空态拍立得寻宝书桌双动作卡可正常展示
        compose.onNodeWithText("拍照").assertIsDisplayed()
        compose.onNodeWithText("从相册选择").assertIsDisplayed()

        // 切换至扫描进行中（验证丝带光束 + 黄铜放大镜巡检层零阻塞立即进入 UI Idle）
        dedupeState = DuplicateCheckUiState(
            imageUri = Uri.parse("file:///tmp/sample.jpg"),
            running = true,
            aiConfigured = true,
            steps = listOf(
                DedupeStep("识别标签", StepStatus.DONE, "奶油白针织开衫"),
                DedupeStep("向量匹配", StepStatus.RUNNING, "找到 2 个候选"),
                DedupeStep("AI 成对比对", StepStatus.WAITING),
            ),
        )
        compose.waitForIdle()
        compose.onNodeWithText("奶油白针织开衫").assertIsDisplayed()

        // 切换至完成态姐妹款拍立得结果卡
        dedupeState = dedupeState.copy(
            running = false,
            finished = true,
            analysis = GarmentAnalysis(name = "奶油白针织开衫"),
            candidates = listOf(
                DuplicateCandidateUi(
                    garmentId = "g1",
                    name = "珍珠扣米白针织衫",
                    thumbName = null,
                    tagScore = 0.92f,
                    imageScore = 0.88f,
                    verdict = ComparisonVerdict(
                        same = true,
                        confidence = 0.91f,
                        reason = "领口罗纹与珍珠纽扣一致",
                        differences = listOf("袖口折边"),
                    ),
                ),
            ),
        )
        compose.waitForIdle()
        compose.onNodeWithText("衣柜里已有相似姐妹款").assertIsDisplayed()
        compose.onNodeWithText("珍珠扣米白针织衫").assertIsDisplayed()
        compose.onNodeWithText("相似度 91%").assertIsDisplayed()
    }
}
