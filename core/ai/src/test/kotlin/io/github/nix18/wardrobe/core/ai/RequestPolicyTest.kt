package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.image.ImageGenClient
import io.github.nix18.wardrobe.core.ai.image.ImageGenRequest
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Base64
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RequestPolicyTest {

    private lateinit var server: MockWebServer
    private val http = OkHttpClient()
    private val png = Base64.getEncoder().encodeToString(byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte(), 1, 2))

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun config(id: String, concurrency: Int = 2, retries: Int? = null, format: ApiFormat = ApiFormat.ARK_IMAGES) = AiProviderConfig(
        id = id,
        name = "T",
        apiFormat = format,
        baseUrl = server.url("/v1").toString(),
        apiKey = "k",
        model = "m",
        maxConcurrency = concurrency,
        maxRetries = retries,
    )

    /** 每个请求停留一会儿，记录同时在处理的最大请求数 */
    private fun slowServer(): AtomicInteger {
        val inFlight = AtomicInteger()
        val peak = AtomicInteger()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val now = inFlight.incrementAndGet()
                peak.accumulateAndGet(now) { a, b -> maxOf(a, b) }
                Thread.sleep(300)
                inFlight.decrementAndGet()
                return MockResponse.Builder().code(200).body("""{"data":[{"b64_json":"$png"}]}""").build()
            }
        }
        return peak
    }

    private fun generateInParallel(config: AiProviderConfig, count: Int) = runBlocking {
        (1..count).map { async(kotlinx.coroutines.Dispatchers.IO) { ImageGenClient(config, http).generate(ImageGenRequest("p")) } }.awaitAll()
    }

    @Test
    fun concurrencyIsLimitedPerProvider() {
        val peak = slowServer()
        generateInParallel(config("serial", concurrency = 1), 3)
        assertEquals(1, peak.get())

        peak.set(0)
        generateInParallel(config("parallel", concurrency = 3), 3)
        assertEquals(3, peak.get())
    }

    @Test
    fun changingTheLimitTakesEffect() {
        val peak = slowServer()
        generateInParallel(config("same", concurrency = 1), 2)
        assertEquals(1, peak.get())
        peak.set(0)
        generateInParallel(config("same", concurrency = 2), 2)
        assertEquals(2, peak.get())
    }

    @Test
    fun retriesFollowProviderSetting() = runTest {
        // 用 500 而不是 “503 + Retry-After: 0”：后者 OkHttp 自己会先重试一次
        repeat(4) { server.enqueue(MockResponse.Builder().code(500).body("busy").build()) }
        server.enqueue(MockResponse.Builder().code(200).body("""{"data":[{"b64_json":"$png"}]}""").build())
        ImageGenClient(config("r3", retries = 4), http).generate(ImageGenRequest("p"))
        assertEquals(5, server.requestCount)
    }

    @Test
    fun noRetryWhenDisabled() = runTest {
        server.enqueue(MockResponse.Builder().code(500).body("busy").build())
        server.enqueue(MockResponse.Builder().code(200).body("""{"data":[{"b64_json":"$png"}]}""").build())
        val e = assertFailsWith<AiException> { ImageGenClient(config("r0", retries = 0), http).generate(ImageGenRequest("p")) }
        assertEquals(AiException.Kind.SERVER, e.kind)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun authErrorsAreNotRetried() = runTest {
        server.enqueue(MockResponse.Builder().code(401).body("""{"error":{"message":"bad key"}}""").build())
        val e = assertFailsWith<AiException> { ImageGenClient(config("auth", retries = 3), http).generate(ImageGenRequest("p")) }
        assertEquals(AiException.Kind.AUTH, e.kind)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun gatewayTimeoutIsServerTimeout_andNotRetriedForImagesByDefault() = runTest {
        server.enqueue(MockResponse.Builder().code(504).body("<html>504 Gateway Time-out</html>").build())
        server.enqueue(MockResponse.Builder().code(200).body("""{"data":[{"b64_json":"$png"}]}""").build())
        val e = assertFailsWith<AiException> { ImageGenClient(config("gw", retries = 2), http).generate(ImageGenRequest("p")) }
        assertEquals(AiException.Kind.SERVER_TIMEOUT, e.kind)
        assertTrue("秒时服务端返回超时" in e.message.orEmpty(), e.message)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun relayTimeoutInsideErrorBodyIsServerTimeout() = runTest {
        server.enqueue(MockResponse.Builder().code(200).body("""{"error":{"message":"upstream request timeout"}}""").build())
        val e = assertFailsWith<AiException> { ImageGenClient(config("relay", retries = 0), http).generate(ImageGenRequest("p")) }
        assertEquals(AiException.Kind.SERVER_TIMEOUT, e.kind)
    }

    @Test
    fun httpStatusesMapToKinds() {
        assertEquals(AiException.Kind.SERVER_TIMEOUT, AiException.fromHttp(408, "", null).kind)
        assertEquals(AiException.Kind.SERVER_TIMEOUT, AiException.fromHttp(524, "A timeout occurred", null).kind)
        assertEquals(AiException.Kind.SERVER_TIMEOUT, AiException.fromHttp(502, """{"error":{"message":"DEADLINE_EXCEEDED"}}""", null).kind)
        assertEquals(AiException.Kind.SERVER_TIMEOUT, AiException.fromHttp(500, """{"message":"请求上游超时"}""", null).kind)
        assertEquals(AiException.Kind.SERVER, AiException.fromHttp(500, "internal error", null).kind)
        assertEquals(AiException.Kind.SERVER, AiException.fromHttp(503, "overloaded", null).kind)
        val e = AiException.fromHttp(504, "Gateway Time-out", null, elapsedSeconds = 201)
        assertEquals("第 201 秒时服务端返回超时：Gateway Time-out", e.message)
    }

    @Test
    fun timeoutRetryDefaultsDependOnServiceKind() {
        val timeout = AiException(AiException.Kind.TIMEOUT, "timeout")
        val image = config("img")
        val chat = config("chat", format = ApiFormat.CHAT_COMPLETIONS)
        assertFalse(RetryPolicy.shouldRetry(timeout, image))
        assertTrue(RetryPolicy.shouldRetry(timeout, chat))
        assertTrue(RetryPolicy.shouldRetry(timeout, image.copy(retryOnTimeout = true)))
        val serverTimeout = AiException(AiException.Kind.SERVER_TIMEOUT, "504")
        assertFalse(RetryPolicy.shouldRetry(serverTimeout, image))
        assertTrue(RetryPolicy.shouldRetry(serverTimeout, chat))
        assertTrue(RetryPolicy.shouldRetry(serverTimeout, image.copy(retryOnTimeout = true)))
        assertEquals(1, image.effectiveMaxRetries)
        assertEquals(2, chat.effectiveMaxRetries)
        assertEquals(AiProviderConfig.MAX_RETRIES, chat.copy(maxRetries = 99).effectiveMaxRetries)
        assertEquals(1, chat.copy(maxConcurrency = 0).effectiveConcurrency)
    }

    @Test
    fun backoffDoublesAndHonoursRetryAfter() {
        val e = AiException(AiException.Kind.SERVER, "busy")
        val random = Random(1)
        val delays = (1..4).map { RetryPolicy.delayMs(it, e, random) }
        delays.forEachIndexed { i, d ->
            val base = 1000L shl i
            assertTrue(d in (base * 0.8).toLong()..(base * 1.2).toLong(), "第 ${i + 1} 次等待 $d ms")
        }
        assertTrue(RetryPolicy.delayMs(20, e, random) <= 36_000)
        assertEquals(5_000, RetryPolicy.delayMs(1, AiException(AiException.Kind.RATE_LIMIT, "x", retryAfterMs = 5_000)))
    }
}
