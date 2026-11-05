package io.github.nix18.wardrobe.data.repo

import io.github.nix18.wardrobe.core.model.*
import io.github.nix18.wardrobe.data.image.StoredImage
import io.github.nix18.wardrobe.ui.garment.partsForEditing
import org.junit.Test
import kotlin.test.*

class GarmentPartsTest {
    private val taxonomy = TaxonomySnapshot(emptyList())
    private val photo = DraftImage.New(StoredImage("photo", "images/photo.jpg", "thumbs/photo.jpg", 750, 1000, ImageSignature(0, emptyList())))
    private val parts = listOf(TryOnPart(GarmentType.TOP, name = "内搭", id = "inner"), TryOnPart(GarmentType.TOP, name = "绿色外搭", id = "outer"))

    @Test fun newRecognitionBindsEveryPartToItsPhotoAndKeepsIdentityOnReanalysis() {
        val draft = GarmentDraft(images = listOf(photo))
        val recognized = AnalysisMerger.apply(draft, GarmentAnalysis(parts = parts), taxonomy, true)
        assertEquals(listOf("inner", "outer"), recognized.tryOn.identifiedParts.map { it.id })
        assertTrue(recognized.tryOn.detected.all { it.imageId == "photo" })
        val again = AnalysisMerger.apply(recognized, GarmentAnalysis(parts = parts.map { it.copy(id = Ids.newId()) }), taxonomy, true)
        assertEquals(recognized.tryOn.detected.map { it.id }, again.tryOn.detected.map { it.id })
    }

    @Test fun backgroundAnalysisCannotReplaceManuallyCorrectedPartsOrCrop() {
        val corrected = parts.first().copy(name = "手动修正内搭", bbox = NormalizedRect(0.2f, 0.2f, 0.7f, 0.6f))
        val draft = GarmentDraft(tryOn = TryOnSpec(detected = listOf(corrected), partsEdited = true), images = listOf(photo))
        val analysis = GarmentAnalysis(name = "识别补标签", parts = parts)
        assertEquals(draft.tryOn, AnalysisMerger.apply(draft, analysis, taxonomy, false).tryOn)
        assertFalse(AnalysisMerger.apply(draft, analysis, taxonomy, true).tryOn.partsEdited)
        assertEquals(2, AnalysisMerger.apply(draft, analysis, taxonomy, true).tryOn.detected.size)
    }

    @Test fun convertingLegacyTypeChoiceDoesNotEnableOtherPieces() {
        val draft = GarmentDraft(tryOn = TryOnSpec(type = GarmentType.TOP, detected = parts + TryOnPart(GarmentType.SKIRT, name = "裙子", id = "skirt")))
        assertEquals(listOf(true, true, false), draft.partsForEditing(taxonomy).map { it.enabled })
    }

    @Test fun sourceRemainsTheAnalyzedPhotoWhenCoverChangesDuringRecognition() {
        val newCover = DraftImage.New(photo.stored.copy(id = "new", fileName = "images/new.jpg"))
        val changed = GarmentDraft(images = listOf(newCover, photo))
        val recognized = AnalysisMerger.apply(changed, GarmentAnalysis(parts = parts), taxonomy, true, sourceImageId = "photo")
        assertTrue(recognized.tryOn.detected.all { it.imageId == "photo" })
    }

    @Test fun oldSpecJsonAndExactHistorySurviveRoundTrip() {
        val json = kotlinx.serialization.json.Json { encodeDefaults = true; ignoreUnknownKeys = true }
        val old = json.decodeFromString<TryOnSpec>("""{"detected":[{"type":"TOP","name":"内搭"},{"type":"TOP","name":"外搭"}]}""")
        assertEquals(2, old.identifiedParts.map { it.id }.toSet().size)
        assertEquals(old.identifiedParts, json.decodeFromString<TryOnSpec>(json.encodeToString(TryOnSpec.serializer(), old)).identifiedParts)
        val outfit = Outfit("o", "", garmentIds = listOf("g"), garmentSelection = listOf(WornGarment("g", GarmentType.TOP, "2"), WornGarment("g", GarmentType.TOP, "1")), createdAt = 0, updatedAt = 0)
        assertEquals(outfit.worn, json.decodeFromString<Outfit>(json.encodeToString(Outfit.serializer(), outfit)).worn)
    }
}
