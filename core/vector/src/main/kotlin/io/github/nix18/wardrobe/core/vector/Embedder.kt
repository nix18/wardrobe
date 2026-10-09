package io.github.nix18.wardrobe.core.vector

import io.github.nix18.wardrobe.core.model.TagDimension
import kotlin.math.sqrt

/** 文档向量化器 */
interface DocumentEmbedder {
    /** 唯一标识（包含算法版本与维度），变化后需要重建索引 */
    val id: String
    val dimension: Int

    suspend fun embed(documents: List<TagDocument>): List<FloatArray>
}

/**
 * 离线的“特征哈希”向量化器（默认）。无需模型、无需联网、结果确定，适合标签检索：
 *
 * - `F|维度|值`：维度内精确匹配，权重最高；
 * - `V|值`：跨维度值匹配（如自由文本里的 “白色” 也能命中颜色）；
 * - `E|组:规范名`：同义词/颜色族扩展（藏青 → 蓝）；
 * - `G|n-gram`：中文单字 + 双字、英文单词 + 字符三元组，提供模糊匹配。
 *
 * 每个特征经 MurmurHash3 映射到 [dimension] 维中的一维，并用另一个哈希决定正负号以抵消碰撞偏差，最后做 L2 归一化。
 */
class HashingEmbedder(override val dimension: Int = 1024) : DocumentEmbedder {

    override val id: String = "hash-v1-$dimension"

    override suspend fun embed(documents: List<TagDocument>): List<FloatArray> = documents.map(::embedOne)

    fun embedOne(document: TagDocument): FloatArray {
        val vector = FloatArray(dimension)
        document.fields.forEach { (key, values) ->
            val weight = weightOf(key)
            values.forEach { raw -> addValue(vector, key, raw, weight) }
        }
        if (document.text.isNotBlank()) addText(vector, document.text, FREE_TEXT_WEIGHT)
        VectorMath.normalizeInPlace(vector)
        return vector
    }

    private fun addValue(vector: FloatArray, key: String, raw: String, weight: Float) {
        val value = TextNormalizer.normalizeValue(key, raw)
        if (value.isEmpty()) return
        add(vector, "F|$key|$value", weight)
        add(vector, "V|$value", weight * 0.5f)
        TextNormalizer.expansions(value).forEach { add(vector, "E|$it", weight * 0.6f) }
        val grams = ngrams(value)
        if (grams.isNotEmpty()) {
            val gramWeight = weight * 0.4f / sqrt(grams.size.toFloat())
            grams.forEach { add(vector, "G|$it", gramWeight) }
        }
    }

    private fun addText(vector: FloatArray, text: String, weight: Float) {
        val normalized = TextNormalizer.normalize(text)
        if (normalized.isEmpty()) return
        TextNormalizer.expansions(normalized).forEach { add(vector, "E|$it", weight) }
        val grams = ngrams(normalized)
        if (grams.isEmpty()) return
        val gramWeight = weight / sqrt(grams.size.toFloat())
        grams.forEach { add(vector, "G|$it", gramWeight) }
    }

    private fun add(vector: FloatArray, feature: String, weight: Float) {
        val bytes = feature.toByteArray(Charsets.UTF_8)
        val h = MurmurHash3.hash32(bytes, SEED_INDEX)
        val index = Math.floorMod(h, dimension)
        val sign = if (MurmurHash3.hash32(bytes, SEED_SIGN) and 1 == 0) 1f else -1f
        vector[index] += sign * weight
    }

    companion object {
        private const val SEED_INDEX = 0x5f3759df
        private const val SEED_SIGN = 0x2545f491
        private const val FREE_TEXT_WEIGHT = 0.6f

        private const val USER_CATEGORY_WEIGHT = 2.0f
        private const val USER_STYLE_WEIGHT = 1.0f

        fun weightOf(key: String): Float = when (key) {
            TagDocument.USER_CATEGORY -> USER_CATEGORY_WEIGHT
            TagDocument.USER_STYLE -> USER_STYLE_WEIGHT
            else -> TagDimension.fromKey(key)?.weight ?: 1f
        }

        /** 中文：单字 + 相邻双字；其他：整词 + 带边界的字符三元组 */
        fun ngrams(text: String): List<String> {
            val out = ArrayList<String>()
            val latin = StringBuilder()

            fun flushLatin() {
                if (latin.isEmpty()) return
                val word = latin.toString()
                out += "w:$word"
                if (word.length > 3) {
                    val padded = "^$word$"
                    for (i in 0..padded.length - 3) out += "t:" + padded.substring(i, i + 3)
                }
                latin.setLength(0)
            }

            var prevCjk: Char? = null
            for (c in text) {
                if (TextNormalizer.isCjk(c)) {
                    flushLatin()
                    out += "u:$c"
                    prevCjk?.let { out += "b:$it$c" }
                    prevCjk = c
                } else {
                    prevCjk = null
                    if (c.isLetterOrDigit()) latin.append(c) else flushLatin()
                }
            }
            flushLatin()
            return out
        }
    }
}
