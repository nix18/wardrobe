package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask

enum class BundleCapability {
    /** 识图打标 + 查重 + 搜索 + AI 试穿 + 生成模特 全套配齐 */
    ALL_IN_ONE,
    /** 自动认衣服、贴标签、查重与智能搜索（不含试穿生图） */
    RECOGNITION_ONLY,
}

enum class NetworkRequirement {
    /** 国内网络直连，免翻墙 */
    CN_DIRECT,
    /** 需要海外网络环境 */
    OVERSEAS,
}

/** 套装中的一个底层服务角色：粘贴一次 Key，自动创建 1~3 个 AiProviderConfig 并绑定任务路由 */
data class BundleRoleSpec(
    val roleKey: String,
    val presetId: String,
    val friendlyNameZh: String,
    val friendlyNameEn: String,
    val modelOverride: String? = null,
    val extraBody: String = "",
    val maxConcurrency: Int = AiProviderConfig.DEFAULT_CONCURRENCY,
    val setAsDefaultChat: Boolean = false,
    val routeTasks: Set<AiTask> = emptySet(),
) {
    fun friendlyName(isChinese: Boolean): String = if (isChinese) friendlyNameZh else friendlyNameEn
}

data class WizardBundle(
    val id: String,
    val capability: BundleCapability,
    val network: NetworkRequirement,
    val apiKeyUrl: String,
    val activationUrl: String? = null,
    val docUrl: String? = null,
    val keyPattern: Regex,
    val roles: List<BundleRoleSpec>,
)

object WizardBundles {
    val all: List<WizardBundle> = listOf(
        // 1. 豆包 · 穿搭全能包（国内直连：识图 + Seedream 试穿一站配齐）
        WizardBundle(
            id = "doubao_all",
            capability = BundleCapability.ALL_IN_ONE,
            network = NetworkRequirement.CN_DIRECT,
            apiKeyUrl = "https://console.volcengine.com/ark/region:cn-beijing/apiKey",
            activationUrl = "https://console.volcengine.com/ark/region:cn-beijing/openManagement",
            docUrl = "https://docs.volcengine.com/docs/ark/quick-start?lang=zh",
            keyPattern = Regex("^(ark-[A-Za-z0-9_-]{16,}|[0-9a-fA-F]{8}-([0-9a-fA-F]{4}-){3}[0-9a-fA-F]{12})$"),
            roles = listOf(
                BundleRoleSpec(
                    roleKey = "doubao_chat",
                    presetId = "doubao",
                    friendlyNameZh = "豆包 · 自动认衣服",
                    friendlyNameEn = "Doubao · Auto Tagging",
                    setAsDefaultChat = true,
                    routeTasks = setOf(AiTask.ANALYZE, AiTask.COMPARE, AiTask.PARSE_QUERY),
                ),
                BundleRoleSpec(
                    roleKey = "doubao_tryon",
                    presetId = "seedream",
                    friendlyNameZh = "豆包 · 魔法试衣镜",
                    friendlyNameEn = "Doubao · Magic Mirror",
                    routeTasks = setOf(AiTask.TRY_ON, AiTask.MODEL_CREATE, AiTask.MODEL_CLEANUP),
                ),
            ),
        ),
        // 2. 通义千问 · 百炼全能包（一键三配：自动区分图生图试穿与文生图捏模特）
        WizardBundle(
            id = "qwen_all",
            capability = BundleCapability.ALL_IN_ONE,
            network = NetworkRequirement.CN_DIRECT,
            apiKeyUrl = "https://bailian.console.aliyun.com/?tab=model#/api-key",
            docUrl = "https://help.aliyun.com/zh/model-studio/get-api-key",
            keyPattern = Regex("^sk-[a-zA-Z0-9_-]{24,}$"),
            roles = listOf(
                BundleRoleSpec(
                    roleKey = "qwen_chat",
                    presetId = "qwen",
                    friendlyNameZh = "通义千问 · 自动认衣服",
                    friendlyNameEn = "Qwen · Auto Tagging",
                    extraBody = "{\"enable_thinking\": false}",
                    setAsDefaultChat = true,
                    routeTasks = setOf(AiTask.ANALYZE, AiTask.COMPARE, AiTask.PARSE_QUERY),
                ),
                BundleRoleSpec(
                    roleKey = "qwen_tryon_edit",
                    presetId = "qwen-image",
                    friendlyNameZh = "通义万相 · 魔法试衣镜",
                    friendlyNameEn = "Qwen Image · Magic Mirror",
                    modelOverride = "qwen-image-edit-plus",
                    routeTasks = setOf(AiTask.TRY_ON, AiTask.MODEL_CLEANUP),
                ),
                BundleRoleSpec(
                    roleKey = "qwen_model_create",
                    presetId = "qwen-image",
                    friendlyNameZh = "通义万相 · 虚拟模特",
                    friendlyNameEn = "Qwen Image · Model Muse",
                    modelOverride = "qwen-image-plus",
                    routeTasks = setOf(AiTask.MODEL_CREATE),
                ),
            ),
        ),
        // 3. Google Gemini · 海外全能包（免绑卡 + Nano Banana 试穿）
        WizardBundle(
            id = "gemini_all",
            capability = BundleCapability.ALL_IN_ONE,
            network = NetworkRequirement.OVERSEAS,
            apiKeyUrl = "https://aistudio.google.com/apikey",
            docUrl = "https://aistudio.google.com/docs/api-key",
            keyPattern = Regex("^AIza[A-Za-z0-9_-]{31,45}$"),
            roles = listOf(
                BundleRoleSpec(
                    roleKey = "gemini_chat",
                    presetId = "gemini",
                    friendlyNameZh = "Gemini · 自动认衣服",
                    friendlyNameEn = "Gemini · Auto Tagging",
                    modelOverride = "gemini-2.5-flash",
                    setAsDefaultChat = true,
                    routeTasks = setOf(AiTask.ANALYZE, AiTask.COMPARE, AiTask.PARSE_QUERY),
                ),
                BundleRoleSpec(
                    roleKey = "gemini_image",
                    presetId = "gemini-image",
                    friendlyNameZh = "Gemini · 魔法试衣镜",
                    friendlyNameEn = "Gemini · Magic Mirror",
                    modelOverride = "gemini-2.5-flash-image",
                    routeTasks = setOf(AiTask.TRY_ON, AiTask.MODEL_CREATE, AiTask.MODEL_CLEANUP),
                ),
            ),
        ),
        // 4. 智谱清言 · 零元免费认衣服卡（GLM-4V-Flash 免费视觉模型）
        WizardBundle(
            id = "zhipu_free",
            capability = BundleCapability.RECOGNITION_ONLY,
            network = NetworkRequirement.CN_DIRECT,
            apiKeyUrl = "https://open.bigmodel.cn/apikey/platform",
            docUrl = "https://docs.bigmodel.cn/cn/guide/start/quick-start",
            keyPattern = Regex("^[0-9a-zA-Z_-]{16,48}\\.[0-9a-zA-Z_-]{10,48}$"),
            roles = listOf(
                BundleRoleSpec(
                    roleKey = "zhipu_free_vision",
                    presetId = "zhipu",
                    friendlyNameZh = "智谱 GLM · 免费认衣服",
                    friendlyNameEn = "Zhipu GLM · Free Tagging",
                    modelOverride = "glm-4v-flash",
                    maxConcurrency = 1,
                    setAsDefaultChat = true,
                    routeTasks = setOf(AiTask.ANALYZE, AiTask.COMPARE, AiTask.PARSE_QUERY),
                ),
            ),
        ),
        // 5. 硅基流动 · 手机号秒开识图入门包
        WizardBundle(
            id = "siliconflow_starter",
            capability = BundleCapability.RECOGNITION_ONLY,
            network = NetworkRequirement.CN_DIRECT,
            apiKeyUrl = "https://cloud.siliconflow.cn/me/account/ak",
            docUrl = "https://docs.siliconflow.cn/docs/userguide/quickstart",
            keyPattern = Regex("^sk-[a-zA-Z0-9_-]{24,}$"),
            roles = listOf(
                BundleRoleSpec(
                    roleKey = "siliconflow_vision",
                    presetId = "siliconflow",
                    friendlyNameZh = "硅基流动 · 自动认衣服",
                    friendlyNameEn = "SiliconFlow · Auto Tagging",
                    modelOverride = "Qwen/Qwen2.5-VL-72B-Instruct",
                    setAsDefaultChat = true,
                    routeTasks = setOf(AiTask.ANALYZE, AiTask.COMPARE, AiTask.PARSE_QUERY),
                ),
            ),
        ),
    )

    fun byId(id: String): WizardBundle? = all.firstOrNull { it.id == id }
}

/**
 * 智能剪贴板清洗与贴错平台识别：
 * 自动剔除复制时混入的空格、引号、`Bearer ` 前缀或说明文字，并在贴错平台钥匙时温柔提示对应套装。
 */
object SmartKeyExtractor {
    private val CANDIDATE_TOKENS = listOf(
        Regex("AIza[A-Za-z0-9_-]{31,45}"),
        Regex("ark-[A-Za-z0-9_-]{16,}"),
        Regex("[0-9a-fA-F]{8}-([0-9a-fA-F]{4}-){3}[0-9a-fA-F]{12}"),
        Regex("[0-9a-zA-Z_-]{16,48}\\.[0-9a-zA-Z_-]{10,48}"),
        Regex("sk-[A-Za-z0-9_-]{24,}"),
    )

    data class ParseOutcome(
        val extractedKey: String,
        val matchesCurrentBundle: Boolean,
        val suggestedBundle: WizardBundle? = null,
    )

    fun parse(rawText: String, target: WizardBundle): ParseOutcome {
        val cleaned = rawText.trim()
            .removePrefix("Bearer ")
            .removePrefix("bearer ")
            .trim('"', '\'', '“', '”', ' ', '\n', '\r', '\t')
        if (cleaned.isEmpty()) {
            return ParseOutcome("", matchesCurrentBundle = false)
        }
        val exactInText = target.keyPattern.find(cleaned)?.value
            ?: CANDIDATE_TOKENS.firstNotNullOfOrNull { it.find(cleaned)?.value }
            ?: cleaned

        if (target.keyPattern.matches(exactInText)) {
            return ParseOutcome(exactInText, matchesCurrentBundle = true)
        }

        val detectedOther = when {
            exactInText.startsWith("AIza") && WizardBundles.byId("gemini_all")?.keyPattern?.matches(exactInText) == true ->
                WizardBundles.byId("gemini_all")
            exactInText.contains('.') && WizardBundles.byId("zhipu_free")?.keyPattern?.matches(exactInText) == true ->
                WizardBundles.byId("zhipu_free")
            (exactInText.startsWith("ark-") || exactInText.count { it == '-' } == 4) &&
                WizardBundles.byId("doubao_all")?.keyPattern?.matches(exactInText) == true ->
                WizardBundles.byId("doubao_all")
            exactInText.startsWith("sk-") && target.id !in setOf("qwen_all", "siliconflow_starter") ->
                WizardBundles.byId("qwen_all")
            else -> null
        }
        return ParseOutcome(exactInText, matchesCurrentBundle = false, suggestedBundle = detectedOther)
    }
}
