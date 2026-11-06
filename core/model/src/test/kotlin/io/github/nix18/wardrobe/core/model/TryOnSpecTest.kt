package io.github.nix18.wardrobe.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TryOnSpecTest {

    /** 试穿记录：只穿了照片中某几类的衣物按记录的类别展开，其余整件 */
    @Test
    fun outfitWornGarments() {
        val outfit = Outfit(
            id = "o", name = "", garmentIds = listOf("a", "b"), garmentParts = mapOf("a" to listOf(GarmentType.TOP, GarmentType.PANTS)),
            createdAt = 0, updatedAt = 0,
        )
        assertEquals(listOf(WornGarment("a", GarmentType.TOP), WornGarment("a", GarmentType.PANTS), WornGarment("b")), outfit.worn)
        assertEquals("a#PANTS", WornGarment("a", GarmentType.PANTS).key)
        assertEquals("b", WornGarment("b").key)
    }
}
