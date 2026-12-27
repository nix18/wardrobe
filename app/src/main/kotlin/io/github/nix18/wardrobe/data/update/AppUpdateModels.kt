package io.github.nix18.wardrobe.data.update

import io.github.nix18.wardrobe.data.AppJson
import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import java.io.File
import java.util.Locale
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** 语义化版本号（支持可选的 `-rN` 修订号，自动忽略 `-debug` / `-preview` 构建后缀）。 */
data class ParsedAppVersion(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val revision: Int = 0,
) : Comparable<ParsedAppVersion> {
    override fun compareTo(other: ParsedAppVersion): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        return revision.compareTo(other.revision)
    }
}

object AppVersionComparator {
    private val VERSION_REGEX = Regex("""^[vV]?(\d+)(?:\.(\d+))?(?:\.(\d+))?(?:-r(\d+))?(?:-[A-Za-z0-9._-]+)?$""")

    fun normalize(raw: String): String = raw.trim().removePrefix("v").removePrefix("V")

    fun parse(raw: String): ParsedAppVersion? {
        val trimmed = raw.trim()
        val match = VERSION_REGEX.matchEntire(trimmed) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0
        val patch = match.groupValues[3].takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0
        val revision = match.groupValues[4].takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0
        return ParsedAppVersion(major, minor, patch, revision)
    }

    /** 仅当远端版本严格高于本机版本时返回 true；任一版本格式非法时安全返回 false。 */
    fun isNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remote = parse(remoteVersion) ?: return false
        val current = parse(currentVersion) ?: return false
        return remote > current
    }

    /** 检查是否已达到自动检查时间间隔。 */
    fun isCheckDue(interval: UpdateCheckInterval, lastCheckAtMs: Long, nowMs: Long): Boolean {
        if (interval == UpdateCheckInterval.OFF || interval.intervalMs <= 0L) return false
        if (lastCheckAtMs <= 0L) return true
        return (nowMs - lastCheckAtMs) >= interval.intervalMs
    }
}

/** 远端可用新版本的元数据。 */
data class ReleaseUpdateInfo(
    val version: String,
    val date: String,
    val sizeBytes: Long,
    val sha256: String?,
    val apkUrl: String,
    val releasePageUrl: String,
    val summary: String,
    val notes: String,
    val localizedSummaries: Map<String, String> = emptyMap(),
    val localizedNotes: Map<String, String> = emptyMap(),
) {
    fun summaryFor(languageTag: String): String =
        UpdateManifestParser.pickLocalized(localizedSummaries, languageTag).ifBlank { summary }

    fun notesFor(languageTag: String): String =
        UpdateManifestParser.pickLocalized(localizedNotes, languageTag)
            .ifBlank { UpdateManifestParser.pickLocalized(localizedSummaries, languageTag) }
            .ifBlank { notes }
            .ifBlank { summary }
}

/** 更新失败类型（在界面层按当前应用语言实时解析文案，兼容 Android 8–12 应用内语言切换）。 */
enum class UpdateErrorReason {
    NETWORK,
    DOWNLOAD,
    CHECKSUM,
    UNTRUSTED_URL,
}

/** 应用内更新流程的状态机。 */
sealed interface UpdateState {
    data object Idle : UpdateState
    data class Checking(val manual: Boolean) : UpdateState
    data class UpToDate(val checkedAt: Long, val currentVersion: String) : UpdateState
    data class Available(val info: ReleaseUpdateInfo) : UpdateState
    data class Downloading(
        val info: ReleaseUpdateInfo,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : UpdateState {
        val fraction: Float?
            get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else null
    }
    data class Verifying(val info: ReleaseUpdateInfo) : UpdateState
    data class ReadyToInstall(val info: ReleaseUpdateInfo, val apkFile: File) : UpdateState
    data class Error(
        val reason: UpdateErrorReason,
        val info: ReleaseUpdateInfo? = null,
        val isDownloadError: Boolean = false,
    ) : UpdateState
}

/** 更新链接与校验和白名单校验，防止跳出受信任的官方发布域名与仓库路径。 */
object UpdateUrlValidator {
    val ALLOWED_CDN_HOSTS: Set<String> = setOf(
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com",
    )

    val ALLOWED_HOSTS: Set<String> = setOf(
        "nix18.github.io",
        "github.com",
        "api.github.com",
    ) + ALLOWED_CDN_HOSTS

    private val SHA256_REGEX = Regex("""^[0-9a-fA-F]{64}$""")

    fun isAllowedUrl(url: String): Boolean {
        val parsed = url.trim().toHttpUrlOrNull() ?: return false
        if (!parsed.isHttps) return false
        if (parsed.username.isNotEmpty() || parsed.password.isNotEmpty()) return false
        val host = parsed.host.lowercase(Locale.ROOT)
        val path = parsed.encodedPath
        return when (host) {
            "nix18.github.io" -> path == "/wardrobe-website" || path.startsWith("/wardrobe-website/")
            "github.com" -> path.startsWith("/nix18/wardrobe-website/")
            "api.github.com" -> path.startsWith("/repos/nix18/wardrobe-website/")
            in ALLOWED_CDN_HOSTS -> true
            else -> false
        }
    }

    fun normalizeSha256(raw: String?): String? {
        val candidate = raw?.trim()?.removePrefix("sha256:")?.removePrefix("SHA256:")?.trim() ?: return null
        return candidate.lowercase(Locale.ROOT).takeIf { SHA256_REGEX.matches(it) }
    }

    fun sanitizeVersionForFile(version: String): String =
        normalize(version).replace(Regex("""[^A-Za-z0-9._-]"""), "_").ifBlank { "latest" }

    private fun normalize(version: String): String = AppVersionComparator.normalize(version)
}

@Serializable
internal data class LatestManifestPayload(
    val version: String,
    val date: String = "",
    val size: Long = 0L,
    val sha256: String? = null,
    val apkUrl: String,
    val releaseUrl: String = "",
    val summaries: Map<String, String> = emptyMap(),
    val notes: Map<String, String> = emptyMap(),
)

@Serializable
internal data class GitHubReleasePayload(
    @SerialName("tag_name") val tagName: String = "",
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    @SerialName("published_at") val publishedAt: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val body: String = "",
    val assets: List<GitHubReleaseAssetPayload> = emptyList(),
)

@Serializable
internal data class GitHubReleaseAssetPayload(
    val name: String = "",
    val size: Long = 0L,
    val digest: String? = null,
    @SerialName("browser_download_url") val downloadUrl: String = "",
)

/** 解析官方静态 `latest.json` 与 GitHub Releases API 兜底响应。 */
object UpdateManifestParser {
    private val BODY_SHA256_REGEX = Regex("""(?i)sha-?256[^0-9a-fA-F]{0,16}([0-9a-fA-F]{64})""")

    fun parseStaticManifest(rawJson: String, languageTag: String): ReleaseUpdateInfo? {
        val payload = runCatching { AppJson.decodeFromString(LatestManifestPayload.serializer(), rawJson) }.getOrNull()
            ?: return null
        val version = AppVersionComparator.normalize(payload.version)
        if (AppVersionComparator.parse(version) == null) return null
        if (!UpdateUrlValidator.isAllowedUrl(payload.apkUrl)) return null
        val normalizedSha = if (payload.sha256.isNullOrBlank()) {
            null
        } else {
            // 非空但格式非法的 sha256 拒绝解析（fail-closed），避免静默跳过完整性校验
            UpdateUrlValidator.normalizeSha256(payload.sha256) ?: return null
        }
        val releasePage = payload.releaseUrl.takeIf { UpdateUrlValidator.isAllowedUrl(it) }
            ?: "https://github.com/nix18/wardrobe-website/releases/tag/v$version"
        val localizedSummaries = payload.summaries.mapValues { it.value.trim() }.filterValues { it.isNotEmpty() }
        val localizedNotes = payload.notes.mapValues { it.value.trim() }.filterValues { it.isNotEmpty() }
        val summary = pickLocalized(localizedSummaries, languageTag)
        val notes = pickLocalized(localizedNotes, languageTag).ifBlank { summary }
        return ReleaseUpdateInfo(
            version = version,
            date = payload.date.trim(),
            sizeBytes = payload.size.coerceAtLeast(0L),
            sha256 = normalizedSha,
            apkUrl = payload.apkUrl.trim(),
            releasePageUrl = releasePage,
            summary = summary,
            notes = notes,
            localizedSummaries = localizedSummaries,
            localizedNotes = localizedNotes,
        )
    }

    fun parseGitHubRelease(rawJson: String, languageTag: String): ReleaseUpdateInfo? {
        val payload = runCatching { AppJson.decodeFromString(GitHubReleasePayload.serializer(), rawJson) }.getOrNull()
            ?: return null
        if (payload.draft || payload.prerelease) return null
        val version = AppVersionComparator.normalize(payload.tagName)
        if (AppVersionComparator.parse(version) == null) return null
        val apkAssets = payload.assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
        val asset = apkAssets.firstOrNull { it.name.contains("wardrobe", ignoreCase = true) }
            ?: apkAssets.firstOrNull()
            ?: return null
        if (!UpdateUrlValidator.isAllowedUrl(asset.downloadUrl)) return null
        val releasePage = payload.htmlUrl.takeIf { UpdateUrlValidator.isAllowedUrl(it) }
            ?: "https://github.com/nix18/wardrobe-website/releases/tag/v$version"
        val bodySha = BODY_SHA256_REGEX.find(payload.body)?.groupValues?.getOrNull(1)
        val sha256 = UpdateUrlValidator.normalizeSha256(asset.digest) ?: UpdateUrlValidator.normalizeSha256(bodySha)
        val cleanedBody = payload.body.trim()
        val firstLine = cleanedBody.lineSequence()
            .map { it.trim().trimStart('#', '-', '*', '•').trim() }
            .firstOrNull { it.isNotBlank() && !it.startsWith("SHA", ignoreCase = true) }
            .orEmpty()
        return ReleaseUpdateInfo(
            version = version,
            date = payload.publishedAt.take(10),
            sizeBytes = asset.size.coerceAtLeast(0L),
            sha256 = sha256,
            apkUrl = asset.downloadUrl.trim(),
            releasePageUrl = releasePage,
            summary = firstLine,
            notes = cleanedBody.ifBlank { firstLine },
        )
    }

    internal fun pickLocalized(map: Map<String, String>, languageTag: String): String {
        if (map.isEmpty()) return ""
        val key = localeKeyOf(languageTag)
        val candidates = buildList {
            add(key)
            if (key == "zh-hant") add("zh")
            add("en")
            add("zh")
        }
        for (candidate in candidates) {
            val found = map.entries.firstOrNull { it.key.equals(candidate, ignoreCase = true) }?.value?.trim()
            if (!found.isNullOrEmpty()) return found
        }
        return map.values.firstOrNull { it.isNotBlank() }?.trim().orEmpty()
    }

    internal fun localeKeyOf(languageTag: String): String {
        val tag = languageTag.trim().lowercase(Locale.ROOT).replace('_', '-')
        return when {
            tag.startsWith("zh-hant") || tag.startsWith("zh-tw") || tag.startsWith("zh-hk") || tag.startsWith("zh-mo") -> "zh-hant"
            tag.startsWith("zh") -> "zh"
            tag.startsWith("ja") -> "ja"
            tag.startsWith("fr") -> "fr"
            tag.startsWith("de") -> "de"
            tag.startsWith("es") -> "es"
            tag.startsWith("pt") -> "pt"
            else -> "en"
        }
    }
}
