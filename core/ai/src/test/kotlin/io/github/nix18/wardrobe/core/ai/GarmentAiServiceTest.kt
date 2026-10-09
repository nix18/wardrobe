package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.prompt.DefaultPrompts
import io.github.nix18.wardrobe.core.ai.prompt.PromptOverrides
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.ai.prompt.PromptVariables
import io.github.nix18.wardrobe.core.ai.prompt.StyleGuide
import io.github.nix18.wardrobe.core.ai.prompt.TaxonomyContext
import io.github.nix18.wardrobe.core.ai.prompt.TemplateRenderer
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PromptTemplate
import io.github.nix18.wardrobe.core.model.TagDimension
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GarmentAiServiceTest {

    private lateinit var server: MockWebServer
    private val context = TaxonomyContext(categories = listOf("上衣", "外套", "裤装"), styles = listOf("休闲", "通勤"))
    private val image = ImagePayload(byteArrayOf(9, 9, 9), width = 1000, height = 1000)

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() = server.close()

    private fun config(model: String = "qwen-vl-max", vision: Boolean = true) = AiProviderConfig(
        id = "p",
        name = "Test",
        apiFormat = ApiFormat.CHAT_COMPLETIONS,
        baseUrl = server.url("/v1").toString(),
        apiKey = "k",
        model = model,
        supportsVision = vision,
    )

    /** 构造一个 Chat Completions 响应，content 为给定文本 */
    private fun reply(content: String): MockResponse {
        val body = buildJsonObject {
            put("choices", buildJsonArray {
                add(buildJsonObject { putJsonObject("message") { put("content", content) } })
            })
        }
        return MockResponse.Builder().code(200).body(body.toString()).build()
    }

    private fun service(overrides: PromptOverrides = PromptOverrides.NONE) =
        GarmentAiService(OkHttpClient(), PromptResolver(overrides))

    @Test
    fun analyze_mapsCategoryAndStylesToUserOptions() = runTest {
        server.enqueue(
            reply(
                """```json
                {"name":"灰色连帽卫衣","category":"上衣类","styles":["休闲风","街头"],"garment_type":"TOP",
                 "tags":{"color":["灰色"],"neckline":["连帽"]},"description":"胸前白色字母印花"}
                ```""",
            ),
        )
        val analysis = service().analyze(config(), image, context)
        assertEquals("灰色连帽卫衣", analysis.name)
        assertEquals(listOf("上衣"), analysis.categories)
        assertEquals(listOf("休闲"), analysis.styles)
        assertEquals(listOf("连帽"), analysis.tags[TagDimension.NECKLINE])
        assertEquals("qwen-vl-max", analysis.model)

        // 中文家族模板 + 用户类别写进了提示词
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        val userText = body["messages"]!!.jsonArray[1].jsonObject["content"]!!.jsonArray[0].jsonObject["text"]!!.jsonPrimitive.content
        assertTrue(userText.contains("上衣、外套、裤装"))
        assertTrue(userText.contains("相对坐标"), "Qwen 家族应附带 bbox 坐标说明")
    }

    @Test
    fun analyze_dropsStylesThatContradictTheModelsOwnStyleJudgement() = runTest {
        server.enqueue(
            reply(
                """{"name":"黑色不对称解构外套","category":"外套","styles":["复古"],"garment_type":"OUTERWEAR",
                 "tags":{"style":["前卫","解构"]},"description":"左右不对称下摆"}""",
            ),
        )
        val styles = listOf("休闲", "复古", "前卫", "街头")
        val analysis = service().analyze(config(), image, context.copy(styles = styles))
        assertEquals(listOf("前卫"), analysis.styles)

        // 提示词带有风格说明，并把复古与前卫区分开
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        val userText = body["messages"]!!.jsonArray[1].jsonObject["content"]!!.jsonArray[0].jsonObject["text"]!!.jsonPrimitive.content
        assertTrue(userText.contains("不等于复古"))
        assertTrue(userText.contains("前卫："))
    }

    @Test
    fun analyze_keepsAllMatchingCategories() = runTest {
        server.enqueue(reply("""{"name":"白色牛津纺衬衫","categories":["上衣","衬衫","不存在的类别"],"tags":{}}"""))
        val analysis = service().analyze(config(), image, context.copy(categories = listOf("上衣", "衬衫", "外套")))
        assertEquals(listOf("上衣", "衬衫"), analysis.categories)
    }

    @Test
    fun resolveStyles() {
        val user = listOf("休闲", "简约", "复古", "前卫", "我的通勤风")
        // 与 tags.style 不符的选择被去掉，tags.style 中能对应上的补上
        assertEquals(listOf("前卫"), GarmentAiService.resolveStyles(listOf("复古"), listOf("先锋设计"), user))
        assertEquals(listOf("复古", "休闲"), GarmentAiService.resolveStyles(listOf("复古"), listOf("vintage", "日常休闲"), user))
        // 同义词：极简 → 简约
        assertEquals(listOf("简约"), GarmentAiService.resolveStyles(listOf("简约"), listOf("极简"), user))
        // tags.style 为空（自定义旧模板）时只做名称对应
        assertEquals(listOf("休闲", "复古"), GarmentAiService.resolveStyles(listOf("休闲风", "复古", "不存在"), emptyList(), user))
        // 用户自定义的风格名也能对应
        assertEquals(listOf("我的通勤风"), GarmentAiService.resolveStyles(listOf("我的通勤风"), listOf("我的通勤风"), user))
        // 都对应不上时输出空，而不是硬凑
        assertEquals(emptyList(), GarmentAiService.resolveStyles(listOf("复古"), listOf("暗黑"), user))
        // 最多 3 个
        assertEquals(3, GarmentAiService.resolveStyles(emptyList(), listOf("休闲", "简约", "复古", "前卫"), user).size)
    }

    @Test
    fun styleGuideListsUserStylesWithDefinitions() {
        val block = StyleGuide.promptBlock(listOf("复古", "我的自定义风格"))
        assertTrue(block.lines().any { it.contains("复古：") })
        assertTrue(block.lines().any { it.trim() == "- 我的自定义风格" })
        assertTrue(block.contains("前卫："), "常用风格词也带定义，便于模型判断")
    }

    @Test
    fun analyze_invalidJson_sendsCorrectionRound() = runTest {
        server.enqueue(reply("这是一件灰色卫衣。"))
        server.enqueue(reply("""{"name":"灰色卫衣","tags":{"color":["灰色"]}}"""))
        val analysis = service().analyze(config(), image, context)
        assertEquals("灰色卫衣", analysis.name)
        assertEquals(2, server.requestCount)

        server.takeRequest()
        val second = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        val messages = second["messages"]!!.jsonArray
        assertEquals("assistant", messages[2].jsonObject["role"]!!.jsonPrimitive.content)
    }

    @Test
    fun analyze_withoutVision_fails() = runTest {
        val error = assertFailsWith<AiException> { service().analyze(config(vision = false), image, context) }
        assertEquals(AiException.Kind.UNSUPPORTED, error.kind)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun compare_sendsBothImagesInOrder() = runTest {
        server.enqueue(reply("""{"same":true,"confidence":0.9,"reason":"图案位置一致"}"""))
        val verdict = service().compare(
            config(),
            CompareSubject(image, "名称：A"),
            CompareSubject(ImagePayload(byteArrayOf(7)), "名称：B"),
        )
        assertTrue(verdict.same)
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        val parts = body["messages"]!!.jsonArray[1].jsonObject["content"]!!.jsonArray
        assertEquals(5, parts.size)
        assertTrue(parts[0].jsonObject["text"]!!.jsonPrimitive.content.contains("名称：A"))
        assertEquals("image_url", parts[2].jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals("image_url", parts[4].jsonObject["type"]!!.jsonPrimitive.content)
    }

    @Test
    fun compare_textOnly_capsConfidence() = runTest {
        server.enqueue(reply("""{"same":true,"confidence":0.99}"""))
        val verdict = service().compare(config(vision = false), CompareSubject(image, "A"), CompareSubject(image, "B"))
        assertTrue(verdict.same)
        assertEquals(0.6f, verdict.confidence, 1e-4f)
    }

    @Test
    fun userOverride_isUsed() = runTest {
        server.enqueue(reply("""{"category":"外套","tags":{"season":["冬"]}}"""))
        val overrides = PromptOverrides { family, task ->
            if (family == ModelFamily.DEEPSEEK && task == AiTask.PARSE_QUERY) PromptTemplate("SYS", "Q={{query}}") else null
        }
        val q = service(overrides).parseQuery(config(model = "deepseek-v4-flash"), "冬天的外套", context)
        assertEquals("外套", q.category)
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        val messages = body["messages"]!!.jsonArray
        assertEquals("SYS", messages[0].jsonObject["content"]!!.jsonPrimitive.content)
        assertEquals("Q=冬天的外套", messages[1].jsonObject["content"]!!.jsonPrimitive.content)
    }

    @Test
    fun defaultTemplates_haveNoUnknownVariables() {
        ModelFamily.entries.forEach { family ->
            AiTask.entries.forEach { task ->
                val template = DefaultPrompts.get(family, task)
                val known = PromptVariables.documentation.getValue(task).map { it.first }.toSet()
                val used = TemplateRenderer.placeholders(template.system) + TemplateRenderer.placeholders(template.user)
                assertTrue(known.containsAll(used), "$family/$task 使用了未登记的变量：${used - known}")
                // DeepSeek / 通义的 JSON 模式要求提示词包含 json 字样（图像任务不输出 JSON）
                if (!task.generatesImage) assertTrue((template.system + template.user).contains("json", ignoreCase = true))
            }
        }
    }

    @Test
    fun matchOption() {
        assertEquals("上衣", GarmentAiService.matchOption("上衣", listOf("上衣", "外套")))
        assertEquals("外套", GarmentAiService.matchOption("羽绒外套", listOf("上衣", "外套")))
        assertEquals(null, GarmentAiService.matchOption("帽子", listOf("上衣", "外套")))
        assertFalse(GarmentAiService.matchOption(null, listOf("上衣")) != null)
    }
}
