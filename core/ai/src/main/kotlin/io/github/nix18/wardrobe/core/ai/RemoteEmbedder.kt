package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AuthStyle
import io.github.nix18.wardrobe.core.vector.DocumentEmbedder
import io.github.nix18.wardrobe.core.vector.TagDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.io.InterruptedIOException
import java.util.concurrent.TimeUnit

/**
 * 远程 Embedding 向量化器（OpenAI 兼容 /embeddings 接口）。
 * 适用于 OpenAI text-embedding-3、通义 text-embedding-v3/v4、硅基流动 bge-m3、Ollama nomic-embed 等。
 *
 * 语义检索效果优于本地哈希，但需要联网并产生费用；切换后需重建索引。
 * [sendDimensions] 为 true 时在请求中传 dimensions 参数（OpenAI v3 / 通义 v3+ 支持）。
 */
class RemoteEmbedder(
    private val provider: AiProviderConfig,
    private val model: String,
    override val dimension: Int,
    private val sendDimensions: Boolean,
    httpClient: OkHttpClient,
    private val limiter: RequestLimiter = RequestLimiter.Shared,
) : DocumentEmbedder {

    override val id: String = "remote-$model-$dimension"

    private val http = httpClient.newBuilder()
        .readTimeout(provider.timeoutSeconds.toLong(), TimeUnit.SECONDS)
        .build()

    override suspend fun embed(documents: List<TagDocument>): List<FloatArray> {
        if (documents.isEmpty()) return emptyList()
        val vectors = request(documents.map { it.toPlainText().ifBlank { "（空）" } }, sendDimensions)
        vectors.firstOrNull { it.size != dimension }?.let {
            throw AiException(
                AiException.Kind.CONFIG,
                "Embedding 返回 ${it.size} 维，与配置的 $dimension 维不一致，请修改维度或勾选“传递 dimensions 参数”",
            )
        }
        return vectors
    }

    /** 实际调用一次，返回模型输出的维度（用于设置页“自动探测”） */
    suspend fun probeDimension(): Int = request(listOf("dimension probe"), sendDimensions = false).first().size

    /** 按服务的并发与重试设置调用；读取响应体与解析在 IO 线程（await() 恢复在调用方线程） */
    private suspend fun request(texts: List<String>, sendDimensions: Boolean): List<FloatArray> =
        provider.withRetries(AiLogger.NONE) {
            limiter.withPermit(provider) { withContext(Dispatchers.IO) { requestOnce(texts, sendDimensions) } }
        }

    private suspend fun requestOnce(texts: List<String>, sendDimensions: Boolean): List<FloatArray> {
        val body = buildJsonObject {
            put("model", model)
            putJsonArray("input") { texts.forEach { add(it) } }
            put("encoding_format", "float")
            if (sendDimensions) put("dimensions", dimension)
        }
        val builder = Request.Builder()
            .url(EndpointResolver.embeddingsEndpoint(provider.baseUrl))
            .post(body.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
        val key = provider.apiKey.trim()
        if (key.isNotEmpty()) {
            when (provider.authStyle) {
                AuthStyle.X_API_KEY -> builder.header("x-api-key", key)
                AuthStyle.API_KEY_HEADER -> builder.header("api-key", key)
                AuthStyle.NONE -> Unit
                AuthStyle.AUTO, AuthStyle.BEARER -> builder.header("Authorization", "Bearer $key")
            }
        }
        provider.extraHeaders.forEach { (k, v) -> if (k.isNotBlank()) builder.header(k.trim(), v.trim()) }

        val response = try {
            http.newCall(builder.build()).await()
        } catch (e: InterruptedIOException) {
            throw AiException(AiException.Kind.TIMEOUT, e.message ?: "timeout", cause = e)
        } catch (e: IOException) {
            throw AiException(AiException.Kind.NETWORK, e.message ?: e.javaClass.simpleName, cause = e)
        }
        val text = response.use {
            val t = it.body.string()
            if (!it.isSuccessful) throw AiException.fromHttp(it.code, t, it.header("Retry-After"))
            t
        }
        val root = runCatching { LenientJson.parseToJsonElement(text).jsonObject }.getOrNull()
            ?: throw AiException(AiException.Kind.PARSE, "Embedding 响应不是 JSON", responseBody = text.take(1000))
        val data = root["data"].asArrayOrNull()
            ?: throw AiException(AiException.Kind.PARSE, ErrorMessages.extract(text), responseBody = text.take(1000))
        val sorted = data.mapNotNull { it.asObjectOrNull() }
            .sortedBy { it["index"].asIntOrNull() ?: 0 }
        if (sorted.size != texts.size) {
            throw AiException(AiException.Kind.PARSE, "Embedding 数量 ${sorted.size} 与输入 ${texts.size} 不一致")
        }
        return sorted.map { item ->
            val arr = item["embedding"].asArrayOrNull()
                ?: throw AiException(AiException.Kind.PARSE, "Embedding 不是浮点数组（请确认 encoding_format=float）")
            FloatArray(arr.size) { i -> arr[i].asDoubleOrNull()?.toFloat() ?: 0f }
        }
    }
}
