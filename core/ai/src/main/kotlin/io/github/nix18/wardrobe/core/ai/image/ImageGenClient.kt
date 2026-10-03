package io.github.nix18.wardrobe.core.ai.image

import io.github.nix18.wardrobe.core.ai.AiClient
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.AiLogger
import io.github.nix18.wardrobe.core.ai.EndpointResolver
import io.github.nix18.wardrobe.core.ai.ErrorMessages
import io.github.nix18.wardrobe.core.ai.LenientJson
import io.github.nix18.wardrobe.core.ai.applyAuthHeaders
import io.github.nix18.wardrobe.core.ai.await
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.io.InterruptedIOException
import java.util.Base64
import java.util.concurrent.TimeUnit

/**
 * 图像生成客户端：同一套调用支持方舟 Seedream、OpenAI Images、Gemini、阿里云百炼、Chat 输出图片五种接口。
 *
 * - 返回的图片统一下载/解码为字节，调用方不需要关心是 base64 还是临时链接；
 * - 生图通常需要几十秒，超时时间至少按 [MIN_TIMEOUT_SECONDS] 计算；
 * - 只对限流与服务端错误重试一次（超时可能已在服务端生成并计费，不自动重试）。
 */
class ImageGenClient(
    private val config: AiProviderConfig,
    httpClient: OkHttpClient,
    private val logger: AiLogger = AiLogger.NONE,
    private val maxRetries: Int = 1,
) {
    private val timeoutSeconds = config.timeoutSeconds.coerceAtLeast(MIN_TIMEOUT_SECONDS).toLong()

    private val http: OkHttpClient = httpClient.newBuilder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(timeoutSeconds, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .callTimeout(timeoutSeconds + 60, TimeUnit.SECONDS)
        .build()

    suspend fun generate(request: ImageGenRequest): ImageGenResult {
        val adapter = validateConfig()
        var attempt = 0
        while (true) {
            try {
                return execute(adapter, request)
            } catch (e: AiException) {
                val retryable = e.kind == AiException.Kind.RATE_LIMIT || e.kind == AiException.Kind.SERVER
                if (retryable && attempt < maxRetries) {
                    attempt++
                    val wait = (e.retryAfterMs ?: 3000L).coerceAtMost(20_000L)
                    logger.log("第 $attempt 次重试（${e.kind}），等待 ${wait}ms")
                    delay(wait)
                    continue
                }
                throw e
            }
        }
    }

    /** 模型列表（百炼没有统一的列表接口，会抛出 UNSUPPORTED） */
    suspend fun listModels(): List<String> = AiClient(config, http, logger).listModels()

    /**
     * 整个请求（含读取响应体、解析 JSON、解码 base64、下载结果图）都放在 IO 线程：
     * await() 恢复在调用方线程，生图响应有几 MB，在主线程读取会触发 NetworkOnMainThreadException。
     */
    private suspend fun execute(adapter: ImageFormatAdapter, request: ImageGenRequest): ImageGenResult = withContext(Dispatchers.IO) {
        val url = EndpointResolver.imageEndpoint(config.baseUrl, config.apiFormat, config.model, request.images.isNotEmpty())
        val httpRequest = Request.Builder()
            .url(url)
            .post(adapter.buildBody(config, request))
            .applyAuthHeaders(config)
            .build()
        logger.log("POST $url model=${config.model} 参考图 ${request.images.size} 张")
        val start = System.nanoTime()
        val text = send(httpRequest)
        val root = parseRoot(text)
        val parsed = adapter.parse(root)
        if (parsed.refs.isEmpty()) {
            val reason = parsed.failure
                ?: parsed.text?.let { "模型没有生成图片，只返回了文字：${it.take(200)}" }
                ?: "响应中没有图片"
            throw AiException(AiException.Kind.EMPTY_RESPONSE, reason, responseBody = text.take(2000))
        }
        val images = parsed.refs.map { resolve(it) }
        val latency = (System.nanoTime() - start) / 1_000_000
        logger.log("完成 ${latency}ms，得到 ${images.size} 张图片")
        ImageGenResult(images, parsed.text, latency)
    }

    private suspend fun resolve(ref: ImageRef): GeneratedImage = when (ref) {
        is ImageRef.Inline -> {
            val bytes = try {
                Base64.getMimeDecoder().decode(ref.base64)
            } catch (e: IllegalArgumentException) {
                throw AiException(AiException.Kind.PARSE, "返回的图片数据不是合法的 base64", cause = e)
            }
            GeneratedImage(bytes, ref.mimeType ?: sniffImageMime(bytes))
        }
        is ImageRef.Remote -> {
            // 结果链接自带签名，不附加鉴权头
            val response = try {
                http.newCall(Request.Builder().url(ref.url).get().build()).await()
            } catch (e: IOException) {
                throw AiException(AiException.Kind.NETWORK, "下载生成的图片失败：${e.message}", cause = e)
            }
            val bytes = response.use {
                if (!it.isSuccessful) throw AiException(AiException.Kind.NETWORK, "下载生成的图片失败（HTTP ${it.code}）", httpStatus = it.code)
                it.body.bytes()
            }
            GeneratedImage(bytes, sniffImageMime(bytes))
        }
    }

    private suspend fun send(request: Request): String {
        val response = try {
            http.newCall(request).await()
        } catch (e: InterruptedIOException) {
            throw AiException(AiException.Kind.TIMEOUT, e.message ?: "timeout", cause = e)
        } catch (e: IOException) {
            throw AiException(AiException.Kind.NETWORK, e.message ?: e.javaClass.simpleName, cause = e)
        }
        return response.use {
            val text = it.body.string()
            if (!it.isSuccessful) throw AiException.fromHttp(it.code, text, it.header("Retry-After"))
            text
        }
    }

    private fun parseRoot(text: String): JsonObject {
        val root = try {
            LenientJson.parseToJsonElement(text).jsonObject
        } catch (e: Exception) {
            throw AiException(AiException.Kind.PARSE, "响应不是合法的 JSON：${text.take(200)}", responseBody = text.take(2000), cause = e)
        }
        // 部分服务以 HTTP 200 返回错误体
        val hasResult = listOf("data", "candidates", "output", "choices").any { root[it] != null && root[it] != JsonNull }
        if (!hasResult && (root["error"] != null && root["error"] != JsonNull)) {
            throw AiException(AiException.Kind.BAD_REQUEST, ErrorMessages.extract(text), responseBody = text.take(2000))
        }
        return root
    }

    private fun validateConfig(): ImageFormatAdapter {
        EndpointResolver.validate(config.baseUrl)?.let { throw AiException(AiException.Kind.CONFIG, it) }
        if (config.model.isBlank()) throw AiException(AiException.Kind.CONFIG, "请填写模型名")
        return ImageFormatAdapter.of(config.apiFormat) ?: throw AiException(
            AiException.Kind.CONFIG,
            "“${config.name}”是对话服务，不能生成图片。请添加图像生成服务，并在“任务分配”中指定",
        )
    }

    companion object {
        const val MIN_TIMEOUT_SECONDS = 180
    }
}
