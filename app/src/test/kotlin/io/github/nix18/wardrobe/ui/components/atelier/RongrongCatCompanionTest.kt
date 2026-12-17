package io.github.nix18.wardrobe.ui.components.atelier

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "zh-rCN-w390dp-h844dp-xhdpi", application = Application::class)
class RongrongCatCompanionTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `whisper overlay produces zero layout shift, allows 100 percent touch pass-through beneath bubble and auto-dismisses`() {
        val controller = RongrongWhisperController()
        var clickedUnderBubble = 0

        compose.setContent {
            WardrobeTheme {
                CompositionLocalProvider(LocalRongrongWhisper provides controller) {
                    RongrongWhisperHost(
                        controller = controller,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "小衣柜",
                                    modifier = Modifier.weight(1f).testTag("topbar_title"),
                                )
                                InteractiveRongrong(
                                    scene = RongrongScene.WARDROBE,
                                    spriteSize = 44.dp,
                                    modifier = Modifier.testTag("topbar_cat"),
                                )
                                IconButton(
                                    onClick = {},
                                    modifier = Modifier.testTag("topbar_action"),
                                ) {
                                    Text("搜")
                                }
                            }
                            // 位于猫咪下巴正下方的按钮（悬浮气泡悬停覆盖区域）
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                Button(
                                    onClick = { clickedUnderBubble++ },
                                    modifier = Modifier.testTag("under_bubble_btn"),
                                ) {
                                    Text("画册切换")
                                }
                            }
                        }
                    }
                }
            }
        }
        compose.waitForIdle()

        val titleBoundsBefore = compose.onNodeWithTag("topbar_title").fetchSemanticsNode().boundsInRoot
        val actionBoundsBefore = compose.onNodeWithTag("topbar_action").fetchSemanticsNode().boundsInRoot
        assertNull(controller.activeWhisper)

        // 触发长句事件气泡：顶栏兄弟组件 0px 位移，且位于气泡正下方的按钮点击 100% 穿透不被吞掉
        compose.runOnIdle {
            controller.onEvent(
                event = RongrongEvent.DEDUPE_CHECK,
                scene = RongrongScene.WARDROBE,
                nowMs = 10_000L,
            )
        }
        compose.waitForIdle()
        assertNotNull(controller.activeWhisper)

        val titleBoundsAfter = compose.onNodeWithTag("topbar_title").fetchSemanticsNode().boundsInRoot
        val actionBoundsAfter = compose.onNodeWithTag("topbar_action").fetchSemanticsNode().boundsInRoot
        assertEquals("Title bounds must experience 0px layout shift", titleBoundsBefore, titleBoundsAfter)
        assertEquals("Action button bounds must experience 0px layout shift", actionBoundsBefore, actionBoundsAfter)

        compose.onNodeWithTag("under_bubble_btn").performClick()
        compose.waitForIdle()
        assertEquals("Clicks right beneath the whisper bubble must pass straight through", 1, clickedUnderBubble)

        // 根级有限时长倒计时结束后自动收起气泡（即使在关闭无限动画环境下也可靠消失）
        compose.mainClock.advanceTimeBy(4_200L)
        compose.waitForIdle()
        assertNull(controller.activeWhisper)
    }

    @Test
    fun `whisper controller handles greeting cooldown, idle chatter, event debounce, cross-tab cleanup and subpage exit`() {
        val controller = RongrongWhisperController()

        // 首次进入衣柜主动问候
        controller.tryGreetOnEnter(RongrongScene.WARDROBE, nowMs = 1_000L)
        val firstGreeting = controller.activeWhisper
        assertNotNull(firstGreeting)
        assertEquals(WhisperPriority.ENTRY_GREETING, firstGreeting?.priority)
        assertTrue(firstGreeting?.waving == true)

        // 冷却期内重复进入同一场景不会刷屏覆盖
        val firstToken = firstGreeting!!.token
        controller.dismiss(nowMs = 2_000L)
        controller.tryGreetOnEnter(RongrongScene.WARDROBE, nowMs = 5_000L)
        assertNull(controller.activeWhisper)

        // 超过冷却期后允许定时轻声搭话
        controller.tryEmitIdleChatter(RongrongScene.WARDROBE, nowMs = 100_000L)
        val idleMsg = controller.activeWhisper
        assertNotNull(idleMsg)
        assertEquals(WhisperPriority.IDLE_CHATTER, idleMsg?.priority)
        assertTrue(idleMsg!!.token > firstToken)

        // 高优事件去抖生效
        controller.onEvent(RongrongEvent.FAVORITE_ON, scene = RongrongScene.WARDROBE, nowMs = 110_000L)
        val eventToken = controller.activeWhisper?.token
        assertNotNull(eventToken)
        controller.onEvent(RongrongEvent.FAVORITE_ON, scene = RongrongScene.WARDROBE, nowMs = 110_500L)
        assertEquals(eventToken, controller.activeWhisper?.token)

        // 切换到其他顶级 Tab 时，即便是高优事件气泡也会被干净收起，不会孤立阻塞新 Tab 问候
        controller.onTopLevelChanged(RongrongScene.TRY_ON)
        assertNull(controller.activeWhisper)
        controller.tryGreetOnEnter(RongrongScene.TRY_ON, nowMs = 130_000L)
        assertNotNull(controller.activeWhisper)
        assertEquals(RongrongScene.TRY_ON, controller.activeWhisper?.scene)

        // 进入二级页时立即收起气泡，返回时不会“复现”旧气泡
        controller.onLeaveTopLevel()
        assertNull(controller.activeWhisper)
    }
}
