package io.github.nix18.wardrobe.ui.components.atelier

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.nix18.wardrobe.core.ai.WizardBundle
import io.github.nix18.wardrobe.core.ai.WizardBundles
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.ai.AiStylistUiState
import io.github.nix18.wardrobe.data.ai.StylistDeckPiece
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.settings.ai.AiConciergeCatalog
import io.github.nix18.wardrobe.ui.settings.ai.BundleActivationState
import io.github.nix18.wardrobe.ui.settings.ai.BundleKeyActivationSheet
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import org.junit.Assert.assertNotNull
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
class OutfitInspirationDeckOverlapTest {

    @get:Rule
    val compose = createComposeRule()

    private fun samplePieces(): List<StylistDeckPiece> = listOf(
        StylistDeckPiece(
            key = "g1",
            worn = WornGarment("g1"),
            garmentId = "g1",
            partId = null,
            name = "奶油白针织开衫",
            thumbName = null,
            bbox = null,
            slot = TryOnSlot.TOP,
            categoryIds = emptyList(),
        ),
        StylistDeckPiece(
            key = "g2",
            worn = WornGarment("g2"),
            garmentId = "g2",
            partId = null,
            name = "燕麦色百褶长裙",
            thumbName = null,
            bbox = null,
            slot = TryOnSlot.BOTTOM,
            categoryIds = emptyList(),
        ),
        StylistDeckPiece(
            key = "g3",
            worn = WornGarment("g3"),
            garmentId = "g3",
            partId = null,
            name = "焦糖腋下包",
            thumbName = null,
            bbox = null,
            slot = TryOnSlot.ACCESSORY,
            categoryIds = emptyList(),
        ),
    )

    @Test
    fun `outfit inspiration deck has strictly non-overlapping layout in both AI Stylist and Card Flip modes`() {
        compose.setContent {
            WardrobeTheme {
                OutfitDeckSheet(
                    pieces = samplePieces(),
                    taxonomy = TaxonomySnapshot(emptyList()),
                    aiConfigured = true,
                    stylistState = AiStylistUiState(),
                    onDismiss = {},
                    onOpenPiece = { _, _ -> },
                    onSendToTryOn = {},
                )
            }
        }
        compose.waitForIdle()

        // 1. AI 灵感搭配模式：场景胶囊、心愿输入框、生成主按钮必须按顺序垂直排布，绝不重叠
        val tabRect = compose.onNodeWithText("✨ AI 灵感搭配").assertIsDisplayed().getUnclippedBoundsInRoot()
        val sceneRect = compose.onNodeWithText("🌸 温柔约会").assertIsDisplayed().getUnclippedBoundsInRoot()
        val wishRect = compose.onNodeWithText("出行场合或天气").assertIsDisplayed().getUnclippedBoundsInRoot()
        val ctaRect = compose.onNodeWithText("生成灵感搭配").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue("Scene chip ($sceneRect) must be strictly below mode tab ($tabRect)", sceneRect.top >= tabRect.bottom)
        assertTrue("Wish field ($wishRect) must be strictly below scene chip ($sceneRect)", wishRect.top >= sceneRect.bottom)
        assertTrue("Generate CTA ($ctaRect) must be strictly below wish field ($wishRect)", ctaRect.top >= wishRect.bottom)

        // 2. 切换至「随心翻牌」模式：心情胶囊、三卡托盘、提示文案与底部按钮也必须零重叠
        compose.onNodeWithText("🎴 随心翻牌").assertIsDisplayed().performClick()
        compose.waitForIdle()

        val moodRect = compose.onNodeWithText("✨ 随心").assertIsDisplayed().getUnclippedBoundsInRoot()
        val trayRect = compose.onNodeWithText("上装 / 裙装").assertIsDisplayed().getUnclippedBoundsInRoot()
        val hintRect = compose.onNodeWithText("点顶端胶带固定单品，点 ✓ 选择试穿单品").assertIsDisplayed().getUnclippedBoundsInRoot()
        val flipBtnRect = compose.onNodeWithText("洗牌翻一套").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue("Card tray ($trayRect) must be strictly below mood chip ($moodRect)", trayRect.top >= moodRect.bottom)
        assertTrue("Tape hint ($hintRect) must be strictly below card header ($trayRect)", hintRect.top >= trayRect.bottom)
        assertTrue("Flip CTA ($flipBtnRect) must be strictly below tape hint ($hintRect)", flipBtnRect.top >= hintRect.bottom)
    }

    @Test
    fun `AI concierge catalog switches cleanly to Agent Token Plan tab with pricing and animated walkthrough sheet`() {
        var picked by mutableStateOf<WizardBundle?>(null)

        compose.setContent {
            WardrobeTheme {
                Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    AiConciergeCatalog(
                        showEmptyAnchor = true,
                        onPickBundle = { picked = it },
                        onManualSetup = {},
                    )
                }
                picked?.let { bundle ->
                    BundleKeyActivationSheet(
                        bundle = bundle,
                        activationState = BundleActivationState.Idle,
                        onSwitchBundle = { target, _ -> picked = target },
                        onActivate = { _, _ -> },
                        onDismiss = { picked = null },
                    )
                }
            }
        }
        compose.waitForIdle()

        // 默认「按量 / 免费入门」页展示透明价格与免费额度
        compose.onNodeWithText("豆包 · 穿搭全能包").assertIsDisplayed()
        compose.onNodeWithText("免费：新人赠免费调用额度 · 参考价：识图约 ¥0.002/张，试穿约 ¥0.20~0.25/张（失败不扣费）").assertIsDisplayed()

        // 切换到「Agent / Token Plan」标签页，展示 5 家主流 Coding / Token Plan 通道
        compose.onNodeWithText("Agent / Token Plan").assertIsDisplayed().performClick()
        compose.waitForIdle()

        compose.onNodeWithText("阿里云百炼 · Coding Plan").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()

        assertNotNull(picked)
        // 验证打开后的激活弹层包含资费说明卡片、适用范围提示与动态矢量演示分步卡
        compose.onNodeWithText("资费与额度说明").assertIsDisplayed()
        compose.onNodeWithText("确认已开通百炼 Coding Plan 套餐").assertIsDisplayed()
        compose.onNodeWithText("在 Coding Plan 区域生成 sk-sp- 专属 Key").assertIsDisplayed()
        assertTrue("Selected bundle must be qwen_coding_plan", picked?.id == WizardBundles.byId("qwen_coding_plan")?.id)
    }
}
