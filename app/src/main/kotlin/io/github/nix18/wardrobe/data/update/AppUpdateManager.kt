package io.github.nix18.wardrobe.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.nix18.wardrobe.BuildConfig
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import io.github.nix18.wardrobe.di.ApplicationScope
import io.github.nix18.wardrobe.ui.settings.PrivacyPolicy
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import java.util.zip.ZipFile
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

/**
 * 应用内自动更新管理器：
 * - 严格遵守隐私同意前置条件，未同意隐私政策前绝不发任何网络请求；
 * - 仅在正式打标签发布构建（[BuildConfig.AUTO_UPDATE_SUPPORTED]）启用后台静默自动检查，避免开发版与 CI 冒烟测试被弹窗打断；
 * - 优先拉取公开官网静态清单 `latest.json`（无 API 频率限制且带 SHA-256 校验和与多语言更新摘要），
 *   失败时自动降级到公开仓库 `nix18/wardrobe-website` 的 GitHub Releases API；
 * - 手动校验每一跳 HTTP 重定向（发起连接前先验证域名与路径白名单），流式写入独立代次临时分片文件，
 *   验证字节长度、APK 包名与签名证书一致性、SHA-256 完整性后再原子重命名。
 */
@Singleton
class AppUpdateManager internal constructor(
    private val cacheRootDir: File,
    baseHttpClient: OkHttpClient,
    private val settings: SettingsRepository,
    private val scope: CoroutineScope,
    private val manifestUrl: String,
    private val fallbackReleaseUrl: String,
    private val urlValidator: (String) -> Boolean,
    private val currentVersionProvider: () -> String,
    private val autoUpdateEnabled: Boolean,
    private val manifestParser: (String, String) -> ReleaseUpdateInfo?,
    private val githubParser: (String, String) -> ReleaseUpdateInfo?,
    private val apkVerifier: (File) -> Boolean,
) {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        baseHttpClient: OkHttpClient,
        settings: SettingsRepository,
        @ApplicationScope scope: CoroutineScope,
    ) : this(
        cacheRootDir = context.cacheDir,
        baseHttpClient = baseHttpClient,
        settings = settings,
        scope = scope,
        manifestUrl = STATIC_MANIFEST_URL,
        fallbackReleaseUrl = GITHUB_RELEASES_FALLBACK_URL,
        urlValidator = UpdateUrlValidator::isAllowedUrl,
        currentVersionProvider = { BuildConfig.RELEASE_VERSION },
        autoUpdateEnabled = BuildConfig.AUTO_UPDATE_SUPPORTED,
        manifestParser = UpdateManifestParser::parseStaticManifest,
        githubParser = UpdateManifestParser::parseGitHubRelease,
        apkVerifier = { file -> verifyApkPackageAndSignature(context, file) },
    )

    private val checkStateLock = Any()
    private var checkRunning = false
    private var checkManual = false
    private var activeCheckToken = 0L
    private var checkStartGen = 0L
    private var checkPriorReady: UpdateState.ReadyToInstall? = null
    private val downloadGeneration = AtomicLong(0L)
    @Volatile private var downloadJob: Job? = null
    @Volatile private var activeDownloadCall: Call? = null
    @Volatile private var lastAutoAttemptMs: Long = 0L
    @Volatile private var autoPromptedVersion: String? = null

    private val metadataClient: OkHttpClient = baseHttpClient.newBuilder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private val downloadClient: OkHttpClient = baseHttpClient.newBuilder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val _availableUpdate = MutableStateFlow<ReleaseUpdateInfo?>(null)
    val availableUpdate: StateFlow<ReleaseUpdateInfo?> = _availableUpdate.asStateFlow()

    private val _promptVisible = MutableStateFlow(false)
    val promptVisible: StateFlow<Boolean> = _promptVisible.asStateFlow()

    /**
     * 按用户配置的检查频率执行静默自动检查（关闭或非正式发布构建时不请求；网络失败静默返回不打扰）。
     */
    fun checkIfDue(languageTag: String) {
        if (!autoUpdateEnabled) return
        scope.launch(Dispatchers.IO) {
            checkIfDueInternal(languageTag)
        }
    }

    internal suspend fun checkIfDueInternal(languageTag: String) {
        if (!autoUpdateEnabled) return
        val current = settings.current()
        if (current.privacyAcceptedVersion < PrivacyPolicy.VERSION) return
        if (current.updateCheckInterval == UpdateCheckInterval.OFF) return
        val now = System.currentTimeMillis()
        if (!AppVersionComparator.isCheckDue(current.updateCheckInterval, current.lastUpdateCheckAt, now)) {
            return
        }
        if ((now - lastAutoAttemptMs) < AUTO_RETRY_COOLDOWN_MS) return
        val token = tryAcquireCheck(manual = false) ?: return
        lastAutoAttemptMs = now
        performCheckLocked(languageTag = languageTag, initialManual = false, token = token)
    }

    /**
     * 用户手动点击“检查更新”：
     * - 通过 [checkStateLock] 原子占用检查锁并立即进入 Checking 状态，防止双击或后台静默检查期间重复排队网络请求；
     * - 若后台静默检查正在进行，原子将其升级为手动检查并刷新当前下载代次，绝不会永久卡死在 Checking。
     */
    fun checkNow(languageTag: String) {
        val token = tryAcquireCheck(manual = true) ?: return
        scope.launch(Dispatchers.IO) {
            performCheckLocked(languageTag = languageTag, initialManual = true, token = token)
        }
    }

    internal suspend fun checkNowInternal(languageTag: String) {
        val token = tryAcquireCheck(manual = true) ?: return
        performCheckLocked(languageTag = languageTag, initialManual = true, token = token)
    }

    private fun tryAcquireCheck(manual: Boolean): Long? = synchronized(checkStateLock) {
        if (isDownloadActive()) {
            if (manual) _promptVisible.value = true
            return@synchronized null
        }
        if (checkRunning) {
            if (manual) {
                checkManual = true
                checkStartGen = downloadGeneration.get()
                if (_state.value !is UpdateState.Checking) {
                    checkPriorReady = _state.value as? UpdateState.ReadyToInstall
                }
                _state.value = UpdateState.Checking(manual = true)
            }
            return@synchronized null
        }
        val token = ++activeCheckToken
        checkRunning = true
        checkManual = manual
        checkStartGen = downloadGeneration.get()
        checkPriorReady = _state.value as? UpdateState.ReadyToInstall
        if (manual) {
            _state.value = UpdateState.Checking(manual = true)
        }
        token
    }

    private fun releaseCheckLocked(token: Long) {
        if (activeCheckToken != token || !checkRunning) return
        val savedPriorReady = checkPriorReady
        checkRunning = false
        checkManual = false
        checkPriorReady = null
        if (!isDownloadActive() && _state.value is UpdateState.Checking) {
            _state.value = savedPriorReady?.takeIf { it.apkFile.isFile }
                ?: _availableUpdate.value?.let { UpdateState.Available(it) }
                ?: UpdateState.Idle
        }
    }

    private fun isDownloadActive(): Boolean =
        downloadJob?.isActive == true ||
            _state.value is UpdateState.Downloading ||
            _state.value is UpdateState.Verifying

    private suspend fun performCheckLocked(
        languageTag: String,
        initialManual: Boolean,
        token: Long,
    ) {
        try {
            val result = runCatching { fetchLatestRelease(languageTag) }
            val err = result.exceptionOrNull()
            if (err is CancellationException) throw err
            val info = result.getOrNull()
            if (info == null) {
                Log.w(TAG, "Update check failed (initialManual=$initialManual): ${err?.message}", err)
                synchronized(checkStateLock) {
                    val manual = initialManual || checkManual
                    if (!isDownloadActive() && downloadGeneration.get() == checkStartGen && manual) {
                        _state.value = UpdateState.Error(
                            reason = UpdateErrorReason.NETWORK,
                            info = _availableUpdate.value,
                            isDownloadError = false,
                        )
                    }
                    releaseCheckLocked(token)
                }
                return
            }

            val checkedAt = System.currentTimeMillis()
            settings.setLastUpdateCheckAt(checkedAt)

            val currentVersion = currentVersionProvider()
            if (AppVersionComparator.isNewer(remoteVersion = info.version, currentVersion = currentVersion)) {
                val priorReady = synchronized(checkStateLock) {
                    if (isDownloadActive() || downloadGeneration.get() != checkStartGen) {
                        releaseCheckLocked(token)
                        return
                    }
                    checkPriorReady
                }
                cleanupStaleApks(keepVersion = info.version)
                val cachedApk = findVerifiedCachedApk(info)
                    ?: priorReady?.takeIf {
                        it.info.version == info.version &&
                            info.sha256 == null &&
                            it.apkFile.isFile &&
                            it.apkFile.length() > 0L &&
                            (info.sizeBytes <= 0L || it.apkFile.length() == info.sizeBytes) &&
                            isValidApkArchive(it.apkFile) &&
                            apkVerifier(it.apkFile)
                    }?.apkFile
                val skippedBefore = settings.current().skippedUpdateVersion
                var shouldClearSkipped = false
                synchronized(checkStateLock) {
                    val manual = initialManual || checkManual
                    if (!isDownloadActive() && downloadGeneration.get() == checkStartGen) {
                        shouldClearSkipped = manual && skippedBefore != null
                        _availableUpdate.value = info
                        _state.value = if (cachedApk != null) {
                            UpdateState.ReadyToInstall(info, cachedApk)
                        } else {
                            UpdateState.Available(info)
                        }
                        val shouldPrompt = manual || (skippedBefore != info.version && autoPromptedVersion != info.version)
                        if (shouldPrompt) {
                            autoPromptedVersion = info.version
                            _promptVisible.value = true
                        }
                    }
                    releaseCheckLocked(token)
                }
                if (shouldClearSkipped) {
                    settings.setSkippedUpdateVersion(null)
                }
            } else {
                // 已是最新版本：彻底清理升级后残留的旧安装包与异常中断遗留的 .part 文件
                synchronized(checkStateLock) {
                    if (isDownloadActive() || downloadGeneration.get() != checkStartGen) {
                        releaseCheckLocked(token)
                        return
                    }
                }
                cleanupStaleApks(keepVersion = null)
                synchronized(checkStateLock) {
                    val manual = initialManual || checkManual
                    if (!isDownloadActive() && downloadGeneration.get() == checkStartGen) {
                        _availableUpdate.value = null
                        _promptVisible.value = false
                        if (manual) {
                            _state.value = UpdateState.UpToDate(checkedAt = checkedAt, currentVersion = currentVersion)
                        } else if (_state.value is UpdateState.Available || _state.value is UpdateState.ReadyToInstall) {
                            _state.value = UpdateState.Idle
                        }
                    }
                    releaseCheckLocked(token)
                }
            }
        } finally {
            synchronized(checkStateLock) {
                releaseCheckLocked(token)
            }
        }
    }

    /**
     * 离线零网络启动清理：
     * 升级完成后首次启动即可立即回收 `cacheDir/updates/` 中版本号 `<= 当前版本` 的已安装 APK 与崩溃残留 `.part` 文件，
     * 无需等待下一次检查周期（即使用户关闭自动更新或处于离线状态也能及时释放约 45MB 缓存）。
     */
    suspend fun cleanupInstalledOrOrphanedApks() = withContext(Dispatchers.IO) {
        if (synchronized(checkStateLock) { isDownloadActive() }) return@withContext
        val dir = File(cacheRootDir, UPDATES_DIR)
        if (!dir.isDirectory) return@withContext
        val currentVersion = currentVersionProvider()
        dir.listFiles().orEmpty().forEach { file ->
            if (!file.isFile) return@forEach
            if (file.name.endsWith(".part")) {
                if (!synchronized(checkStateLock) { isDownloadActive() }) {
                    runCatching { file.delete() }
                }
                return@forEach
            }
            val parsedVer = extractVersionFromApkFileName(file.name)
            if (parsedVer == null || !AppVersionComparator.isNewer(parsedVer, currentVersion)) {
                runCatching { file.delete() }
            }
        }
    }

    /** 开始下载并校验目标版本 APK（受 [checkStateLock] 保护的同步防双击、代次隔离与阻塞读主动中止）。 */
    fun startDownload(info: ReleaseUpdateInfo) {
        if (!urlValidator(info.apkUrl)) {
            synchronized(checkStateLock) {
                if (!isDownloadActive()) {
                    _state.value = UpdateState.Error(
                        reason = UpdateErrorReason.UNTRUSTED_URL,
                        info = info,
                        isDownloadError = true,
                    )
                }
            }
            return
        }
        val (prevCall, prevJob, launchedJob) = synchronized(checkStateLock) {
            val current = _state.value
            if (isDownloadActive() &&
                ((current is UpdateState.Downloading && current.info.version == info.version) ||
                    (current is UpdateState.Verifying && current.info.version == info.version))
            ) {
                return
            }
            val nextGen = downloadGeneration.incrementAndGet()
            val oldCall = activeDownloadCall
            val oldJob = downloadJob
            activeDownloadCall = null
            _state.value = UpdateState.Downloading(info, downloadedBytes = 0L, totalBytes = info.sizeBytes)
            val newJob = scope.launch(Dispatchers.IO, start = CoroutineStart.LAZY) {
                downloadApkAttempt(info, nextGen)
            }
            downloadJob = newJob
            Triple(oldCall, oldJob, newJob)
        }
        prevCall?.cancel()
        prevJob?.cancel()
        launchedJob.start()
    }

    private inline fun updateDownloadStateIfCurrent(gen: Long, transform: (UpdateState) -> UpdateState?) {
        synchronized(checkStateLock) {
            if (downloadGeneration.get() != gen) return
            val next = transform(_state.value) ?: return
            _state.value = next
        }
    }

    internal suspend fun downloadApkAttempt(info: ReleaseUpdateInfo, gen: Long) {
        val dir = updatesDir()
        val targetFile = apkFileFor(dir, info.version)
        val partFile = File(dir, "${targetFile.name}.$gen.part")
        try {
            // 若本地已有通过 SHA-256、包名及签名校验的同版本缓存包，直接进入安装阶段
            findVerifiedCachedApk(info)?.let { cached ->
                updateDownloadStateIfCurrent(gen) { UpdateState.ReadyToInstall(info, cached) }
                return
            }
            if (partFile.exists()) partFile.delete()
            updateDownloadStateIfCurrent(gen) {
                UpdateState.Downloading(info, downloadedBytes = 0L, totalBytes = info.sizeBytes)
            }

            val digest = MessageDigest.getInstance("SHA-256")
            var expectedContentLength = -1L
            var downloaded = 0L

            executeWithValidatedRedirects(
                client = downloadClient,
                initialUrl = info.apkUrl,
                accept = "*/*",
                downloadGen = gen,
            ) { response ->
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code}")
                }
                val body = response.body
                expectedContentLength = body.contentLength()
                val displayTotal = expectedContentLength.takeIf { it > 0L } ?: info.sizeBytes
                if (displayTotal > MAX_APK_SIZE_BYTES) {
                    throw IOException("APK size exceeds safety limit: $displayTotal")
                }
                var lastEmitMs = 0L
                val buffer = ByteArray(16 * 1024)
                val headerBytes = ByteArray(4)
                var headerRead = 0

                partFile.outputStream().use { out ->
                    body.byteStream().use { input ->
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            if (headerRead < 4) {
                                val copyLen = minOf(4 - headerRead, read)
                                System.arraycopy(buffer, 0, headerBytes, headerRead, copyLen)
                                headerRead += copyLen
                            }
                            out.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            downloaded += read
                            if (downloaded > MAX_APK_SIZE_BYTES) {
                                throw IOException("Downloaded APK exceeds safety limit")
                            }
                            val now = System.currentTimeMillis()
                            if (now - lastEmitMs >= PROGRESS_EMIT_INTERVAL_MS || (displayTotal > 0L && downloaded >= displayTotal)) {
                                lastEmitMs = now
                                updateDownloadStateIfCurrent(gen) {
                                    UpdateState.Downloading(info, downloadedBytes = downloaded, totalBytes = displayTotal)
                                }
                            }
                        }
                    }
                }

                if (downloaded <= 0L || headerRead < 4 || !isZipMagic(headerBytes)) {
                    throw IOException("Invalid APK archive header")
                }
                if (expectedContentLength > 0L && downloaded != expectedContentLength) {
                    throw IOException("Truncated APK download: got=$downloaded expected=$expectedContentLength")
                }
                if (info.sha256 == null && info.sizeBytes > 0L && downloaded != info.sizeBytes) {
                    throw IOException("APK size mismatch against metadata: got=$downloaded expected=${info.sizeBytes}")
                }
            }

            if (downloadGeneration.get() != gen) return
            updateDownloadStateIfCurrent(gen) { UpdateState.Verifying(info) }

            // 先在 O(1) 时间内校验 SHA-256，防止篡改字节被送入 ZipFile / PackageParser 解析
            val actualSha256 = digest.digest().toSha256Hex()
            if (info.sha256 != null && !actualSha256.equals(info.sha256, ignoreCase = true)) {
                Log.w(TAG, "APK SHA-256 mismatch for v${info.version}: expected=${info.sha256}, actual=$actualSha256")
                updateDownloadStateIfCurrent(gen) {
                    UpdateState.Error(
                        reason = UpdateErrorReason.CHECKSUM,
                        info = info,
                        isDownloadError = true,
                    )
                }
                return
            }
            if (!isValidApkArchive(partFile) || !apkVerifier(partFile)) {
                Log.w(TAG, "APK package/signature verification failed for v${info.version}")
                updateDownloadStateIfCurrent(gen) {
                    UpdateState.Error(
                        reason = UpdateErrorReason.CHECKSUM,
                        info = info,
                        isDownloadError = true,
                    )
                }
                return
            }

            if (downloadGeneration.get() != gen) return
            if (targetFile.exists()) targetFile.delete()
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }
            cleanupStaleApks(keepVersion = info.version)
            updateDownloadStateIfCurrent(gen) { UpdateState.ReadyToInstall(info, targetFile) }
        } catch (e: CancellationException) {
            updateDownloadStateIfCurrent(gen) { current ->
                if (current is UpdateState.Downloading || current is UpdateState.Verifying) {
                    UpdateState.Available(info)
                } else {
                    null
                }
            }
            throw e
        } catch (e: UntrustedRedirectException) {
            Log.w(TAG, "Blocked untrusted redirect for v${info.version}: ${e.message}")
            updateDownloadStateIfCurrent(gen) {
                UpdateState.Error(
                    reason = UpdateErrorReason.UNTRUSTED_URL,
                    info = info,
                    isDownloadError = true,
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "APK download failed for v${info.version}: ${e.message}", e)
            updateDownloadStateIfCurrent(gen) {
                UpdateState.Error(
                    reason = UpdateErrorReason.DOWNLOAD,
                    info = info,
                    isDownloadError = true,
                )
            }
        } finally {
            if (partFile.exists()) {
                runCatching { partFile.delete() }
            }
            val thisJob = currentCoroutineContext()[Job]
            synchronized(checkStateLock) {
                if (downloadGeneration.get() == gen && downloadJob === thisJob) {
                    downloadJob = null
                }
            }
        }
    }

    fun cancelDownload() {
        val (callToCancel, jobToCancel) = synchronized(checkStateLock) {
            downloadGeneration.incrementAndGet()
            val prevCall = activeDownloadCall
            val prevJob = downloadJob
            activeDownloadCall = null
            downloadJob = null
            if (_state.value is UpdateState.Downloading || _state.value is UpdateState.Verifying) {
                val available = _availableUpdate.value
                _state.value = if (available != null) {
                    UpdateState.Available(available)
                } else {
                    UpdateState.Idle
                }
            }
            prevCall to prevJob
        }
        callToCancel?.cancel()
        jobToCancel?.cancel()
    }

    /** 安装前核对缓存 APK 是否仍存在，且先验证 SHA-256（若清单提供）再检查归档结构与签名；失效则仅在仍处于对应 ReadyToInstall 时安全回退。 */
    suspend fun verifyReadyApkOrReset(info: ReleaseUpdateInfo, apkFile: File): Boolean = withContext(Dispatchers.IO) {
        val expectedSha = info.sha256
        val valid = apkFile.isFile &&
            apkFile.length() > 0L &&
            (expectedSha != null || info.sizeBytes <= 0L || apkFile.length() == info.sizeBytes) &&
            runCatching {
                (expectedSha == null || computeFileSha256(apkFile).equals(expectedSha, ignoreCase = true)) &&
                    isValidApkArchive(apkFile) &&
                    apkVerifier(apkFile)
            }.getOrDefault(false)
        if (!valid) {
            if (apkFile.isFile) runCatching { apkFile.delete() }
            synchronized(checkStateLock) {
                val current = _state.value
                if (current is UpdateState.ReadyToInstall && current.apkFile == apkFile) {
                    _state.value = UpdateState.Available(info)
                }
            }
        }
        valid
    }

    fun openPrompt() {
        val readyToVerify = synchronized(checkStateLock) {
            val current = _state.value
            val available = _availableUpdate.value
            when {
                current is UpdateState.Idle && available != null -> {
                    _state.value = UpdateState.Available(available)
                    null
                }
                current is UpdateState.Error && !current.isDownloadError && available != null -> {
                    _state.value = UpdateState.Available(available)
                    null
                }
                current is UpdateState.ReadyToInstall -> current
                else -> null
            }.also {
                _promptVisible.value = true
            }
        }
        if (readyToVerify != null) {
            scope.launch(Dispatchers.IO) {
                if (!readyToVerify.apkFile.isFile || readyToVerify.apkFile.length() <= 0L) {
                    synchronized(checkStateLock) {
                        if (_state.value == readyToVerify) {
                            _state.value = UpdateState.Available(readyToVerify.info)
                        }
                    }
                }
            }
        }
    }

    fun dismissPrompt() {
        _promptVisible.value = false
    }

    fun skipVersion(version: String) {
        _promptVisible.value = false
        scope.launch(Dispatchers.IO) {
            settings.setSkippedUpdateVersion(version)
        }
    }

    fun setInterval(interval: UpdateCheckInterval) {
        scope.launch(Dispatchers.IO) {
            settings.setUpdateCheckInterval(interval)
        }
    }

    private suspend fun fetchLatestRelease(languageTag: String): ReleaseUpdateInfo {
        val primary = runCatching {
            val body = httpGetText(manifestUrl)
            manifestParser(body, languageTag)
                ?: throw IOException("Malformed latest.json")
        }
        primary.getOrNull()?.let { return it }
        if (primary.exceptionOrNull() is CancellationException) throw primary.exceptionOrNull()!!
        Log.w(TAG, "Primary manifest fetch failed, falling back to GitHub Releases API: ${primary.exceptionOrNull()?.message}")

        val fallbackBody = httpGetText(fallbackReleaseUrl, accept = "application/vnd.github+json")
        return githubParser(fallbackBody, languageTag)
            ?: throw IOException("No valid APK release found in fallback response")
    }

    private suspend fun httpGetText(url: String, accept: String = "application/json"): String =
        executeWithValidatedRedirects(
            client = metadataClient,
            initialUrl = url,
            accept = accept,
            downloadGen = null,
        ) { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code} for $url")
            }
            response.body.string()
        }

    /**
     * 手动跟随最多 [MAX_REDIRECTS] 跳 HTTP 重定向，在建立任何 DNS/TCP/TLS 连接之前先验证目标 URL 白名单；
     * 将 [activeDownloadCall] 与协程取消钩子的生命周期覆盖至 [block] 完整读取响应体完毕，保证取消下载能立即中断阻塞读。
     */
    private suspend fun <T> executeWithValidatedRedirects(
        client: OkHttpClient,
        initialUrl: String,
        accept: String,
        downloadGen: Long?,
        block: suspend (Response) -> T,
    ): T {
        var currentUrl = initialUrl
        for (hop in 0..MAX_REDIRECTS) {
            currentCoroutineContext().ensureActive()
            if (!urlValidator(currentUrl)) {
                throw UntrustedRedirectException("Blocked untrusted URL: $currentUrl")
            }
            val request = Request.Builder()
                .url(currentUrl)
                .header("Accept", accept)
                .header("User-Agent", userAgent())
                .cacheControl(CacheControl.FORCE_NETWORK)
                .build()
            val call = client.newCall(request)
            if (downloadGen != null) {
                val stale = synchronized(checkStateLock) {
                    if (downloadGeneration.get() != downloadGen) {
                        true
                    } else {
                        activeDownloadCall = call
                        false
                    }
                }
                if (stale) throw CancellationException("Superseded download generation")
            }
            val cancelHook = currentCoroutineContext()[Job]?.invokeOnCompletion { call.cancel() }
            try {
                val response = call.execute()
                if (response.code in REDIRECT_CODES) {
                    val location = response.header("Location")
                    val resolved = location?.let { response.request.url.resolve(it)?.toString() }
                    response.close()
                    if (resolved.isNullOrBlank()) {
                        throw IOException("Redirect without Location header")
                    }
                    if (hop == MAX_REDIRECTS) {
                        throw IOException("Too many redirects")
                    }
                    currentUrl = resolved
                    continue
                }
                return response.use { block(it) }
            } finally {
                cancelHook?.dispose()
                if (downloadGen != null) {
                    synchronized(checkStateLock) {
                        if (activeDownloadCall === call) {
                            activeDownloadCall = null
                        }
                    }
                }
            }
        }
        throw IOException("Too many redirects")
    }

    private fun updatesDir(): File = File(cacheRootDir, UPDATES_DIR).apply { mkdirs() }

    private fun apkFileFor(dir: File, version: String): File =
        File(dir, "wardrobe-${UpdateUrlValidator.sanitizeVersionForFile(version)}.apk")

    private fun findVerifiedCachedApk(info: ReleaseUpdateInfo): File? {
        val expectedSha = info.sha256 ?: return null
        val file = apkFileFor(updatesDir(), info.version)
        if (!file.isFile || file.length() <= 0L) return null
        val valid = runCatching {
            // 先校验 SHA-256，绝不将未通过哈希校验的本地字节送入 ZipFile / PackageParser 解析
            computeFileSha256(file).equals(expectedSha, ignoreCase = true) &&
                isValidApkArchive(file) &&
                apkVerifier(file)
        }.getOrDefault(false)
        return if (valid) {
            file
        } else {
            runCatching { file.delete() }
            null
        }
    }

    private fun cleanupStaleApks(keepVersion: String?) {
        val dir = File(cacheRootDir, UPDATES_DIR)
        if (!dir.isDirectory) return
        val keepName = keepVersion?.let { "wardrobe-${UpdateUrlValidator.sanitizeVersionForFile(it)}.apk" }
        dir.listFiles().orEmpty().forEach { file ->
            if (!file.isFile) return@forEach
            if (file.name.endsWith(".part") && synchronized(checkStateLock) { isDownloadActive() }) {
                return@forEach
            }
            if (file.name != keepName) {
                runCatching { file.delete() }
            }
        }
    }

    private fun userAgent(): String = "Wardrobe-Android/${currentVersionProvider()}"

    private class UntrustedRedirectException(message: String) : IOException(message)

    companion object {
        private const val TAG = "AppUpdateManager"
        private const val UPDATES_DIR = "updates"
        private const val PROGRESS_EMIT_INTERVAL_MS = 80L
        private const val AUTO_RETRY_COOLDOWN_MS = 10L * 60_000L
        private const val MAX_APK_SIZE_BYTES = 500L * 1024L * 1024L
        private const val MAX_REDIRECTS = 5
        private val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
        private val APK_FILE_NAME_REGEX = Regex("""^wardrobe-(.+)\.apk$""")

        const val STATIC_MANIFEST_URL = "https://nix18.github.io/wardrobe-website/latest.json"
        const val GITHUB_RELEASES_FALLBACK_URL = "https://api.github.com/repos/nix18/wardrobe-website/releases/latest"

        fun canInstallPackages(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

        fun buildInstallIntent(context: Context, apkFile: File): Intent {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
            return Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        fun buildUnknownSourcesIntent(context: Context): Intent =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }

        /** 校验下载 APK 的 `packageName` 与签名证书 SHA-256 指纹与当前已安装应用严格一致，防止跨包名或不同签名仿冒安装。 */
        @Suppress("DEPRECATION")
        internal fun verifyApkPackageAndSignature(context: Context, apkFile: File): Boolean = runCatching {
            val pm = context.packageManager
            val installedInfo: PackageInfo = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> pm.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()),
                )
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> pm.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES,
                )
                else -> pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            }
            val installedDigests = installedInfo.signingCertificateDigests()
            if (installedDigests.isEmpty()) return@runCatching false

            val archiveFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // 同时传入 GET_SIGNATURES 规避 Android 9–13 上仅传 GET_SIGNING_CERTIFICATES 时 AOSP 返回 signingInfo == null 的缺陷
                PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
            } else {
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo: PackageInfo = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> pm.getPackageArchiveInfo(
                    apkFile.absolutePath,
                    PackageManager.PackageInfoFlags.of(archiveFlags.toLong()),
                )
                else -> pm.getPackageArchiveInfo(apkFile.absolutePath, archiveFlags)
            } ?: return@runCatching false

            if (archiveInfo.packageName != context.packageName) {
                Log.w(TAG, "APK packageName mismatch: expected=${context.packageName}, actual=${archiveInfo.packageName}")
                return@runCatching false
            }
            val archiveDigests = archiveInfo.signingCertificateDigests()
            archiveDigests.isNotEmpty() && archiveDigests == installedDigests
        }.getOrDefault(false)

        @Suppress("DEPRECATION")
        private fun PackageInfo.signingCertificateDigests(): Set<String> {
            val sigs: List<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val fromSigningInfo = signingInfo?.let { info ->
                    val arr = if (info.hasMultipleSigners()) info.apkContentsSigners else info.signingCertificateHistory
                    arr?.toList().orEmpty()
                }.orEmpty()
                fromSigningInfo.ifEmpty { signatures?.toList().orEmpty() }
            } else {
                signatures?.toList().orEmpty()
            }
            return sigs.map { sig ->
                MessageDigest.getInstance("SHA-256").digest(sig.toByteArray()).toSha256Hex()
            }.toSet()
        }

        internal fun extractVersionFromApkFileName(name: String): String? =
            APK_FILE_NAME_REGEX.matchEntire(name)?.groupValues?.getOrNull(1)
                ?.takeIf { AppVersionComparator.parse(it) != null }

        internal fun computeFileSha256(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(16 * 1024)
            file.inputStream().use { input ->
                while (true) {
                    val read = input.read(buf)
                    if (read < 0) break
                    digest.update(buf, 0, read)
                }
            }
            return digest.digest().toSha256Hex()
        }

        internal fun isZipMagic(bytes: ByteArray): Boolean =
            bytes.size >= 4 &&
                bytes[0] == 0x50.toByte() &&
                bytes[1] == 0x4B.toByte() &&
                bytes[2] == 0x03.toByte() &&
                bytes[3] == 0x04.toByte()

        internal fun isValidApkArchive(file: File): Boolean = runCatching {
            ZipFile(file).use { zip ->
                zip.getEntry("AndroidManifest.xml") != null
            }
        }.getOrDefault(false)

        private fun ByteArray.toSha256Hex(): String = joinToString("") { "%02x".format(it) }
    }
}
