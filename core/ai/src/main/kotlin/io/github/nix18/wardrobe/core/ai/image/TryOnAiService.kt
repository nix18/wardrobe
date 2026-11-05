package io.github.nix18.wardrobe.core.ai.image

import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.AiLogger
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.prompt.ScenePrompts
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.ai.prompt.TemplateRenderer
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.core.model.TryOnView
import okhttp3.OkHttpClient

/**
 * AI 试穿与模特形象生成：渲染提示词、组织参考图并调用图像模型。
 *
 * 每个视角最多经过两代生成：模特形象一次画成设定图（头肩特写 + 正、侧、背三个全身视角，由应用切开），
 * 试穿时以该视角的模特图为底图、头肩特写为长相参考，各视角互不依赖：可以每个视角各调用一次、并行生成（[tryOn]），
 * 也可以几个视角一次生成（[tryOnTogether]：并排画在一张图里，或用 Seedream 的组图一次返回一组），
 * 一起生成时穿法、动作和光线天然一致。
 */
class TryOnAiService(
    private val httpClient: OkHttpClient,
    private val prompts: PromptResolver,
    private val logger: AiLogger = AiLogger.NONE,
) {
    fun client(config: AiProviderConfig): ImageGenClient = ImageGenClient(config, httpClient, logger)

    /** 一张衣物参考图：单件，或按阅读顺序排列的多件拼图 */
    class GarmentReference(val image: ImagePayload, val items: List<ImagePrompts.GarmentInfo>, val sharedPhoto: Boolean = false)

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
        /** 照片动作优先使用原图，占用同一个动作参考图名额。 */
        val photo: ImagePayload? = null,
        val backGuide: Boolean = false,
    ) {
        fun text(english: Boolean): String = if (english) descriptionEn.ifBlank { description } else description
    }

    class BackgroundInput(val image: ImagePayload, val description: String = "")

    /** 长相参考：[image] 为头肩特写（[kind] = HEAD），旧模特没有特写时为正面全身照（FRONT） */
    class IdentityInput(val image: ImagePayload, val kind: ImagePrompts.Identity)

    /** 这次试穿的外观：[look] 为实际使用的外观，[changed] 表示试穿时临时调整过、与模特形象不同 */
    class LookInput(val look: ModelLook = ModelLook(), val gender: BodyGender = BodyGender.FEMALE, val changed: Boolean = false)

    /**
     * 生成一个视角的试穿图。
     * @param base 该视角的模特图；[baseView] 是它实际的视角（模特缺少该视角时用正面代替，由模型自行转身）
     * @param pose 动作要求；null 表示保持模特底图的姿势
     * @param identity 长相参考，放在最后；背面看不到脸，不必附带
     */
    suspend fun tryOn(
        config: AiProviderConfig,
        view: TryOnView,
        base: ImagePayload,
        baseView: TryOnView,
        garments: List<GarmentReference>,
        note: String = "",
        pose: PoseInput? = null,
        look: LookInput = LookInput(),
        identity: IdentityInput? = null,
        background: BackgroundInput? = null,
    ): GeneratedImage {
        if (garments.isEmpty()) throw AiException(AiException.Kind.CONFIG, "请至少选择一件衣物")
        val english = ImagePrompts.isEnglish(config.effectiveFamily)
        // 没有骨骼图也没有文字说明的动作没有意义，按默认处理
        val effectivePose = pose?.takeIf { it.photo != null || it.skeleton != null || it.text(english).isNotBlank() }
        val poseImage = effectivePose?.photo ?: effectivePose?.skeleton
        val total = 1 + (if (poseImage != null) 1 else 0) + (if (background != null) 1 else 0) + garments.size + (if (identity != null) 1 else 0)
        val limit = maxInputImages(config)
        if (total > limit) {
            throw AiException(AiException.Kind.UNSUPPORTED, "参考图共 $total 张，超过“${config.model}”支持的 $limit 张")
        }
        val vars = ImagePrompts.forTryOn(
            view = view,
            baseView = baseView,
            garments = garments.map { ImagePrompts.GarmentImage(it.items, it.sharedPhoto) },
            note = note,
            english = english,
            pose = effectivePose?.let { ImagePrompts.PoseHint(imageView = it.skeletonView.takeIf { poseImage != null }, description = it.text(english), photo = it.photo != null, backGuide = it.backGuide) },
            look = look.look,
            gender = look.gender,
            lookChanged = look.changed,
            identity = identity?.kind,
            scene = background?.description,
        )
        val images = listOf(base) + listOfNotNull(poseImage, background?.image) + garments.map { it.image } + listOfNotNull(identity?.image)
        logger.log("AI 试穿（${view.label}${if (effectivePose != null) "，指定动作" else ""}）→ ${config.name} / ${config.model}")
        // 旧模板没有 {{pose_rule}} 时，只有选择了动作才追加（未选动作的要求就是保持原姿势，旧模板本身已经写了）
        val text = prompt(config, AiTask.TRY_ON, vars, skipAppend = if (effectivePose == null) setOf(ImagePrompts.POSE_RULE) else emptySet())
        return client(config).generate(ImageGenRequest(text, images, ImageAspect.PORTRAIT)).first
    }

    /**
     * 几个视角一次生成（[views] 按正面、侧面、背面排序）。
     * [together] 为 GRID 时 [bases] 只有一张：各视角底图并排拼成的横版图，返回一张同样排版的多视角试穿图，由调用方切开；
     * 为 SET 时 [bases] 依次是各视角的底图，返回一组独立的图（接口可能少返回几张，按顺序对应 [views]）。
     * [pose] 的骨骼图（如有）是各视角骨骼并排拼成的一张，顺序与 [views] 相同。
     */
    suspend fun tryOnTogether(
        config: AiProviderConfig,
        together: ImagePrompts.Together,
        views: List<TryOnView>,
        bases: List<ImagePayload>,
        garments: List<GarmentReference>,
        note: String = "",
        pose: PoseInput? = null,
        look: LookInput = LookInput(),
        identity: IdentityInput? = null,
        background: BackgroundInput? = null,
    ): List<GeneratedImage> {
        if (garments.isEmpty()) throw AiException(AiException.Kind.CONFIG, "请至少选择一件衣物")
        require(bases.size == if (together == ImagePrompts.Together.GRID) 1 else views.size) { "底图数量与生成方式不符" }
        val english = ImagePrompts.isEnglish(config.effectiveFamily)
        val effectivePose = pose?.takeIf { it.photo != null || it.skeleton != null || it.text(english).isNotBlank() }
        val poseImage = effectivePose?.photo ?: effectivePose?.skeleton
        val total = bases.size + (if (poseImage != null) 1 else 0) + (if (background != null) 1 else 0) + garments.size + (if (identity != null) 1 else 0)
        val limit = maxTogetherInputs(config, together, views.size)
        if (total > limit) {
            throw AiException(AiException.Kind.UNSUPPORTED, "参考图共 $total 张，超过“${config.model}”一起生成时支持的 $limit 张")
        }
        val vars = ImagePrompts.forTryOnTogether(
            together = together,
            views = views,
            garments = garments.map { ImagePrompts.GarmentImage(it.items, it.sharedPhoto) },
            note = note,
            english = english,
            pose = effectivePose?.let { ImagePrompts.PoseHint(imageView = TryOnView.FRONT.takeIf { poseImage != null }, description = it.text(english), photo = it.photo != null, backGuide = it.backGuide) },
            look = look.look,
            gender = look.gender,
            lookChanged = look.changed,
            identity = identity?.kind,
            scene = background?.description,
        )
        val images = bases + listOfNotNull(poseImage, background?.image) + garments.map { it.image } + listOfNotNull(identity?.image)
        val how = if (together == ImagePrompts.Together.GRID) "并排画在一张图里" else "组图"
        logger.log("AI 试穿（${views.joinToString("、") { it.label }}一起生成，$how${if (effectivePose != null) "，指定动作" else ""}）→ ${config.name} / ${config.model}")
        val text = prompt(config, AiTask.TRY_ON, vars, skipAppend = if (effectivePose == null) setOf(ImagePrompts.POSE_RULE) else emptySet())
        val request = when (together) {
            ImagePrompts.Together.GRID -> ImageGenRequest(text, images, ImageAspect.views(views.size))
            ImagePrompts.Together.SET -> ImageGenRequest(text, images, ImageAspect.PORTRAIT, count = views.size)
        }
        val result = client(config).generate(request)
        return if (together == ImagePrompts.Together.GRID) listOf(result.first) else result.images.take(views.size)
    }

    /**
     * 当前的试穿提示词能否几个视角一起生成：一起生成要换掉“生成一张某视角全身照”这句（{{output}}），
     * 用户自定义的旧模板没有这个变量时只能分别生成
     */
    fun supportsTogether(config: AiProviderConfig): Boolean {
        val template = prompts.resolve(config.effectiveFamily, AiTask.TRY_ON)
        return ImagePrompts.OUTPUT in TemplateRenderer.placeholders(template.system) + TemplateRenderer.placeholders(template.user)
    }

    /** 模板创建时只处理空场景，不进入人物试穿的编辑链。 */
    suspend fun extractBackground(config: AiProviderConfig, photo: ImagePayload): GeneratedImage {
        logger.log("提取空背景 → ${config.name} / ${config.model}")
        return client(config).generate(ImageGenRequest(ScenePrompts.extract(ImagePrompts.isEnglish(config.effectiveFamily)),
            listOf(photo), ImageAspect.PORTRAIT)).first
    }

    /** 按身材、外貌与外观选项生成模特设定图（文生图，横版四列，由应用切开） */
    suspend fun createSheet(config: AiProviderConfig, profile: BodyProfile, note: String = ""): GeneratedImage {
        val vars = ImagePrompts.forModelCreate(profile, note, ImagePrompts.isEnglish(config.effectiveFamily))
        logger.log("生成模特设定图 → ${config.name} / ${config.model}")
        return client(config).generate(ImageGenRequest(prompt(config, AiTask.MODEL_CREATE, vars), aspect = ImageAspect.SHEET)).first
    }

    /** 把用户照片做成模特设定图 */
    suspend fun cleanupSheet(config: AiProviderConfig, photo: ImagePayload, profile: BodyProfile, note: String = ""): GeneratedImage {
        val vars = ImagePrompts.forModelCleanup(profile, note, ImagePrompts.isEnglish(config.effectiveFamily))
        logger.log("模特照片生成设定图 → ${config.name} / ${config.model}")
        return client(config).generate(ImageGenRequest(prompt(config, AiTask.MODEL_CLEANUP, vars), listOf(photo), ImageAspect.SHEET)).first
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

    /**
     * 渲染 [task] 的提示词。用户自定义的旧模板里没有动作、排版、外观等变量时（[ImagePrompts.appendIfMissing]），
     * 把它们的值追加在末尾；[skipAppend] 中的变量不追加。
     */
    fun prompt(config: AiProviderConfig, task: AiTask, variables: Map<String, String>, skipAppend: Set<String> = emptySet()): String {
        val template = prompts.resolve(config.effectiveFamily, task)
        val used = TemplateRenderer.placeholders(template.system) + TemplateRenderer.placeholders(template.user)
        val missing = ImagePrompts.appendIfMissing[task].orEmpty()
            .filter { it !in used && it !in skipAppend }
            .mapNotNull { variables[it]?.takeIf(String::isNotBlank) }
        return (listOf(ImagePrompts.render(template, variables)) + missing).joinToString("\n")
    }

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
         * 能否一次请求返回一组相互一致的图：火山方舟 Seedream 4.0 / 4.5 / 5.0-lite 的组图
         * （sequential_image_generation；5.0 Pro、5.0 Flash 与 3.x 不支持）
         */
        fun supportsImageSets(config: AiProviderConfig): Boolean {
            if (config.apiFormat != ApiFormat.ARK_IMAGES) return false
            val model = config.model.lowercase().substringAfterLast('/')
            val version = Regex("""seedream[-_ ]?(\d+)[-._](\d+)""").find(model)?.destructured ?: return false
            return when (version.component1()) {
                "4" -> true
                "5" -> "pro" !in model && "flash" !in model
                else -> false
            }
        }

        /** 一起生成时最多附带的参考图：组图还要满足“参考图 + 生成的图 ≤ 15” */
        fun maxTogetherInputs(config: AiProviderConfig, together: ImagePrompts.Together, views: Int): Int {
            val limit = maxInputImages(config)
            return if (together == ImagePrompts.Together.SET) minOf(limit, SET_TOTAL_LIMIT - views) else limit
        }

        /** Seedream 组图：参考图与生成的图合计不超过 15 张 */
        private const val SET_TOTAL_LIMIT = 15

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
