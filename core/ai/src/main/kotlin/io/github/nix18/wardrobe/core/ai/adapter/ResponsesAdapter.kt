package io.github.nix18.wardrobe.core.ai.adapter

import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.ChatMessage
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
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** OpenAI Responses：POST {base}/responses */
internal object ResponsesAdapter : ApiFormatAdapter {

    override fun buildBody(
        config: AiProviderConfig,
        request: ChatRequest,
        temperature: Double?,
        maxTokens: Int?,
    ): JsonObject {
        val quirks = ModelQuirks.of(config)
        return buildJsonObject {
            put("model", config.model)
            request.system?.takeIf { it.isNotBlank() }?.let { put("instructions", it) }
            putJsonArray("input") {
                request.messages.forEach { message ->
                    addJsonObject {
                        put("role", message.role.wire)
                        putJsonArray("content") {
                            message.parts.forEach { part ->
                                when (part) {
                                    is ContentPart.Text -> addJsonObject {
                                        put("type", if (message.role == ChatMessage.Role.ASSISTANT) "output_text" else "input_text")
                                        put("text", part.text)
                                    }
                                    is ContentPart.Image -> addJsonObject {
                                        put("type", "input_image")
                                        put("image_url", part.dataUrl())
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (temperature != null && quirks.supportsTemperature) put("temperature", temperature)
            if (maxTokens != null) put("max_output_tokens", maxTokens)
            if (request.jsonMode) {
                putJsonObject("text") {
                    putJsonObject("format") { put("type", "json_object") }
                }
            }
            if (quirks.sendStoreFalse) put("store", false)
        }
    }

    override fun parseResponse(root: JsonObject): ChatResult {
        val texts = mutableListOf<String>()
        val reasoning = mutableListOf<String>()

        root["output"].asArrayOrNull()?.forEach { item ->
            val obj = item.asObjectOrNull() ?: return@forEach
            when (obj["type"].asStringOrNull()) {
                "message" -> obj["content"].asArrayOrNull()?.forEach { c ->
                    val part = c.asObjectOrNull() ?: return@forEach
                    val type = part["type"].asStringOrNull()
                    if (type == "output_text" || type == "text") part["text"].asStringOrNull()?.let(texts::add)
                }
                "reasoning" -> obj["summary"].asArrayOrNull()?.forEach { s ->
                    s.asObjectOrNull()?.get("text").asStringOrNull()?.let(reasoning::add)
                }
            }
        }
        // 部分兼容实现直接给出 output_text 汇总字段
        if (texts.isEmpty()) root["output_text"].asStringOrNull()?.let(texts::add)
        if (texts.isEmpty() && reasoning.isEmpty() && root["output"] == null) {
            throw AiException(AiException.Kind.EMPTY_RESPONSE, "响应中没有 output")
        }

        val usage = root["usage"].asObjectOrNull()?.let {
            TokenUsage(it["input_tokens"].asIntOrNull(), it["output_tokens"].asIntOrNull())
        }
        val status = root["status"].asStringOrNull()
        val incompleteReason = root["incomplete_details"].asObjectOrNull()?.get("reason").asStringOrNull()
        return ChatResult(
            text = texts.joinToString(""),
            reasoning = reasoning.joinToString("\n").ifBlank { null },
            finishReason = incompleteReason ?: status,
            usage = usage,
            model = root["model"].asStringOrNull(),
        )
    }
}
