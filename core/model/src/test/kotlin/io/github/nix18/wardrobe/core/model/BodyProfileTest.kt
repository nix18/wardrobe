package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BodyProfileTest {

    private val local = profile(front = "images/front.jpg", head = "images/head.jpg", look = ModelLook(expression = Expression.SMILE))

    @Test
    fun legacyRecordKeepsLocalHeadAndLookWhenFrontIsUnchanged() {
        // 旧版本只改了名字，记录里没有特写和外观
        val incoming = profile(front = "images/front.jpg").copy(name = "改名")
        val merged = incoming.fromLegacyDevice(local)
        assertEquals("改名", merged.name)
        assertEquals("images/head.jpg", merged.headImage)
        assertEquals(Expression.SMILE, merged.look.expression)
    }

    @Test
    fun legacyRecordDropsHeadWhenFrontWasReplaced() {
        // 旧版本换了正面：旧特写不再对应这张脸
        val merged = profile(front = "images/other.jpg").fromLegacyDevice(local)
        assertNull(merged.headImage)
        assertEquals(ModelLook(), merged.look)
    }

    @Test
    fun headImageIsReferencedAndLookIsSerialized() {
        assertTrue("images/head.jpg" in local.imageFiles)
        val json = Json { encodeDefaults = true }
        val payload = json.encodeToJsonElement(BodyProfile.serializer(), profile(front = null)).jsonObject
        // 同步按有没有 look 键区分旧版本的记录：新版本必须总是写出它
        assertTrue("look" in payload)
    }

    @Test
    fun overrideReplacesOnlyTheChosenItems() {
        val look = ModelLook(makeup = Makeup.GLOW, expression = Expression.COOL)
        val result = look.with(LookOverride(expression = Expression.SWEET))
        assertEquals(ModelLook(makeup = Makeup.GLOW, expression = Expression.SWEET), result)
        assertTrue(LookOverride().isEmpty)
    }

    private fun profile(front: String?, head: String? = null, look: ModelLook = ModelLook()) = BodyProfile(
        id = "m", name = "模特", heightCm = 165f, weightKg = 50f, bustCm = 84f, waistCm = 64f, hipCm = 90f,
        shoulderCm = 38f, inseamCm = 76f, frontImage = front, headImage = head, look = look, createdAt = 0, updatedAt = 0,
    )
}
