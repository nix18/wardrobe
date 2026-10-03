package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.vector.TagDocument
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RemoteEmbedderTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() = server.close()

    private fun embedder(dimension: Int, send: Boolean = true) = RemoteEmbedder(
        provider = AiProviderConfig(id = "p", name = "p", baseUrl = server.url("/v1").toString(), apiKey = "k", model = "chat"),
        model = "text-embedding-v4",
        dimension = dimension,
        sendDimensions = send,
        httpClient = OkHttpClient(),
    )

    @Test
    fun embedsInIndexOrder() = runTest {
        server.enqueue(
            MockResponse.Builder().code(200).body(
                """{"data":[{"index":1,"embedding":[0.0,1.0]},{"index":0,"embedding":[1.0,0.0]}],"model":"m"}""",
            ).build(),
        )
        val vectors = embedder(2).embed(listOf(TagDocument(mapOf("color" to listOf("白色"))), TagDocument(emptyMap(), "x")))
        assertEquals(1f, vectors[0][0])
        assertEquals(1f, vectors[1][1])

        val recorded = server.takeRequest()
        assertEquals("/v1/embeddings", recorded.url.encodedPath)
        val body = LenientJson.parseToJsonElement(recorded.body!!.utf8()).jsonObject
        assertEquals(2, body["dimensions"]!!.jsonPrimitive.content.toInt())
        assertEquals("颜色：白色；", body["input"]!!.jsonArray[0].jsonPrimitive.content)
    }

    @Test
    fun dimensionMismatchIsConfigError() = runTest {
        server.enqueue(MockResponse.Builder().code(200).body("""{"data":[{"index":0,"embedding":[1.0,0.0,0.0]}]}""").build())
        val error = assertFailsWith<AiException> { embedder(2).embed(listOf(TagDocument(emptyMap(), "x"))) }
        assertEquals(AiException.Kind.CONFIG, error.kind)
    }

    @Test
    fun probeDimension() = runTest {
        server.enqueue(MockResponse.Builder().code(200).body("""{"data":[{"index":0,"embedding":[1,2,3,4]}]}""").build())
        assertEquals(4, embedder(1024).probeDimension())
    }
}
