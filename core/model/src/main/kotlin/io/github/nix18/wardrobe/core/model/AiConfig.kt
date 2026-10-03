package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** 接口协议格式 */
enum class ApiFormat(val label: String, val description: String) {
    CHAT_COMPLETIONS("Chat Completions", "OpenAI /v1/chat/completions，兼容面最广（DeepSeek、通义、智谱、豆包、Ollama 等）"),
    RESPONSES("Responses", "OpenAI /v1/responses，新一代接口（OpenAI、部分兼容平台）"),
    ANTHROPIC_MESSAGES("Messages", "Anthropic /v1/messages（Claude，以及提供 Anthropic 兼容端点的平台）"),
}

/** 鉴权头的写法 */
enum class AuthStyle(val label: String) {
    AUTO("自动"),
    BEARER("Authorization: Bearer"),
    X_API_KEY("x-api-key"),
    API_KEY_HEADER("api-key（Azure）"),
    NONE("无"),
}

/**
 * 模型家族：用于自动匹配提示词模板以及少量协议差异（参数名、是否支持温度等）。
 */
enum class ModelFamily(val label: String) {
    GPT("OpenAI GPT"),
    CLAUDE("Anthropic Claude"),
    GEMINI("Google Gemini"),
    DEEPSEEK("DeepSeek"),
    QWEN("通义千问 Qwen"),
    GLM("智谱 GLM"),
    DOUBAO("豆包 Doubao"),
    KIMI("Kimi / Moonshot"),
    OPEN_SOURCE("开源/本地模型"),
    GENERIC("通用"),
    ;

    companion object {
        private val modelRules: List<Pair<ModelFamily, Regex>> = listOf(
            CLAUDE to Regex("claude"),
            GEMINI to Regex("gemini"),
            DEEPSEEK to Regex("deepseek"),
            QWEN to Regex("qwen|qwq|qvq"),
            GLM to Regex("glm|cogvlm"),
            DOUBAO to Regex("doubao|skylark|(^|/)seed-"),
            KIMI to Regex("kimi|moonshot"),
            OPEN_SOURCE to Regex("llava|llama|minicpm|internvl|gemma|mistral|pixtral|phi-?\\d|(^|/)yi-|moondream|smolvlm|granite"),
            GPT to Regex("gpt|chatgpt|(^|/)o\\d([-.]|$)|codex"),
        )

        private val urlRules: List<Pair<ModelFamily, String>> = listOf(
            CLAUDE to "anthropic.com",
            GPT to "openai.com",
            GEMINI to "generativelanguage.googleapis.com",
            DEEPSEEK to "deepseek.com",
            QWEN to "dashscope",
            QWEN to "aliyuncs.com",
            GLM to "bigmodel.cn",
            GLM to "z.ai",
            DOUBAO to "volces.com",
            KIMI to "moonshot",
            OPEN_SOURCE to ":11434",
        )

        /** 根据模型名（优先）与 baseUrl 推断模型家族 */
        fun detect(model: String, baseUrl: String = ""): ModelFamily {
            val m = model.trim().lowercase()
            if (m.isNotEmpty()) {
                modelRules.firstOrNull { (_, regex) -> regex.containsMatchIn(m) }?.let { return it.first }
            }
            val url = baseUrl.trim().lowercase()
            if (url.isNotEmpty()) {
                urlRules.firstOrNull { (_, key) -> url.contains(key) }?.let { return it.first }
            }
            return GENERIC
        }
    }
}

/** AI 任务类型；每种任务有独立的提示词，也可以分配给不同的服务 */
enum class AiTask(val label: String, val needsVision: Boolean) {
    ANALYZE("识图打标", true),
    COMPARE("查重比对", true),
    PARSE_QUERY("搜索理解", false),
}

/**
 * 一个 AI 服务配置。[apiKey] 在内存中为明文，持久化时由应用层加密。
 */
@Serializable
data class AiProviderConfig(
    val id: String,
    val name: String,
    val apiFormat: ApiFormat = ApiFormat.CHAT_COMPLETIONS,
    val baseUrl: String,
    val apiKey: String = "",
    val model: String,
    /** null 表示根据模型名自动识别 */
    val family: ModelFamily? = null,
    /** null 表示不传，使用模型默认值（部分推理模型不接受 temperature） */
    val temperature: Double? = null,
    /** null 表示不传（Messages 格式必须传，会使用默认 2048） */
    val maxTokens: Int? = null,
    val jsonMode: Boolean = true,
    val supportsVision: Boolean = true,
    val authStyle: AuthStyle = AuthStyle.AUTO,
    val extraHeaders: Map<String, String> = emptyMap(),
    /** 合并进请求体的额外 JSON（对象），例如 {"enable_thinking": false} */
    val extraBody: String = "",
    val timeoutSeconds: Int = 120,
    /** 发送给模型前图片最长边（像素），越小越省 token */
    val imageMaxSide: Int = 1024,
    val sortOrder: Int = 0,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    val effectiveFamily: ModelFamily get() = family ?: ModelFamily.detect(model, baseUrl)
}

/** 提示词模板：system + user 两段，支持 {{变量}} 占位 */
@Serializable
data class PromptTemplate(
    val system: String,
    val user: String,
)
