package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.adapter.AnthropicMessagesAdapter
import io.github.nix18.wardrobe.core.ai.adapter.ApiFormatAdapter
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.AuthStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.io.InterruptedIOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** 记录调用过程（可接入应用内日志页），默认不输出 */
fun interface AiLogger {
    fun log(message: String)

    companion object {
        val NONE = AiLogger { }
    }
}

/**
 * 统一的 AI 客户端：同一套调用代码支持 Chat Completions / Responses / Anthropic Messages 三种协议。
 *
 * 特性：
 * - 自定义 Base URL、API Key、鉴权头、额外请求头与请求体（深度合并，值为 null 表示删除该字段）；
 * - 429 / 5xx / 网络错误自动重试（指数退避，遵守 Retry-After）；
 * - 服务不支持 JSON 模式（返回 400）时自动去掉 JSON 模式重试一次。
 */
class AiClient(
    private val config: AiProviderConfig,
    httpClient: OkHttpClient,
    private val logger: AiLogger = AiLogger.NONE,
    private val maxRetries: Int = 2,
) {
    private val http: OkHttpClient = httpClient.newBuilder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(config.timeoutSeconds.toLong(), TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .callTimeout(config.timeoutSeconds.toLong() + 30, TimeUnit.SECONDS)
        .build()

    private val adapter = ApiFormatAdapter.of(config.apiFormat)

    val endpoint: String get() = EndpointResolver.chatEndpoint(config.baseUrl, config.apiFormat)

    suspend fun chat(request: ChatRequest): ChatResult {
        validateConfig()
        var jsonMode = request.jsonMode && config.jsonMode
        var attempt = 0
        while (true) {
            try {
                return execute(request.copy(jsonMode = jsonMode))
            } catch (e: AiException) {
                if (jsonMode && e.kind == AiException.Kind.BAD_REQUEST) {
                    logger.log("JSON 模式被拒绝（${e.message}），关闭 JSON 模式后重试")
                    jsonMode = false
                    continue
                }
                if (e.retryable && attempt < maxRetries) {
                    attempt++
                    val wait = (e.retryAfterMs ?: (1000L * (1 shl attempt))).coerceAtMost(15_000L)
                    logger.log("第 $attempt 次重试（${e.kind}），等待 ${wait}ms")
                    delay(wait)
                    continue
                }
                throw e
            }
        }
    }

    /** 获取模型列表（OpenAI / Anthropic 均为 GET .../models，返回 data[].id） */
    suspend fun listModels(): List<String> {
        validateConfig(requireModel = false)
        val url = EndpointResolver.modelsEndpoint(config.baseUrl, config.apiFormat)
        val request = Request.Builder().url(url).get().applyHeaders().build()
        val body = send(request)
        val root = parseRoot(body)
        val data = root["data"].asArrayOrNull() ?: root["models"].asArrayOrNull()
            ?: throw AiException(AiException.Kind.PARSE, "无法识别的模型列表格式")
        return data.mapNotNull { el ->
            el.asObjectOrNull()?.firstOf("id", "name", "model").asStringOrNull() ?: el.asStringOrNull()
        }.distinct().sorted()
    }

    private suspend fun execute(request: ChatRequest): ChatResult {
        val body = adapter.buildBody(
            config = config,
            request = request,
            temperature = request.temperature ?: config.temperature,
            maxTokens = request.maxTokens ?: config.maxTokens,
        )
        val merged = mergeExtraBody(body, config.extraBody)
        val httpRequest = Request.Builder()
            .url(endpoint)
            .post(merged.toString().toRequestBody(JSON_MEDIA_TYPE))
            .applyHeaders()
            .build()

        logger.log("POST $endpoint model=${config.model} json=${request.jsonMode}")
        val start = System.nanoTime()
        val text = send(httpRequest)
        val root = parseRoot(text)
        val result = adapter.parseResponse(root)
        val latency = (System.nanoTime() - start) / 1_000_000
        logger.log("完成 ${latency}ms finish=${result.finishReason} usage=${result.usage}")
        if (result.text.isBlank() && result.reasoning.isNullOrBlank()) {
            throw AiException(AiException.Kind.EMPTY_RESPONSE, "finish_reason=${result.finishReason}", responseBody = text.take(2000))
        }
        return result.copy(latencyMs = latency)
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
        val error = root["error"]
        if (error != null && error != JsonNull && root["choices"] == null && root["output"] == null && root["content"] == null) {
            throw AiException(AiException.Kind.BAD_REQUEST, ErrorMessages.extract(text), responseBody = text.take(2000))
        }
        return root
    }

    private fun Request.Builder.applyHeaders(): Request.Builder = apply {
        val key = config.apiKey.trim()
        val style = when (config.authStyle) {
            AuthStyle.AUTO -> if (config.apiFormat == ApiFormat.ANTHROPIC_MESSAGES) AuthStyle.X_API_KEY else AuthStyle.BEARER
            else -> config.authStyle
        }
        if (key.isNotEmpty()) {
            when (style) {
                AuthStyle.BEARER -> header("Authorization", "Bearer $key")
                AuthStyle.X_API_KEY -> header("x-api-key", key)
                AuthStyle.API_KEY_HEADER -> header("api-key", key)
                AuthStyle.NONE, AuthStyle.AUTO -> Unit
            }
        }
        if (config.apiFormat == ApiFormat.ANTHROPIC_MESSAGES) {
            header("anthropic-version", AnthropicMessagesAdapter.API_VERSION)
        }
        header("Accept", "application/json")
        config.extraHeaders.forEach { (name, value) ->
            if (name.isNotBlank()) header(name.trim(), value.trim())
        }
    }

    private fun validateConfig(requireModel: Boolean = true) {
        EndpointResolver.validate(config.baseUrl)?.let { throw AiException(AiException.Kind.CONFIG, it) }
        if (requireModel && config.model.isBlank()) throw AiException(AiException.Kind.CONFIG, "请填写模型名")
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        /**
         * 把用户填写的额外 JSON 深度合并进请求体：对象递归合并，其余类型直接覆盖，null 表示删除该字段。
         */
        fun mergeExtraBody(body: JsonObject, extra: String): JsonObject {
            if (extra.isBlank()) return body
            val extraObj = try {
                LenientJson.parseToJsonElement(extra).jsonObject
            } catch (e: Exception) {
                throw AiException(AiException.Kind.CONFIG, "“额外请求参数”不是合法的 JSON 对象", cause = e)
            }
            return deepMerge(body, extraObj)
        }

        private fun deepMerge(base: JsonObject, override: JsonObject): JsonObject {
            val result = base.toMutableMap()
            override.forEach { (key, value) ->
                val current = result[key]
                when {
                    value == JsonNull -> result.remove(key)
                    current is JsonObject && value is JsonObject -> result[key] = deepMerge(current, value)
                    else -> result[key] = value
                }
            }
            return JsonObject(result)
        }
    }
}

/** OkHttp 调用的协程封装，协程取消时同步取消请求 */
internal suspend fun Call.await(): Response = suspendCancellableCoroutine { cont ->
    enqueue(object : Callback {
        override fun onResponse(call: Call, response: Response) {
            cont.resume(response) { _, value, _ -> value.close() }
        }

        override fun onFailure(call: Call, e: IOException) {
            if (!cont.isCancelled) cont.resumeWithException(e)
        }
    })
    cont.invokeOnCancellation { runCatching { cancel() } }
}
