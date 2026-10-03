package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.ApiFormat
import java.net.URI

/**
 * 根据 Base URL 与协议格式拼出最终请求地址。规则：
 * - 以 `#` 结尾：去掉 `#` 后原样使用（适合非标准路径的代理/网关）；
 * - 已经以目标路径结尾（如 /chat/completions）：原样使用；
 * - OpenAI 格式：Base URL 没有任何路径时自动补 `/v1`，然后拼接 `/chat/completions` 或 `/responses`；
 * - Anthropic 格式：以 `/v1` 结尾则拼 `/messages`，否则拼 `/v1/messages`（与官方 SDK 行为一致）。
 */
object EndpointResolver {

    fun chatEndpoint(baseUrl: String, format: ApiFormat): String {
        val raw = baseUrl.trim()
        if (raw.endsWith("#")) return raw.dropLast(1)
        val base = raw.trimEnd('/')
        return when (format) {
            ApiFormat.CHAT_COMPLETIONS ->
                if (base.endsWith("/chat/completions")) base else openAiBase(base) + "/chat/completions"
            ApiFormat.RESPONSES ->
                if (base.endsWith("/responses")) base else openAiBase(base) + "/responses"
            ApiFormat.ANTHROPIC_MESSAGES -> when {
                base.endsWith("/messages") -> base
                base.endsWith("/v1") -> "$base/messages"
                else -> "$base/v1/messages"
            }
        }
    }

    /** 模型列表地址（OpenAI 与 Anthropic 都是 GET .../models） */
    fun modelsEndpoint(baseUrl: String, format: ApiFormat): String {
        val raw = baseUrl.trim().removeSuffix("#").trimEnd('/')
        val base = raw
            .removeSuffix("/chat/completions")
            .removeSuffix("/responses")
            .removeSuffix("/messages")
            .trimEnd('/')
        return when (format) {
            ApiFormat.ANTHROPIC_MESSAGES -> if (base.endsWith("/v1")) "$base/models" else "$base/v1/models"
            else -> openAiBase(base) + "/models"
        }
    }

    /** OpenAI 兼容的 Embedding 地址：{base}/embeddings */
    fun embeddingsEndpoint(baseUrl: String): String {
        val raw = baseUrl.trim()
        if (raw.endsWith("#")) return raw.dropLast(1)
        val base = raw.trimEnd('/')
            .removeSuffix("/chat/completions")
            .removeSuffix("/responses")
            .trimEnd('/')
        return if (base.endsWith("/embeddings")) base else openAiBase(base) + "/embeddings"
    }

    /** 主机后没有任何路径时补上 /v1（如 https://api.openai.com、http://192.168.1.2:11434） */
    private fun openAiBase(base: String): String {
        val path = runCatching { URI(base).path }.getOrNull().orEmpty()
        return if (path.isEmpty() || path == "/") "$base/v1" else base
    }

    /** 基本校验，返回错误描述；合法返回 null */
    fun validate(baseUrl: String): String? {
        val raw = baseUrl.trim().removeSuffix("#")
        if (raw.isEmpty()) return "请填写 Base URL"
        val uri = runCatching { URI(raw) }.getOrNull() ?: return "Base URL 格式不正确"
        if (uri.scheme !in setOf("http", "https")) return "Base URL 需以 http:// 或 https:// 开头"
        if (uri.host.isNullOrBlank()) return "Base URL 缺少主机名"
        return null
    }
}
