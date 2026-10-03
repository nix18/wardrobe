package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.AuthStyle

/**
 * 常见服务的预设，仅用于“一键填充”。模型名更新很快，界面上提供“获取模型列表”按钮，
 * 预设中的模型名只是示例，用户可以随意修改。
 */
data class ProviderPreset(
    val id: String,
    val name: String,
    val format: ApiFormat,
    val baseUrl: String,
    val exampleModels: List<String>,
    val supportsVision: Boolean = true,
    val jsonMode: Boolean = true,
    val authStyle: AuthStyle = AuthStyle.AUTO,
    val note: String = "",
) {
    val defaultModel: String get() = exampleModels.firstOrNull().orEmpty()
}

object ProviderPresets {

    val all: List<ProviderPreset> = listOf(
        ProviderPreset(
            id = "openai",
            name = "OpenAI",
            format = ApiFormat.RESPONSES,
            baseUrl = "https://api.openai.com/v1",
            exampleModels = listOf("gpt-5.4-mini", "gpt-5-mini", "gpt-4.1-mini"),
            note = "支持 Chat Completions 与 Responses 两种格式。",
        ),
        ProviderPreset(
            id = "anthropic",
            name = "Anthropic Claude",
            format = ApiFormat.ANTHROPIC_MESSAGES,
            baseUrl = "https://api.anthropic.com",
            exampleModels = listOf("claude-sonnet-5-5", "claude-haiku-4-5"),
            jsonMode = false,
            note = "Messages 协议无 JSON 模式，依靠提示词约束输出。",
        ),
        ProviderPreset(
            id = "deepseek",
            name = "DeepSeek",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://api.deepseek.com",
            exampleModels = listOf("deepseek-v4-flash", "deepseek-v4-pro"),
            note = "也提供 Anthropic 兼容端点 https://api.deepseek.com/anthropic 。若所选模型不支持图片，请关闭“支持图片输入”，并把识图任务分配给其他模型。",
        ),
        ProviderPreset(
            id = "qwen",
            name = "通义千问（阿里云百炼）",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1",
            exampleModels = listOf("qwen3-vl-plus", "qwen-vl-max", "qwen-vl-plus"),
            note = "国际站使用 https://dashscope-intl.aliyuncs.com/compatible-mode/v1 。Qwen3 思考模型如遇 JSON 模式报错，可在额外参数中加入 {\"enable_thinking\": false}。",
        ),
        ProviderPreset(
            id = "zhipu",
            name = "智谱 GLM",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://open.bigmodel.cn/api/paas/v4",
            exampleModels = listOf("glm-4.6v", "glm-4.5v", "glm-4v-flash"),
        ),
        ProviderPreset(
            id = "doubao",
            name = "豆包（火山方舟）",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://ark.cn-beijing.volces.com/api/v3",
            exampleModels = listOf("doubao-seed-1-6-vision-250815", "doubao-1-5-thinking-vision-pro-250428"),
            note = "模型名填写方舟控制台中的 Model ID 或推理接入点 ID（ep-…）。",
        ),
        ProviderPreset(
            id = "moonshot",
            name = "Kimi（月之暗面）",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://api.moonshot.cn/v1",
            exampleModels = listOf("moonshot-v1-8k-vision-preview", "kimi-latest"),
        ),
        ProviderPreset(
            id = "gemini",
            name = "Google Gemini",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://generativelanguage.googleapis.com/v1beta/openai",
            exampleModels = listOf("gemini-3-flash-preview", "gemini-2.5-flash"),
        ),
        ProviderPreset(
            id = "siliconflow",
            name = "硅基流动 SiliconFlow",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://api.siliconflow.cn/v1",
            exampleModels = listOf("Qwen/Qwen2.5-VL-72B-Instruct", "deepseek-ai/deepseek-vl2"),
        ),
        ProviderPreset(
            id = "openrouter",
            name = "OpenRouter",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://openrouter.ai/api/v1",
            exampleModels = listOf("openai/gpt-5-mini", "qwen/qwen3-vl-235b-a22b-instruct"),
        ),
        ProviderPreset(
            id = "ollama",
            name = "Ollama（本地 / 局域网）",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "http://192.168.1.100:11434/v1",
            exampleModels = listOf("qwen2.5vl:7b", "gemma3:12b", "llava:13b"),
            authStyle = AuthStyle.NONE,
            note = "把地址改为运行 Ollama 的电脑 IP；需在电脑上设置 OLLAMA_HOST=0.0.0.0。",
        ),
        ProviderPreset(
            id = "custom",
            name = "自定义",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "",
            exampleModels = emptyList(),
        ),
    )

    fun byId(id: String): ProviderPreset? = all.firstOrNull { it.id == id }
}
