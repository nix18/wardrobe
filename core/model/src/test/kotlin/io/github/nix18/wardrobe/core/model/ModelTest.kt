package io.github.nix18.wardrobe.core.model

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ModelTest {

    @Test
    fun detectFamilyByModelName() {
        assertEquals(ModelFamily.GPT, ModelFamily.detect("gpt-5.4-mini"))
        assertEquals(ModelFamily.GPT, ModelFamily.detect("o4-mini"))
        assertEquals(ModelFamily.GPT, ModelFamily.detect("openai/gpt-5-mini"))
        assertEquals(ModelFamily.CLAUDE, ModelFamily.detect("claude-sonnet-5-5"))
        assertEquals(ModelFamily.DEEPSEEK, ModelFamily.detect("deepseek-v4-flash"))
        assertEquals(ModelFamily.DEEPSEEK, ModelFamily.detect("deepseek-ai/deepseek-vl2"))
        assertEquals(ModelFamily.QWEN, ModelFamily.detect("Qwen/Qwen2.5-VL-72B-Instruct"))
        assertEquals(ModelFamily.QWEN, ModelFamily.detect("qvq-max"))
        assertEquals(ModelFamily.GLM, ModelFamily.detect("glm-4.5v"))
        assertEquals(ModelFamily.DOUBAO, ModelFamily.detect("doubao-seed-1-6-vision-250815"))
        assertEquals(ModelFamily.KIMI, ModelFamily.detect("moonshot-v1-8k-vision-preview"))
        assertEquals(ModelFamily.GEMINI, ModelFamily.detect("gemini-2.5-flash"))
        assertEquals(ModelFamily.OPEN_SOURCE, ModelFamily.detect("gemma3:12b"))
        assertEquals(ModelFamily.OPEN_SOURCE, ModelFamily.detect("llava:13b"))
    }

    @Test
    fun detectFamilyByBaseUrlFallback() {
        assertEquals(ModelFamily.DOUBAO, ModelFamily.detect("ep-20250101-abcde", "https://ark.cn-beijing.volces.com/api/v3"))
        assertEquals(ModelFamily.QWEN, ModelFamily.detect("my-model", "https://dashscope.aliyuncs.com/compatible-mode/v1"))
        assertEquals(ModelFamily.GENERIC, ModelFamily.detect("my-model", "https://example.com/v1"))
    }

    @Test
    fun garmentTypeParsing() {
        assertEquals(GarmentType.DRESS, GarmentType.parse("连衣裙"))
        assertEquals(GarmentType.SKIRT, GarmentType.parse("百褶半身裙"))
        assertEquals(GarmentType.SHORTS, GarmentType.parse("牛仔短裤"))
        assertEquals(GarmentType.PANTS, GarmentType.parse("西装裤"))
        assertEquals(GarmentType.OUTERWEAR, GarmentType.parse("羽绒服"))
        assertEquals(GarmentType.TOP, GarmentType.parse("top"))
        assertEquals(GarmentType.SHOES, GarmentType.parse("SHOES"))
        assertEquals(null, GarmentType.parse(""))
    }

    @Test
    fun tagsNormalizeAndMerge() {
        val tags = GarmentTags(mapOf("color" to listOf(" 白色", "白色", ""), "pattern" to emptyList()), " 描述 ").normalized()
        assertEquals(listOf("白色"), tags[TagDimension.COLOR])
        assertTrue("pattern" !in tags.values)
        assertEquals("描述", tags.description)

        val merged = tags.mergedWith(GarmentTags.of(TagDimension.SEASON to listOf("夏")))
        assertEquals(listOf("夏"), merged[TagDimension.SEASON])
        assertEquals(listOf("白色"), merged[TagDimension.COLOR])
    }

    @Test
    fun defaultTaxonomyHasStableIds() {
        val a = DefaultTaxonomy.all(1)
        val b = DefaultTaxonomy.all(2)
        assertEquals(a.map { it.id }, b.map { it.id })
        assertEquals(a.size, a.map { it.id }.toSet().size)
    }

    @Test
    fun laterDefaultsArePartOfFreshDefaultsAndLoseToRealEdits() {
        val fresh = DefaultTaxonomy.all(100).map { it.id }.toSet()
        val later = DefaultTaxonomy.addedLater(100)
        assertTrue(later.isNotEmpty())
        assertTrue(fresh.containsAll(later.map { it.id }))
        assertTrue(later.any { it.name == "前卫" && it.kind == TaxonomyKind.STYLE })
        // 补项的修改时间很早，其他设备上的删除或修改在合并时总会胜出
        assertTrue(later.all { it.updatedAt < 100 })
    }
}
