package io.github.nix18.wardrobe.core.sync

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

/** 提供 Google 访问令牌（应用层用 Google 授权 API 实现）；[refresh] 为 true 时丢弃缓存的令牌重新获取 */
fun interface AccessTokenProvider {
    suspend fun token(refresh: Boolean): String
}

/** Google 账号与云端硬盘空间 */
data class DriveAccount(val email: String, val displayName: String, val usageBytes: Long?, val limitBytes: Long?)

/**
 * Google 云端硬盘存储：数据放在应用专属的隐藏文件夹 appDataFolder（只有本应用能访问，不占用户的文件列表），
 * 只需要 drive.appdata 权限。
 *
 * 云端硬盘按文件 id 而不是路径寻址：这里把相对路径（加上 [rootDir] 前缀）直接作为文件名，
 * 例如 `wardrobe/blobs/abc.jpg`，目录只是名称前缀，[ensureDir] 不需要做任何事。
 * 乐观锁用文件的 version（每次修改递增）实现：写入前比较 version，不一致说明已被其他设备改写。
 *
 * @param apiBase 便于测试替换的 API 根地址
 * @param multipartLimit 超过该大小改用可续传上传（简单上传上限 5MB）
 */
class GoogleDriveStorage(
    private val tokens: AccessTokenProvider,
    rootDir: String,
    httpClient: OkHttpClient,
    private val apiBase: String = "https://www.googleapis.com",
    private val multipartLimit: Int = 4 * 1024 * 1024,
) : RemoteStorage {

    private val http = httpClient
    private val prefix = RemotePaths.segments(rootDir).joinToString("/").let { if (it.isEmpty()) "" else "$it/" }

    /** 文件名 → 文件信息；list 时整体刷新，读写时增量更新，减少按名称查询的次数 */
    private val cache = ConcurrentHashMap<String, DriveFile>()

    private data class DriveFile(val id: String, val name: String, val size: Long, val version: String?, val modified: Long?)

    override suspend fun testConnection() {
        about()
    }

    suspend fun about(): DriveAccount = withContext(Dispatchers.IO) {
        val url = "$apiBase/drive/v3/about".toHttpUrl().newBuilder()
            .addQueryParameter("fields", "user(emailAddress,displayName),storageQuota(limit,usage)")
            .build()
        val root = json(call { get(url, it) })
        val user = root["user"] as? JsonObject
        val quota = root["storageQuota"] as? JsonObject
        DriveAccount(
            email = user?.string("emailAddress").orEmpty(),
            displayName = user?.string("displayName").orEmpty(),
            usageBytes = quota?.string("usage")?.toLongOrNull(),
            limitBytes = quota?.string("limit")?.toLongOrNull(),
        )
    }

    override suspend fun list(dir: String): List<RemoteFile> = withContext(Dispatchers.IO) {
        val all = listAll()
        cache.clear()
        all.forEach { file -> cache.merge(file.name, file) { a, b -> if ((b.modified ?: 0) > (a.modified ?: 0)) b else a } }
        val dirPrefix = prefix + RemotePaths.join(dir).let { if (it.isEmpty()) "" else "$it/" }
        cache.values
            .filter { it.name.startsWith(dirPrefix) && '/' !in it.name.removePrefix(dirPrefix) }
            .map { RemoteFile(it.name.removePrefix(prefix), isDirectory = false, size = it.size, lastModified = it.modified, etag = it.version) }
    }

    override suspend fun read(path: String): RemoteContent? = withContext(Dispatchers.IO) {
        val file = find(prefix + RemotePaths.join(path)) ?: return@withContext null
        val url = "$apiBase/drive/v3/files/${file.id}".toHttpUrl().newBuilder().addQueryParameter("alt", "media").build()
        call { get(url, it) }.use { response ->
            if (response.code == 404) {
                cache.remove(file.name)
                return@withContext null
            }
            ensureSuccess(response)
            RemoteContent(response.body.bytes(), file.version)
        }
    }

    override suspend fun write(path: String, bytes: ByteArray, ifMatch: String?) {
        withContext(Dispatchers.IO) {
            val name = prefix + RemotePaths.join(path)
            val existing = find(name, fresh = ifMatch != null)
            if (ifMatch != null && existing?.version != ifMatch) {
                throw RemoteConflictException("$path 已被其他设备修改")
            }
            cache[name] = if (existing == null) create(name, bytes) else update(existing.id, bytes)
        }
    }

    override suspend fun delete(path: String) {
        withContext(Dispatchers.IO) {
            val name = prefix + RemotePaths.join(path)
            val file = find(name) ?: return@withContext
            call { Request.Builder().url("$apiBase/drive/v3/files/${file.id}").delete().auth(it).build() }.use { response ->
                if (response.code != 404) ensureSuccess(response)
            }
            cache.remove(name)
        }
    }

    /** 云端硬盘没有真正的目录层级（路径只是文件名前缀），无需创建 */
    override suspend fun ensureDir(dir: String) = Unit

    // ------------------------------------------------------------------ 内部实现

    private suspend fun listAll(): List<DriveFile> {
        val files = mutableListOf<DriveFile>()
        var pageToken: String? = null
        do {
            val url = filesUrl().newBuilder()
                .addQueryParameter("q", "trashed = false")
                .addQueryParameter("pageSize", "1000")
                .addQueryParameter("fields", "nextPageToken,files($FILE_FIELDS)")
                .apply { pageToken?.let { addQueryParameter("pageToken", it) } }
                .build()
            val root = json(call { get(url, it) })
            (root["files"] as? JsonArray).orEmpty().mapNotNullTo(files) { (it as? JsonObject)?.toDriveFile() }
            pageToken = root.string("nextPageToken")
        } while (pageToken != null)
        return files
    }

    /** 按文件名查找（同名多个时取最近修改的）；[fresh] 为 true 时不使用缓存，保证拿到最新 version */
    private suspend fun find(name: String, fresh: Boolean = false): DriveFile? {
        if (!fresh) cache[name]?.let { return it }
        val url = filesUrl().newBuilder()
            .addQueryParameter("q", "name = '${escape(name)}' and trashed = false")
            .addQueryParameter("orderBy", "modifiedTime desc")
            .addQueryParameter("pageSize", "10")
            .addQueryParameter("fields", "files($FILE_FIELDS)")
            .build()
        val root = json(call { get(url, it) })
        val file = (root["files"] as? JsonArray)?.firstNotNullOfOrNull { (it as? JsonObject)?.toDriveFile() }
        if (file != null) cache[name] = file else cache.remove(name)
        return file
    }

    private suspend fun create(name: String, bytes: ByteArray): DriveFile {
        val metadata = buildJsonObject {
            put("name", name)
            putJsonArray("parents") { add(APP_DATA) }
        }
        if (bytes.size > multipartLimit) {
            return resumable(Request.Builder().url(uploadUrl("files", "resumable")).method("POST", metadata.toJsonBody()), bytes)
        }
        val body = MultipartBody.Builder().setType(MULTIPART_RELATED)
            .addPart(metadata.toJsonBody())
            .addPart(bytes.toRequestBody(OCTET_STREAM))
            .build()
        return json(call { Request.Builder().url(uploadUrl("files", "multipart")).post(body).auth(it).build() }).toDriveFileOrThrow()
    }

    private suspend fun update(id: String, bytes: ByteArray): DriveFile {
        if (bytes.size > multipartLimit) {
            return resumable(Request.Builder().url(uploadUrl("files/$id", "resumable")).method("PATCH", "{}".toRequestBody(JSON_TYPE)), bytes)
        }
        return json(
            call { Request.Builder().url(uploadUrl("files/$id", "media")).patch(bytes.toRequestBody(OCTET_STREAM)).auth(it).build() },
        ).toDriveFileOrThrow()
    }

    /** 可续传上传：先发起会话拿到上传地址，再一次性上传内容 */
    private suspend fun resumable(start: Request.Builder, bytes: ByteArray): DriveFile {
        val location = call {
            start.header("X-Upload-Content-Type", OCTET_STREAM.toString())
                .header("X-Upload-Content-Length", bytes.size.toString())
                .auth(it)
                .build()
        }.use { response ->
            ensureSuccess(response)
            response.header("Location") ?: throw SyncException("云端硬盘没有返回上传地址")
        }
        return json(call { Request.Builder().url(location).put(bytes.toRequestBody(OCTET_STREAM)).auth(it).build() }).toDriveFileOrThrow()
    }

    /** 发送请求；令牌过期（401）时刷新令牌重试一次 */
    private suspend fun call(build: (token: String) -> Request): Response {
        var response = execute(build(tokens.token(refresh = false)))
        if (response.code == 401) {
            response.close()
            response = execute(build(tokens.token(refresh = true)))
        }
        return response
    }

    private suspend fun execute(request: Request): Response = try {
        http.newCall(request).await()
    } catch (e: IOException) {
        throw SyncException("网络错误：${e.message}", e)
    }

    private fun get(url: HttpUrl, token: String): Request = Request.Builder().url(url).get().auth(token).build()

    private fun Request.Builder.auth(token: String): Request.Builder = header("Authorization", "Bearer $token")

    private fun filesUrl(): HttpUrl = "$apiBase/drive/v3/files".toHttpUrl().newBuilder()
        .addQueryParameter("spaces", APP_DATA)
        .build()

    private fun uploadUrl(path: String, type: String): HttpUrl = "$apiBase/upload/drive/v3/$path".toHttpUrl().newBuilder()
        .addQueryParameter("uploadType", type)
        .addQueryParameter("fields", FILE_FIELDS)
        .build()

    /** 读取 JSON 响应（非 2xx 时抛出可读的错误） */
    private fun json(response: Response): JsonObject = response.use {
        ensureSuccess(it)
        val text = it.body.string()
        runCatching { Json.parseToJsonElement(text).jsonObject }.getOrElse { e ->
            throw SyncException("云端硬盘返回了无法识别的内容：${text.take(200)}", e)
        }
    }

    private fun ensureSuccess(response: Response) {
        if (response.isSuccessful) return
        val text = runCatching { response.peekBody(64 * 1024).string() }.getOrDefault("")
        val error = runCatching { Json.parseToJsonElement(text).jsonObject["error"] as? JsonObject }.getOrNull()
        val reason = (error?.get("errors") as? JsonArray)?.firstNotNullOfOrNull { (it as? JsonObject)?.string("reason") }
        val message = when {
            response.code == 401 -> "Google 授权已失效，请在同步设置中重新登录"
            reason == "storageQuotaExceeded" -> "Google 云端硬盘空间已满"
            reason == "rateLimitExceeded" || reason == "userRateLimitExceeded" || response.code == 429 -> "请求过于频繁，请稍后再同步"
            response.code == 403 && reason == "accessNotConfigured" -> "Google Cloud 项目未启用 Drive API"
            else -> error?.string("message") ?: text.take(200)
        }
        throw SyncException("Google 云端硬盘请求失败（HTTP ${response.code}）：$message")
    }

    private fun JsonObject.toDriveFile(): DriveFile? {
        val id = string("id") ?: return null
        val name = string("name") ?: return null
        return DriveFile(
            id = id,
            name = name,
            size = string("size")?.toLongOrNull() ?: -1,
            version = string("version"),
            modified = string("modifiedTime")?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() },
        )
    }

    private fun JsonObject.toDriveFileOrThrow(): DriveFile = toDriveFile() ?: throw SyncException("云端硬盘返回的文件信息不完整")

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString || it.content != "null" }?.content

    private fun JsonElement.toJsonBody() = toString().toRequestBody(JSON_TYPE)

    private fun escape(name: String) = name.replace("\\", "\\\\").replace("'", "\\'")

    companion object {
        /** 只访问应用专属文件夹，不需要读取用户的其他文件 */
        const val SCOPE = "https://www.googleapis.com/auth/drive.appdata"

        /** 固定的文件名前缀：应用专属文件夹本来就只属于本应用，不让用户配置，保证各设备读写同一份数据 */
        const val ROOT_DIR = "wardrobe"
        private const val APP_DATA = "appDataFolder"
        private const val FILE_FIELDS = "id,name,size,version,modifiedTime"
        private val JSON_TYPE = "application/json; charset=UTF-8".toMediaType()
        private val OCTET_STREAM = "application/octet-stream".toMediaType()
        private val MULTIPART_RELATED = "multipart/related".toMediaType()
    }
}
