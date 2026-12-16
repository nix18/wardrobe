package io.github.nix18.wardrobe.ui.tryon

import android.app.Application
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.tryon.StepState
import io.github.nix18.wardrobe.data.tryon.TryOnJob
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "zh-rCN-w390dp-h844dp-xhdpi", application = Application::class)
class TryOnLaunchFeedbackTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `dispatching try-on morphs button to Biu sent state, displays quick banner and scrolls JobCard into view`() {
        val model = BodyProfile(
            id = "m1",
            name = "薇薇",
            heightCm = 165f,
            weightKg = 49f,
            bustCm = 83f,
            waistCm = 62f,
            hipCm = 88f,
            shoulderCm = 38f,
            inseamCm = 76f,
            frontImage = "models/m1.jpg",
            isDefault = true,
            createdAt = 1L,
            updatedAt = 1L,
        )
        val shirt = WearableGarment(
            id = "g1",
            name = "山茶花真丝衬衫",
            thumbName = null,
            slot = TryOnSlot.TOP,
        )
        val job = TryOnJob(
            id = "job-1",
            modelId = "m1",
            worn = listOf(WornGarment("g1")),
            views = mapOf(TryOnView.FRONT to StepState.Running),
            title = "山茶花真丝衬衫",
            queued = false,
            createdAt = 100L,
        )

        var uiState by mutableStateOf(
            TryOnUiState(
                loading = false,
                providersLoaded = true,
                hasImageProvider = true,
                models = listOf(model),
                selectedModelId = "m1",
                garments = listOf(shirt),
                selection = mapOf(TryOnSlot.TOP to listOf("g1")),
                views = setOf(TryOnView.FRONT),
            ),
        )
        var event by mutableStateOf<TryOnDispatchedEvent?>(null)
        var token by mutableIntStateOf(0)

        compose.setContent {
            WardrobeTheme {
                TryOnContent(
                    state = uiState,
                    snackbar = remember { SnackbarHostState() },
                    actions = TryOnActions(),
                    dispatchedEvent = event,
                    dispatchToken = token,
                )
            }
        }
        compose.waitForIdle()

        event = TryOnDispatchedEvent(
            jobId = "job-1",
            title = "山茶花真丝衬衫",
            viewCount = 1,
            queued = false,
        )
        uiState = uiState.copy(jobs = listOf(job))
        token = 1
        compose.waitForIdle()

        compose.onNodeWithText("Biu~ 试穿任务已发出 ✨").assertIsDisplayed()
        compose.onNodeWithText("山茶花真丝衬衫 · 1 个视角后台绘制中").assertIsDisplayed()
        compose.onNodeWithText("看进度").assertIsDisplayed()
        compose.onNodeWithText("Biu~ 已发往试衣镜 ✨").assertIsDisplayed()

        // 即使在无障碍关闭动画环境下，发送确认状态与顶部胶囊也会在倒计时结束后自动复位
        compose.mainClock.advanceTimeBy(4500)
        compose.waitForIdle()
        assertEquals(0, compose.onAllNodesWithText("Biu~ 试穿任务已发出 ✨").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithText("Biu~ 已发往试衣镜 ✨").fetchSemanticsNodes().size)
    }
}
