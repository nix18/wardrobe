package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ModelFamily

/**
 * 少量已知的协议差异。只放“不处理就会报错”的情况，其余交给用户的“额外请求参数”覆盖。
 */
internal data class ModelQuirks(
    /** Chat Completions 中最大输出 token 的字段名 */
    val maxTokensField: String,
    /** 是否可以传 temperature（OpenAI 推理模型只接受默认值） */
    val supportsTemperature: Boolean,
    /** Responses 接口是否附带 store=false（仅 OpenAI 官方确定支持） */
    val sendStoreFalse: Boolean,
) {
    companion object {
        private val openAiReasoning = Regex("(^|/)(o\\d|gpt-5)")

        fun of(config: AiProviderConfig): ModelQuirks {
            val model = config.model.lowercase()
            val family = config.effectiveFamily
            val isOpenAiReasoning = family == ModelFamily.GPT && openAiReasoning.containsMatchIn(model)
            val isOfficialOpenAi = config.baseUrl.contains("api.openai.com")
            return ModelQuirks(
                maxTokensField = if (family == ModelFamily.GPT) "max_completion_tokens" else "max_tokens",
                supportsTemperature = !isOpenAiReasoning,
                sendStoreFalse = isOfficialOpenAi,
            )
        }
    }
}
