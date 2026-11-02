package io.github.nix18.wardrobe.ui.screenshots

import android.app.Application
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import io.github.nix18.wardrobe.ui.tryon.TryOnActions
import io.github.nix18.wardrobe.ui.tryon.TryOnContent
import io.github.nix18.wardrobe.ui.tryon.TryOnUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 从“我的”页的试穿统计进入试穿页时滚到试穿记录（与截图测试共用 Robolectric 配置，-Pscreenshots 时运行） */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "zh-rCN-w390dp-h844dp-xhdpi", application = Application::class)
class TryOnHistoryScrollTest {

    @get:Rule
    val compose = createComposeRule()

    /**
     * 页面先按默认值排版（以为有图像服务），衣物和服务商随后读出，没有图像服务时顶部插入提示卡片：仍要停在试穿记录。
     * 发布 v1.0.11 时模拟器冒烟测试在这里停在了“生成视角”卡片（时序问题，这里没能复现；保留作为这一流程的回归测试）
     */
    @Test
    fun scrollsToHistoryOnceThePageHasLoaded() {
        var state by mutableStateOf(TryOnUiState(loading = true))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            WardrobeTheme {
                TryOnContent(state = state, snackbar = remember { SnackbarHostState() }, actions = TryOnActions(), scrollToHistory = true)
            }
        }
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        state = state.copy(loading = false)
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        state = state.copy(hasImageProvider = false, providersLoaded = true)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        val empty = ApplicationProvider.getApplicationContext<Application>().getString(R.string.tryon_history_empty)
        compose.onNodeWithText(empty).assertIsDisplayed()
    }
}
