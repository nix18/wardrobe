package io.github.nix18.wardrobe.core.ai.image

import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.AiLogger
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.ai.prompt.TemplateRenderer
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.TryOnView
import okhttp3.OkHttpClient

/**
 * AI 试穿与模特形象生成：渲染提示词、组织参考图并调用图像模型。
 *
 * 三视图的生成顺序由应用层决定：通常先生成正面，再把正面结果作为参考图分别生成侧面与背面，
 * 以保证三张图中衣物细节一致。
 */
class TryOnAiService(
    private val httpClient: OkHttpClient,
    private val prompts: PromptResolver,
    private val logger: AiLogger = AiLogger.NONE,
) {
    fun client(config: AiProviderConfig): ImageGenClient = ImageGenClient(config, httpClient, logger)

    /** 一张衣物参考图：单件，或按阅读顺序排列的多件拼图 */
    class GarmentReference(val image: ImagePayload, val items: List<ImagePrompts.GarmentInfo>)

    data class TestResult(val image: GeneratedImage, val latencyMs: Long, val text: String?)

    /**
     * 试穿动作：[skeleton] 为渲染好的动作骨骼图（null 表示只发送文字说明），[skeletonView] 是骨骼所画的视角；
     * [description] / [descriptionEn] 为中英文说明（英文为空时用中文）。
     */
    class PoseInput(
        val skeleton: ImagePayload?,
        val description: String,
        val descriptionEn: String = "",
        val skeletonView: TryOnView = TryOnView.FRONT,
    ) {
        fun text(english: Boolean): String = if (english) descriptionEn.ifBlank { description } else description
    }

    /**
     * 生成一个视角的试穿图。
     * @param base 模特底图；[baseView] 是它实际的视角（缺少该视角底图时用正面代替）
     * @param reference 已生成的正面试穿效果（生成侧面、背面时传入）；[referenceHeadless] 时已裁掉头部，只用于保持衣物细节
     * @param pose 动作要求；null 表示保持模特底图的姿势
     * @param baseIsResult [base] 是已经穿好衣物、摆好动作的正面结果（选择了动作时生成侧面、背面用）
     * @param identity 模特最初的正面形象，放在最后；[base] 是生成结果或由正面生成的侧面形象时，脸、发型、肤色以它为准，
     *   避免沿着多轮生成的链路逐轮走样
     */
    suspend fun tryOn(
        config: AiProviderConfig,
        view: TryOnView,
        base: ImagePayload,
        baseView: TryOnView,
        garments: List<GarmentReference>,
        reference: ImagePayload? = null,
        note: String = "",
        pose: PoseInput? = null,
        baseIsResult: Boolean = false,
        referenceHeadless: Boolean = false,
        identity: ImagePayload? = null,
    ): GeneratedImage {
        if (garments.isEmpty()) throw AiException(AiException.Kind.CONFIG, "请至少选择一件衣物")
        val english = ImagePrompts.isEnglish(config.effectiveFamily)
        // 没有骨骼图也没有文字说明的动作没有意义，按默认处理
        val effectivePose = pose?.takeIf { it.skeleton != null || it.text(english).isNotBlank() }
        val skeleton = effectivePose?.skeleton
        val total = 1 + (if (skeleton != null) 1 else 0) + garments.size + (if (reference != null) 1 else 0) + (if (identity != null) 1 else 0)
        val limit = maxInputImages(config)
        if (total > limit) {
            throw AiException(AiException.Kind.UNSUPPORTED, "参考图共 $total 张，超过“${config.model}”支持的 $limit 张")
        }
        val vars = ImagePrompts.forTryOn(
            view = view,
            baseView = baseView,
            garments = garments.map { ImagePrompts.GarmentImage(it.items) },
            hasReference = reference != null,
            note = note,
            english = english,
            pose = effectivePose?.let { ImagePrompts.PoseHint(imageView = it.skeletonView.takeIf { skeleton != null }, description = it.text(english)) },
            baseIsResult = baseIsResult,
            referenceHeadless = reference != null && referenceHeadless,
            hasIdentity = identity != null,
        )
        val images = listOf(base) + listOfNotNull(skeleton) + garments.map { it.image } + listOfNotNull(reference, identity)
        logger.log("AI 试穿（${view.label}${if (effectivePose != null) "，指定动作" else ""}）→ ${config.name} / ${config.model}")
        val template = prompts.resolve(config.effectiveFamily, AiTask.TRY_ON)
        var text = ImagePrompts.render(template, vars)
        // 用户自定义的旧模板里没有 {{pose_rule}}：选择了动作时把动作要求追加在末尾
        val usesPoseRule = ImagePrompts.POSE_RULE in TemplateRenderer.placeholders(template.system) + TemplateRenderer.placeholders(template.user)
        if (effectivePose != null && !usesPoseRule) text += "\n" + vars.getValue(ImagePrompts.POSE_RULE)
        return client(config).generate(ImageGenRequest(text, images)).first
    }

    /** 按身材与外貌描述生成模特正面形象（文生图） */
    suspend fun createModel(config: AiProviderConfig, profile: BodyProfile, note: String = ""): GeneratedImage {
        val vars = ImagePrompts.forModelCreate(profile, note, ImagePrompts.isEnglish(config.effectiveFamily))
        logger.log("生成模特 → ${config.name} / ${config.model}")
        return client(config).generate(ImageGenRequest(prompt(config, AiTask.MODEL_CREATE, vars))).first
    }

    /** 把用户照片预处理成干净的正面全身照 */
    suspend fun cleanupPhoto(config: AiProviderConfig, photo: ImagePayload, profile: BodyProfile, note: String = ""): GeneratedImage {
        val vars = ImagePrompts.forModelCleanup(profile, note, ImagePrompts.isEnglish(config.effectiveFamily))
        logger.log("模特照片预处理 → ${config.name} / ${config.model}")
        return client(config).generate(ImageGenRequest(prompt(config, AiTask.MODEL_CLEANUP, vars), listOf(photo))).first
    }

    /** 根据正面形象生成侧面或背面 */
    suspend fun modelView(config: AiProviderConfig, front: ImagePayload, view: TryOnView, note: String = ""): GeneratedImage {
        val vars = ImagePrompts.forModelView(view, note, ImagePrompts.isEnglish(config.effectiveFamily))
        logger.log("生成模特${view.label} → ${config.name} / ${config.model}")
        return client(config).generate(ImageGenRequest(prompt(config, AiTask.MODEL_VIEWS, vars), listOf(front))).first
    }

    /**
     * 脸部修复：[head] 为生成结果的头部特写（[view] 为正面或侧面），[reference] 为模特最初形象的头部特写。
     * 只重画脸、构图不变，返回正方形的特写，由应用对齐后只把脸部贴回原图。
     */
    suspend fun repairFace(config: AiProviderConfig, head: ImagePayload, reference: ImagePayload, view: TryOnView): GeneratedImage {
        val vars = ImagePrompts.forFaceFix(view, ImagePrompts.isEnglish(config.effectiveFamily))
        logger.log("脸部修复（${view.label}）→ ${config.name} / ${config.model}")
        val request = ImageGenRequest(prompt(config, AiTask.FACE_FIX, vars), listOf(head, reference), ImageAspect.SQUARE)
        return client(config).generate(request).first
    }

    /** 生成一张小图验证配置（会产生一次生图费用） */
    suspend fun testConnection(config: AiProviderConfig): TestResult {
        val prompt = if (ImagePrompts.isEnglish(config.effectiveFamily)) {
            "A product photo of a plain white cotton T-shirt laid flat on a pure white background."
        } else {
            "一件白色纯棉短袖T恤平铺在纯白背景上的商品图。"
        }
        logger.log("测试图像服务 → ${config.name} / ${config.model}")
        val result = client(config).generate(ImageGenRequest(prompt, aspect = ImageAspect.SQUARE))
        return TestResult(result.first, result.latencyMs, result.text)
    }

    fun prompt(config: AiProviderConfig, task: AiTask, variables: Map<String, String>): String =
        ImagePrompts.render(prompts.resolve(config.effectiveFamily, task), variables)

    companion object {
        /**
         * 把 [count] 件衣物分配到最多 [budget] 张参考图中：放得下时每件单独一张；
         * 放不下时前 budget-1 件单独成图，其余拼成最后一张。返回每张图包含的衣物下标。
         */
        fun groupGarments(count: Int, budget: Int): List<List<Int>> {
            require(budget >= 1) { "budget must be >= 1" }
            if (count <= budget) return (0 until count).map { listOf(it) }
            val singles = budget - 1
            return (0 until singles).map { listOf(it) } + listOf((singles until count).toList())
        }

        /**
         * 单次请求最多附带的参考图数量（含模特底图），按各家文档的上限保守取值：
         * 通义千问图像编辑、万相、Gemini 2.5 Flash Image 为 3 张；Seedream 4.x 输入最多 14 张；gpt-image 最多 16 张。
         * 衣物较多时由应用层拼成一张图，避免超限。
         */
        fun maxInputImages(config: AiProviderConfig): Int {
            val model = config.model.lowercase()
            return when {
                model.contains("qwen-image") || Regex("(^|/)wan").containsMatchIn(model) -> 3
                model.contains("gemini") && (model.contains("2.0") || model.contains("2.5")) -> 3
                model.contains("seedream") || model.contains("seededit") -> 10
                config.apiFormat == ApiFormat.ARK_IMAGES || config.apiFormat == ApiFormat.OPENAI_IMAGES -> 10
                model.contains("gemini") -> 6
                else -> 4
            }
        }
    }
}
