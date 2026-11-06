package io.github.nix18.wardrobe.core.vector

import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.TagDimension
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import org.junit.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VectorTest {

    private val embedder = HashingEmbedder(1024)

    private fun doc(vararg pairs: Pair<TagDimension, List<String>>, text: String = "") =
        TagDocument.of(GarmentTags.of(*pairs), name = text)

    @Test
    fun murmurKnownVectors() {
        assertEquals(0, MurmurHash3.hash32(ByteArray(0), 0))
        assertEquals(0x248bfa47, MurmurHash3.hash32("hello".toByteArray(), 0))
        assertEquals(0x2e4ff723, MurmurHash3.hash32("The quick brown fox jumps over the lazy dog".toByteArray(), 0))
    }

    @Test
    fun embeddingIsDeterministicAndNormalized() {
        val d = doc(TagDimension.COLOR to listOf("白色"), TagDimension.CATEGORY to listOf("T恤"))
        val a = embedder.embedOne(d)
        val b = embedder.embedOne(d)
        assertContentEquals(a, b)
        assertEquals(1f, VectorMath.dot(a, a), 1e-4f)
    }

    @Test
    fun rankingPrefersMatchingTags() {
        val index = VectorIndex(embedder.dimension)
        index.upsert("white-tee", embedder.embedOne(doc(TagDimension.COLOR to listOf("白色"), TagDimension.CATEGORY to listOf("T恤"), TagDimension.SLEEVE to listOf("短袖"))))
        index.upsert("white-shirt", embedder.embedOne(doc(TagDimension.COLOR to listOf("白色"), TagDimension.CATEGORY to listOf("衬衫"), TagDimension.SLEEVE to listOf("长袖"))))
        index.upsert("black-jacket", embedder.embedOne(doc(TagDimension.COLOR to listOf("黑色"), TagDimension.CATEGORY to listOf("夹克"))))

        val query = embedder.embedOne(doc(TagDimension.COLOR to listOf("白"), TagDimension.CATEGORY to listOf("T恤")))
        val hits = index.search(query, topK = 3)
        assertEquals(listOf("white-tee", "white-shirt", "black-jacket"), hits.map { it.id })
        assertTrue(hits[0].score > 0.6f, "精确匹配的分数应较高：${hits[0].score}")
    }

    @Test
    fun colorFamilyExpansion() {
        val navy = embedder.embedOne(doc(TagDimension.COLOR to listOf("藏青色"), TagDimension.CATEGORY to listOf("大衣")))
        val red = embedder.embedOne(doc(TagDimension.COLOR to listOf("酒红色"), TagDimension.CATEGORY to listOf("大衣")))
        val query = embedder.embedOne(doc(TagDimension.COLOR to listOf("蓝色")))
        assertTrue(VectorMath.dot(query, navy) > VectorMath.dot(query, red))
    }

    @Test
    fun englishSynonyms() {
        val jeans = embedder.embedOne(doc(TagDimension.CATEGORY to listOf("牛仔裤"), TagDimension.COLOR to listOf("蓝色")))
        val skirt = embedder.embedOne(doc(TagDimension.CATEGORY to listOf("半身裙"), TagDimension.COLOR to listOf("蓝色")))
        val query = embedder.embedOne(TagDocument(emptyMap(), "blue jeans"))
        assertTrue(VectorMath.dot(query, jeans) > VectorMath.dot(query, skirt))
    }

    @Test
    fun ngrams() {
        val grams = HashingEmbedder.ngrams("白色tshirt")
        assertTrue("u:白" in grams && "b:白色" in grams)
        assertTrue("w:tshirt" in grams && "t:^ts" in grams)
    }

    @Test
    fun indexRemoveAndFilter() {
        val index = VectorIndex(4)
        index.upsert("a", floatArrayOf(1f, 0f, 0f, 0f))
        index.upsert("b", floatArrayOf(0f, 1f, 0f, 0f))
        index.upsert("c", floatArrayOf(1f, 1f, 0f, 0f))
        assertEquals(3, index.size)

        assertTrue(index.remove("a"))
        assertFalse(index.remove("a"))
        assertEquals(2, index.size)
        assertNull(index.get("a"))

        val hits = index.search(floatArrayOf(1f, 0f, 0f, 0f), topK = 5)
        assertEquals(listOf("c", "b"), hits.map { it.id })

        val filtered = index.search(floatArrayOf(1f, 0f, 0f, 0f), topK = 5, filter = { it != "c" })
        assertEquals(listOf("b"), filtered.map { it.id })

        val thresholded = index.search(floatArrayOf(1f, 0f, 0f, 0f), topK = 5, minScore = 0.5f)
        assertEquals(listOf("c"), thresholded.map { it.id })
    }

    @Test
    fun indexGrowsBeyondInitialCapacity() {
        val index = VectorIndex(8)
        repeat(500) { i -> index.upsert("id$i", FloatArray(8) { j -> if (j == i % 8) 1f else 0.01f }) }
        assertEquals(500, index.size)
        assertEquals(10, index.search(FloatArray(8) { if (it == 3) 1f else 0f }, topK = 10).size)
    }

    @Test
    fun codecRoundTrip() {
        val v = floatArrayOf(0.5f, -1.25f, 3e-7f)
        assertContentEquals(v, VectorCodec.decode(VectorCodec.encode(v)))
    }

    private class FakeStore : VectorStore {
        val rows = linkedMapOf<String, StoredVector>()
        var upserts = 0
        override suspend fun loadAll(embedderId: String) = rows.values.filter { it.embedderId == embedderId }
        override suspend fun upsert(vector: StoredVector) { upserts++; rows[vector.id] = vector }
        override suspend fun delete(id: String) { rows.remove(id) }
        override suspend fun deleteOtherEmbedders(embedderId: String) { rows.values.removeIf { it.embedderId != embedderId } }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @Test
    fun slowEmbeddingCannotOverwriteANewerEditOrResurrectDeletedItem() = runTest {
        for (delete in listOf(false, true)) {
            val gate = CompletableDeferred<Unit>()
            var calls = 0
            val delayed = object : DocumentEmbedder {
                override val id = "delayed"; override val dimension = 2
                override suspend fun embed(documents: List<TagDocument>): List<FloatArray> {
                    val call = ++calls
                    if (call == 1) gate.await()
                    return listOf(if (call == 1) floatArrayOf(1f, 0f) else floatArrayOf(0f, 1f))
                }
            }
            val store = FakeStore(); val semantic = SemanticIndex(delayed, store)
            val first = async { semantic.upsert("g", doc(text = "old")) }; runCurrent()
            if (delete) semantic.remove("g") else semantic.upsert("g", doc(text = "new"))
            gate.complete(Unit)
            assertFalse(first.await())
            if (delete) assertTrue(store.rows.isEmpty()) else assertEquals(doc(text = "new").fingerprint(), store.rows.getValue("g").fingerprint)
        }
    }

    @Test
    fun batchEmbedsAllPiecesOnceAndKeepsTheirIndependentFingerprints() = runTest {
        var calls=0
        val batched=object: DocumentEmbedder {
            override val id="pieces"; override val dimension=4
            override suspend fun embed(documents: List<TagDocument>): List<FloatArray> {
                calls++; return documents.map { HashingEmbedder(4).embedOne(it) }
            }
        }
        val store=FakeStore(); val index=SemanticIndex(batched,store)
        val docs=listOf("g#shirt" to doc(text="白色衬衫"),"g#band" to doc(text="蓝色发箍"))
        index.upsertBatch(docs); assertEquals(1,calls); assertEquals(2,store.rows.size)
        index.upsertBatch(docs); assertEquals(1,calls)
        index.upsertBatch(listOf("g#band" to doc(text="珍珠发箍"))); assertEquals(2,calls)
        assertEquals(docs[0].second.fingerprint(),store.rows.getValue("g#shirt").fingerprint)
        index.remove("g#band"); assertEquals(listOf("g#shirt"),index.keys())
    }

    @Test
    fun semanticIndexSkipsUnchangedAndRebuilds() = runTest {
        val store = FakeStore()
        val semantic = SemanticIndex(embedder, store)
        val d1 = doc(TagDimension.COLOR to listOf("白色"))
        assertTrue(semantic.upsert("g1", d1))
        assertFalse(semantic.upsert("g1", d1), "内容未变化时不应重新向量化")
        assertEquals(1, store.upserts)

        // 新实例从持久层加载
        val reloaded = SemanticIndex(embedder, store)
        assertEquals(1, reloaded.stats().count)

        store.rows["old"] = StoredVector("old", "other-embedder", FloatArray(3), 0)
        reloaded.rebuild(listOf("g2" to doc(TagDimension.COLOR to listOf("黑色"))))
        assertEquals(setOf("g2"), store.rows.keys)
        assertEquals(1, reloaded.stats().count)
        assertEquals("g2", reloaded.search(doc(TagDimension.COLOR to listOf("黑")), 1).single().id)
    }
}
