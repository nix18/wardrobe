package io.github.nix18.wardrobe.ui.settings

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import io.github.nix18.wardrobe.data.update.ReleaseUpdateInfo
import io.github.nix18.wardrobe.data.update.UpdateErrorReason
import io.github.nix18.wardrobe.data.update.UpdateState
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.MissingImagePlaceholder
import io.github.nix18.wardrobe.ui.garment.GarmentDetailContent
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import java.io.File
import org.junit.Assert.assertEquals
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
class AppUpdateUiTest {

    @get:Rule
    val compose = createComposeRule()

    private val sampleInfo = ReleaseUpdateInfo(
        version = "2.1.2",
        date = "2026-12-28",
        sizeBytes = 44_564_480L,
        sha256 = "d".repeat(64),
        apkUrl = "https://github.com/nix18/wardrobe-website/releases/download/v2.1.2/wardrobe-2.1.2.apk",
        releasePageUrl = "https://github.com/nix18/wardrobe-website/releases/tag/v2.1.2",
        summary = "新增自动更新与静止功耗优化",
        notes = "## 更新亮点\n- **应用内自动更新**：支持关闭 / 12h / 24h / 3d / 7d\n- 静止界面 GPU 功耗大幅降低",
    )

    @Test
    fun `auto update card renders all 5 cadence options and switches cleanly`() {
        var selected by mutableStateOf(UpdateCheckInterval.HOURS_24)
        var checkClicks = 0
        var openClicks = 0
        var updateState by mutableStateOf<UpdateState>(UpdateState.Idle)
        var available by mutableStateOf<ReleaseUpdateInfo?>(null)

        compose.setContent {
            WardrobeTheme {
                AutoUpdateCard(
                    interval = selected,
                    lastCheckAt = 0L,
                    updateState = updateState,
                    availableUpdate = available,
                    onSelectInterval = { selected = it },
                    onCheckNow = { checkClicks++ },
                    onOpenUpdateSheet = { openClicks++ },
                    currentVersion = "2.1.1",
                )
            }
        }
        compose.waitForIdle()

        listOf(
            "关闭" to UpdateCheckInterval.OFF,
            "12h" to UpdateCheckInterval.HOURS_12,
            "24h" to UpdateCheckInterval.HOURS_24,
            "3d" to UpdateCheckInterval.DAYS_3,
            "7d" to UpdateCheckInterval.DAYS_7,
        ).forEach { (label, expected) ->
            compose.onNodeWithText(label).assertIsDisplayed().performClick()
            compose.waitForIdle()
            assertEquals(expected, selected)
        }

        compose.onNodeWithText("立即检查更新").assertIsDisplayed().performClick()
        assertEquals(1, checkClicks)

        available = sampleInfo
        updateState = UpdateState.Available(sampleInfo)
        compose.waitForIdle()
        compose.onNodeWithText("新版").assertIsDisplayed()
        compose.onNodeWithText("查看新版本 v2.1.2").assertIsDisplayed().performClick()
        assertEquals(1, openClicks)
    }

    @Test
    fun `update sheet transitions cleanly across available, downloading, permission-needed, ready and error`() {
        var state by mutableStateOf<UpdateState>(UpdateState.Available(sampleInfo))
        var canInstall by mutableStateOf(false)
        var downloads = 0
        var cancels = 0
        var skips = 0
        var grants = 0
        var installs = 0

        compose.setContent {
            WardrobeTheme {
                AppUpdateSheetBody(
                    info = sampleInfo,
                    state = state,
                    currentVersion = "2.1.1",
                    canInstallPackages = canInstall,
                    onStartDownload = { downloads++ },
                    onCancelDownload = { cancels++ },
                    onRequestInstallPermission = { grants++ },
                    onLaunchInstall = { installs++ },
                    onSkipVersion = { skips++ },
                    onLater = {},
                    onOpenBrowser = {},
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText("v2.1.2").assertIsDisplayed()
        compose.onNodeWithText("SHA-256 校验").assertIsDisplayed()
        compose.onNodeWithText("立即下载更新").assertIsDisplayed().performClick()
        assertEquals(1, downloads)
        compose.onNodeWithText("忽略此版本").assertIsDisplayed().performClick()
        assertEquals(1, skips)

        state = UpdateState.Downloading(sampleInfo, downloadedBytes = 22_282_240L, totalBytes = 44_564_480L)
        compose.waitForIdle()
        compose.onNodeWithText("50%").assertIsDisplayed()
        compose.onNodeWithText("取消下载").assertIsDisplayed().performClick()
        assertEquals(1, cancels)

        val dummyApk = File("wardrobe-2.1.2.apk")
        state = UpdateState.ReadyToInstall(sampleInfo, dummyApk)
        compose.waitForIdle()
        compose.onNodeWithText("去开启安装权限").assertIsDisplayed().performClick()
        assertEquals(1, grants)

        canInstall = true
        compose.waitForIdle()
        compose.onNodeWithText("立即安装新版本").assertIsDisplayed().performClick()
        assertEquals(1, installs)

        state = UpdateState.Error(UpdateErrorReason.DOWNLOAD, sampleInfo, isDownloadError = true)
        compose.waitForIdle()
        compose.onNodeWithText("重试").assertIsDisplayed()

        // 非下载错误（如手动刷新检查网络失败）时，仍应展示下载/忽略/稍后再说按钮，而非把“重试”误导成触发下载
        state = UpdateState.Error(UpdateErrorReason.NETWORK, sampleInfo, isDownloadError = false)
        compose.waitForIdle()
        compose.onNodeWithText("立即下载更新").assertIsDisplayed()
        compose.onNodeWithText("忽略此版本").assertIsDisplayed()

        // 多语言映射随语言标签实时切换，无需等待下一次网络检查
        val multiLocaleInfo = sampleInfo.copy(
            localizedNotes = mapOf(
                "zh" to "- 中文更新说明",
                "en" to "- English release highlight",
            ),
        )
        assertEquals(listOf("English release highlight"), extractReadableReleaseHighlights(multiLocaleInfo, "en-US"))
        assertEquals(listOf("中文更新说明"), extractReadableReleaseHighlights(multiLocaleInfo, "zh-CN"))
    }

    @Test
    fun `garment detail missing image banner and placeholder expose recovery actions clearly`() {
        var readdClicks = 0
        var restoreClicks = 0
        val garment = Garment(id = "g-missing", name = "山茶花真丝衬衫", createdAt = 1_700_000_000_000L, updatedAt = 1_700_000_000_000L)

        compose.setContent {
            WardrobeTheme {
                Column {
                    MissingImagePlaceholder(Modifier.size(120.dp))
                    GarmentDetailContent(
                        garment = garment,
                        taxonomy = TaxonomySnapshot(emptyList()),
                        onEditParts = { readdClicks++ },
                        onOpenBackup = { restoreClicks++ },
                        missingImageCount = 2,
                    )
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText("图片文件缺失").assertIsDisplayed()
        compose.onNodeWithText("去编辑补图").assertIsDisplayed().performClick()
        compose.onNodeWithText("从备份恢复").assertIsDisplayed().performClick()
        assertTrue(readdClicks == 1 && restoreClicks == 1)
    }

    @Test
    fun `local image with missing file settles stably on missing placeholder without infinite lifecycle retry loop`() {
        compose.setContent {
            WardrobeTheme {
                LocalImage(
                    relativePath = "images/nonexistent_regression_check.jpg",
                    contentDescription = "missing garment",
                    modifier = Modifier.size(160.dp),
                )
            }
        }
        compose.waitUntil(timeoutMillis = 5_000L) {
            runCatching {
                compose.onNodeWithText("图片文件缺失").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        // 二次同步验证在 RESUMED 状态下占位视图稳定停留且不会因 Lifecycle catch-up 陷入死循环
        compose.waitForIdle()
        compose.onNodeWithText("图片文件缺失").assertIsDisplayed()
    }
}
