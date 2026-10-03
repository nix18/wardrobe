package io.github.nix18.wardrobe.data.dedupe

import android.net.Uri
import io.github.nix18.wardrobe.core.ai.CompareSubject
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.prompt.PromptVariables
import io.github.nix18.wardrobe.core.domain.DedupeCandidate
import io.github.nix18.wardrobe.core.domain.DedupeEnvironment
import io.github.nix18.wardrobe.core.domain.DedupeProgress
import io.github.nix18.wardrobe.core.domain.DuplicateFinder
import io.github.nix18.wardrobe.core.domain.ImageSignatures
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ComparisonVerdict
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.core.model.ImageSignature
import io.github.nix18.wardrobe.core.vector.TagDocument
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 以图查重服务：把 [DuplicateFinder] 流程接到应用的 AI、向量库与图片存储上。
 */
@Singleton
class DuplicateCheckService @Inject constructor(
    private val ai: AiService,
    private val vectorIndex: VectorIndexManager,
    private val garments: GarmentRepository,
    private val taxonomy: TaxonomyRepository,
    private val imageStore: ImageStore,
    private val settings: SettingsRepository,
) {

    /** 以图查重：完整流程（识别 → 向量匹配 → 成对比对）。流程在 Default 线程执行，界面直接收集即可 */
    fun checkImage(uri: Uri): Flow<DedupeProgress> = flow {
        val provider = ai.providerFor(AiTask.ANALYZE)
        val (payload, signature) = imageStore.readUriForAi(uri, provider.imageMaxSide)
        emitAll(pipeline(payload, signature, presetAnalysis = null, excludeId = null))
    }.flowOn(Dispatchers.Default)

    /**
     * 已有识别结果时查重（例如新增衣物的编辑页）：跳过识别步骤。
     * [excludeId] 为正在编辑的衣物，避免与自身比对。
     */
    fun checkAnalysis(
        analysis: GarmentAnalysis,
        imageFile: String?,
        signature: ImageSignature?,
        excludeId: String?,
    ): Flow<DedupeProgress> = flow {
        val payload = imageFile?.let { ai.compareImage(it) }
        emitAll(pipeline(payload, signature, analysis, excludeId))
    }.flowOn(Dispatchers.Default)

    /** 只做本地向量匹配（不调用 AI），用于保存前的快速提醒 */
    suspend fun quickCandidates(analysis: GarmentAnalysis, excludeId: String?): List<DedupeCandidate> {
        val dedupe = settings.current().dedupe
        return vectorIndex.search(documentOf(analysis), dedupe.candidateTopK, dedupe.minTagSimilarity) { it != excludeId }
            .map { DedupeCandidate(it.id, it.score, null, it.score) }
    }

    private suspend fun pipeline(
        payload: ImagePayload?,
        signature: ImageSignature?,
        presetAnalysis: GarmentAnalysis?,
        excludeId: String?,
    ): Flow<DedupeProgress> {
        val dedupe = settings.current().dedupe
        val cache = HashMap<String, Garment?>()
        suspend fun garment(id: String) = cache.getOrPut(id) { garments.get(id) }

        val env = object : DedupeEnvironment {
            override suspend fun analyze(): GarmentAnalysis = presetAnalysis
                ?: ai.analyze(payload ?: error("缺少待查图片"))

            override suspend fun findCandidates(analysis: GarmentAnalysis, topK: Int, minScore: Float) =
                vectorIndex.search(documentOf(analysis), topK, minScore) { it != excludeId }.map { it.id to it.score }

            override suspend fun imageSimilarity(garmentId: String): Float? {
                val query = signature ?: return null
                val other = garment(garmentId)?.coverImage?.signature ?: return null
                return ImageSignatures.similarity(query, other)
            }

            override suspend fun compare(garmentId: String, analysis: GarmentAnalysis): ComparisonVerdict {
                val candidate = garment(garmentId) ?: error("衣物不存在")
                val snapshot = taxonomy.current()
                val candidateImage = candidate.coverImage?.let { ai.compareImage(it.fileName) }
                return ai.compare(
                    a = CompareSubject(payload, PromptVariables.describe(analysis.name, analysis.categories, analysis.styles, analysis.tags)),
                    b = CompareSubject(
                        candidateImage,
                        PromptVariables.describe(
                            candidate.displayName,
                            snapshot.names(candidate.categoryIds),
                            snapshot.names(candidate.styleIds),
                            candidate.tags,
                        ),
                    ),
                )
            }
        }
        return DuplicateFinder(dedupe).run(env)
    }

    private fun documentOf(analysis: GarmentAnalysis) = TagDocument.of(
        tags = analysis.tags,
        name = analysis.name,
        categories = analysis.categories,
        styles = analysis.styles,
    )
}
