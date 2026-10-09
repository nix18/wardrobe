package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.ComparisonVerdict
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable

/** 查重参数（在设置页可调） */
@Serializable
data class DedupeSettings(
    /** 向量检索取回的候选数量 */
    val candidateTopK: Int = 8,
    /** 标签向量相似度阈值，低于此值不视为候选 */
    val minTagSimilarity: Float = 0.45f,
    /** 最多进行多少次 AI 成对比对（控制费用） */
    val maxPairwiseChecks: Int = 4,
    /** 综合分中图像指纹相似度的权重 */
    val imageWeight: Float = 0.25f,
    /** 只有一个候选时是否也调用 AI 确认 */
    val verifySingleCandidate: Boolean = true,
    /** AI 判定“相同”且置信度不低于该值时提前结束，节省调用 */
    val stopConfidence: Float = 0.9f,
)

data class DedupeCandidate(
    val garmentId: String,
    val tagScore: Float,
    val imageScore: Float?,
    val combinedScore: Float,
)

data class DedupeVerdict(
    val candidate: DedupeCandidate,
    val verdict: ComparisonVerdict?,
    val error: String? = null,
)

data class DedupeReport(
    val analysis: GarmentAnalysis?,
    val candidates: List<DedupeCandidate>,
    val verdicts: List<DedupeVerdict>,
    /** 未经 AI 比对的候选（超过次数上限或单候选未验证） */
    val unverified: List<DedupeCandidate>,
) {
    val duplicates: List<DedupeVerdict>
        get() = verdicts.filter { it.verdict?.same == true }.sortedByDescending { it.verdict!!.confidence }

    val hasDuplicate: Boolean get() = duplicates.isNotEmpty()
}

sealed interface DedupeProgress {
    data object Analyzing : DedupeProgress
    data class Analyzed(val analysis: GarmentAnalysis) : DedupeProgress
    data object Searching : DedupeProgress
    data class CandidatesFound(val candidates: List<DedupeCandidate>) : DedupeProgress
    data class Comparing(val index: Int, val total: Int, val candidate: DedupeCandidate) : DedupeProgress
    data class Compared(val result: DedupeVerdict) : DedupeProgress
    data class Finished(val report: DedupeReport) : DedupeProgress
}

/** 查重所需的外部能力，由应用层实现（AI 调用、向量检索、图片指纹） */
interface DedupeEnvironment {
    /** 识别待查图片的标签（已有识别结果时可直接返回） */
    suspend fun analyze(): GarmentAnalysis

    /** 用标签向量检索候选：返回 (衣物 id, 相似度) */
    suspend fun findCandidates(analysis: GarmentAnalysis, topK: Int, minScore: Float): List<Pair<String, Float>>

    /** 待查图片与候选封面图的指纹相似度，无法计算时返回 null */
    suspend fun imageSimilarity(garmentId: String): Float?

    /** 把待查图片与候选成对交给多模态模型判断 */
    suspend fun compare(garmentId: String, analysis: GarmentAnalysis): ComparisonVerdict
}

/**
 * 以图查重流程：
 * 1. 识别待查图片的多维标签；
 * 2. 标签向量检索 + 图像指纹，得到按综合分排序的候选；
 * 3. 对排名靠前的候选逐一“成对”交给模型判断是否同一件（遇到高置信度的相同结果提前结束）。
 *
 * 这样只需对少量候选调用多模态模型，而不是把整个衣橱都发给模型。
 */
class DuplicateFinder(private val settings: DedupeSettings = DedupeSettings()) {

    fun run(env: DedupeEnvironment): Flow<DedupeProgress> = flow {
        emit(DedupeProgress.Analyzing)
        val analysis = env.analyze()
        emit(DedupeProgress.Analyzed(analysis))

        emit(DedupeProgress.Searching)
        val hits = env.findCandidates(analysis, settings.candidateTopK, settings.minTagSimilarity)
        val candidates = hits.map { (id, tagScore) ->
            val imageScore = runCatching { env.imageSimilarity(id) }.getOrNull()
            val w = settings.imageWeight.coerceIn(0f, 1f)
            val combined = if (imageScore == null) tagScore else (1 - w) * tagScore + w * imageScore
            DedupeCandidate(id, tagScore, imageScore, combined)
        }.sortedByDescending { it.combinedScore }
        emit(DedupeProgress.CandidatesFound(candidates))

        val shouldVerify = candidates.size > 1 || (candidates.size == 1 && settings.verifySingleCandidate)
        val toVerify = if (shouldVerify) candidates.take(settings.maxPairwiseChecks.coerceAtLeast(0)) else emptyList()
        val verdicts = mutableListOf<DedupeVerdict>()
        for ((index, candidate) in toVerify.withIndex()) {
            emit(DedupeProgress.Comparing(index, toVerify.size, candidate))
            val result = try {
                DedupeVerdict(candidate, env.compare(candidate.garmentId, analysis))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DedupeVerdict(candidate, null, e.message ?: e.javaClass.simpleName)
            }
            verdicts += result
            emit(DedupeProgress.Compared(result))
            val v = result.verdict
            if (v != null && v.same && v.confidence >= settings.stopConfidence) break
        }
        val verifiedIds = verdicts.map { it.candidate.garmentId }.toSet()
        emit(
            DedupeProgress.Finished(
                DedupeReport(
                    analysis = analysis,
                    candidates = candidates,
                    verdicts = verdicts,
                    unverified = candidates.filter { it.garmentId !in verifiedIds },
                ),
            ),
        )
    }
}
