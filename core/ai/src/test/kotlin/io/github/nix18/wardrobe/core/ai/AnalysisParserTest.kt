package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.TagDimension
import kotlinx.serialization.json.jsonObject
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnalysisParserTest {

    private fun obj(text: String) = LenientJson.parseToJsonElement(text).jsonObject

    @Test
    fun standardAnalysis() {
        val analysis = AnalysisParser.parseAnalysis(
            obj(
                """{"name":"白色T恤","category":"上衣","styles":["休闲"],"garment_type":"TOP",
                "tags":{"color":["白色"],"sleeve":["短袖"],"details":[],"brand":["未知"]},
                "description":"纯白","bbox":[0.1,0.2,0.9,0.95]}""",
            ),
        )
        assertEquals("白色T恤", analysis.name)
        assertEquals(listOf("上衣"), analysis.categories)
        assertEquals(GarmentType.TOP, analysis.garmentType)
        assertEquals(listOf("白色"), analysis.tags[TagDimension.COLOR])
        assertTrue(analysis.tags[TagDimension.BRAND].isEmpty(), "“未知”应被过滤")
        assertEquals("纯白", analysis.tags.description)
        assertEquals(0.9f, analysis.bbox!!.right)
    }

    /** 照片里的各件衣物：认不出类别、不参与试穿的去掉，同一类保留不同的衣物，坐标与主体一样兼容 0~1000 */
    @Test
    fun partsOfAnOutfitPhoto() {
        val analysis = AnalysisParser.parseAnalysis(
            obj(
                """{"name":"白T","garment_type":"TOP","bbox":[0.2,0.1,0.8,0.5],"parts":[
                {"garment_type":"TOP","name":"白色圆领T恤","bbox":[0.2,0.1,0.8,0.5]},
                {"garment_type":"PANTS","name":"蓝色直筒牛仔裤","bbox":[250,450,750,950]},
                {"garment_type":"jeans","name":"重复的裤子"},
                {"garment_type":"NONE","name":"背景里的椅子"},
                {"garment_type":"???"},
                {"type":"SHOES","name":"白色运动鞋"}]}""",
            ),
        )
        assertEquals(listOf(GarmentType.TOP, GarmentType.PANTS, GarmentType.PANTS, GarmentType.SHOES), analysis.parts.map { it.type })
        assertEquals("蓝色直筒牛仔裤", analysis.parts[1].name)
        assertEquals(0.45f, analysis.parts[1].bbox!!.top)
        assertNull(analysis.parts[3].bbox)
        assertEquals(4, analysis.parts.map { it.id }.toSet().size)
        assertTrue(analysis.parts.all { it.id.isNotBlank() })
        assertTrue(AnalysisParser.parseAnalysis(obj("""{"name":"白T"}""")).parts.isEmpty(), "旧模板没有 parts")
    }

    @Test
    fun multipleCategories() {
        val analysis = AnalysisParser.parseAnalysis(obj("""{"categories":["上衣","衬衫","上衣",null],"category":"外套"}"""))
        assertEquals(listOf("上衣", "衬衫"), analysis.categories, "categories 优先，去重并忽略 null")
        assertTrue(AnalysisParser.parseAnalysis(obj("""{"category":null}""")).categories.isEmpty())
    }

    @Test
    fun lenientShapes() {
        val analysis = AnalysisParser.parseAnalysis(
            obj(
                """{"名称":"牛仔外套","类别":["外套"],"garment_type":"夹克",
                "标签":{"颜色":"蓝色，白色","材质":"牛仔"},"bbox":[100,50,900,1000]}""",
            ),
        )
        assertEquals("牛仔外套", analysis.name)
        assertEquals(listOf("外套"), analysis.categories)
        assertEquals(GarmentType.OUTERWEAR, analysis.garmentType)
        assertEquals(listOf("蓝色", "白色"), analysis.tags[TagDimension.COLOR])
        assertEquals(listOf("牛仔"), analysis.tags[TagDimension.MATERIAL])
        val box = assertNotNull(analysis.bbox)
        assertEquals(0.1f, box.left, 1e-4f)
        assertEquals(1.0f, box.bottom, 1e-4f)
    }

    @Test
    fun pixelBoxUsesImageSize() {
        val box = AnalysisParser.parseBox(obj("""{"b":[200,100,1800,1500]}""")["b"], 2000, 1600)
        assertNotNull(box)
        assertEquals(0.1f, box.left, 1e-4f)
        assertEquals(0.9375f, box.bottom, 1e-4f)
    }

    @Test
    fun invalidBoxDropped() {
        assertNull(AnalysisParser.parseBox(obj("""{"b":[0.9,0.1,0.2,0.8]}""")["b"], null, null))
        assertNull(AnalysisParser.parseBox(obj("""{"b":[1,2,3]}""")["b"], null, null))
    }

    @Test
    fun verdictVariants() {
        val v1 = AnalysisParser.parseVerdict(obj("""{"same":true,"confidence":0.92,"reason":"一致","differences":[]}"""))
        assertTrue(v1.same)
        assertEquals(0.92f, v1.confidence, 1e-4f)

        val v2 = AnalysisParser.parseVerdict(obj("""{"是否同一件":"否","置信度":"85%","原因":"颜色不同","差异":"颜色、领型"}"""))
        assertFalse(v2.same)
        assertEquals(0.85f, v2.confidence, 1e-4f)
        assertEquals(listOf("颜色", "领型"), v2.differences)

        val v3 = AnalysisParser.parseVerdict(obj("""{"same":"yes","confidence":90}"""))
        assertTrue(v3.same)
        assertEquals(0.9f, v3.confidence, 1e-4f)
    }

    @Test
    fun queryInterpretation() {
        val q = AnalysisParser.parseQuery(
            obj("""{"category":null,"styles":["约会风"],"tags":{"season":["夏"],"occasion":["约会"]},"keywords":["轻薄"]}"""),
        )
        assertNull(q.category)
        assertEquals(listOf("夏"), q.tags[TagDimension.SEASON])
        assertEquals(listOf("轻薄"), q.keywords)
    }
}
