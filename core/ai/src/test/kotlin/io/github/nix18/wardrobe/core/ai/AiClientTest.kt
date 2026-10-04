package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.AuthStyle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AiClientTest {

    private lateinit var server: MockWebServer
    private val http = OkHttpClient()
    private val image = ContentPart.Image(byteArrayOf(1, 2, 3), "image/jpeg")

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun config(format: ApiFormat, model: String = "test-model", extra: AiProviderConfig.() -> AiProviderConfig = { this }) =
        AiProviderConfig(
            id = "p1",
            name = "Test",
            apiFormat = format,
            baseUrl = server.url("/v1").toString(),
            apiKey = "sk-test",
            model = model,
            temperature = 0.2,
        ).extra()

    private fun json(body: String) = MockResponse.Builder().code(200).setHeader("Content-Type", "application/json").body(body).build()

    private fun requestJson(): JsonObject {
        val recorded = server.takeRequest()
        return LenientJson.parseToJsonElement(recorded.body!!.utf8()).jsonObject
    }

    private fun visionRequest() = ChatRequest(
        system = "sys",
        messages = listOf(ChatMessage.user(ContentPart.Text("describe"), image)),
        jsonMode = true,
    )

    @Test
    fun chatCompletions_buildsRequestAndParsesResponse() = runTest {
        server.enqueue(
            json(
                """{"id":"1","model":"test-model","choices":[{"index":0,"finish_reason":"stop",
                "message":{"role":"assistant","content":"{\"a\":1}","reasoning_content":"think"}}],
                "usage":{"prompt_tokens":10,"completion_tokens":5}}""",
            ),
        )
        val result = AiClient(config(ApiFormat.CHAT_COMPLETIONS), http).chat(visionRequest())

        assertEquals("{\"a\":1}", result.text)
        assertEquals("think", result.reasoning)
        assertEquals(10, result.usage?.inputTokens)

        val recorded = server.takeRequest()
        assertEquals("/v1/chat/completions", recorded.url.encodedPath)
        assertEquals("Bearer sk-test", recorded.headers["Authorization"])
        val body = LenientJson.parseToJsonElement(recorded.body!!.utf8()).jsonObject
        val messages = body["messages"]!!.jsonArray
        assertEquals("system", messages[0].jsonObject["role"]!!.jsonPrimitive.content)
        val content = messages[1].jsonObject["content"]!!.jsonArray
        assertEquals("text", content[0].jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals("image_url", content[1].jsonObject["type"]!!.jsonPrimitive.content)
        assertTrue(content[1].jsonObject["image_url"]!!.jsonObject["url"]!!.jsonPrimitive.content.startsWith("data:image/jpeg;base64,"))
        assertEquals("json_object", body["response_format"]!!.jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals(0.2, body["temperature"]!!.jsonPrimitive.content.toDouble())
    }

    @Test
    fun chatCompletions_contentPartsArray() = runTest {
        server.enqueue(json("""{"choices":[{"message":{"content":[{"type":"text","text":"he"},{"type":"text","text":"llo"}]}}]}"""))
        val result = AiClient(config(ApiFormat.CHAT_COMPLETIONS), http).chat(visionRequest())
        assertEquals("hello", result.text)
    }

    @Test
    fun responses_buildsRequestAndParsesResponse() = runTest {
        server.enqueue(
            json(
                """{"id":"r1","status":"completed","model":"test-model","output":[
                {"type":"reasoning","summary":[{"type":"summary_text","text":"thinking"}]},
                {"type":"message","role":"assistant","content":[{"type":"output_text","text":"done"}]}],
                "usage":{"input_tokens":7,"output_tokens":3}}""",
            ),
        )
        val result = AiClient(config(ApiFormat.RESPONSES), http).chat(visionRequest())
        assertEquals("done", result.text)
        assertEquals("thinking", result.reasoning)
        assertEquals(3, result.usage?.outputTokens)

        val recorded = server.takeRequest()
        assertEquals("/v1/responses", recorded.url.encodedPath)
        val body = LenientJson.parseToJsonElement(recorded.body!!.utf8()).jsonObject
        assertEquals("sys", body["instructions"]!!.jsonPrimitive.content)
        val content = body["input"]!!.jsonArray[0].jsonObject["content"]!!.jsonArray
        assertEquals("input_text", content[0].jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals("input_image", content[1].jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals("json_object", body["text"]!!.jsonObject["format"]!!.jsonObject["type"]!!.jsonPrimitive.content)
        // 非 OpenAI 官方地址不发送 store
        assertNull(body["store"])
    }

    @Test
    fun anthropicMessages_buildsRequestAndParsesResponse() = runTest {
        server.enqueue(
            json(
                """{"id":"m1","type":"message","model":"claude-x","stop_reason":"end_turn",
                "content":[{"type":"thinking","thinking":"hmm"},{"type":"text","text":"answer"}],
                "usage":{"input_tokens":11,"output_tokens":2}}""",
            ),
        )
        val result = AiClient(config(ApiFormat.ANTHROPIC_MESSAGES, model = "claude-x"), http).chat(visionRequest())
        assertEquals("answer", result.text)
        assertEquals("hmm", result.reasoning)
        assertEquals("end_turn", result.finishReason)

        val recorded = server.takeRequest()
        assertEquals("/v1/messages", recorded.url.encodedPath)
        assertEquals("sk-test", recorded.headers["x-api-key"])
        assertEquals("2023-06-01", recorded.headers["anthropic-version"])
        assertNull(recorded.headers["Authorization"])
        val body = LenientJson.parseToJsonElement(recorded.body!!.utf8()).jsonObject
        assertEquals(2048, body["max_tokens"]!!.jsonPrimitive.content.toInt())
        assertEquals("sys", body["system"]!!.jsonPrimitive.content)
        val content = body["messages"]!!.jsonArray[0].jsonObject["content"]!!.jsonArray
        val source = content[1].jsonObject["source"]!!.jsonObject
        assertEquals("base64", source["type"]!!.jsonPrimitive.content)
        assertEquals("AQID", source["data"]!!.jsonPrimitive.content)
        assertNull(body["response_format"])
    }

    @Test
    fun anthropicMessages_bearerOverride() = runTest {
        server.enqueue(json("""{"content":[{"type":"text","text":"ok"}]}"""))
        AiClient(config(ApiFormat.ANTHROPIC_MESSAGES) { copy(authStyle = AuthStyle.BEARER) }, http).chat(visionRequest())
        val recorded = server.takeRequest()
        assertEquals("Bearer sk-test", recorded.headers["Authorization"])
        assertNull(recorded.headers["x-api-key"])
    }

    @Test
    fun jsonModeRejected_retriesWithoutJsonMode() = runTest {
        server.enqueue(MockResponse.Builder().code(400).body("""{"error":{"message":"response_format is not supported"}}""").build())
        server.enqueue(json("""{"choices":[{"message":{"content":"plain"}}]}"""))
        val result = AiClient(config(ApiFormat.CHAT_COMPLETIONS), http).chat(visionRequest())
        assertEquals("plain", result.text)

        val first = requestJson()
        val second = requestJson()
        assertTrue(first.containsKey("response_format"))
        assertFalse(second.containsKey("response_format"))
    }

    @Test
    fun serverError_isRetried() = runTest {
        server.enqueue(MockResponse.Builder().code(503).setHeader("Retry-After", "0").body("busy").build())
        server.enqueue(json("""{"choices":[{"message":{"content":"ok"}}]}"""))
        val result = AiClient(config(ApiFormat.CHAT_COMPLETIONS), http).chat(visionRequest())
        assertEquals("ok", result.text)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun authError_notRetried_andMessageExtracted() = runTest {
        server.enqueue(MockResponse.Builder().code(401).body("""{"error":{"message":"Invalid API key","type":"auth"}}""").build())
        val error = assertFailsWith<AiException> {
            AiClient(config(ApiFormat.CHAT_COMPLETIONS), http).chat(visionRequest())
        }
        assertEquals(AiException.Kind.AUTH, error.kind)
        assertEquals("Invalid API key", error.message)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun errorInSuccessfulResponse_isDetected() = runTest {
        server.enqueue(json("""{"error":{"code":"InvalidParameter","message":"model not found"}}"""))
        val error = assertFailsWith<AiException> {
            AiClient(config(ApiFormat.CHAT_COMPLETIONS) { copy(jsonMode = false) }, http).chat(visionRequest())
        }
        assertEquals("model not found", error.message)
    }

    @Test
    fun extraBody_deepMergedAndNullRemoves() = runTest {
        server.enqueue(json("""{"choices":[{"message":{"content":"ok"}}]}"""))
        val cfg = config(ApiFormat.CHAT_COMPLETIONS) {
            copy(extraBody = """{"enable_thinking": false, "temperature": null, "response_format": {"strict": true}}""")
        }
        AiClient(cfg, http).chat(visionRequest())
        val body = requestJson()
        assertEquals("false", body["enable_thinking"]!!.jsonPrimitive.content)
        assertFalse(body.containsKey("temperature"))
        val format = body["response_format"]!!.jsonObject
        assertEquals("json_object", format["type"]!!.jsonPrimitive.content)
        assertEquals("true", format["strict"]!!.jsonPrimitive.content)
    }

    @Test
    fun invalidExtraBody_isConfigError() = runTest {
        val cfg = config(ApiFormat.CHAT_COMPLETIONS) { copy(extraBody = "not json") }
        val error = assertFailsWith<AiException> { AiClient(cfg, http).chat(visionRequest()) }
        assertEquals(AiException.Kind.CONFIG, error.kind)
    }

    @Test
    fun gpt5_omitsTemperature_andUsesMaxCompletionTokens() = runTest {
        server.enqueue(json("""{"choices":[{"message":{"content":"ok"}}]}"""))
        val cfg = config(ApiFormat.CHAT_COMPLETIONS, model = "gpt-5-mini") { copy(maxTokens = 500) }
        AiClient(cfg, http).chat(visionRequest())
        val body = requestJson()
        assertFalse(body.containsKey("temperature"))
        assertEquals(500, body["max_completion_tokens"]!!.jsonPrimitive.content.toInt())
    }

    @Test
    fun listModels_parsesData() = runTest {
        server.enqueue(json("""{"object":"list","data":[{"id":"b-model"},{"id":"a-model"}]}"""))
        val models = AiClient(config(ApiFormat.CHAT_COMPLETIONS), http).listModels()
        assertEquals(listOf("a-model", "b-model"), models)
        assertEquals("/v1/models", server.takeRequest().url.encodedPath)
    }

    @Test
    fun customHeaders_areSent() = runTest {
        server.enqueue(json("""{"choices":[{"message":{"content":"ok"}}]}"""))
        val cfg = config(ApiFormat.CHAT_COMPLETIONS) { copy(extraHeaders = mapOf("X-Title" to "Wardrobe")) }
        AiClient(cfg, http).chat(visionRequest())
        assertEquals("Wardrobe", server.takeRequest().headers["X-Title"])
    }

    /** 先返回响应头、迟迟不写响应体（不少服务和网关在生成完成后才写响应体）：超时发生在读取响应体时 */
    private fun slowBody(body: String) = MockResponse.Builder()
        .code(200)
        .setHeader("Content-Type", "application/json")
        .bodyDelay(3, TimeUnit.SECONDS)
        .body(body)
        .build()

    @Test
    fun timeoutWhileReadingBody_isRetriedWhenEnabled() = runTest {
        server.enqueue(slowBody("""{"choices":[{"message":{"content":"late"}}]}"""))
        server.enqueue(json("""{"choices":[{"message":{"content":"ok"}}]}"""))
        val cfg = config(ApiFormat.CHAT_COMPLETIONS) { copy(timeoutSeconds = 1, maxRetries = 1, retryOnTimeout = true) }
        assertEquals("ok", AiClient(cfg, http).chat(visionRequest()).text)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun timeoutWhileReadingBody_isReportedAsTimeout() = runTest {
        server.enqueue(slowBody("""{"choices":[{"message":{"content":"late"}}]}"""))
        val cfg = config(ApiFormat.CHAT_COMPLETIONS) { copy(timeoutSeconds = 1, maxRetries = 2, retryOnTimeout = false) }
        val error = assertFailsWith<AiException> { AiClient(cfg, http).chat(visionRequest()) }
        assertEquals(AiException.Kind.TIMEOUT, error.kind)
        assertTrue("本机超时设置 1 秒" in error.message.orEmpty(), error.message)
        assertEquals(1, server.requestCount)
    }
}
