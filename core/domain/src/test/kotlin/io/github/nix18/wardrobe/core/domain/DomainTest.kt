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

    @Test
    fun tryOnResolverKeepsEveryDetectedPieceRegardlessOfTaxonomy() {
        val tags = GarmentTags.of(TagDimension.CATEGORY to listOf("T恤"))
        val detected = listOf(
            TryOnPart(GarmentType.TOP, NormalizedRect(0.2f, 0.1f, 0.8f, 0.5f), "奶油色内搭", id = "inner"),
            TryOnPart(GarmentType.TOP, NormalizedRect(0.1f, 0.1f, 0.9f, 0.6f), "薄荷绿针织外搭", id = "outer"),
            TryOnPart(GarmentType.SKIRT, name = "棕色短裙，奶油色花边", id = "skirt"),
            TryOnPart(GarmentType.ACCESSORY, name = "棕色袜子", id = "socks"),
            TryOnPart(GarmentType.ACCESSORY, name = "薄荷绿手提包", id = "bag"),
        )
        val spec = TryOnSpec(detected = detected)
        assertEquals(detected, TryOnResolver.resolveParts(spec, listOf(GarmentType.TOP), tags))
        assertEquals(listOf(GarmentType.TOP, GarmentType.SKIRT, GarmentType.ACCESSORY), TryOnResolver.resolveTypes(spec, emptyList(), tags))
        assertEquals(detected.take(2), TryOnResolver.resolveParts(spec.copy(type = GarmentType.TOP), emptyList(), tags))
        assertEquals(emptyList(), TryOnResolver.resolveParts(spec.copy(type = GarmentType.NONE), emptyList(), tags))
        assertEquals(listOf("inner", "outer"), TryOnResolver.selectedParts(detected, io.github.nix18.wardrobe.core.model.WornGarment("g", GarmentType.TOP)).map { it.id })
        val onlyOuter = io.github.nix18.wardrobe.core.model.WornGarment("g", GarmentType.TOP, "outer")
        assertEquals(listOf(detected[1]), TryOnResolver.selectedParts(detected, onlyOuter))
        kotlin.test.assertFailsWith<IllegalStateException> { TryOnResolver.selectedParts(detected.drop(2), onlyOuter) }
    }

    @Test
    fun legacyTypeAndBoxFallbackRemainCompatibleWithoutInventingExtraPieces() {
        val tags = GarmentTags.of(TagDimension.CATEGORY to listOf("针织毛衣"))
        val box = NormalizedRect(0.2f, 0.1f, 0.8f, 0.6f)
        val legacy = TryOnSpec(bbox = box)
        val resolved = TryOnResolver.resolveParts(legacy, listOf(GarmentType.TOP, GarmentType.OUTERWEAR), tags)
        assertEquals(1, resolved.size)
        assertEquals(GarmentType.TOP, resolved.single().type)
        assertEquals(box, resolved.single().bbox)
        assertEquals(listOf(GarmentType.TOP), TryOnResolver.resolveTypes(legacy, emptyList(), tags))
        val both = legacy.copy(type = GarmentType.TOP, parts = listOf(GarmentType.PANTS, GarmentType.TOP))
        assertEquals(listOf(null, box), TryOnResolver.resolveParts(both, emptyList(), tags).map { it.bbox })
    }

    @Test
    fun disabledAndRemovedPiecesStayDisabledEvenWhenTaxonomySuggestsThem() {
        val spec = TryOnSpec(type = GarmentType.TOP, detected = listOf(TryOnPart(GarmentType.TOP, id = "a", enabled = false)))
        assertTrue(TryOnResolver.resolveParts(spec, listOf(GarmentType.TOP), GarmentTags()).isEmpty())
        assertTrue(TryOnResolver.resolveParts(TryOnSpec(partsEdited = true), listOf(GarmentType.TOP), GarmentTags()).isEmpty())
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
