package io.github.nix18.wardrobe.core.sync

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SyncTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun rec(id: String, updatedAt: Long, name: String = id, deletedAt: Long? = null, image: String? = null) = SyncRecord(
        type = "garment",
        id = id,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        payload = buildJsonObject {
            put("name", name)
            image?.let { put("image", it) }
        },
    )

    @Test
    fun merger_lastWriterWins_andDeletionWinsTies() {
        val local = listOf(rec("a", 10, "local-a"), rec("b", 5, "local-b"), rec("c", 7, "c", deletedAt = 7))
        val remote = listOf(rec("a", 8, "remote-a"), rec("b", 9, "remote-b"), rec("c", 7, "c"), rec("d", 1))
        val result = SnapshotMerger.merge(local, remote, now = 100)

        val merged = result.merged.associateBy { it.id }
        assertEquals("local-a", merged.getValue("a").payload.jsonObject["name"]!!.jsonPrimitive.content)
        assertEquals("remote-b", merged.getValue("b").payload.jsonObject["name"]!!.jsonPrimitive.content)
        assertEquals(7L, merged.getValue("c").deletedAt)
        assertEquals(setOf("b", "d"), result.toApplyLocally.map { it.id }.toSet())
        assertTrue(result.remoteNeedsUpdate)
    }

    @Test
    fun merger_dropsExpiredTombstones() {
        val day = 24L * 3600 * 1000
        val result = SnapshotMerger.merge(
            local = listOf(rec("x", 1, deletedAt = 1)),
            remote = listOf(rec("x", 1, deletedAt = 1)),
            now = 200 * day,
        )
        assertTrue(result.merged.isEmpty())
        assertTrue(result.remoteNeedsUpdate)
    }

    @Test
    fun merger_identicalSides_noUpdate() {
        val records = listOf(rec("a", 1), rec("b", 2))
        val result = SnapshotMerger.merge(records, records, now = 3)
        assertTrue(result.toApplyLocally.isEmpty())
        assertTrue(!result.remoteNeedsUpdate)
    }

    /** 内存中的“设备” */
    private class FakeDevice : SyncLocalSource {
        val records = linkedMapOf<String, SyncRecord>()
        val blobs = linkedMapOf<String, ByteArray>()

        fun put(r: SyncRecord) { records[r.key] = r }

        override suspend fun exportRecords() = records.values.toList()
        override suspend fun applyRecords(records: List<SyncRecord>) = records.forEach { put(it) }
        override suspend fun localBlobNames() = blobs.keys.toSet()
        override fun referencedBlobNames(records: List<SyncRecord>) = records
            .filter { it.deletedAt == null }
            .mapNotNull { (it.payload.jsonObject["image"] as? JsonPrimitive)?.content }
            .toSet()
        override suspend fun readBlob(name: String) = blobs[name]
        override suspend fun writeBlob(name: String, bytes: ByteArray) { blobs[name] = bytes }
    }

    @Test
    fun engine_twoDevicesConverge() = runTest {
        val remote = LocalDirectoryStorage(tmp.newFolder("remote"))
        val phone = FakeDevice().apply {
            put(rec("g1", 10, "phone-g1", image = "g1.jpg"))
            blobs["g1.jpg"] = byteArrayOf(1, 2, 3)
        }
        val tablet = FakeDevice().apply {
            put(rec("g2", 20, "tablet-g2", image = "g2.jpg"))
            blobs["g2.jpg"] = byteArrayOf(4, 5)
        }

        val r1 = SyncEngine(remote, phone, "phone", clock = { 1000 }).sync()
        assertTrue(r1.pushedSnapshot)
        assertEquals(1, r1.uploadedBlobs)

        val r2 = SyncEngine(remote, tablet, "tablet", clock = { 1000 }).sync()
        assertEquals(1, r2.pulledRecords)
        assertEquals(1, r2.downloadedBlobs)
        assertEquals(1, r2.uploadedBlobs)

        val r3 = SyncEngine(remote, phone, "phone", clock = { 1000 }).sync()
        assertEquals(1, r3.pulledRecords)
        assertTrue(!r3.pushedSnapshot, "两端一致后不应再上传快照")
        assertEquals(phone.records.keys, tablet.records.keys)
        assertEquals(setOf("g1.jpg", "g2.jpg"), phone.blobs.keys)

        // 平板删除 g1，手机同步后也应删除
        tablet.put(rec("g1", 30, "phone-g1", deletedAt = 30, image = "g1.jpg"))
        SyncEngine(remote, tablet, "tablet", clock = { 1000 }).sync()
        SyncEngine(remote, phone, "phone", clock = { 1000 }).sync()
        assertEquals(30L, phone.records["garment/g1"]!!.deletedAt)
    }

    @Test
    fun localStorage_optimisticLock() = runTest {
        val storage = LocalDirectoryStorage(tmp.newFolder("lock"))
        storage.write("snapshot.json", "v1".toByteArray())
        val etag = storage.read("snapshot.json")!!.etag
        storage.write("snapshot.json", "v2".toByteArray(), ifMatch = etag)
        assertFailsWith<RemoteConflictException> { storage.write("snapshot.json", "v3".toByteArray(), ifMatch = etag) }
    }

    @Test
    fun webDav_requestsAndParsing() = runTest {
        val server = MockWebServer()
        server.start()
        try {
            val storage = WebDavStorage(server.url("/dav").toString(), "wardrobe", "user", "pass", OkHttpClient())

            // MKCOL wardrobe/ (已存在) + wardrobe/blobs/
            server.enqueue(MockResponse.Builder().code(405).build())
            server.enqueue(MockResponse.Builder().code(201).build())
            storage.ensureDir("blobs")
            val mk1 = server.takeRequest()
            assertEquals("MKCOL", mk1.method)
            assertEquals("/dav/wardrobe/", mk1.url.encodedPath)
            assertTrue(mk1.headers["Authorization"]!!.startsWith("Basic "))
            assertEquals("/dav/wardrobe/blobs/", server.takeRequest().url.encodedPath)

            server.enqueue(
                MockResponse.Builder().code(207).body(
                    """<?xml version="1.0" encoding="utf-8"?>
                    <d:multistatus xmlns:d="DAV:">
                      <d:response><d:href>/dav/wardrobe/blobs/</d:href>
                        <d:propstat><d:prop><d:resourcetype><d:collection/></d:resourcetype></d:prop></d:propstat></d:response>
                      <d:response><d:href>/dav/wardrobe/blobs/a%20b.jpg</d:href>
                        <d:propstat><d:prop><d:resourcetype/><d:getcontentlength>12</d:getcontentlength>
                        <d:getlastmodified>Sat, 03 Oct 2026 04:00:00 GMT</d:getlastmodified><d:getetag>"e1"</d:getetag></d:prop></d:propstat></d:response>
                    </d:multistatus>""",
                ).build(),
            )
            val files = storage.list("blobs")
            assertEquals(1, files.size)
            assertEquals("blobs/a b.jpg", files[0].path)
            assertEquals("a b.jpg", files[0].name)
            assertEquals(12L, files[0].size)
            assertEquals("\"e1\"", files[0].etag)
            val propfind = server.takeRequest()
            assertEquals("PROPFIND", propfind.method)
            assertEquals("1", propfind.headers["Depth"])

            server.enqueue(MockResponse.Builder().code(404).build())
            assertNull(storage.read("snapshot.json"))
            server.takeRequest()

            server.enqueue(MockResponse.Builder().code(412).build())
            assertFailsWith<RemoteConflictException> { storage.write("snapshot.json", byteArrayOf(1), ifMatch = "\"e0\"") }
            assertEquals("\"e0\"", server.takeRequest().headers["If-Match"])
        } finally {
            server.close()
        }
    }

    @Test
    fun snapshotRoundTrip() {
        val snapshot = SyncSnapshot(generatedAt = 1, deviceId = "d", records = listOf(rec("a", 1)))
        assertEquals(snapshot, SyncSnapshot.decode(SyncSnapshot.encode(snapshot)))
    }
}
