package io.github.nix18.wardrobe.data.update

import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateModelsTest {

    @Test
    fun `version comparator handles semver, revisions, prefixes and debug suffixes`() {
        assertTrue(AppVersionComparator.isNewer("2.1.2", "2.1.1"))
        assertTrue(AppVersionComparator.isNewer("v2.1.2", "2.1.1"))
        assertTrue(AppVersionComparator.isNewer("2.10.0", "2.2.9"))
        assertTrue(AppVersionComparator.isNewer("2.1.2-r2", "2.1.2"))
        assertTrue(AppVersionComparator.isNewer("2.1.2-r10", "2.1.2-r2"))
        assertTrue(AppVersionComparator.isNewer("2.1.2", "0.2.385-debug"))
        assertFalse(AppVersionComparator.isNewer("2.1.2", "2.1.2"))
        assertFalse(AppVersionComparator.isNewer("2.1.2", "2.1.2-debug"))
        assertFalse(AppVersionComparator.isNewer("2.1.1", "2.1.2"))
        assertFalse(AppVersionComparator.isNewer("not-a-version", "2.1.1"))
        assertFalse(AppVersionComparator.isNewer("2.1.2", "invalid"))
    }

    @Test
    fun `check due respects OFF and exact 12h, 24h, 3d, 7d cadences`() {
        val now = 1_800_000_000_000L
        assertFalse(AppVersionComparator.isCheckDue(UpdateCheckInterval.OFF, 0L, now))
        assertFalse(AppVersionComparator.isCheckDue(UpdateCheckInterval.OFF, now - 999_999_999L, now))

        val activeIntervals = listOf(
            UpdateCheckInterval.HOURS_12 to 12L * 3_600_000L,
            UpdateCheckInterval.HOURS_24 to 24L * 3_600_000L,
            UpdateCheckInterval.DAYS_3 to 3L * 24L * 3_600_000L,
            UpdateCheckInterval.DAYS_7 to 7L * 24L * 3_600_000L,
        )
        for ((interval, expectedMs) in activeIntervals) {
            assertEquals(expectedMs, interval.intervalMs)
            assertTrue("$interval should be due when never checked", AppVersionComparator.isCheckDue(interval, 0L, now))
            assertFalse(
                "$interval should not be due 1ms early",
                AppVersionComparator.isCheckDue(interval, now - expectedMs + 1L, now),
            )
            assertTrue(
                "$interval should be due at exact boundary",
                AppVersionComparator.isCheckDue(interval, now - expectedMs, now),
            )
        }
    }

    @Test
    fun `url validator strictly enforces HTTPS, official host allowlist, path prefixes, and rejects userinfo`() {
        assertTrue(UpdateUrlValidator.isAllowedUrl("https://nix18.github.io/wardrobe-website/latest.json"))
        assertTrue(UpdateUrlValidator.isAllowedUrl("https://github.com/nix18/wardrobe-website/releases/download/v2.1.2/wardrobe-2.1.2.apk"))
        assertTrue(UpdateUrlValidator.isAllowedUrl("https://api.github.com/repos/nix18/wardrobe-website/releases/latest"))
        assertTrue(UpdateUrlValidator.isAllowedUrl("https://objects.githubusercontent.com/github-production-release-asset/foo.apk"))
        assertTrue(UpdateUrlValidator.isAllowedUrl("https://release-assets.githubusercontent.com/foo.apk"))

        assertFalse(UpdateUrlValidator.isAllowedUrl("http://nix18.github.io/wardrobe-website/latest.json"))
        assertFalse(UpdateUrlValidator.isAllowedUrl("https://nix18.github.io/other-site/latest.json"))
        assertFalse(UpdateUrlValidator.isAllowedUrl("https://github.com/other/repo/releases/download/v1/x.apk"))
        assertFalse(UpdateUrlValidator.isAllowedUrl("https://api.github.com/repos/other/repo/releases/latest"))
        assertFalse(UpdateUrlValidator.isAllowedUrl("https://user:pass@github.com/nix18/wardrobe-website/releases/download/v2.1.2/wardrobe.apk"))
        assertFalse(UpdateUrlValidator.isAllowedUrl("https://evil.example.com/wardrobe.apk"))
        assertFalse(UpdateUrlValidator.isAllowedUrl("https://github.com.evil.example/wardrobe.apk"))
        assertFalse(UpdateUrlValidator.isAllowedUrl("javascript:alert(1)"))

        val syntheticHash = "a".repeat(64)
        assertEquals(syntheticHash, UpdateUrlValidator.normalizeSha256("sha256:$syntheticHash"))
        assertEquals(syntheticHash, UpdateUrlValidator.normalizeSha256("SHA256:${syntheticHash.uppercase()}"))
        assertNull(UpdateUrlValidator.normalizeSha256("short-hash"))
        assertNull(UpdateUrlValidator.normalizeSha256("g".repeat(64)))
    }

    @Test
    fun `static manifest parser resolves localized summaries and rejects untrusted URLs`() {
        val fakeSha = "b".repeat(64)
        val json = """
            {
              "version": "2.1.2",
              "date": "2026-12-28",
              "size": 44564480,
              "sha256": "$fakeSha",
              "apkUrl": "https://github.com/nix18/wardrobe-website/releases/download/v2.1.2/wardrobe-2.1.2.apk",
              "releaseUrl": "https://github.com/nix18/wardrobe-website/releases/tag/v2.1.2",
              "summaries": {
                "zh": "新增应用内自动更新与静止功耗优化",
                "zh-hant": "新增應用內自動更新與靜止功耗優化",
                "en": "In-app auto-updates and idle GPU optimization",
                "ja": "アプリ内自動更新と待機時GPU最適化"
              },
              "notes": {
                "zh": "## 更新亮点\n- 支持关闭 / 12h / 24h / 3d / 7d 频率",
                "en": "## Highlights\n- Configurable Off / 12h / 24h / 3d / 7d cadence"
              }
            }
        """.trimIndent()

        val zh = UpdateManifestParser.parseStaticManifest(json, "zh-CN")
        assertNotNull(zh)
        assertEquals("2.1.2", zh!!.version)
        assertEquals(44564480L, zh.sizeBytes)
        assertEquals(fakeSha, zh.sha256)
        assertEquals("新增应用内自动更新与静止功耗优化", zh.summary)
        assertTrue(zh.notes.contains("12h / 24h"))

        val zhHant = UpdateManifestParser.parseStaticManifest(json, "zh-TW")!!
        assertEquals("新增應用內自動更新與靜止功耗優化", zhHant.summary)

        val ja = UpdateManifestParser.parseStaticManifest(json, "ja-JP")!!
        assertEquals("アプリ内自動更新と待機時GPU最適化", ja.summary)

        // 同一 ReleaseUpdateInfo 实例在应用内切换语言后可实时按新语言解析摘要与更新亮点，无需等待下次网络检查
        assertEquals("In-app auto-updates and idle GPU optimization", zh.summaryFor("en-US"))
        assertEquals("アプリ内自動更新と待機時GPU最適化", zh.summaryFor("ja-JP"))
        assertTrue(zh.notesFor("en-US").contains("Configurable Off"))
        assertTrue(zh.notesFor("zh-CN").contains("12h / 24h"))

        val untrusted = json.replace("https://github.com", "https://malicious.invalid")
        assertNull(UpdateManifestParser.parseStaticManifest(untrusted, "zh-CN"))

        // 非空但格式错误的 sha256 必须 fail-closed 拒绝解析，绝不静默跳过校验
        val malformedSha = json.replace(fakeSha, "not-a-valid-sha256")
        assertNull(UpdateManifestParser.parseStaticManifest(malformedSha, "zh-CN"))
    }

    @Test
    fun `github release fallback parser selects wardrobe apk and ignores drafts or prereleases`() {
        val fakeSha = "c".repeat(64)
        val json = """
            {
              "tag_name": "v2.1.2",
              "draft": false,
              "prerelease": false,
              "published_at": "2026-12-28T01:00:00Z",
              "html_url": "https://github.com/nix18/wardrobe-website/releases/tag/v2.1.2",
              "body": "# v2.1.2\n- Added auto-update\nSHA-256: $fakeSha",
              "assets": [
                {
                  "name": "notes.txt",
                  "size": 120,
                  "browser_download_url": "https://github.com/nix18/wardrobe-website/releases/download/v2.1.2/notes.txt"
                },
                {
                  "name": "wardrobe-2.1.2.apk",
                  "size": 45000000,
                  "digest": "sha256:$fakeSha",
                  "browser_download_url": "https://github.com/nix18/wardrobe-website/releases/download/v2.1.2/wardrobe-2.1.2.apk"
                }
              ]
            }
        """.trimIndent()

        val parsed = UpdateManifestParser.parseGitHubRelease(json, "en-US")
        assertNotNull(parsed)
        assertEquals("2.1.2", parsed!!.version)
        assertEquals("2026-12-28", parsed.date)
        assertEquals(45000000L, parsed.sizeBytes)
        assertEquals(fakeSha, parsed.sha256)
        assertTrue(parsed.apkUrl.endsWith("wardrobe-2.1.2.apk"))

        val prerelease = json.replace("\"prerelease\": false", "\"prerelease\": true")
        assertNull(UpdateManifestParser.parseGitHubRelease(prerelease, "en-US"))

        val draft = json.replace("\"draft\": false", "\"draft\": true")
        assertNull(UpdateManifestParser.parseGitHubRelease(draft, "en-US"))
    }

    @Test
    fun `zip magic and sha256 helpers validate archive bytes accurately`() {
        assertTrue(AppUpdateManager.isZipMagic(byteArrayOf(0x50, 0x4B, 0x03, 0x04)))
        assertFalse(AppUpdateManager.isZipMagic(byteArrayOf(0x3C, 0x68, 0x74, 0x6D))) // "<htm"
        assertFalse(AppUpdateManager.isZipMagic(byteArrayOf(0x50, 0x4B)))

        val tmp = File.createTempFile("wardrobe-sha-test-", ".bin")
        try {
            tmp.writeBytes("wardrobe-update-check".toByteArray(Charsets.UTF_8))
            val digest = AppUpdateManager.computeFileSha256(tmp)
            assertEquals(64, digest.length)
            assertEquals(digest, AppUpdateManager.computeFileSha256(tmp))
        } finally {
            tmp.delete()
        }
    }
}
