package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.ComparisonVerdict
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnSpec
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DomainTest {

    @Test
    fun standardBodiesMapToNationalSizeCodes() {
        assertEquals("160/84A", BodyEstimator.recommend(BodyGender.FEMALE, 160f, 52f).sizeCode)
        assertEquals("170/88A", BodyEstimator.recommend(BodyGender.MALE, 170f, 63f).sizeCode)
    }

    @Test
    fun heavierBodyHasLargerWaistAndLooserType() {
        val slim = BodyEstimator.recommend(BodyGender.FEMALE, 160f, 48f)
        val heavy = BodyEstimator.recommend(BodyGender.FEMALE, 160f, 72f)
        assertTrue(heavy.measurements.waistCm - slim.measurements.waistCm > 15f)
        assertTrue(heavy.bodyType > slim.bodyType, "${heavy.bodyType} 应比 ${slim.bodyType} 更宽松")
        assertEquals("肥胖", heavy.bmiLabel)
        assertTrue(BodyEstimator.warnings(heavy.measurements).isEmpty())
    }

    @Test
    fun imageSignatures() {
        val w = 32
        val h = 32
        val redOnWhite = IntArray(w * h) { i -> if ((i % w) in 8..23 && (i / w) in 8..23) 0xFFE53935.toInt() else 0xFFFFFFFF.toInt() }
        val blueOnWhite = IntArray(w * h) { i -> if ((i % w) in 8..23 && (i / w) in 8..23) 0xFF1E3A8A.toInt() else 0xFFFFFFFF.toInt() }
        val a = ImageSignatures.compute(redOnWhite, w, h)
        val b = ImageSignatures.compute(redOnWhite, w, h)
        val c = ImageSignatures.compute(blueOnWhite, w, h)
        assertEquals(1f, ImageSignatures.similarity(a, b), 1e-4f)
        assertTrue(ImageSignatures.similarity(a, c) < 0.8f)
        assertEquals(1f, a.colorHistogram.sum(), 1e-3f)
    }

    private class FakeEnv(
        private val candidates: List<Pair<String, Float>>,
        private val sameIds: Set<String>,
    ) : DedupeEnvironment {
        val compared = mutableListOf<String>()
        override suspend fun analyze() = GarmentAnalysis(name = "白T")
        override suspend fun findCandidates(analysis: GarmentAnalysis, topK: Int, minScore: Float) =
            candidates.filter { it.second >= minScore }.take(topK)
        override suspend fun imageSimilarity(garmentId: String): Float? = if (garmentId == "g2") 0.95f else null
        override suspend fun compare(garmentId: String, analysis: GarmentAnalysis): ComparisonVerdict {
            compared += garmentId
            if (garmentId == "boom") error("network")
            return ComparisonVerdict(same = garmentId in sameIds, confidence = 0.95f)
        }
    }

    @Test
    fun duplicateFinder_verifiesTopCandidatesAndStopsEarly() = runTest {
        val env = FakeEnv(listOf("g1" to 0.8f, "g2" to 0.7f, "g3" to 0.6f, "low" to 0.1f), sameIds = setOf("g2"))
        val events = DuplicateFinder(DedupeSettings(imageWeight = 0.5f)).run(env).toList()
        val report = (events.last() as DedupeProgress.Finished).report

        // g2 因图像相似度更高排到第一
        assertEquals(listOf("g2", "g1", "g3"), report.candidates.map { it.garmentId })
        // g2 第一个比对即高置信度相同，提前结束
        assertEquals(listOf("g2"), env.compared)
        assertEquals("g2", report.duplicates.single().candidate.garmentId)
        assertEquals(listOf("g1", "g3"), report.unverified.map { it.garmentId })
    }

    @Test
    fun duplicateFinder_errorsAreCollected() = runTest {
        val env = FakeEnv(listOf("boom" to 0.9f, "g1" to 0.8f), sameIds = emptySet())
        val report = (DuplicateFinder().run(env).toList().last() as DedupeProgress.Finished).report
        assertEquals(2, report.verdicts.size)
        assertEquals("network", report.verdicts.first().error)
        assertTrue(!report.hasDuplicate)
    }

    @Test
    fun duplicateFinder_noCandidates() = runTest {
        val env = FakeEnv(emptyList(), emptySet())
        val report = (DuplicateFinder().run(env).toList().last() as DedupeProgress.Finished).report
        assertTrue(report.candidates.isEmpty() && report.verdicts.isEmpty())
    }

    @Test
    fun searchRanker_combinesVectorAndKeywords() {
        val tags = GarmentTags.of(TagDimension.COLOR to listOf("白色"), TagDimension.CATEGORY to listOf("T恤"))
        val candidates = listOf(
            SearchRanker.Candidate("a", SearchRanker.searchText("白色T恤", tags = tags), 1),
            SearchRanker.Candidate("b", SearchRanker.searchText("黑色夹克", tags = GarmentTags()), 2),
        )
        val query = SearchQuery(tags = GarmentTags.of(TagDimension.COLOR to listOf("白色")))
        val hits = SearchRanker.rank(query, candidates, mapOf("a" to 0.8f, "b" to 0.05f))
        assertEquals(listOf("a"), hits.map { it.garmentId })
        assertEquals(listOf("白色"), hits.single().matchedTerms)

        // 无检索词时按更新时间返回全部
        assertEquals(listOf("b", "a"), SearchRanker.rank(SearchQuery(), candidates, emptyMap()).map { it.garmentId })
    }

    @Test
    fun tryOnResolver_priority() {
        val tags = GarmentTags.of(TagDimension.CATEGORY to listOf("连衣裙"))
        assertEquals(GarmentType.DRESS, TryOnResolver.resolveType(TryOnSpec(), null, tags))
        assertEquals(GarmentType.SKIRT, TryOnResolver.resolveType(TryOnSpec(), GarmentType.SKIRT, tags))
        assertEquals(GarmentType.TOP, TryOnResolver.resolveType(TryOnSpec(type = GarmentType.TOP), GarmentType.SKIRT, tags))
        // 配饰也可以参与 AI 试穿
        val bag = GarmentTags.of(TagDimension.CATEGORY to listOf("托特包"))
        assertEquals(TryOnSlot.ACCESSORY, TryOnResolver.resolveType(TryOnSpec(), null, bag).slot)
    }

    /** 一张照片里有几类衣物：选了多个试穿类别时每类一部分，位置与名称取 AI 识别到的同类衣物 */
    @Test
    fun tryOnResolver_partsOfAMultiGarmentPhoto() {
        val tags = GarmentTags.of(TagDimension.CATEGORY to listOf("T恤"))
        val main = NormalizedRect(0.2f, 0.1f, 0.8f, 0.5f)
        val pantsBox = NormalizedRect(0.25f, 0.45f, 0.75f, 0.95f)
        val detected = listOf(
            TryOnPart(GarmentType.TOP, main, "白色圆领T恤"),
            TryOnPart(GarmentType.PANTS, pantsBox, "蓝色直筒牛仔裤"),
            TryOnPart(GarmentType.SHOES, null, "白色运动鞋"),
        )
        // 只有一类：识别到的同类衣物位置优先，没有时用整件衣物的位置
        val single = TryOnResolver.resolveParts(TryOnSpec(bbox = main, detected = detected), null, tags)
        assertEquals(listOf(TryOnPart(GarmentType.TOP, main, "白色圆领T恤")), single)
        assertEquals(listOf(TryOnPart(GarmentType.TOP, main)), TryOnResolver.resolveParts(TryOnSpec(bbox = main), null, tags))

        // 选了上装和长裤：各自的位置和名称
        val spec = TryOnSpec(type = GarmentType.TOP, bbox = main, parts = listOf(GarmentType.TOP, GarmentType.PANTS), detected = detected)
        assertTrue(spec.multiPart)
        assertEquals(
            listOf(TryOnPart(GarmentType.TOP, main, "白色圆领T恤"), TryOnPart(GarmentType.PANTS, pantsBox, "蓝色直筒牛仔裤")),
            TryOnResolver.resolveParts(spec, null, tags),
        )
        // 没识别到的类别不裁剪；主要的那件用整件衣物的位置
        val noDetection = TryOnResolver.resolveParts(spec.copy(detected = emptyList(), parts = listOf(GarmentType.PANTS, GarmentType.TOP)), null, tags)
        assertEquals(listOf(TryOnPart(GarmentType.PANTS, null), TryOnPart(GarmentType.TOP, main)), noDetection)
        // 不参与试穿的类别不算
        assertEquals(emptyList(), TryOnResolver.resolveParts(TryOnSpec(type = GarmentType.NONE), null, tags))
    }

    @Test
    fun modelPresets_haveRealisticMeasurements() {
        assertEquals(ModelPresets.all.size, ModelPresets.all.map { it.id }.toSet().size)
        ModelPresets.all.forEach { preset ->
            val profile = ModelPresets.toProfile(preset)
            assertEquals(preset.heightCm, profile.heightCm)
            assertTrue(profile.appearance.isNotBlank())
            assertTrue(profile.waistCm < profile.hipCm, "${preset.id} 腰围应小于臀围")
            assertTrue(profile.frontImage == null && profile.id.isEmpty())
        }
    }

    @Test
    fun tagVocabulary() {
        val vocab = TagVocabulary.build(
            listOf(
                GarmentTags.of(TagDimension.COLOR to listOf("白色", "黑色")),
                GarmentTags.of(TagDimension.COLOR to listOf("白色")),
            ),
        )
        assertEquals(listOf("白色", "黑色"), vocab.getValue(TagDimension.COLOR).map { it.value })
        assertEquals("白色", TagVocabulary.suggestions(TagDimension.COLOR, vocab).first())
    }
}
