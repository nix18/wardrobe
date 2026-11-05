package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.PoseTemplate
import kotlinx.serialization.json.*
import org.junit.Test
import kotlin.test.*

class PhotoPoseRegressionTest {
    private fun realPhoto() = javaClass.getResource("/pose/foreshortened-lunge.json")!!.readText().let { text ->
        val raw = Json.parseToJsonElement(text).jsonObject.getValue("landmarks").jsonArray.map { item ->
            if (item == JsonNull) null else item.jsonObject.let {
                PoseFitter.Landmark(it.getValue("x").jsonPrimitive.float, it.getValue("y").jsonPrimitive.float,
                    it.getValue("confidence").jsonPrimitive.float, it["z"]?.jsonPrimitive?.floatOrNull)
            }
        }
        assertNotNull(PoseFitter.fromBlazePose(raw))
    }

    @Test fun realAsymmetricCrouchIsNotClassifiedAsSitting() {
        val skeleton = realPhoto()
        // Real ML Kit output from the supplied 1280 x 1280 photo, not a synthetic preset.
        assertFalse(PoseDescriber.describe(PoseDepth.rebuild(skeleton))!!.zh.startsWith("坐姿："))
        val guide = PoseTemplate("old", "old", "", skeleton, 0, 0).toGuide()
        assertContains(guide.promptText, "膝盖高于")
        assertContains(guide.promptTextEn, "preserve the asymmetric legs")
        assertFalse(guide.promptText.contains("像在迈步"))
    }

    @Test fun photoSourceOverridesGuessesAndMirrorKeepsPhotoAndSkeletonTogether() {
        val template = PoseTemplate("photo", "photo", "", realPhoto(), 0, 0, sourceImage = "images/pose.jpg")
        val guide = template.toGuide()
        assertEquals("images/pose.jpg", guide.sourceImage)
        assertEquals("", guide.promptText)
        assertEquals("", guide.promptTextEn)
        val flipped = template.mirrored()
        assertTrue(flipped.sourceMirrored)
        assertEquals(template.skeleton.mirrored(), flipped.skeleton)
        assertFalse(flipped.mirrored().sourceMirrored)
        assertEquals(template.sourceImage, flipped.mirrored().sourceImage)
        assertTrue(PoseFitter.distance(template.skeleton, flipped.mirrored().skeleton) < 0.000001f)
        assertEquals("右手比耶", template.copy(description = "右手比耶").toGuide().promptText)
    }

    @Test fun legacyRenameAndFlipDoNotLoseSourcePhoto() {
        val local = PoseTemplate("photo", "photo", "", realPhoto(), 0, 0, sourceImage = "images/pose.jpg")
        val incoming = local.copy(name = "renamed", sourceImage = null)
        assertEquals("images/pose.jpg", incoming.fromLegacyDevice(local).sourceImage)
        assertEquals("renamed", incoming.fromLegacyDevice(local).name)
        val mirrored = incoming.copy(skeleton = incoming.skeleton.mirrored()).fromLegacyDevice(local)
        assertTrue(mirrored.sourceMirrored)
        assertEquals(local.sourceImage, mirrored.sourceImage)
    }

    @Test fun oldSyncedTemplateStillDecodesWithoutPhotoFields() {
        val json = """{"id":"old","name":"old","skeleton":{"points":[]},"createdAt":0,"updatedAt":0}"""
        val template = Json.decodeFromString<PoseTemplate>(json)
        assertNull(template.sourceImage)
        assertFalse(template.sourceMirrored)
    }
}
