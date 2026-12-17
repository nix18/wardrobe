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

    val generatesImages: Boolean get() = format.generatesImages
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
        // ---- Agent / Token Plan 订阅套餐通道（识图打标、查重与灵感搭配，不含试穿生图）
        ProviderPreset(
            id = "doubao-coding-plan",
            name = "豆包 Coding Plan（火山方舟套餐）",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://ark.cn-beijing.volces.com/api/coding/v3",
            exampleModels = listOf("doubao-seed-2.0-code", "ark-code-latest", "doubao-seed-2.0-pro"),
            note = "火山方舟 Coding Plan 专属订阅通道，支持个人交互式识图与穿搭推荐（不含试穿生图）；需使用 Coding Plan 专用 API Key。",
        ),
        ProviderPreset(
            id = "qwen-coding-plan",
            name = "百炼 Coding Plan（阿里云套餐）",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://coding.dashscope.aliyuncs.com/v1",
            exampleModels = listOf("qwen3.7-plus", "qwen3.6-plus", "qwen3.5-plus", "kimi-k2.5"),
            note = "需使用百炼 Coding Plan 专属 Key（sk-sp- 开头），与普通按量 Key（sk-）严格隔离；仅支持多模态对话与识图，不含试穿生图。",
        ),
        ProviderPreset(
            id = "zhipu-coding-plan",
            name = "智谱 GLM Coding Plan（包月套餐）",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://open.bigmodel.cn/api/coding/paas/v4",
            exampleModels = listOf("glm-5.3-flash", "glm-4.6v", "glm-4.5v"),
            note = "需在智谱控制台切换到「Coding Plan」标签页获取专属 Key；额度耗尽等待 5 小时自动刷新，不扣现金余额，不含试穿生图。",
        ),
        ProviderPreset(
            id = "minimax-token-plan",
            name = "MiniMax Token Plan / M Plan",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://api.minimaxi.com/v1",
            exampleModels = listOf("MiniMax-M4", "MiniMax-M3.1-Flash", "MiniMax-M3"),
            note = "国际版账号可将 Base URL 改为 https://api.minimax.io/v1 ；M4 原生支持多模态理解，不含试穿生图。",
        ),
        ProviderPreset(
            id = "tencent-token-plan",
            name = "腾讯云 TokenHub / Coding Plan",
            format = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = "https://api.lkeap.cloud.tencent.com/coding/v3",
            exampleModels = listOf("tc-code-latest", "hy4", "hy4-flash", "kimi-k3"),
            note = "需使用腾讯云 Token Plan 专属 Key（sk-sp- 或 sk-tp- 开头），与按量付费 Key 不互通；不含试穿生图。",
        ),
        // ---- 图像生成（AI 试穿、生成模特）
        ProviderPreset(
            id = "seedream",
            name = "豆包 Seedream（火山方舟）",
            format = ApiFormat.ARK_IMAGES,
            baseUrl = "https://ark.cn-beijing.volces.com/api/v3",
            exampleModels = listOf("doubao-seedream-4-5-251128", "doubao-seedream-4-0-250828"),
            note = "支持多张参考图，适合 AI 试穿与生成模特。需先在方舟控制台开通 Seedream 模型；模型名也可以填推理接入点 ID（ep-…）。",
        ),
        ProviderPreset(
            id = "qwen-image",
            name = "通义千问图像（阿里云百炼）",
            format = ApiFormat.DASHSCOPE_IMAGE,
            baseUrl = "https://dashscope.aliyuncs.com/api/v1",
            exampleModels = listOf("qwen-image-edit-plus", "qwen-image-2.0-pro", "qwen-image-plus"),
            note = "qwen-image-edit-plus 用于试穿与照片预处理（每次最多 3 张参考图，衣物较多时自动拼图）；“生成模特”是文生图，可在“任务分配”中改用 qwen-image-plus 等文生图模型。国际站使用 https://dashscope-intl.aliyuncs.com/api/v1 。",
        ),
        ProviderPreset(
            id = "gemini-image",
            name = "Gemini 图像（Nano Banana）",
            format = ApiFormat.GEMINI_IMAGE,
            baseUrl = "https://generativelanguage.googleapis.com",
            exampleModels = listOf("gemini-2.5-flash-image", "gemini-3.1-flash-image", "gemini-3-pro-image"),
            note = "Gemini 原生接口。使用中转平台时，若平台提供 Gemini 原生格式，把 Base URL 改为平台地址即可。",
        ),
        ProviderPreset(
            id = "openai-image",
            name = "OpenAI gpt-image",
            format = ApiFormat.OPENAI_IMAGES,
            baseUrl = "https://api.openai.com/v1",
            exampleModels = listOf("gpt-image-2", "gpt-image-1.5", "gpt-image-1-mini"),
            note = "有参考图时调用 /images/edits，否则调用 /images/generations。可在额外参数中加入 {\"quality\": \"high\"} 提高画质。",
        ),
        ProviderPreset(
            id = "openrouter-image",
            name = "OpenRouter 图像",
            format = ApiFormat.CHAT_IMAGE,
            baseUrl = "https://openrouter.ai/api/v1",
            exampleModels = listOf("google/gemini-2.5-flash-image", "openai/gpt-5-image-mini"),
            note = "通过 Chat Completions 输出图片，也适用于其他以同样方式返回图片的聚合平台。",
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
