package io.github.nix18.wardrobe.core.ai.adapter

import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.ChatRequest
import io.github.nix18.wardrobe.core.ai.ChatResult
import io.github.nix18.wardrobe.core.ai.ContentPart
import io.github.nix18.wardrobe.core.ai.TokenUsage
import io.github.nix18.wardrobe.core.ai.asArrayOrNull
import io.github.nix18.wardrobe.core.ai.asIntOrNull
import io.github.nix18.wardrobe.core.ai.asObjectOrNull
import io.github.nix18.wardrobe.core.ai.asStringOrNull
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Anthropic Messages：POST {base}/v1/messages
 *
 * 该协议没有 JSON 模式开关，依靠提示词约束 + 解析端的宽松提取。
 * max_tokens 为必填，未配置时使用 [DEFAULT_MAX_TOKENS]。
 */
internal object AnthropicMessagesAdapter : ApiFormatAdapter {

    const val DEFAULT_MAX_TOKENS = 2048
    const val API_VERSION = "2023-06-01"

    override fun buildBody(
        config: AiProviderConfig,
        request: ChatRequest,
        temperature: Double?,
        maxTokens: Int?,
    ): JsonObject = buildJsonObject {
        put("model", config.model)
        put("max_tokens", maxTokens ?: DEFAULT_MAX_TOKENS)
        request.system?.takeIf { it.isNotBlank() }?.let { put("system", it) }
        putJsonArray("messages") {
            request.messages.forEach { message ->
                addJsonObject {
                    put("role", message.role.wire)
                    putJsonArray("content") {
                        message.parts.forEach { part ->
                            when (part) {
                                is ContentPart.Text -> addJsonObject {
                                    put("type", "text")
                                    put("text", part.text)
                                }
                                is ContentPart.Image -> addJsonObject {
                                    put("type", "image")
                                    putJsonObject("source") {
                                        put("type", "base64")
                                        put("media_type", part.mimeType)
                                        put("data", part.base64())
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (temperature != null) put("temperature", temperature)
    }

    override fun parseResponse(root: JsonObject): ChatResult {
        val content = root["content"].asArrayOrNull()
            ?: throw AiException(AiException.Kind.EMPTY_RESPONSE, "响应中没有 content")
        val texts = mutableListOf<String>()
        val thinking = mutableListOf<String>()
        content.forEach { block ->
            val obj = block.asObjectOrNull() ?: return@forEach
            when (obj["type"].asStringOrNull()) {
                "text" -> obj["text"].asStringOrNull()?.let(texts::add)
                "thinking" -> obj["thinking"].asStringOrNull()?.let(thinking::add)
            }
        }
        val usage = root["usage"].asObjectOrNull()?.let {
            TokenUsage(it["input_tokens"].asIntOrNull(), it["output_tokens"].asIntOrNull())
        }
        return ChatResult(
            text = texts.joinToString(""),
            reasoning = thinking.joinToString("\n").ifBlank { null },
            finishReason = root["stop_reason"].asStringOrNull(),
            usage = usage,
            model = root["model"].asStringOrNull(),
        )
    }
}
