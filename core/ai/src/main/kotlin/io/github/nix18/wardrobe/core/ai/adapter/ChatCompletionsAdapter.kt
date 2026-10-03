package io.github.nix18.wardrobe.core.ai.adapter

import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.ChatRequest
import io.github.nix18.wardrobe.core.ai.ChatResult
import io.github.nix18.wardrobe.core.ai.ContentPart
import io.github.nix18.wardrobe.core.ai.ModelQuirks
import io.github.nix18.wardrobe.core.ai.TokenUsage
import io.github.nix18.wardrobe.core.ai.asArrayOrNull
import io.github.nix18.wardrobe.core.ai.asIntOrNull
import io.github.nix18.wardrobe.core.ai.asObjectOrNull
import io.github.nix18.wardrobe.core.ai.asStringOrNull
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** OpenAI Chat Completions：POST {base}/chat/completions */
internal object ChatCompletionsAdapter : ApiFormatAdapter {

    override fun buildBody(
        config: AiProviderConfig,
        request: ChatRequest,
        temperature: Double?,
        maxTokens: Int?,
    ): JsonObject {
        val quirks = ModelQuirks.of(config)
        return buildJsonObject {
            put("model", config.model)
            putJsonArray("messages") {
                request.system?.takeIf { it.isNotBlank() }?.let { system ->
                    addJsonObject {
                        put("role", "system")
                        put("content", system)
                    }
                }
                request.messages.forEach { message ->
                    addJsonObject {
                        put("role", message.role.wire)
                        val textOnly = message.parts.all { it is ContentPart.Text }
                        if (textOnly) {
                            // 纯文本时使用字符串形式，兼容只认字符串 content 的老旧服务
                            put("content", message.parts.joinToString("\n") { (it as ContentPart.Text).text })
                        } else {
                            putJsonArray("content") {
                                message.parts.forEach { part ->
                                    when (part) {
                                        is ContentPart.Text -> addJsonObject {
                                            put("type", "text")
                                            put("text", part.text)
                                        }
                                        is ContentPart.Image -> addJsonObject {
                                            put("type", "image_url")
                                            putJsonObject("image_url") { put("url", part.dataUrl()) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (temperature != null && quirks.supportsTemperature) put("temperature", temperature)
            if (maxTokens != null) put(quirks.maxTokensField, maxTokens)
            if (request.jsonMode) putJsonObject("response_format") { put("type", "json_object") }
            put("stream", false)
        }
    }

    override fun parseResponse(root: JsonObject): ChatResult {
        val choice = root["choices"].asArrayOrNull()?.firstOrNull().asObjectOrNull()
            ?: throw AiException(AiException.Kind.EMPTY_RESPONSE, "响应中没有 choices")
        val message = choice["message"].asObjectOrNull()
        val text = contentToText(message?.get("content"))
        val reasoning = message?.get("reasoning_content").asStringOrNull()
            ?: message?.get("reasoning").asStringOrNull()
        val usage = root["usage"].asObjectOrNull()?.let {
            TokenUsage(it["prompt_tokens"].asIntOrNull(), it["completion_tokens"].asIntOrNull())
        }
        return ChatResult(
            text = text,
            reasoning = reasoning,
            finishReason = choice["finish_reason"].asStringOrNull(),
            usage = usage,
            model = root["model"].asStringOrNull(),
        )
    }

    /** content 可能是字符串，也可能是 [{type:text,text:...}] 数组 */
    private fun contentToText(content: JsonElement?): String = when (content) {
        is JsonPrimitive -> content.asStringOrNull().orEmpty()
        is JsonArray -> content.mapNotNull { part ->
            val obj = part.asObjectOrNull() ?: return@mapNotNull part.asStringOrNull()
            obj["text"].asStringOrNull()
        }.joinToString("")
        else -> ""
    }
}
