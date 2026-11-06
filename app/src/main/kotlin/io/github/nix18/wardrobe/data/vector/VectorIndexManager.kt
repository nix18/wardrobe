package io.github.nix18.wardrobe.data.vector

import android.util.Log
import io.github.nix18.wardrobe.core.ai.RemoteEmbedder
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.domain.SearchDocumentFactory
import io.github.nix18.wardrobe.core.domain.GarmentClassification
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import io.github.nix18.wardrobe.core.vector.DocumentEmbedder
import io.github.nix18.wardrobe.core.vector.HashingEmbedder
import io.github.nix18.wardrobe.core.vector.IndexStats
import io.github.nix18.wardrobe.core.vector.SemanticIndex
import io.github.nix18.wardrobe.core.vector.StoredVector
import io.github.nix18.wardrobe.core.vector.TagDocument
import io.github.nix18.wardrobe.core.vector.VectorCodec
import io.github.nix18.wardrobe.core.vector.VectorHit
import io.github.nix18.wardrobe.core.vector.VectorStore
import io.github.nix18.wardrobe.data.db.GarmentDao
import io.github.nix18.wardrobe.data.db.GarmentVectorEntity
import io.github.nix18.wardrobe.data.db.VectorDao
import io.github.nix18.wardrobe.data.db.toDomain
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.settings.EmbeddingMode
import io.github.nix18.wardrobe.data.settings.EmbeddingSettings
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import javax.inject.Inject
import io.github.nix18.wardrobe.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Singleton

/**
 * 应用层的“本地向量库”入口：根据设置选择向量化器（本地哈希 / 远程 Embedding），
 * 用 Room 持久化向量，内存中做精确检索。
 */
@Singleton
class VectorIndexManager @Inject constructor(
    private val garmentDao: GarmentDao,
    private val vectorDao: VectorDao,
    private val taxonomy: TaxonomyRepository,
    private val settings: SettingsRepository,
    private val providers: AiProviderRepository,
    private val http: OkHttpClient,
    @param:ApplicationScope private val scope: CoroutineScope,
) {
    private val mutex = Mutex()
    private val updates = ConcurrentHashMap<String, Job>()
    private val changed = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val changes = changed.asSharedFlow()
    private var index: SemanticIndex? = null
    private var indexKey: Pair<EmbeddingSettings, Long?>? = null

    private val store = object : VectorStore {
        override suspend fun loadAll(embedderId: String) = vectorDao.loadAll(embedderId).map {
            StoredVector(it.garmentId, it.embedderId, VectorCodec.decode(it.data), it.fingerprint)
        }

        override suspend fun upsert(vector: StoredVector) = vectorDao.upsert(
            GarmentVectorEntity(
                garmentId = vector.id,
                embedderId = vector.embedderId,
                dimension = vector.vector.size,
                data = VectorCodec.encode(vector.vector),
                fingerprint = vector.fingerprint,
                updatedAt = System.currentTimeMillis(),
            ),
        )

        override suspend fun delete(id: String) = vectorDao.delete(id)

        override suspend fun deleteOtherEmbedders(embedderId: String) = vectorDao.deleteOtherEmbedders(embedderId)
    }

    /** 当前设置对应的索引；设置变化后自动切换 */
    private suspend fun index(): SemanticIndex = mutex.withLock {
        val embedding = settings.current().embedding
        val provider = embedding.providerId?.let { providers.get(it) }
        val key = embedding to provider?.updatedAt
        index?.takeIf { indexKey == key }?.let { return it }
        val base = createEmbedder(embedding, provider)
        val projected = object : DocumentEmbedder by base { override val id = "${base.id}-${SearchDocumentFactory.VERSION}" }
        SemanticIndex(projected, store).also {
            index = it
            indexKey = key
        }
    }

    private fun createEmbedder(embedding: EmbeddingSettings, provider: AiProviderConfig?): DocumentEmbedder {
        if (embedding.mode == EmbeddingMode.REMOTE) {
            if (provider != null && embedding.model.isNotBlank() && embedding.dimension > 0) {
                return RemoteEmbedder(provider, embedding.model, embedding.dimension, embedding.sendDimensions, http)
            }
            Log.w(TAG, "远程 Embedding 配置不完整，回退到本地向量化")
        }
        return HashingEmbedder(LOCAL_DIMENSION)
    }

    private fun documents(garment: Garment, taxonomy: TaxonomySnapshot) = SearchDocumentFactory.documents(
        GarmentClassification.normalize(garment, taxonomy.catalog), taxonomy.catalog)

    /** 写入/更新一件衣物的向量；失败只记录日志，不影响保存 */
    suspend fun index(garment: Garment, taxonomySnapshot: TaxonomySnapshot? = null) {
        updates.remove(garment.id)?.cancel()
        updates[garment.id] = scope.launch(Dispatchers.Default) {
            try {
                val latest = garmentDao.get(garment.id)?.takeIf { it.garment.deletedAt == null }?.toDomain() ?: return@launch
                val snapshot = taxonomySnapshot ?: taxonomy.current()
                val docs = documents(latest, snapshot)
                val semantic = index()
                val keep = docs.map { it.key }.toSet()
                semantic.keys().filter { (it == garment.id || it.startsWith("${garment.id}#")) && it !in keep }.forEach { semantic.remove(it) }
                semantic.upsertBatch(docs.map { it.key to it.document })
                changed.tryEmit(Unit)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { Log.w(TAG, "index ${garment.id} failed", e) }
        }
    }

    suspend fun remove(garmentId: String): Unit = withContext(Dispatchers.Default) {
        updates.remove(garmentId)?.cancel()
        runCatching { val semantic = index(); semantic.keys().filter { it == garmentId || it.startsWith("$garmentId#") }.forEach { semantic.remove(it) }; changed.tryEmit(Unit) }.onFailure { if (it is CancellationException) throw it }
        Unit
    }

    // 加载/解码全部向量、计算余弦相似度是 CPU 密集操作，统一放到 Default 线程，调用方可以直接在主线程调用

    suspend fun search(
        document: TagDocument,
        topK: Int,
        minScore: Float = Float.NEGATIVE_INFINITY,
        filter: ((String) -> Boolean)? = null,
    ): List<VectorHit> = withContext(Dispatchers.Default) {
        val semantic = index()
        semantic.search(document, semantic.stats().count, minScore) { filter?.invoke(it.substringBefore('#')) != false }
            .groupBy { it.id.substringBefore('#') }.map { (id, hits) -> VectorHit(id, hits.maxOf { it.score }) }.sortedByDescending { it.score }.take(topK)
    }

    suspend fun scoreAll(document: TagDocument, ids: Collection<String>): Map<String, Float> =
        withContext(Dispatchers.Default) { index().scoreAll(document, ids) }

    suspend fun missing(ids: Collection<String>): List<String> = index().missing(ids)

    suspend fun stats(): IndexStats = withContext(Dispatchers.Default) { index().stats() }

    /**
     * 对全部衣物做增量对齐：内容指纹未变的跳过，已删除的移除。
     * 启动时、分类改名后、切换向量化方式后调用。
     */
    suspend fun reconcile(onProgress: (Int, Int) -> Unit = { _, _ -> }): Unit = withContext(Dispatchers.Default) {
        val snapshot = taxonomy.current()
        val docs = garmentDao.getAllActive().flatMap { documents(it.toDomain(), snapshot) }.map { it.key to it.document }
        val semantic = index()
        val batch = if (indexKey?.first?.mode == EmbeddingMode.REMOTE) 10 else 64
        semantic.rebuild(docs, batchSize = batch, onProgress = onProgress)
        changed.tryEmit(Unit)
        Unit
    }

    private companion object {
        const val TAG = "VectorIndex"
        const val LOCAL_DIMENSION = 1024
    }
}
