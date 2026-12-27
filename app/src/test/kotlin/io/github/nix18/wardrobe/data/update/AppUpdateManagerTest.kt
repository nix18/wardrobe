package io.github.nix18.wardrobe.data.update

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.nix18.wardrobe.data.security.SecretCipher
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import io.github.nix18.wardrobe.ui.settings.PrivacyPolicy
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class AppUpdateManagerTest {

    private lateinit var server: MockWebServer
    private lateinit var context: Context
    private lateinit var settings: SettingsRepository
    private lateinit var cacheDir: File
    private lateinit var scope: CoroutineScope

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        context = ApplicationProvider.getApplicationContext()
        settings = SettingsRepository(context, SecretCipher())
        cacheDir = File(context.cacheDir, "update-test-${System.nanoTime()}").apply { mkdirs() }
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

    @After
    fun tearDown() {
        scope.cancel()
        cacheDir.deleteRecursively()
        server.close()
    }

    private fun buildManager(
        currentVersion: String = "2.1.1",
        autoUpdateEnabled: Boolean = true,
        urlValidator: (String) -> Boolean = { it.startsWith(server.url("/").toString()) },
        apkVerifier: (File) -> Boolean = { true },
    ): AppUpdateManager {
        val manifestUrl = server.url("/wardrobe-website/latest.json").toString()
        val fallbackUrl = server.url("/repos/nix18/wardrobe-website/releases/latest").toString()
        return AppUpdateManager(
            cacheRootDir = cacheDir,
            baseHttpClient = OkHttpClient(),
            settings = settings,
            scope = scope,
            manifestUrl = manifestUrl,
            fallbackReleaseUrl = fallbackUrl,
            urlValidator = urlValidator,
            currentVersionProvider = { currentVersion },
            autoUpdateEnabled = autoUpdateEnabled,
            manifestParser = { raw, lang ->
                // 测试中 MockWebServer 走 127.0.0.1 HTTP，仅解析结构并由 manager 的 urlValidator 验证路径
                val replaced = raw.replace(server.url("/").toString(), "https://github.com/nix18/wardrobe-website/")
                UpdateManifestParser.parseStaticManifest(replaced, lang)?.let { parsed ->
                    parsed.copy(
                        apkUrl = parsed.apkUrl.replace("https://github.com/nix18/wardrobe-website/", server.url("/").toString()),
                        releasePageUrl = parsed.releasePageUrl.replace("https://github.com/nix18/wardrobe-website/", server.url("/").toString()),
                    )
                }
            },
            githubParser = { raw, lang ->
                val replaced = raw.replace(server.url("/").toString(), "https://github.com/nix18/wardrobe-website/")
                UpdateManifestParser.parseGitHubRelease(replaced, lang)?.let { parsed ->
                    parsed.copy(
                        apkUrl = parsed.apkUrl.replace("https://github.com/nix18/wardrobe-website/", server.url("/").toString()),
                        releasePageUrl = parsed.releasePageUrl.replace("https://github.com/nix18/wardrobe-website/", server.url("/").toString()),
                    )
                }
            },
            apkVerifier = apkVerifier,
        )
    }

    private fun fakeApkBytes(payload: String = "manifest-v2.1.2"): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
            zip.write(payload.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        return out.toByteArray()
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    @Test
    fun `privacy gate and non-release flag block all automatic update network calls`() = runBlocking {
        settings.setPrivacyAccepted(0)
        settings.setUpdateCheckInterval(UpdateCheckInterval.HOURS_12)
        val manager = buildManager(autoUpdateEnabled = true)
        manager.checkIfDueInternal("zh-CN")
        assertEquals("No network requests allowed before privacy consent", 0, server.requestCount)

        settings.setPrivacyAccepted(PrivacyPolicy.VERSION)
        val devManager = buildManager(currentVersion = "0.2.385-debug", autoUpdateEnabled = false)
        devManager.checkIfDueInternal("zh-CN")
        assertEquals("Non-release builds must not auto-check", 0, server.requestCount)
    }

    @Test
    fun `falls back to GitHub Releases API when static manifest fails`() = runBlocking {
        settings.setPrivacyAccepted(PrivacyPolicy.VERSION)
        val apkBytes = fakeApkBytes()
        val sha = sha256Hex(apkBytes)
        val apkUrl = server.url("/releases/download/v2.1.2/wardrobe-2.1.2.apk").toString()

        server.enqueue(MockResponse.Builder().code(503).body("unavailable").build())
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .body(
                    """
                    {
                      "tag_name": "v2.1.2",
                      "draft": false,
                      "prerelease": false,
                      "published_at": "2026-12-28T00:00:00Z",
                      "html_url": "${server.url("/releases/tag/v2.1.2")}",
                      "body": "Auto update release",
                      "assets": [{
                        "name": "wardrobe-2.1.2.apk",
                        "size": ${apkBytes.size},
                        "digest": "sha256:$sha",
                        "browser_download_url": "$apkUrl"
                      }]
                    }
                    """.trimIndent(),
                )
                .build(),
        )

        val manager = buildManager(currentVersion = "2.1.1")
        manager.checkNowInternal("zh-CN")

        val state = manager.state.value
        assertTrue("Expected Available after fallback, got $state", state is UpdateState.Available)
        assertEquals("2.1.2", (state as UpdateState.Available).info.version)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `blocks untrusted redirect before connecting and cleans up on SHA-256 mismatch`() = runBlocking {
        val apkBytes = fakeApkBytes()
        val apkUrl = server.url("/releases/download/v2.1.2/wardrobe-2.1.2.apk").toString()
        val manager = buildManager(currentVersion = "2.1.1")

        // 1. 302 跳转到非白名单域名必须在建立连接前拦截并返回 UNTRUSTED_URL
        server.enqueue(
            MockResponse.Builder()
                .code(302)
                .setHeader("Location", "https://evil.invalid/hijack.apk")
                .build(),
        )
        val info = ReleaseUpdateInfo(
            version = "2.1.2",
            date = "2026-12-28",
            sizeBytes = apkBytes.size.toLong(),
            sha256 = sha256Hex(apkBytes),
            apkUrl = apkUrl,
            releasePageUrl = server.url("/releases/tag/v2.1.2").toString(),
            summary = "summary",
            notes = "notes",
        )
        manager.downloadApkAttempt(info, gen = 0L)
        val redirectState = manager.state.value
        assertTrue("Expected Error(UNTRUSTED_URL), got $redirectState", redirectState is UpdateState.Error)
        assertEquals(UpdateErrorReason.UNTRUSTED_URL, (redirectState as UpdateState.Error).reason)

        // 2. 校验和不匹配必须删除临时分片且不留残余文件
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .body(Buffer().write(apkBytes))
                .build(),
        )
        val badShaInfo = info.copy(sha256 = "f".repeat(64))
        manager.downloadApkAttempt(badShaInfo, gen = 0L)
        val checksumState = manager.state.value
        assertTrue("Expected Error(CHECKSUM), got $checksumState", checksumState is UpdateState.Error)
        assertEquals(UpdateErrorReason.CHECKSUM, (checksumState as UpdateState.Error).reason)
        val remaining = File(cacheDir, "updates").listFiles().orEmpty()
        assertEquals("No stale or corrupted APK files may remain after checksum failure", 0, remaining.size)
    }

    @Test
    fun `downloads valid APK, verifies SHA-256, and resets cleanly if OS evicts cached APK`() = runBlocking {
        val apkBytes = fakeApkBytes("apk-valid-v2.1.2")
        val sha = sha256Hex(apkBytes)
        val apkUrl = server.url("/releases/download/v2.1.2/wardrobe-2.1.2.apk").toString()
        val manager = buildManager(currentVersion = "2.1.1")

        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .body(Buffer().write(apkBytes))
                .build(),
        )
        val info = ReleaseUpdateInfo(
            version = "2.1.2",
            date = "2026-12-28",
            sizeBytes = apkBytes.size.toLong(),
            sha256 = sha,
            apkUrl = apkUrl,
            releasePageUrl = server.url("/releases/tag/v2.1.2").toString(),
            summary = "summary",
            notes = "notes",
        )
        manager.downloadApkAttempt(info, gen = 0L)

        val ready = manager.state.value
        assertTrue("Expected ReadyToInstall, got $ready", ready is UpdateState.ReadyToInstall)
        val apkFile = (ready as UpdateState.ReadyToInstall).apkFile
        assertTrue(apkFile.isFile)
        assertTrue(manager.verifyReadyApkOrReset(info, apkFile))

        // 模拟系统清理缓存目录删除了已下载的 APK：应自动重置回 Available 以便重新下载
        assertTrue(apkFile.delete())
        assertFalse(manager.verifyReadyApkOrReset(info, apkFile))
        assertTrue("Expected reset to Available after cache eviction", manager.state.value is UpdateState.Available)
    }

    @Test
    fun `verifyReadyApkOrReset and cached APK lookup verify SHA-256 before invoking apkVerifier`() = runBlocking {
        val apkBytes = fakeApkBytes("apk-good-v2.1.2")
        val tamperedBytes = fakeApkBytes("apk-tampered-v2.1.2")
        val sha = sha256Hex(apkBytes)
        val apkUrl = server.url("/releases/download/v2.1.2/wardrobe-2.1.2.apk").toString()
        var verifierCalls = 0
        val manager = buildManager(
            currentVersion = "2.1.1",
            apkVerifier = {
                verifierCalls++
                true
            },
        )
        val info = ReleaseUpdateInfo(
            version = "2.1.2",
            date = "2026-12-28",
            sizeBytes = apkBytes.size.toLong(),
            sha256 = sha,
            apkUrl = apkUrl,
            releasePageUrl = server.url("/releases/tag/v2.1.2").toString(),
            summary = "summary",
            notes = "notes",
        )

        // 1. 先预置篡改后的本地缓存 APK：downloadApkAttempt 内的 findVerifiedCachedApk 必须先验 SHA-256，
        //    不得在哈希未通过前调用 apkVerifier，随后删除脏缓存并重新下载校验正确的包
        val updatesDir = File(cacheDir, "updates").apply { mkdirs() }
        val cachedApk = File(updatesDir, "wardrobe-2.1.2.apk").apply { writeBytes(tamperedBytes) }
        server.enqueue(MockResponse.Builder().code(200).body(Buffer().write(apkBytes)).build())
        manager.downloadApkAttempt(info, gen = 0L)
        assertEquals("apkVerifier must be called only once (after fresh SHA-256 passes), not on tampered cache", 1, verifierCalls)
        assertTrue(manager.state.value is UpdateState.ReadyToInstall)

        // 2. 安装前磁盘文件被篡改：verifyReadyApkOrReset 必须先比对 SHA-256 拒绝，绝不调用 apkVerifier
        cachedApk.writeBytes(tamperedBytes)
        assertFalse(manager.verifyReadyApkOrReset(info, cachedApk))
        assertEquals("verifyReadyApkOrReset must reject SHA-256 mismatch before invoking apkVerifier", 1, verifierCalls)
        assertFalse("Tampered APK must be deleted", cachedApk.exists())
        assertTrue("State must reset to Available after tampered ReadyToInstall rejection", manager.state.value is UpdateState.Available)
    }

    @Test
    fun `rN revision tag does not loop when RELEASE_VERSION matches remote`() = runBlocking {
        settings.setPrivacyAccepted(PrivacyPolicy.VERSION)
        val apkUrl = server.url("/releases/download/v2.1.2-r1/wardrobe-2.1.2-r1.apk").toString()
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .body(
                    """
                    {
                      "version": "2.1.2-r1",
                      "date": "2026-12-28",
                      "size": 1024,
                      "apkUrl": "$apkUrl"
                    }
                    """.trimIndent(),
                )
                .build(),
        )
        val manager = buildManager(currentVersion = "2.1.2-r1")
        manager.checkNowInternal("zh-CN")
        assertTrue("Matching -rN revision must be UpToDate", manager.state.value is UpdateState.UpToDate)
    }

    @Test
    fun `up-to-date check purges installed APK and orphan part files, and ReadyToInstall still discovers newer hotfixes`() = runBlocking {
        settings.setPrivacyAccepted(PrivacyPolicy.VERSION)
        val updatesDir = File(cacheDir, "updates").apply { mkdirs() }
        val installedApk = File(updatesDir, "wardrobe-2.1.2.apk").apply { writeBytes(fakeApkBytes("v2.1.2")) }
        val orphanPart = File(updatesDir, "wardrobe-2.1.2.apk.99.part").apply { writeBytes(byteArrayOf(1, 2, 3)) }

        val apkUrl212 = server.url("/releases/download/v2.1.2/wardrobe-2.1.2.apk").toString()
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .body("""{"version":"2.1.2","date":"2026-12-28","size":1024,"apkUrl":"$apkUrl212"}""")
                .build(),
        )
        val upToDateMgr = buildManager(currentVersion = "2.1.2")
        upToDateMgr.checkNowInternal("zh-CN")
        assertTrue(upToDateMgr.state.value is UpdateState.UpToDate)
        assertFalse("Installed APK must be deleted once up-to-date", installedApk.exists())
        assertFalse("Orphan .part file must be purged when no download is active", orphanPart.exists())

        // ReadyToInstall(2.1.2) 状态下手动检查应能发现新热修版本 2.1.3
        val apkBytes212 = fakeApkBytes("apk-2.1.2")
        val sha212 = sha256Hex(apkBytes212)
        val info212 = ReleaseUpdateInfo(
            version = "2.1.2",
            date = "2026-12-28",
            sizeBytes = apkBytes212.size.toLong(),
            sha256 = sha212,
            apkUrl = apkUrl212,
            releasePageUrl = server.url("/releases/tag/v2.1.2").toString(),
            summary = "2.1.2",
            notes = "2.1.2",
        )
        server.enqueue(MockResponse.Builder().code(200).body(Buffer().write(apkBytes212)).build())
        val upgradeMgr = buildManager(currentVersion = "2.1.1")
        upgradeMgr.downloadApkAttempt(info212, gen = 0L)
        assertTrue(upgradeMgr.state.value is UpdateState.ReadyToInstall)

        val apkUrl213 = server.url("/releases/download/v2.1.3/wardrobe-2.1.3.apk").toString()
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .body("""{"version":"2.1.3","date":"2026-12-29","size":2048,"apkUrl":"$apkUrl213"}""")
                .build(),
        )
        upgradeMgr.checkNowInternal("zh-CN")
        val nextState = upgradeMgr.state.value
        assertTrue("Expected Available(2.1.3), got $nextState", nextState is UpdateState.Available)
        assertEquals("2.1.3", (nextState as UpdateState.Available).info.version)
    }

    @Test
    fun `offline startup cleanup removes installed APK and orphan part files while keeping newer downloads, and apkVerifier blocks spoofed packages`() = runBlocking {
        val updatesDir = File(cacheDir, "updates").apply { mkdirs() }
        val oldApk = File(updatesDir, "wardrobe-2.1.1.apk").apply { writeBytes(fakeApkBytes("2.1.1")) }
        val sameApk = File(updatesDir, "wardrobe-2.1.2.apk").apply { writeBytes(fakeApkBytes("2.1.2")) }
        val newerApk = File(updatesDir, "wardrobe-2.1.3.apk").apply { writeBytes(fakeApkBytes("2.1.3")) }
        val orphanPart = File(updatesDir, "wardrobe-2.1.2.apk.42.part").apply { writeBytes(byteArrayOf(1, 2, 3)) }

        val mgr = buildManager(currentVersion = "2.1.2", apkVerifier = { false })
        mgr.cleanupInstalledOrOrphanedApks()
        assertFalse(oldApk.exists())
        assertFalse(sameApk.exists())
        assertFalse(orphanPart.exists())
        assertTrue("Newer pre-downloaded APK should be preserved", newerApk.exists())
        assertEquals("Zero network calls during offline startup cleanup", 0, server.requestCount)

        // apkVerifier 返回 false（例如包名或签名不匹配）时必须拦截并清理下载文件
        val apkBytes = fakeApkBytes("spoofed-apk")
        val apkUrl = server.url("/releases/download/v2.1.3/wardrobe-2.1.3.apk").toString()
        server.enqueue(MockResponse.Builder().code(200).body(Buffer().write(apkBytes)).build())
        val spoofInfo = ReleaseUpdateInfo(
            version = "2.1.3",
            date = "2026-12-29",
            sizeBytes = apkBytes.size.toLong(),
            sha256 = sha256Hex(apkBytes),
            apkUrl = apkUrl,
            releasePageUrl = server.url("/releases/tag/v2.1.3").toString(),
            summary = "2.1.3",
            notes = "2.1.3",
        )
        mgr.downloadApkAttempt(spoofInfo, gen = 0L)
        val state = mgr.state.value
        assertTrue("Expected Error(CHECKSUM) when package/signature verifier rejects APK, got $state", state is UpdateState.Error)
        assertEquals(UpdateErrorReason.CHECKSUM, (state as UpdateState.Error).reason)
    }

    @Test
    fun `manual check upgrades in-flight silent check without deadlocking in Checking and preserves ReadyToInstall on fallback refresh`() = runBlocking {
        settings.setPrivacyAccepted(PrivacyPolicy.VERSION)
        settings.setUpdateCheckInterval(UpdateCheckInterval.HOURS_12)
        settings.setLastUpdateCheckAt(0L)

        // 1. 静默后台检查耗时期间用户点击手动检查：不得发重复请求，且完成后必须落到 UpToDate 绝不卡死在 Checking
        val apkUrl212 = server.url("/releases/download/v2.1.2/wardrobe-2.1.2.apk").toString()
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .headersDelay(250, TimeUnit.MILLISECONDS)
                .body("""{"version":"2.1.2","date":"2026-12-28","size":1024,"apkUrl":"$apkUrl212"}""")
                .build(),
        )
        val mgr = buildManager(currentVersion = "2.1.2")
        val autoJob = async(Dispatchers.IO) { mgr.checkIfDueInternal("zh-CN") }
        delay(60)
        mgr.checkNow("zh-CN")
        assertTrue("Manual upgrade should display Checking immediately", mgr.state.value is UpdateState.Checking)
        autoJob.await()
        assertTrue("Upgraded silent check must resolve to UpToDate (never wedge in Checking), got ${mgr.state.value}", mgr.state.value is UpdateState.UpToDate)
        assertEquals("Concurrent silent + manual check must issue only 1 HTTP request", 1, server.requestCount)

        // 2. 无 sha256 的兜底版本处于 ReadyToInstall 时手动刷新同版本，必须保留 ReadyToInstall 不回退
        val apkBytes = fakeApkBytes("fallback-no-sha")
        val noShaInfo = ReleaseUpdateInfo(
            version = "2.1.3",
            date = "2026-12-29",
            sizeBytes = apkBytes.size.toLong(),
            sha256 = null,
            apkUrl = server.url("/releases/download/v2.1.3/wardrobe-2.1.3.apk").toString(),
            releasePageUrl = server.url("/releases/tag/v2.1.3").toString(),
            summary = "2.1.3",
            notes = "2.1.3",
        )
        server.enqueue(MockResponse.Builder().code(200).body(Buffer().write(apkBytes)).build())
        val fallbackMgr = buildManager(currentVersion = "2.1.2")
        fallbackMgr.downloadApkAttempt(noShaInfo, gen = 0L)
        assertTrue(fallbackMgr.state.value is UpdateState.ReadyToInstall)

        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .headersDelay(200, TimeUnit.MILLISECONDS)
                .body("""{"version":"2.1.3","date":"2026-12-29","size":${apkBytes.size},"apkUrl":"${noShaInfo.apkUrl}"}""")
                .build(),
        )
        // 连点两次 checkNow() 时，第二次重入不得把已捕获的 checkPriorReady 冲掉为 null
        val refreshJob = async(Dispatchers.IO) { fallbackMgr.checkNowInternal("zh-CN") }
        delay(50)
        fallbackMgr.checkNow("zh-CN")
        refreshJob.await()
        assertTrue(
            "Re-entrant manual refresh on same sha256==null version must preserve ReadyToInstall, got ${fallbackMgr.state.value}",
            fallbackMgr.state.value is UpdateState.ReadyToInstall,
        )

        // 3. 后台静默检查进行中若发生下载代次变化（cancelDownload 推进 downloadGeneration），随后手动升级为 checkNow，
        //    即使远端请求最终失败也必须正确落到 Error(NETWORK)，绝不能永久卡死在 Checking
        settings.setLastUpdateCheckAt(0L)
        server.enqueue(MockResponse.Builder().code(503).headersDelay(250, TimeUnit.MILLISECONDS).body("fail1").build())
        server.enqueue(MockResponse.Builder().code(503).body("fail2").build())
        val genMgr = buildManager(currentVersion = "2.1.2")
        val silentJob = async(Dispatchers.IO) { genMgr.checkIfDueInternal("zh-CN") }
        delay(50)
        genMgr.cancelDownload() // 模拟期间下载取消推进了 downloadGeneration
        genMgr.checkNow("zh-CN")
        assertTrue("Manual upgrade after generation bump must enter Checking", genMgr.state.value is UpdateState.Checking)
        silentJob.await()
        assertTrue(
            "Upgraded check must resolve to Error(NETWORK) instead of wedging in Checking, got ${genMgr.state.value}",
            genMgr.state.value is UpdateState.Error && (genMgr.state.value as UpdateState.Error).reason == UpdateErrorReason.NETWORK,
        )
    }
}
