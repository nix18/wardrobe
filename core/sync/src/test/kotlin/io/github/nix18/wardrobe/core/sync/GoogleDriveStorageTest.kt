package io.github.nix18.wardrobe.core.sync

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.MultipartReader
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GoogleDriveStorageTest {

    private lateinit var server: MockWebServer
    private lateinit var drive: FakeDrive
    private val http = OkHttpClient()

    @Before
    fun setUp() {
        server = MockWebServer()
        drive = FakeDrive()
        server.dispatcher = drive
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    /** 令牌提供者：模拟“当前令牌”，refresh 时换新 */
    private class Tokens(var current: String = "t1") : AccessTokenProvider {
        val refreshes = AtomicInteger()
        override suspend fun token(refresh: Boolean): String {
            if (refresh) {
                refreshes.incrementAndGet()
                current = "t" + (current.drop(1).toInt() + 1)
            }
            return current
        }
    }

    private fun storage(tokens: AccessTokenProvider = Tokens(), multipartLimit: Int = 4 * 1024 * 1024) =
        GoogleDriveStorage(tokens, "wardrobe", http, apiBase = server.url("/").toString().trimEnd('/'), multipartLimit = multipartLimit)

    /**
     * 内存中的云端硬盘 appDataFolder：实现本应用用到的接口子集
     * （about、按名称/全部列文件、下载、multipart/可续传上传、更新、删除），并校验令牌。
     */
    private class FakeDrive : Dispatcher() {
        data class File(val id: String, val name: String, var content: ByteArray, var version: Long, var modified: Long)

        val files = linkedMapOf<String, File>()
        var validToken = "t1"
        private var nextId = 1
        private val sessions = mutableMapOf<String, Pair<String?, String?>>() // session -> (fileId, name)

        override fun dispatch(request: RecordedRequest): MockResponse = synchronized(this) {
            if (request.headers["Authorization"] != "Bearer $validToken") return error(401, "authError")
            val url = request.url
            val path = url.encodedPath
            val body = request.body?.toByteArray() ?: ByteArray(0)
            when {
                path == "/drive/v3/about" -> json(
                    buildJsonObject {
                        put("user", buildJsonObject { put("emailAddress", "me@example.com"); put("displayName", "Me") })
                        put("storageQuota", buildJsonObject { put("limit", "1000"); put("usage", "10") })
                    }.toString(),
                )
                path == "/drive/v3/files" && request.method == "GET" -> {
                    check(url.queryParameter("spaces") == "appDataFolder")
                    val q = url.queryParameter("q").orEmpty()
                    val byName = Regex("name = '(.*)' and").find(q)?.groupValues?.get(1)?.replace("\\'", "'")
                    val matched = files.values.filter { byName == null || it.name == byName }.sortedByDescending { it.modified }
                    json(buildJsonObject { put("files", buildJsonArray { matched.forEach { add(it.toJson()) } }) }.toString())
                }
                path.startsWith("/drive/v3/files/") && request.method == "GET" -> {
                    val file = files[path.substringAfterLast('/')] ?: return error(404, "notFound")
                    MockResponse.Builder().code(200).body(Buffer().write(file.content)).build()
                }
                path.startsWith("/drive/v3/files/") && request.method == "DELETE" -> {
                    files.remove(path.substringAfterLast('/')) ?: return error(404, "notFound")
                    MockResponse.Builder().code(204).build()
                }
                path == "/upload/drive/v3/files" && url.queryParameter("uploadType") == "multipart" -> {
                    val boundary = request.headers["Content-Type"]!!.substringAfter("boundary=")
                    val reader = MultipartReader(Buffer().write(body), boundary)
                    val metadata = Json.parseToJsonElement(reader.nextPart()!!.body.readUtf8()).jsonObject
                    assertEquals("appDataFolder", metadata["parents"]!!.jsonArray[0].jsonPrimitive.content)
                    val content = reader.nextPart()!!.body.readByteArray()
                    json(create(metadata["name"]!!.jsonPrimitive.content, content).toJson().toString())
                }
                url.queryParameter("uploadType") == "resumable" -> {
                    val session = "s${sessions.size + 1}"
                    val fileId = path.removePrefix("/upload/drive/v3/files").removePrefix("/").ifEmpty { null }
                    val name = if (fileId == null) Json.parseToJsonElement(body.decodeToString()).jsonObject["name"]!!.jsonPrimitive.content else null
                    sessions[session] = fileId to name
                    MockResponse.Builder().code(200).setHeader("Location", "${url.scheme}://${url.host}:${url.port}/upload/session/$session").build()
                }
                path.startsWith("/upload/session/") && request.method == "PUT" -> {
                    val (fileId, name) = sessions.remove(path.substringAfterLast('/'))!!
                    val file = if (fileId != null) update(fileId, body) else create(name!!, body)
                    json(file.toJson().toString())
                }
                path.startsWith("/upload/drive/v3/files/") && request.method == "PATCH" -> {
                    json(update(path.substringAfterLast('/'), body).toJson().toString())
                }
                else -> error(400, "unexpected ${request.method} $path")
            }
        }

        private fun create(name: String, content: ByteArray): File {
            val file = File("id${nextId++}", name, content, 1, System.nanoTime())
            files[file.id] = file
            return file
        }

        private fun update(id: String, content: ByteArray): File {
            val file = files.getValue(id)
            file.content = content
            file.version++
            file.modified = System.nanoTime()
            return file
        }

        private fun File.toJson() = buildJsonObject {
            put("id", id)
            put("name", name)
            put("size", content.size.toString())
            put("version", version.toString())
            put("modifiedTime", Instant.ofEpochMilli(modified / 1_000_000).toString())
        }

        private fun json(text: String) = MockResponse.Builder().code(200).setHeader("Content-Type", "application/json").body(text).build()

        private fun error(code: Int, reason: String) = MockResponse.Builder().code(code)
            .body("""{"error":{"code":$code,"message":"$reason","errors":[{"reason":"$reason"}]}}""").build()
    }

    @Test
    fun writeReadListAndDelete() = runTest {
        val s = storage()
        s.ensureDir("blobs")
        s.write("snapshot.json", "{}".toByteArray())
        s.write("blobs/a.jpg", byteArrayOf(1, 2, 3))
        s.write("blobs/b.jpg", byteArrayOf(4))
        assertEquals(setOf("wardrobe/snapshot.json", "wardrobe/blobs/a.jpg", "wardrobe/blobs/b.jpg"), drive.files.values.map { it.name }.toSet())

        assertEquals(setOf("blobs/a.jpg", "blobs/b.jpg"), s.list("blobs").map { it.path }.toSet())
        assertEquals(setOf("snapshot.json"), s.list("").map { it.path }.toSet())
        assertContentEquals(byteArrayOf(1, 2, 3), s.read("blobs/a.jpg")!!.bytes)
        assertNull(s.read("blobs/missing.jpg"))

        // 覆盖写入只更新内容，不新建文件
        s.write("blobs/a.jpg", byteArrayOf(9))
        assertEquals(3, drive.files.size)
        assertContentEquals(byteArrayOf(9), storage().read("blobs/a.jpg")!!.bytes)

        s.delete("blobs/b.jpg")
        assertEquals(setOf("blobs/a.jpg"), storage().list("blobs").map { it.path }.toSet())
    }

    @Test
    fun versionIsUsedForOptimisticLocking() = runTest {
        val s = storage()
        s.write("snapshot.json", "v1".toByteArray())
        val read = s.read("snapshot.json")!!
        assertEquals("1", read.etag)

        // 另一台设备先写入
        storage().write("snapshot.json", "other".toByteArray(), ifMatch = "1")
        assertFailsWith<RemoteConflictException> { s.write("snapshot.json", "mine".toByteArray(), ifMatch = read.etag) }
        assertEquals("other", storage().read("snapshot.json")!!.bytes.decodeToString())
    }

    @Test
    fun expiredTokenIsRefreshedOnce() = runTest {
        val tokens = Tokens("t1")
        storage(tokens).write("snapshot.json", "x".toByteArray())
        drive.validToken = "t2"
        assertEquals("x", storage(tokens).read("snapshot.json")!!.bytes.decodeToString())
        assertEquals(1, tokens.refreshes.get())

        drive.validToken = "nobody"
        val e = assertFailsWith<SyncException> { storage(tokens).read("snapshot.json") }
        assertTrue(e.message!!.contains("重新登录"))
    }

    @Test
    fun largeFilesUseResumableUpload() = runTest {
        val s = storage(multipartLimit = 8)
        s.write("snapshot.json", ByteArray(20) { it.toByte() })
        s.write("snapshot.json", ByteArray(30) { 7 })
        val file = drive.files.values.single()
        assertEquals(30, file.content.size)
        assertEquals(2L, file.version)
    }

    @Test
    fun aboutReturnsAccount() = runTest {
        val account = storage().about()
        assertEquals("me@example.com", account.email)
        assertEquals(1000L, account.limitBytes)
    }

    /** 两台设备通过云端硬盘同步：记录与图片双向补齐 */
    @Test
    fun syncEngineConvergesThroughDrive() = runTest {
        val phone = Device().apply { put("g1", 10, image = "g1.jpg"); blobs["g1.jpg"] = byteArrayOf(1) }
        val tablet = Device().apply { put("g2", 20, image = "g2.jpg"); blobs["g2.jpg"] = byteArrayOf(2) }
        SyncEngine(storage(), phone, "phone", clock = { 1000 }).sync()
        SyncEngine(storage(), tablet, "tablet", clock = { 1000 }).sync()
        val last = SyncEngine(storage(), phone, "phone", clock = { 1000 }).sync()
        assertEquals(1, last.pulledRecords)
        assertEquals(phone.records.keys, tablet.records.keys)
        assertEquals(setOf("g1.jpg", "g2.jpg"), phone.blobs.keys)
        assertEquals(setOf("g1.jpg", "g2.jpg"), tablet.blobs.keys)
    }

    private class Device : SyncLocalSource {
        val records = linkedMapOf<String, SyncRecord>()
        val blobs = linkedMapOf<String, ByteArray>()

        fun put(id: String, updatedAt: Long, image: String) {
            val r = SyncRecord("garment", id, updatedAt, null, buildJsonObject { put("image", image) })
            records[r.key] = r
        }

        override suspend fun exportRecords() = records.values.toList()
        override suspend fun applyRecords(records: List<SyncRecord>) = records.forEach { this.records[it.key] = it }
        override suspend fun localBlobNames() = blobs.keys.toSet()
        override fun referencedBlobNames(records: List<SyncRecord>) =
            records.mapNotNull { (it.payload.jsonObject["image"] as? JsonPrimitive)?.content }.toSet()
        override suspend fun readBlob(name: String) = blobs[name]
        override suspend fun writeBlob(name: String, bytes: ByteArray) { blobs[name] = bytes }
    }
}
