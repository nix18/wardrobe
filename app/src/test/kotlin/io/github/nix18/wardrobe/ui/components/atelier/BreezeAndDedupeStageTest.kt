package io.github.nix18.wardrobe.ui.components.atelier

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
