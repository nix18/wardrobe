package io.github.nix18.wardrobe.core.ai

import java.util.Base64

/** 与具体协议无关的对话请求 */
data class ChatRequest(
    val system: String?,
    val messages: List<ChatMessage>,
    /** 是否请求 JSON 输出（服务不支持时会自动降级重试） */
    val jsonMode: Boolean = false,
    /** 覆盖配置中的温度；null 表示沿用配置 */
    val temperature: Double? = null,
    /** 覆盖配置中的最大输出 token；null 表示沿用配置 */
    val maxTokens: Int? = null,
)

data class ChatMessage(val role: Role, val parts: List<ContentPart>) {
    enum class Role(val wire: String) { USER("user"), ASSISTANT("assistant") }

    companion object {
        fun user(vararg parts: ContentPart) = ChatMessage(Role.USER, parts.toList())
        fun user(text: String) = ChatMessage(Role.USER, listOf(ContentPart.Text(text)))
        fun assistant(text: String) = ChatMessage(Role.ASSISTANT, listOf(ContentPart.Text(text)))
    }
}

sealed interface ContentPart {
    data class Text(val text: String) : ContentPart

    class Image(val data: ByteArray, val mimeType: String = "image/jpeg") : ContentPart {
        fun base64(): String = Base64.getEncoder().encodeToString(data)
        fun dataUrl(): String = "data:$mimeType;base64,${base64()}"
        override fun toString(): String = "Image($mimeType, ${data.size} bytes)"
    }
}

data class TokenUsage(val inputTokens: Int?, val outputTokens: Int?)

data class ChatResult(
    val text: String,
    /** 推理模型的思考内容（DeepSeek reasoning_content、Claude thinking 等），可能为空 */
    val reasoning: String? = null,
    val finishReason: String? = null,
    val usage: TokenUsage? = null,
    val model: String? = null,
    val latencyMs: Long = 0,
)
