package io.github.nix18.wardrobe.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TryOnSpecTest {

    /** 编辑页点选试穿类别：“自动”“不参与试穿”单选，其余可以多选；选了多个时第一个也写在 type 里 */
    @Test
    fun togglingTryOnTypes() {
        val top = TryOnSpec().toggle(GarmentType.TOP)
        assertEquals(TryOnSpec(type = GarmentType.TOP), top)
        assertEquals(listOf(GarmentType.TOP), top.chosenTypes)

        val outfit = top.toggle(GarmentType.PANTS).toggle(GarmentType.SHOES)
        assertTrue(outfit.multiPart)
        assertEquals(GarmentType.TOP, outfit.type, "旧版本仍把它当作上装")
        assertEquals(listOf(GarmentType.TOP, GarmentType.PANTS, GarmentType.SHOES), outfit.parts)

        // 取消到只剩一个：回到单一类别
        val pants = outfit.toggle(GarmentType.TOP).toggle(GarmentType.SHOES)
        assertEquals(TryOnSpec(type = GarmentType.PANTS), pants)
        assertFalse(pants.multiPart)
        assertEquals(TryOnSpec(), pants.toggle(GarmentType.PANTS), "全部取消就是自动")

        // “自动”“不参与试穿”清掉多选
        assertEquals(TryOnSpec(type = GarmentType.NONE), outfit.toggle(GarmentType.NONE))
        assertEquals(TryOnSpec(), outfit.toggle(GarmentType.AUTO))
        assertEquals(emptyList(), TryOnSpec(type = GarmentType.NONE).chosenTypes)

        // 识别到的各件衣物与位置不受影响
        val detected = listOf(TryOnPart(GarmentType.TOP, name = "白T"))
        assertEquals(detected, TryOnSpec(detected = detected).toggle(GarmentType.TOP).toggle(GarmentType.PANTS).detected)
    }

    /** “自动”识别出几类时它们显示为已勾选：点选以它们为起点，取消一类即改为手动选择其余几类 */
    @Test
    fun togglingFromAutoTypes() {
        val auto = listOf(GarmentType.TOP, GarmentType.PANTS, GarmentType.SHOES)
        val spec = TryOnSpec()
        assertEquals(TryOnSpec(type = GarmentType.TOP, parts = listOf(GarmentType.TOP, GarmentType.PANTS)), spec.toggle(GarmentType.SHOES, auto))
        assertEquals(TryOnSpec(type = GarmentType.TOP, parts = auto + GarmentType.HAT), spec.toggle(GarmentType.HAT, auto))
        assertEquals(TryOnSpec(type = GarmentType.PANTS), spec.toggle(GarmentType.TOP, auto.take(2)), "只剩一类时回到单一类别")
        assertEquals(spec, spec.toggle(GarmentType.AUTO, auto), "点“自动”保持自动")
        assertEquals(TryOnSpec(type = GarmentType.NONE), spec.toggle(GarmentType.NONE, auto))
    }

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
