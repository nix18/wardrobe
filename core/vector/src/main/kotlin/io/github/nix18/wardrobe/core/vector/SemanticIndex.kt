package io.github.nix18.wardrobe.core.vector

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** 持久化的向量记录 */
class StoredVector(
    val id: String,
    val embedderId: String,
    val vector: FloatArray,
    /** 文档内容指纹：内容不变时跳过重复向量化（远程 Embedding 尤其省钱） */
    val fingerprint: Long,
)

/** 向量持久化接口，由应用层用数据库实现（本模块不依赖 Android） */
interface VectorStore {
    suspend fun loadAll(embedderId: String): List<StoredVector>
    suspend fun upsert(vector: StoredVector)
    suspend fun delete(id: String)
    /** 删除其他向量化器产生的旧向量 */
    suspend fun deleteOtherEmbedders(embedderId: String)
}

data class IndexStats(val embedderId: String, val dimension: Int, val count: Int)

/**
 * 本地“小型向量数据库”：向量化器 + 内存索引 + 持久化。
 *
 * - 启动后首次使用时从 [VectorStore] 加载到内存（懒加载）；
 * - 写入时同时更新内存索引与持久层；
 * - 切换向量化器（如从本地哈希换成远程 Embedding）后调用 [rebuild] 重新生成。
 */
class SemanticIndex(
    private val embedder: DocumentEmbedder,
    private val store: VectorStore,
) {
    private val mutex = Mutex()
    private val index = VectorIndex(embedder.dimension)
    private val fingerprints = HashMap<String, Long>()
    private val revisions = HashMap<String, Long>()
    private var loaded = false

    val embedderId: String get() = embedder.id

    suspend fun ensureLoaded() = mutex.withLock { loadLocked() }

    private suspend fun loadLocked() {
        if (loaded) return
        store.loadAll(embedder.id).forEach { stored ->
            if (stored.vector.size == embedder.dimension) {
                index.upsert(stored.id, stored.vector)
                fingerprints[stored.id] = stored.fingerprint
            }
        }
        loaded = true
    }

    suspend fun stats(): IndexStats {
        ensureLoaded()
        return mutex.withLock { IndexStats(embedder.id, embedder.dimension, index.size) }
    }

    /** 新增或更新一条；内容未变化时直接跳过。返回是否实际重新向量化 */
    suspend fun upsert(id: String, document: TagDocument): Boolean {
        val fingerprint = document.fingerprint()
        val revision = mutex.withLock {
            loadLocked()
            val current = nextRevision(id)
            if (fingerprints[id] == fingerprint && index.contains(id)) return false
            current
        }
        val vector = embedder.embed(listOf(document)).first()
        return mutex.withLock {
            if (revisions[id] != revision) return@withLock false
            // 持久化成功后再更新内存；旧的慢请求不能覆盖更新结果或复活已删除的衣物。
            store.upsert(StoredVector(id, embedder.id, vector, fingerprint))
            index.upsert(id, vector)
            fingerprints[id] = fingerprint
            true
        }
    }

    /** 多个单品一次向量请求；更新版本校验与单条写入保持一致。 */
    suspend fun upsertBatch(documents: List<Pair<String, TagDocument>>) {
        val pending = mutex.withLock {
            loadLocked()
            documents.filter { (id, doc) -> fingerprints[id] != doc.fingerprint() || !index.contains(id) }
                .map { (id, doc) -> Triple(id, doc, nextRevision(id)) }
        }
        if (pending.isEmpty()) return
        val vectors = embedder.embed(pending.map { it.second })
        pending.forEachIndexed { i, (id, doc, revision) -> mutex.withLock {
            if (revisions[id] == revision) {
                store.upsert(StoredVector(id, embedder.id, vectors[i], doc.fingerprint()))
                index.upsert(id, vectors[i]); fingerprints[id] = doc.fingerprint()
            }
        } }
    }

    private fun nextRevision(id: String): Long = ((revisions[id] ?: 0) + 1).also { revisions[id] = it }

    suspend fun remove(id: String) = mutex.withLock {
        loadLocked()
        nextRevision(id)
        store.delete(id)
        index.remove(id)
        fingerprints.remove(id)
        Unit
    }

    suspend fun search(
        document: TagDocument,
        topK: Int,
        minScore: Float = Float.NEGATIVE_INFINITY,
        filter: ((String) -> Boolean)? = null,
    ): List<VectorHit> {
        if (document.isEmpty()) return emptyList()
        ensureLoaded()
        val query = embedder.embed(listOf(document)).first()
        return mutex.withLock { index.search(query, topK, minScore, filter) }
    }

    /** 给指定的一批 id 打分（例如在结构化过滤之后排序） */
    suspend fun scoreAll(document: TagDocument, ids: Collection<String>): Map<String, Float> {
        if (document.isEmpty()) return emptyMap()
        ensureLoaded()
        val query = embedder.embed(listOf(document)).first()
        return mutex.withLock { ids.mapNotNull { id -> index.score(query, id)?.let { id to it } }.toMap() }
    }

    /**
     * 全量重建：只对缺失或内容变化的文档重新向量化，并清理已不存在的 id。
     * [batchSize] 控制远程 Embedding 每批的文档数。
     */
    suspend fun rebuild(
        documents: List<Pair<String, TagDocument>>,
        batchSize: Int = 16,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ) {
        mutex.withLock { loadLocked() }
        store.deleteOtherEmbedders(embedder.id)
        val alive = documents.map { it.first }.toHashSet()
        val stale = mutex.withLock { fingerprints.keys.filter { it !in alive } }
        stale.forEach { remove(it) }

        val pending = mutex.withLock {
            documents.filter { (id, doc) -> fingerprints[id] != doc.fingerprint() || !index.contains(id) }
        }
        var done = documents.size - pending.size
        onProgress(done, documents.size)
        pending.chunked(batchSize.coerceAtLeast(1)).forEach { batch ->
            val expected = mutex.withLock { batch.associate { it.first to nextRevision(it.first) } }
            val vectors = embedder.embed(batch.map { it.second })
            batch.forEachIndexed { i, (id, doc) ->
                val fingerprint = doc.fingerprint()
                mutex.withLock {
                    if (revisions[id] == expected[id]) {
                        store.upsert(StoredVector(id, embedder.id, vectors[i], fingerprint))
                        index.upsert(id, vectors[i])
                        fingerprints[id] = fingerprint
                    }
                }
            }
            done += batch.size
            onProgress(done, documents.size)
        }
    }

    suspend fun keys(): List<String> { ensureLoaded(); return mutex.withLock { fingerprints.keys.toList() } }

    /** 是否所有给定 id 都已在索引中（用于判断是否需要提示重建） */
    suspend fun missing(ids: Collection<String>): List<String> {
        ensureLoaded()
        return mutex.withLock { ids.filter { !index.contains(it) } }
    }
}
