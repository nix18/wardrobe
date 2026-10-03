package io.github.nix18.wardrobe.core.sync

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.w3c.dom.Element
import java.io.IOException
import java.net.URI
import java.net.URLDecoder
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * WebDAV 存储（坚果云、Nextcloud、群晖、AList 等）。
 *
 * @param baseUrl WebDAV 根地址，如 https://dav.jianguoyun.com/dav/
 * @param rootDir 同步数据所在子目录，如 wardrobe
 */
class WebDavStorage(
    baseUrl: String,
    rootDir: String,
    username: String,
    password: String,
    httpClient: OkHttpClient,
) : RemoteStorage {

    private val base: HttpUrl = (baseUrl.trim().let { if (it.endsWith("/")) it else "$it/" }).toHttpUrlOrNull()
        ?: throw SyncException("WebDAV 地址格式不正确：$baseUrl")
    private val rootSegments = RemotePaths.segments(rootDir)
    private val auth: String? = if (username.isNotEmpty()) Credentials.basic(username, password, Charsets.UTF_8) else null
    private val http = httpClient

    /** 构造资源地址；目录以 / 结尾 */
    internal fun url(path: String, directory: Boolean = false): HttpUrl {
        val builder = base.newBuilder()
        (rootSegments + RemotePaths.segments(path)).forEach { builder.addPathSegment(it) }
        if (directory) builder.addPathSegment("")
        return builder.build()
    }

    private fun request(url: HttpUrl): Request.Builder = Request.Builder().url(url).apply {
        auth?.let { header("Authorization", it) }
    }

    override suspend fun testConnection() {
        val response = execute(
            request(base).method("PROPFIND", PROPFIND_BODY.toRequestBody(XML)).header("Depth", "0").build(),
        )
        response.use {
            when {
                it.code == 401 -> throw SyncException("WebDAV 认证失败，请检查账号与（应用）密码")
                it.code == 404 -> throw SyncException("WebDAV 地址不存在：$base")
                !it.isSuccessful && it.code != 207 -> throw SyncException("WebDAV 连接失败：HTTP ${it.code}")
            }
        }
        ensureDir("")
    }

    override suspend fun list(dir: String): List<RemoteFile> {
        val dirUrl = url(dir, directory = true)
        val response = execute(
            request(dirUrl).method("PROPFIND", PROPFIND_BODY.toRequestBody(XML)).header("Depth", "1").build(),
        )
        val body = response.use {
            if (it.code == 404) return emptyList()
            if (it.code != 207 && !it.isSuccessful) throw SyncException("列目录失败 HTTP ${it.code}：$dir")
            it.body.string()
        }
        val requested = normalizePath(dirUrl.encodedPath)
        val rootPath = normalizePath(url("", directory = true).encodedPath)
        return parseMultiStatus(body).mapNotNull { entry ->
            val path = normalizePath(entry.href)
            if (path == requested) return@mapNotNull null
            val relative = path.removePrefix(rootPath).trim('/')
            RemoteFile(relative, entry.isCollection, entry.length, entry.lastModified, entry.etag)
        }
    }

    override suspend fun read(path: String): RemoteContent? {
        val response = execute(request(url(path)).get().build())
        return response.use {
            when {
                it.code == 404 -> null
                !it.isSuccessful -> throw SyncException("下载失败 HTTP ${it.code}：$path")
                else -> RemoteContent(it.body.bytes(), it.header("ETag"))
            }
        }
    }

    override suspend fun write(path: String, bytes: ByteArray, ifMatch: String?) {
        val builder = request(url(path)).put(bytes.toRequestBody(OCTET))
        ifMatch?.let { builder.header("If-Match", it) }
        execute(builder.build()).use {
            if (it.code == 412) throw RemoteConflictException("$path 已被其他设备修改")
            if (!it.isSuccessful) throw SyncException("上传失败 HTTP ${it.code}：$path")
        }
    }

    override suspend fun delete(path: String) {
        execute(request(url(path)).delete().build()).use {
            if (!it.isSuccessful && it.code != 404) throw SyncException("删除失败 HTTP ${it.code}：$path")
        }
    }

    override suspend fun ensureDir(dir: String) {
        val segments = rootSegments + RemotePaths.segments(dir)
        val builder = base.newBuilder()
        for (segment in segments) {
            builder.addPathSegment(segment)
            val dirUrl = builder.build().newBuilder().addPathSegment("").build()
            execute(request(dirUrl).method("MKCOL", null).build()).use {
                // 201 已创建；405 已存在；部分服务对已存在返回 409/301
                if (!it.isSuccessful && it.code !in setOf(405, 409, 301, 302)) {
                    throw SyncException("创建目录失败 HTTP ${it.code}：${dirUrl.encodedPath}")
                }
            }
        }
    }

    private suspend fun execute(request: Request): Response = try {
        http.newCall(request).await()
    } catch (e: IOException) {
        throw SyncException("网络错误：${e.message}", e)
    }

    internal data class DavEntry(
        val href: String,
        val isCollection: Boolean,
        val length: Long,
        val lastModified: Long?,
        val etag: String?,
    )

    internal companion object {
        private val XML = "application/xml; charset=utf-8".toMediaType()
        private val OCTET = "application/octet-stream".toMediaType()
        private const val DAV = "DAV:"

        const val PROPFIND_BODY = """<?xml version="1.0" encoding="utf-8"?>
<d:propfind xmlns:d="DAV:"><d:prop><d:resourcetype/><d:getcontentlength/><d:getlastmodified/><d:getetag/></d:prop></d:propfind>"""

        fun normalizePath(hrefOrPath: String): String {
            val path = if (hrefOrPath.startsWith("http://") || hrefOrPath.startsWith("https://")) {
                runCatching { URI(hrefOrPath).rawPath }.getOrDefault(hrefOrPath)
            } else {
                hrefOrPath
            }
            // 使用 String 字符集名的重载：Charset 重载在 Android API 33 以下不存在
            val decoded = runCatching { URLDecoder.decode(path.replace("+", "%2B"), "UTF-8") }.getOrDefault(path)
            return "/" + decoded.trim('/')
        }

        fun parseMultiStatus(xml: String): List<DavEntry> {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
                runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            }
            val doc = factory.newDocumentBuilder().parse(xml.byteInputStream())
            val responses = doc.getElementsByTagNameNS(DAV, "response")
            return (0 until responses.length).mapNotNull { i ->
                val response = responses.item(i) as Element
                val href = response.firstText("href") ?: return@mapNotNull null
                val isCollection = response.getElementsByTagNameNS(DAV, "collection").length > 0
                val length = response.firstText("getcontentlength")?.trim()?.toLongOrNull() ?: -1
                val modified = response.firstText("getlastmodified")?.let { parseDate(it) }
                DavEntry(href, isCollection, length, modified, response.firstText("getetag"))
            }
        }

        private fun Element.firstText(localName: String): String? {
            val nodes = getElementsByTagNameNS(DAV, localName)
            return if (nodes.length == 0) null else nodes.item(0).textContent
        }

        private fun parseDate(value: String): Long? = runCatching {
            ZonedDateTime.parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()
        }.getOrNull()
    }
}

internal suspend fun Call.await(): Response = suspendCancellableCoroutine { cont ->
    enqueue(object : Callback {
        override fun onResponse(call: Call, response: Response) {
            cont.resume(response) { _, value, _ -> value.close() }
        }

        override fun onFailure(call: Call, e: IOException) {
            if (!cont.isCancelled) cont.resumeWithException(e)
        }
    })
    cont.invokeOnCancellation { runCatching { cancel() } }
}
