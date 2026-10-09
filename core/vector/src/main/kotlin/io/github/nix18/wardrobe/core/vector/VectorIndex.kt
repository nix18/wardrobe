package io.github.nix18.wardrobe.core.vector

import java.util.PriorityQueue
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

data class VectorHit(val id: String, val score: Float)

/**
 * 内存中的扁平向量索引（精确余弦检索）。
 *
 * 为什么不用 HNSW 等近似索引：衣橱的规模通常在几百到几千件，
 * 精确暴力检索 5000 × 1024 维约 500 万次乘加，在手机上只需几毫秒，且结果精确、无需调参。
 * 若未来规模显著增大，可以实现同样接口的近似索引（如 hnswlib / ObjectBox / sqlite-vec）替换。
 *
 * 向量在写入时归一化，检索时用点积即余弦相似度。读写锁保证并发安全。
 */
class VectorIndex(val dimension: Int) {

    private val lock = ReentrantReadWriteLock()
    private var ids = arrayOfNulls<String>(INITIAL_CAPACITY)
    private var data = FloatArray(INITIAL_CAPACITY * dimension)
    private val slots = HashMap<String, Int>()
    private var count = 0

    val size: Int get() = lock.read { count }

    fun contains(id: String): Boolean = lock.read { id in slots }

    fun upsert(id: String, vector: FloatArray) {
        require(vector.size == dimension) { "vector dimension ${vector.size} != $dimension" }
        val normalized = VectorMath.normalized(vector)
        lock.write {
            val slot = slots[id] ?: run {
                ensureCapacity(count + 1)
                val s = count++
                slots[id] = s
                ids[s] = id
                s
            }
            System.arraycopy(normalized, 0, data, slot * dimension, dimension)
        }
    }

    fun remove(id: String): Boolean = lock.write {
        val slot = slots.remove(id) ?: return@write false
        val last = count - 1
        if (slot != last) {
            // 用最后一个元素填补空位，保持数组紧凑
            val lastId = ids[last]!!
            System.arraycopy(data, last * dimension, data, slot * dimension, dimension)
            ids[slot] = lastId
            slots[lastId] = slot
        }
        ids[last] = null
        count--
        true
    }

    fun clear() = lock.write {
        slots.clear()
        ids = arrayOfNulls(INITIAL_CAPACITY)
        data = FloatArray(INITIAL_CAPACITY * dimension)
        count = 0
    }

    fun get(id: String): FloatArray? = lock.read {
        val slot = slots[id] ?: return@read null
        data.copyOfRange(slot * dimension, (slot + 1) * dimension)
    }

    /**
     * 返回与 [query] 最相似的至多 [topK] 个结果（降序）。
     * [filter] 返回 false 的 id 会被跳过；低于 [minScore] 的结果会被丢弃。
     */
    fun search(
        query: FloatArray,
        topK: Int,
        minScore: Float = Float.NEGATIVE_INFINITY,
        filter: ((String) -> Boolean)? = null,
    ): List<VectorHit> {
        require(query.size == dimension) { "query dimension ${query.size} != $dimension" }
        if (topK <= 0) return emptyList()
        val q = VectorMath.normalized(query)
        val heap = PriorityQueue<VectorHit>(topK + 1, compareBy { it.score })
        lock.read {
            for (slot in 0 until count) {
                val id = ids[slot]!!
                if (filter != null && !filter(id)) continue
                var score = 0f
                val base = slot * dimension
                for (i in 0 until dimension) score += q[i] * data[base + i]
                if (score < minScore) continue
                if (heap.size < topK) {
                    heap.add(VectorHit(id, score))
                } else if (score > heap.peek().score) {
                    heap.poll()
                    heap.add(VectorHit(id, score))
                }
            }
        }
        return heap.sortedByDescending { it.score }
    }

    /** 计算查询向量与指定 id 的相似度（用于给已筛选的候选打分） */
    fun score(query: FloatArray, id: String): Float? {
        val q = VectorMath.normalized(query)
        return lock.read {
            val slot = slots[id] ?: return@read null
            var s = 0f
            val base = slot * dimension
            for (i in 0 until dimension) s += q[i] * data[base + i]
            s
        }
    }

    private fun ensureCapacity(required: Int) {
        if (required <= ids.size) return
        val newCapacity = maxOf(required, ids.size * 2)
        ids = ids.copyOf(newCapacity)
        data = data.copyOf(newCapacity * dimension)
    }

    private companion object {
        const val INITIAL_CAPACITY = 64
    }
}
