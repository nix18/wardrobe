package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.adapter.AnthropicMessagesAdapter
import io.github.nix18.wardrobe.core.ai.adapter.ApiFormatAdapter
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.AuthStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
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
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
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
 * - 按服务设置限制并发（[RequestLimiter]），429 / 5xx / 网络错误按服务设置的次数重试（指数退避，遵守 Retry-After）；
 * - 服务不支持 JSON 模式（返回 400）时自动去掉 JSON 模式重试一次。
 */
class AiClient(
    private val config: AiProviderConfig,
    httpClient: OkHttpClient,
    private val logger: AiLogger = AiLogger.NONE,
    private val limiter: RequestLimiter = RequestLimiter.Shared,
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
        return config.withRetries(logger) {
            try {
                execute(request.copy(jsonMode = jsonMode))
            } catch (e: AiException) {
                if (!jsonMode || e.kind != AiException.Kind.BAD_REQUEST) throw e
                logger.log("JSON 模式被拒绝（${e.message}），关闭 JSON 模式后重试")
                jsonMode = false
                execute(request.copy(jsonMode = false))
            }
        }
    }

    /** 获取模型列表（OpenAI / Anthropic 均为 GET .../models，返回 data[].id；Gemini 返回 models[].name）。图像服务也可使用 */
    suspend fun listModels(): List<String> {
        EndpointResolver.validate(config.baseUrl)?.let { throw AiException(AiException.Kind.CONFIG, it) }
        val url = EndpointResolver.modelsEndpoint(config.baseUrl, config.apiFormat)
            ?: throw AiException(AiException.Kind.UNSUPPORTED, "该接口没有模型列表，请参考服务商文档手动填写模型名")
        val request = Request.Builder().url(url).get().applyHeaders().build()
        val body = send(request)
        val root = parseRoot(body)
        val data = root["data"].asArrayOrNull() ?: root["models"].asArrayOrNull()
            ?: throw AiException(AiException.Kind.PARSE, "无法识别的模型列表格式")
        return data.mapNotNull { el ->
            (el.asObjectOrNull()?.firstOf("id", "name", "model").asStringOrNull() ?: el.asStringOrNull())?.removePrefix("models/")
        }.distinct().sorted()
    }

    /** 读取响应体与解析都在 IO 线程：await() 恢复在调用方线程（可能是主线程），较大的响应体此时还在网络上 */
    private suspend fun execute(request: ChatRequest): ChatResult = limiter.withPermit(config) { withContext(Dispatchers.IO) { executeNow(request) } }

    private suspend fun executeNow(request: ChatRequest): ChatResult {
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

        logger.log("POST $endpoint model=${config.model} json=${request.jsonMode} 超时 ${config.timeoutSeconds} 秒")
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

    private suspend fun send(request: Request): String = http.fetchText(request)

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

    private fun Request.Builder.applyHeaders(): Request.Builder = applyAuthHeaders(config)

    private fun validateConfig() {
        EndpointResolver.validate(config.baseUrl)?.let { throw AiException(AiException.Kind.CONFIG, it) }
        if (config.model.isBlank()) throw AiException(AiException.Kind.CONFIG, "请填写模型名")
        if (config.apiFormat.generatesImages) {
            throw AiException(AiException.Kind.CONFIG, "“${config.name}”是图像生成服务，不能用于对话类任务，请在“任务分配”中更换")
        }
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

/**
 * 写入鉴权头、Accept 与用户自定义请求头。自动模式下：Anthropic 用 x-api-key，Gemini 原生接口用 x-goog-api-key，其余用 Bearer。
 */
internal fun Request.Builder.applyAuthHeaders(config: AiProviderConfig): Request.Builder = apply {
    val key = config.apiKey.trim()
    if (key.isNotEmpty()) {
        when (config.authStyle) {
            AuthStyle.AUTO -> when (config.apiFormat) {
                ApiFormat.ANTHROPIC_MESSAGES -> header("x-api-key", key)
                ApiFormat.GEMINI_IMAGE -> header("x-goog-api-key", key)
                else -> header("Authorization", "Bearer $key")
            }
            AuthStyle.BEARER -> header("Authorization", "Bearer $key")
            AuthStyle.X_API_KEY -> header("x-api-key", key)
            AuthStyle.API_KEY_HEADER -> header("api-key", key)
            AuthStyle.NONE -> Unit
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

/**
 * 发送请求并读取完整的响应体（文本），非 2xx 按状态码转换为 [AiException]。
 * 读取响应体时的超时与断线也要转换：不少服务（或前面的网关）先返回响应头、生成完才写响应体，
 * 超时常常发生在读取响应体时，原样抛出的 IOException 不会按服务设置重试。
 */
internal suspend fun OkHttpClient.fetchText(request: Request, clock: ActiveClock? = null): String =
    fetch(request, clock) { response, elapsed ->
        val text = response.body.string()
        if (!response.isSuccessful) {
            throw AiException.fromHttp(response.code, text, response.header("Retry-After"), elapsed())
        }
        text
    }

/**
 * 发送请求并用 [read] 读取响应，网络读写异常转换为 [AiException]（[prefix] 加在说明前面）。
 * [clock] 不为空时由它计时、到时取消请求（客户端应关闭 OkHttp 的读写与整体超时，见 [ActiveClock]）。
 */
internal suspend fun <T> OkHttpClient.fetch(
    request: Request,
    clock: ActiveClock? = null,
    prefix: String = "",
    read: (Response, elapsed: () -> Long) -> T,
): T = withContext(Dispatchers.IO) {
    val start = System.nanoTime()
    val elapsed = { (System.nanoTime() - start) / 1_000_000_000 }
    val call = newCall(request)
    val watchdog = clock?.let { launch { it.start { call.cancel() } } }
    try {
        call.await().use { read(it, elapsed) }
    } catch (e: IOException) {
        if (clock != null && clock.expired) {
            throw AiException(
                AiException.Kind.TIMEOUT,
                prefix + "已等待 ${clock.seconds} 秒（本机超时设置 ${clock.limitSeconds} 秒，不含应用被系统冻结的时间）：timeout",
                cause = e,
            )
        }
        throw e.toAiException(prefix, elapsedSeconds = elapsed(), timeoutSeconds = clock?.limitSeconds ?: (readTimeoutMillis / 1000L))
    } finally {
        watchdog?.cancel()
    }
}

/**
 * 请求超时计时器：只计应用实际在运行的时间，每过 [tickMillis] 累计一秒。
 *
 * 国产系统（如 ColorOS 的 Hans）会在应用切到后台、熄屏后冻结进程，前台服务也挡不住。冻结期间服务端照常返回，
 * 数据留在系统的网络缓冲区里；但 OkHttp 的读写与整体超时按真实时间计算，解冻的一刻发现早已超时，直接关闭连接，
 * 已经生成（并计费）的图片就丢了。这里的计时在冻结期间不会前进（协程不运行，解冻后最多补一秒），
 * 解冻后先把已经到达的响应读完；服务端真的没有响应时，运行时间累计到 [limitSeconds] 仍会取消请求。
 */
class ActiveClock(val limitSeconds: Long, private val tickMillis: Long = 1000) {
    @Volatile
    var seconds: Long = 0
        private set

    @Volatile
    var expired: Boolean = false
        private set

    suspend fun start(onExpired: () -> Unit) {
        while (seconds < limitSeconds) {
            delay(tickMillis)
            seconds++
        }
        expired = true
        onExpired()
    }
}

/**
 * 网络读写异常 → [AiException]：读写超时与整体超时（都是 InterruptedIOException）为 TIMEOUT，其余为 NETWORK。
 * 附上已等待的时间与本机的超时设置，便于区分是本机等到了上限，还是连接被服务端、网关或网络提前断开。
 * 连不上服务器（建连超时、拒绝连接、找不到主机）时请求还没有发出，是网络问题：建连超时虽然也是
 * SocketTimeoutException，但与超时设置无关，不能报成“本机等待时间已到”。
 */
internal fun IOException.toAiException(prefix: String = "", elapsedSeconds: Long? = null, timeoutSeconds: Long? = null): AiException {
    if (isConnectFailure()) {
        val within = elapsedSeconds?.let { "$it 秒内" }.orEmpty()
        return AiException(
            AiException.Kind.NETWORK,
            prefix + within + "没有连上服务器（与超时设置无关，请检查网络，以及服务地址和端口能否访问）：" + (message ?: javaClass.simpleName),
            cause = this,
        )
    }
    val waited = when {
        elapsedSeconds == null -> ""
        timeoutSeconds != null && this is InterruptedIOException -> "已等待 $elapsedSeconds 秒（本机超时设置 $timeoutSeconds 秒）："
        else -> "第 $elapsedSeconds 秒时连接中断："
    }
    return if (this is InterruptedIOException) {
        AiException(AiException.Kind.TIMEOUT, prefix + waited + (message ?: "timeout"), cause = this)
    } else {
        AiException(AiException.Kind.NETWORK, prefix + waited + (message ?: javaClass.simpleName), cause = this)
    }
}

/**
 * 建立连接阶段的失败：建连超时（Android 为 “failed to connect to … after 20000ms”，JVM 为 “Connect timed out”）、
 * 连接被拒绝（OkHttp 为 ConnectException “Failed to connect to …”）、找不到主机、没有路由
 */
internal fun IOException.isConnectFailure(): Boolean =
    this is ConnectException || this is UnknownHostException || this is NoRouteToHostException ||
        (this is SocketTimeoutException && CONNECT_TIMEOUT.containsMatchIn(message.orEmpty()))

private val CONNECT_TIMEOUT = Regex("failed to connect|connect timed out", RegexOption.IGNORE_CASE)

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
