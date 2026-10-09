package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.ApiFormat
import java.net.URI

/**
 * 根据 Base URL 与协议格式拼出最终请求地址。规则：
 * - 以 `#` 结尾：去掉 `#` 后原样使用（适合非标准路径的代理/网关）；
 * - 已经以目标路径结尾（如 /chat/completions）：原样使用；
 * - OpenAI 格式：Base URL 没有任何路径时自动补 `/v1`，然后拼接 `/chat/completions` 或 `/responses`；
 * - Anthropic 格式：以 `/v1` 结尾则拼 `/messages`，否则拼 `/v1/messages`（与官方 SDK 行为一致）；
 * - 图像生成格式见 [imageEndpoint]。
 */
object EndpointResolver {

    /** 任意格式的请求地址（用于界面预览）；图像格式按“带参考图”的请求计算 */
    fun endpoint(baseUrl: String, format: ApiFormat, model: String = ""): String =
        if (format.generatesImages) imageEndpoint(baseUrl, format, model, hasImages = true) else chatEndpoint(baseUrl, format)

    fun chatEndpoint(baseUrl: String, format: ApiFormat): String {
        val raw = baseUrl.trim()
        if (raw.endsWith("#")) return raw.dropLast(1)
        val base = raw.trimEnd('/')
        return when (format) {
            ApiFormat.RESPONSES ->
                if (base.endsWith("/responses")) base else openAiBase(base) + "/responses"
            ApiFormat.ANTHROPIC_MESSAGES -> when {
                base.endsWith("/messages") -> base
                base.endsWith("/v1") -> "$base/messages"
                else -> "$base/v1/messages"
            }
            else -> if (base.endsWith("/chat/completions")) base else openAiBase(base) + "/chat/completions"
        }
    }

    /**
     * 图像生成接口地址：
     * - Seedream：`{base}/images/generations`（方舟 Base URL 形如 https://ark.cn-beijing.volces.com/api/v3）；
     * - OpenAI Images：有参考图走 `/images/edits`，否则 `/images/generations`；
     * - Gemini：`{base}/v1beta/models/{model}:generateContent`；
     * - 百炼：`{host}/api/v1/services/aigc/multimodal-generation/generation`（也接受兼容模式的 Base URL）；
     * - Chat 输出图片：同 Chat Completions。
     */
    fun imageEndpoint(baseUrl: String, format: ApiFormat, model: String, hasImages: Boolean): String {
        val raw = baseUrl.trim()
        if (raw.endsWith("#")) return raw.dropLast(1)
        val base = raw.trimEnd('/')
        return when (format) {
            ApiFormat.ARK_IMAGES ->
                if (base.endsWith("/images/generations")) base else openAiBase(base) + "/images/generations"
            ApiFormat.OPENAI_IMAGES -> {
                val root = base.removeSuffix("/images/generations").removeSuffix("/images/edits").trimEnd('/')
                openAiBase(root) + if (hasImages) "/images/edits" else "/images/generations"
            }
            ApiFormat.GEMINI_IMAGE -> {
                if (base.contains(":generateContent")) return base
                val name = model.trim().removePrefix("models/")
                val root = geminiBase(base)
                "$root/models/$name:generateContent"
            }
            ApiFormat.DASHSCOPE_IMAGE -> when {
                base.endsWith("/generation") -> base
                else -> dashScopeApiBase(base) + "/services/aigc/multimodal-generation/generation"
            }
            else -> chatEndpoint(baseUrl, ApiFormat.CHAT_COMPLETIONS)
        }
    }

    /** 模型列表地址（OpenAI 与 Anthropic 都是 GET .../models；Gemini 为 GET {base}/v1beta/models）；百炼没有统一的列表接口，返回 null */
    fun modelsEndpoint(baseUrl: String, format: ApiFormat): String? {
        val raw = baseUrl.trim().removeSuffix("#").trimEnd('/')
        val base = raw
            .removeSuffix("/chat/completions")
            .removeSuffix("/responses")
            .removeSuffix("/messages")
            .removeSuffix("/images/generations")
            .removeSuffix("/images/edits")
            .trimEnd('/')
        return when (format) {
            ApiFormat.ANTHROPIC_MESSAGES -> if (base.endsWith("/v1")) "$base/models" else "$base/v1/models"
            ApiFormat.GEMINI_IMAGE -> geminiBase(base.substringBefore("/models/")) + "/models"
            ApiFormat.DASHSCOPE_IMAGE -> null
            else -> openAiBase(base) + "/models"
        }
    }

    /** Gemini：主机后没有路径时补 /v1beta；去掉末尾的 /models */
    private fun geminiBase(base: String): String {
        val trimmed = base.removeSuffix("/models").trimEnd('/')
        val path = runCatching { URI(trimmed).path }.getOrNull().orEmpty()
        return if (path.isEmpty() || path == "/") "$trimmed/v1beta" else trimmed
    }

    /** 百炼原生接口根路径 {host}/api/v1（用户填了兼容模式地址或只填主机名时自动换算） */
    private fun dashScopeApiBase(base: String): String {
        val uri = runCatching { URI(base) }.getOrNull()
        val path = uri?.path.orEmpty().trimEnd('/')
        if (path.endsWith("/api/v1")) return base
        val origin = if (uri?.scheme != null && uri.authority != null) "${uri.scheme}://${uri.authority}" else base
        return when {
            path.isEmpty() || path.endsWith("/compatible-mode/v1") || path == "/api" -> "$origin/api/v1"
            else -> base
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
