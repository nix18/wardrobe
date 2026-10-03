package io.github.nix18.wardrobe.ui.tryon

import io.github.nix18.wardrobe.core.domain.ResolvedTryOn
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.FitLevel
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.SleeveLength
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.float
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** 传给 tryon-web 的场景 JSON 与网页端（src/main.js、src/body/fit.js、src/garments/）约定的字段保持一致 */
class TryOnSceneJsonTest {

    private val profile = BodyProfile(
        id = "body-1",
        name = "我",
        gender = BodyGender.FEMALE,
        heightCm = 160f,
        weightKg = 52f,
        bustCm = 84f,
        waistCm = 67f,
        hipCm = 90f,
        shoulderCm = 38.5f,
        inseamCm = 74.6f,
        skinColor = 0xFFE9CDB8,
        createdAt = 0,
        updatedAt = 0,
    )

    private val tee = WearableGarment(
        id = "g-1",
        name = "条纹T恤",
        thumbName = "thumbs/a.jpg",
        imageFile = "images/a.jpg",
        bbox = NormalizedRect(0.1f, 0.2f, 0.9f, 0.95f),
        resolved = ResolvedTryOn(GarmentType.TOP, SleeveLength.SHORT, FitLevel.REGULAR, 0.5f),
    )

    @Test
    fun bodyFieldsMatchWebContract() {
        val json = Json.parseToJsonElement(TryOnSceneJson.build(profile, emptyList(), 0xFFFFF8F5.toInt(), dark = false, autoRotate = false)).jsonObject
        val body = json.getValue("body").jsonObject
        assertEquals("FEMALE", body.getValue("gender").jsonPrimitive.content)
        assertEquals(160f, body.getValue("heightCm").jsonPrimitive.float)
        assertEquals(52f, body.getValue("weightKg").jsonPrimitive.float)
        assertEquals(84f, body.getValue("bustCm").jsonPrimitive.float)
        assertEquals(67f, body.getValue("waistCm").jsonPrimitive.float)
        assertEquals(90f, body.getValue("hipCm").jsonPrimitive.float)
        assertEquals(38.5f, body.getValue("shoulderCm").jsonPrimitive.float)
        assertEquals(74.6f, body.getValue("inseamCm").jsonPrimitive.float)
        assertEquals("#E9CDB8", body.getValue("skinColor").jsonPrimitive.content)
        assertEquals("#FFF8F5", json.getValue("theme").jsonObject.getValue("background").jsonPrimitive.content)
        assertFalse(json.getValue("theme").jsonObject.getValue("dark").jsonPrimitive.boolean)
        assertEquals(0, json.getValue("garments").jsonArray.size)
    }

    @Test
    fun garmentFieldsMatchWebContract() {
        val json = Json.parseToJsonElement(TryOnSceneJson.build(profile, listOf(tee), 0xFF000000.toInt(), dark = true, autoRotate = true)).jsonObject
        val g = json.getValue("garments").jsonArray.single().jsonObject
        assertEquals("g-1", g.getValue("id").jsonPrimitive.content)
        assertEquals("TOP", g.getValue("type").jsonPrimitive.content)
        assertEquals("SHORT", g.getValue("sleeve").jsonPrimitive.content)
        assertEquals("REGULAR", g.getValue("fit").jsonPrimitive.content)
        assertEquals(0.5f, g.getValue("length").jsonPrimitive.float)
        // 与网页同源，canvas 才能读取像素
        assertEquals("https://appassets.androidplatform.net/images/a.jpg", g.getValue("imageUrl").jsonPrimitive.content)
        assertEquals(listOf(0.1f, 0.2f, 0.9f, 0.95f), g.getValue("bbox").jsonArray.map { it.jsonPrimitive.float })
        assertEquals(true, json.getValue("autoRotate").jsonPrimitive.boolean)
    }
}
