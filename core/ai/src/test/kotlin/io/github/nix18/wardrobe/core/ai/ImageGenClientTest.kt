package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.image.ImageAspect
import io.github.nix18.wardrobe.core.ai.image.ImageGenClient
import io.github.nix18.wardrobe.core.ai.image.ImageGenRequest
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.FilterInputStream
import java.io.InputStream
import java.net.InetAddress
import java.net.Socket
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ImageGenClientTest {

    private lateinit var server: MockWebServer
    private val http = OkHttpClient()

    /** 最小的 PNG 文件头 + 若干字节，足够让类型识别生效 */
    private val png = byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte(), 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3)
    private val pngBase64 = Base64.getEncoder().encodeToString(png)
    private val model = ImagePayload(byteArrayOf(1, 2, 3), "image/jpeg")
    private val garment = ImagePayload(byteArrayOf(4, 5, 6), "image/jpeg")

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun config(format: ApiFormat, base: String = server.url("/v1").toString(), model: String = "img-model", extraBody: String = "") =
        AiProviderConfig(id = "p", name = "Img", apiFormat = format, baseUrl = base, apiKey = "sk-test", model = model, extraBody = extraBody)

    private fun json(body: String, code: Int = 200) =
        MockResponse.Builder().code(code).setHeader("Content-Type", "application/json").body(body).build()

    private fun RecordedRequest.json(): JsonObject = LenientJson.parseToJsonElement(body!!.utf8()).jsonObject

    private fun request(vararg images: ImagePayload) = ImageGenRequest("换上衣服", images.toList())

    @Test
    fun ark_sendsDataUrisAndDecodesBase64() = runTest {
        server.enqueue(json("""{"model":"seedream","data":[{"b64_json":"$pngBase64","size":"1728x2304"}],"usage":{"generated_images":1}}"""))
        val result = ImageGenClient(config(ApiFormat.ARK_IMAGES), http).generate(request(model, garment))

        assertContentEquals(png, result.first.bytes)
        assertEquals("image/png", result.first.mimeType)
        val recorded = server.takeRequest()
        assertEquals("/v1/images/generations", recorded.url.encodedPath)
        assertEquals("Bearer sk-test", recorded.headers["Authorization"])
        val body = recorded.json()
        val images = body["image"]!!.jsonArray
        assertEquals(2, images.size)
        assertTrue(images[0].jsonPrimitive.content.startsWith("data:image/jpeg;base64,"))
        assertEquals("b64_json", body["response_format"]!!.jsonPrimitive.content)
        assertEquals("false", body["watermark"]!!.jsonPrimitive.content)
    }

    @Test
    fun ark_singleImageIsStringAndExtraBodyMerges() = runTest {
        server.enqueue(json("""{"data":[{"b64_json":"$pngBase64"}]}"""))
        ImageGenClient(config(ApiFormat.ARK_IMAGES, extraBody = """{"size":"1728x2304","watermark":null}"""), http).generate(request(model))

        val body = server.takeRequest().json()
        assertTrue(body["image"]!!.jsonPrimitive.content.startsWith("data:"))
        assertEquals("1728x2304", body["size"]!!.jsonPrimitive.content)
        assertNull(body["watermark"])
    }

    @Test
    fun ark_perImageErrorBecomesFailureMessage() = runTest {
        server.enqueue(json("""{"data":[{"error":{"code":"OutputImageSensitiveContentDetected","message":"输出图片可能包含敏感信息"}}]}"""))
        val e = assertFailsWith<AiException> { ImageGenClient(config(ApiFormat.ARK_IMAGES), http).generate(request(model)) }
        assertEquals(AiException.Kind.EMPTY_RESPONSE, e.kind)
        assertTrue(e.message!!.contains("敏感"))
    }

    @Test
    fun openAi_editsUsesMultipartWithImageArray() = runTest {
        server.enqueue(json("""{"created":1,"data":[{"b64_json":"$pngBase64"}]}"""))
        ImageGenClient(config(ApiFormat.OPENAI_IMAGES, extraBody = """{"quality":"high"}"""), http).generate(request(model, garment))

        val recorded = server.takeRequest()
        assertEquals("/v1/images/edits", recorded.url.encodedPath)
        assertTrue(recorded.headers["Content-Type"]!!.startsWith("multipart/form-data"))
        val text = recorded.body!!.utf8()
        assertEquals(2, Regex("name=\"image\\[]\"").findAll(text).count())
        assertTrue(text.contains("name=\"quality\""))
        assertTrue(text.contains("1024x1536"))
    }

    /** 画布按模型选：gpt-image-2、Seedream 4 起支持任意尺寸，尽量大一些（脸上分到的像素更多） */
    @Test
    fun sizesFollowTheModel() = runTest {
        suspend fun sizeOf(format: ApiFormat, model: String, aspect: ImageAspect): String {
            server.enqueue(json("""{"data":[{"b64_json":"$pngBase64"}]}"""))
            ImageGenClient(config(format, model = model), http).generate(ImageGenRequest("模特", aspect = aspect))
            return server.takeRequest().json()["size"]!!.jsonPrimitive.content
        }
        assertEquals("1536x2048", sizeOf(ApiFormat.OPENAI_IMAGES, "gpt-image-2.5", ImageAspect.PORTRAIT))
        assertEquals("3072x1536", sizeOf(ApiFormat.OPENAI_IMAGES, "openai/gpt-image-2", ImageAspect.SHEET))
        assertEquals("1024x1536", sizeOf(ApiFormat.OPENAI_IMAGES, "gpt-image-1", ImageAspect.PORTRAIT))
        assertEquals("1536x1024", sizeOf(ApiFormat.OPENAI_IMAGES, "gpt-image-1.5", ImageAspect.SHEET))
        assertEquals("1728x2304", sizeOf(ApiFormat.ARK_IMAGES, "doubao-seedream-4-0-250828", ImageAspect.PORTRAIT))
        assertEquals("2944x1472", sizeOf(ApiFormat.ARK_IMAGES, "doubao-seedream-5-0-pro", ImageAspect.SHEET))
        assertEquals("2K", sizeOf(ApiFormat.ARK_IMAGES, "doubao-seedream-3-0-t2i", ImageAspect.PORTRAIT))
    }

    @Test
    fun gemini3AsksForA2kSheet() = runTest {
        server.enqueue(json("""{"candidates":[{"content":{"parts":[{"inlineData":{"mimeType":"image/png","data":"$pngBase64"}}]}}]}"""))
        ImageGenClient(config(ApiFormat.GEMINI_IMAGE, base = server.url("/").toString(), model = "gemini-3-pro-image-preview"), http)
            .generate(ImageGenRequest("模特", aspect = ImageAspect.SHEET))
        val image = server.takeRequest().json()["generationConfig"]!!.jsonObject["imageConfig"]!!.jsonObject
        assertEquals("16:9", image["aspectRatio"]!!.jsonPrimitive.content)
        assertEquals("2K", image["imageSize"]!!.jsonPrimitive.content)
    }

    @Test
    fun openAi_generationsWithoutImagesUsesJson() = runTest {
        server.enqueue(json("""{"data":[{"url":"${server.url("/files/out.png")}"}]}"""))
        server.enqueue(MockResponse.Builder().code(200).body(Buffer().write(png)).build())
        val result = ImageGenClient(config(ApiFormat.OPENAI_IMAGES), http).generate(ImageGenRequest("一个模特"))

        assertContentEquals(png, result.first.bytes)
        val first = server.takeRequest()
        assertEquals("/v1/images/generations", first.url.encodedPath)
        assertEquals("1024x1536", first.json()["size"]!!.jsonPrimitive.content)
        // 结果链接下载时不附带鉴权头
        val download = server.takeRequest()
        assertEquals("/files/out.png", download.url.encodedPath)
        assertNull(download.headers["Authorization"])
    }

    @Test
    fun gemini_usesNativeEndpointAndReadsInlineData() = runTest {
        server.enqueue(
            json(
                """{"candidates":[{"content":{"parts":[{"text":"好的"},{"inlineData":{"mimeType":"image/png","data":"$pngBase64"}}]},
                "finishReason":"STOP"}]}""",
            ),
        )
        val result = ImageGenClient(config(ApiFormat.GEMINI_IMAGE, base = server.url("/").toString(), model = "gemini-2.5-flash-image"), http)
            .generate(request(model, garment))

        assertContentEquals(png, result.first.bytes)
        assertEquals("好的", result.text)
        val recorded = server.takeRequest()
        assertEquals("/v1beta/models/gemini-2.5-flash-image:generateContent", recorded.url.encodedPath)
        assertEquals("sk-test", recorded.headers["x-goog-api-key"])
        assertNull(recorded.headers["Authorization"])
        val body = recorded.json()
        val parts = body["contents"]!!.jsonArray[0].jsonObject["parts"]!!.jsonArray
        assertEquals(3, parts.size)
        assertEquals("image/jpeg", parts[1].jsonObject["inlineData"]!!.jsonObject["mimeType"]!!.jsonPrimitive.content)
        val config = body["generationConfig"]!!.jsonObject
        assertEquals("3:4", config["imageConfig"]!!.jsonObject["aspectRatio"]!!.jsonPrimitive.content)
        // 2.x 模型不认识 imageSize，不传
        assertNull(config["imageConfig"]!!.jsonObject["imageSize"])
    }

    @Test
    fun gemini_blockedPromptExplainsWhy() = runTest {
        server.enqueue(json("""{"promptFeedback":{"blockReason":"SAFETY"}}"""))
        val e = assertFailsWith<AiException> {
            ImageGenClient(config(ApiFormat.GEMINI_IMAGE, model = "gemini-2.5-flash-image"), http).generate(request(model))
        }
        assertTrue(e.message!!.contains("SAFETY"))
    }

    @Test
    fun dashScope_sendsMessagesAndDownloadsResult() = runTest {
        val resultUrl = server.url("/oss/result.png")
        server.enqueue(
            json(
                """{"output":{"choices":[{"finish_reason":"stop","message":{"role":"assistant","content":[{"image":"$resultUrl"}]}}]},
                "usage":{"image_count":1},"request_id":"r1"}""",
            ),
        )
        server.enqueue(MockResponse.Builder().code(200).body(Buffer().write(png)).build())
        val result = ImageGenClient(config(ApiFormat.DASHSCOPE_IMAGE, base = server.url("/").toString(), model = "qwen-image-edit-plus"), http)
            .generate(request(model, garment))

        assertContentEquals(png, result.first.bytes)
        val recorded = server.takeRequest()
        assertEquals("/api/v1/services/aigc/multimodal-generation/generation", recorded.url.encodedPath)
        val body = recorded.json()
        val content = body["input"]!!.jsonObject["messages"]!!.jsonArray[0].jsonObject["content"]!!.jsonArray
        assertEquals(3, content.size)
        assertTrue(content[0].jsonObject["image"]!!.jsonPrimitive.content.startsWith("data:image/jpeg;base64,"))
        assertEquals("换上衣服", content[2].jsonObject["text"]!!.jsonPrimitive.content)
        // 图像编辑不传 size，输出比例跟随输入
        assertNull(body["parameters"]!!.jsonObject["size"])
    }

    @Test
    fun dashScope_httpErrorKeepsServerMessage() = runTest {
        server.enqueue(json("""{"code":"InvalidParameter","message":"url error, please check url","request_id":"x"}""", code = 400))
        val e = assertFailsWith<AiException> {
            ImageGenClient(config(ApiFormat.DASHSCOPE_IMAGE, model = "qwen-image-edit-plus"), http).generate(request(model))
        }
        assertEquals(AiException.Kind.BAD_REQUEST, e.kind)
        assertTrue(e.message!!.contains("url error"))
    }

    @Test
    fun chatImage_readsImagesArrayAndMarkdown() = runTest {
        server.enqueue(
            json(
                """{"choices":[{"message":{"role":"assistant","content":"给你","images":[{"type":"image_url","image_url":{"url":"data:image/png;base64,$pngBase64"}}]}}]}""",
            ),
        )
        val first = ImageGenClient(config(ApiFormat.CHAT_IMAGE), http).generate(request(model))
        assertContentEquals(png, first.first.bytes)
        val body = server.takeRequest().json()
        assertEquals("image", body["modalities"]!!.jsonArray[0].jsonPrimitive.content)

        server.enqueue(json("""{"choices":[{"message":{"content":"好的 ![result](data:image/png;base64,$pngBase64) 完成"}}]}"""))
        val second = ImageGenClient(config(ApiFormat.CHAT_IMAGE), http).generate(request(model))
        assertContentEquals(png, second.first.bytes)
        assertEquals("好的  完成", second.text)
    }

    @Test
    fun chatFormatIsRejected() = runTest {
        val e = assertFailsWith<AiException> { ImageGenClient(config(ApiFormat.CHAT_COMPLETIONS), http).generate(request(model)) }
        assertEquals(AiException.Kind.CONFIG, e.kind)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun textOnlyReplyIsReported() = runTest {
        server.enqueue(json("""{"choices":[{"message":{"content":"抱歉，我无法生成这张图片"}}]}"""))
        val e = assertFailsWith<AiException> { ImageGenClient(config(ApiFormat.CHAT_IMAGE), http).generate(request(model)) }
        assertEquals(AiException.Kind.EMPTY_RESPONSE, e.kind)
        assertTrue(e.message!!.contains("无法生成"))
    }

    /** 服务端一直不返回：按应用运行的时间计满超时（此处一“秒”缩短为 2 毫秒）后取消请求，报本机超时 */
    @Test
    fun timesOutByActiveTimeWhenServerNeverResponds() {
        server.enqueue(json("""{"data":[{"b64_json":"$pngBase64"}]}""").newBuilder().headersDelay(30, TimeUnit.SECONDS).build())
        val started = System.nanoTime()
        val e = assertFailsWith<AiException> {
            runBlocking { ImageGenClient(config(ApiFormat.ARK_IMAGES), http, clockTickMillis = 2).generate(request(model)) }
        }
        assertEquals(AiException.Kind.TIMEOUT, e.kind)
        val limit = ImageGenClient.MIN_TIMEOUT_SECONDS + ImageGenClient.TRANSFER_SECONDS
        assertTrue("已等待 $limit 秒（本机超时设置 $limit 秒" in e.message.orEmpty(), e.message)
        assertTrue(System.nanoTime() - started < TimeUnit.SECONDS.toNanos(10), "没有按计时器取消请求")
    }

    /**
     * 回归：await() 恢复在调用方线程，若在那里读取几 MB 的响应体，Android 主线程会抛 NetworkOnMainThreadException。
     * 用单线程调度器模拟主线程，记录所有读 socket 的线程，确认响应体不在调用方线程上读取。
     */
    @Test
    fun largeResponseIsNotReadOnCallerThread() {
        val big = Base64.getEncoder().encodeToString(png + ByteArray(2_000_000) { (it % 251).toByte() })
        server.enqueue(
            MockResponse.Builder().code(200).setHeader("Content-Type", "application/json")
                .body("""{"data":[{"b64_json":"$big"}]}""")
                .throttleBody(256 * 1024, 20, TimeUnit.MILLISECONDS)
                .build(),
        )
        val sockets = RecordingSocketFactory()
        val client = OkHttpClient.Builder().socketFactory(sockets).build()
        val main = Executors.newSingleThreadExecutor { Thread(it, "fake-main") }
        try {
            val result = runBlocking(main.asCoroutineDispatcher()) {
                ImageGenClient(config(ApiFormat.ARK_IMAGES), client).generate(request(model))
            }
            assertEquals(2_000_000 + png.size, result.first.bytes.size)
            assertTrue(sockets.readThreads.isNotEmpty())
            // 协程调试模式下线程名会带 “@coroutine#n” 后缀
            assertFalse(sockets.readThreads.any { it.startsWith("fake-main") }, "在调用方线程读取了网络数据：${sockets.readThreads}")
        } finally {
            main.shutdown()
        }
    }

    /** 记录读取 socket 数据的线程名 */
    private class RecordingSocketFactory : SocketFactory() {
        val readThreads: MutableSet<String> = ConcurrentHashMap.newKeySet()

        override fun createSocket(): Socket = object : Socket() {
            override fun getInputStream(): InputStream = object : FilterInputStream(super.getInputStream()) {
                override fun read(): Int {
                    readThreads += Thread.currentThread().name
                    return super.read()
                }

                override fun read(b: ByteArray, off: Int, len: Int): Int {
                    readThreads += Thread.currentThread().name
                    return super.read(b, off, len)
                }
            }
        }

        override fun createSocket(host: String, port: Int): Socket = throw UnsupportedOperationException()
        override fun createSocket(host: String, port: Int, localHost: InetAddress, localPort: Int): Socket = throw UnsupportedOperationException()
        override fun createSocket(host: InetAddress, port: Int): Socket = throw UnsupportedOperationException()
        override fun createSocket(address: InetAddress, port: Int, localAddress: InetAddress, localPort: Int): Socket =
            throw UnsupportedOperationException()
    }

    @Test
    fun rateLimitIsRetriedOnce() = runTest {
        server.enqueue(MockResponse.Builder().code(429).setHeader("Retry-After", "0").body("""{"error":{"message":"slow down"}}""").build())
        server.enqueue(json("""{"data":[{"b64_json":"$pngBase64"}]}"""))
        val result = ImageGenClient(config(ApiFormat.ARK_IMAGES), http).generate(request(model))
        assertContentEquals(png, result.first.bytes)
        assertEquals(2, server.requestCount)
    }
}
