package io.github.nix18.wardrobe.core.ai.adapter

import io.github.nix18.wardrobe.core.ai.ChatRequest
import io.github.nix18.wardrobe.core.ai.ChatResult
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import kotlinx.serialization.json.JsonObject

/**
 * 协议适配器：把统一的 [ChatRequest] 转成具体协议的请求体，并解析响应。
 * 新增协议（如 Gemini 原生 generateContent）只需实现该接口并在 [of] 中注册。
 */
internal interface ApiFormatAdapter {

    /** [temperature] / [maxTokens] 已经合并了请求覆盖值与配置默认值 */
    fun buildBody(
        config: AiProviderConfig,
        request: ChatRequest,
        temperature: Double?,
        maxTokens: Int?,
    ): JsonObject

    fun parseResponse(root: JsonObject): ChatResult

    companion object {
        /** 图像生成格式不走对话接口（由 ImageGenClient 处理），这里按 Chat Completions 兜底，调用前会被拦截 */
        fun of(format: ApiFormat): ApiFormatAdapter = when (format) {
            ApiFormat.RESPONSES -> ResponsesAdapter
            ApiFormat.ANTHROPIC_MESSAGES -> AnthropicMessagesAdapter
            else -> ChatCompletionsAdapter
        }
    }
}
