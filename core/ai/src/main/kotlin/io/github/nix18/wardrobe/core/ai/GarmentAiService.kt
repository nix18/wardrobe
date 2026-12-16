package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.ai.prompt.PromptVariables
import io.github.nix18.wardrobe.core.ai.prompt.StyleGuide
import io.github.nix18.wardrobe.core.ai.prompt.TaxonomyContext
import io.github.nix18.wardrobe.core.ai.prompt.TemplateRenderer
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ComparisonVerdict
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.core.model.QueryInterpretation
import io.github.nix18.wardrobe.core.model.TagDimension
import kotlinx.serialization.json.JsonObject
import okhttp3.OkHttpClient

/** 发送给模型的图片（已在应用层缩放、压缩） */
class ImagePayload(
    val bytes: ByteArray,
    val mimeType: String = "image/jpeg",
    val width: Int? = null,
    val height: Int? = null,
)

/** 参与比对的一件衣物：图片可选（无图时仅按文字比对） */
class CompareSubject(
    val image: ImagePayload?,
    val summary: String,
)

data class ConnectionTestResult(val reply: String, val latencyMs: Long, val model: String?)

/**
 * 衣物相关的 AI 能力：识图打标、成对比对、搜索语句理解。
 * 只依赖 [AiProviderConfig] 与提示词模板，与具体协议无关。
 */
class GarmentAiService(
    private val httpClient: OkHttpClient,
    private val prompts: PromptResolver,
    private val logger: AiLogger = AiLogger.NONE,
) {

    fun client(config: AiProviderConfig): AiClient = AiClient(config, httpClient, logger)

    suspend fun analyze(
        config: AiProviderConfig,
        image: ImagePayload,
        context: TaxonomyContext,
        hint: String? = null,
    ): GarmentAnalysis {
        if (!config.supportsVision) {
            throw AiException(
                AiException.Kind.UNSUPPORTED,
                "“${config.name}”未开启图片输入。请在服务配置中开启，或在“任务分配”里为识图打标指定支持图片的模型",
            )
        }
        val template = prompts.resolve(config.effectiveFamily, AiTask.ANALYZE)
        val vars = PromptVariables.forAnalyze(context, hint)
        val request = ChatRequest(
            system = TemplateRenderer.render(template.system, vars),
            messages = listOf(
                ChatMessage.user(
                    ContentPart.Text(TemplateRenderer.render(template.user, vars) + "\n\n" + PARTS_CONTRACT),
                    ContentPart.Image(image.bytes, image.mimeType),
                ),
            ),
            jsonMode = true,
        )
        val parsed = AnalysisParser.parseAnalysis(completeJson(config, request), image.width, image.height)
        return parsed.copy(
            categories = parsed.categories.mapNotNull { matchOption(it, context.categories) }.distinct(),
            styles = resolveStyles(parsed.styles, parsed.tags[TagDimension.STYLE], context.styles),
            model = config.model,
        )
    }

    suspend fun compare(config: AiProviderConfig, a: CompareSubject, b: CompareSubject): ComparisonVerdict {
        val template = prompts.resolve(config.effectiveFamily, AiTask.COMPARE)
        val vars = PromptVariables.forCompare(a.summary, b.summary)
        val withImages = config.supportsVision && a.image != null && b.image != null
        val parts = buildList {
            add(ContentPart.Text(TemplateRenderer.render(template.user, vars)))
            if (withImages) {
                add(ContentPart.Text("图A（Image A）："))
                add(ContentPart.Image(a.image!!.bytes, a.image.mimeType))
                add(ContentPart.Text("图B（Image B）："))
                add(ContentPart.Image(b.image!!.bytes, b.image.mimeType))
            } else {
                add(ContentPart.Text("（本次没有附带图片，请仅根据文字信息判断，并相应降低 confidence。）"))
            }
        }
        val request = ChatRequest(
            system = TemplateRenderer.render(template.system, vars),
            messages = listOf(ChatMessage(ChatMessage.Role.USER, parts)),
            jsonMode = true,
        )
        val verdict = AnalysisParser.parseVerdict(completeJson(config, request))
        // 纯文本比对的可信度上限
        return if (withImages) verdict else verdict.copy(confidence = verdict.confidence.coerceAtMost(0.6f))
    }

    suspend fun parseQuery(config: AiProviderConfig, query: String, context: TaxonomyContext): QueryInterpretation {
        val template = prompts.resolve(config.effectiveFamily, AiTask.PARSE_QUERY)
        val vars = PromptVariables.forQuery(query, context)
        val request = ChatRequest(
            system = TemplateRenderer.render(template.system, vars),
            messages = listOf(ChatMessage.user(TemplateRenderer.render(template.user, vars))),
            jsonMode = true,
        )
        val parsed = AnalysisParser.parseQuery(completeJson(config, request))
        return parsed.copy(
            category = matchOption(parsed.category, context.categories),
            styles = parsed.styles.flatMap { StyleGuide.match(it, context.styles) }.distinct(),
        )
    }

    /**
     * AI 穿搭灵感推荐：根据用户当前衣橱单品、场合/天气心愿以及必穿固定单品，推荐 2～3 套可直接勾选去 AI 试穿的搭配方案。
     */
    suspend fun recommendOutfits(
        config: AiProviderConfig,
        items: List<ClosetStylistItem>,
        wish: String,
        pinnedIds: List<String> = emptyList(),
        languageTag: String = "zh-CN",
    ): List<AiOutfitProposal> {
        if (items.isEmpty()) return emptyList()
        val pinnedSet = pinnedIds.toSet()
        val catalog = OutfitInspirationStylist.selectCatalogForPrompt(items, wish, pinnedSet)
        val validIds = catalog.map { it.id }.toSet()
        val request = ChatRequest(
            system = OutfitInspirationStylist.buildSystemPrompt(languageTag),
            messages = listOf(
                ChatMessage.user(
                    OutfitInspirationStylist.buildUserPrompt(
                        catalog = catalog,
                        wish = wish,
                        pinnedIds = pinnedIds.filter { it in validIds },
                    ),
                ),
            ),
            jsonMode = true,
        )
        val json = completeJson(config, request)
        return OutfitInspirationStylist.parseProposals(json, validIds)
    }

    /** 连通性测试：发送一句极短的文本 */
    suspend fun testConnection(config: AiProviderConfig): ConnectionTestResult {
        val result = client(config).chat(
            ChatRequest(
                system = null,
                messages = listOf(ChatMessage.user("请只回复两个字母：OK")),
                jsonMode = false,
                maxTokens = config.maxTokens,
            ),
        )
        return ConnectionTestResult(
            reply = result.text.ifBlank { result.reasoning.orEmpty() }.trim().take(200),
            latencyMs = result.latencyMs,
            model = result.model,
        )
    }

    /**
     * 请求并提取 JSON；若第一次输出无法解析，追加一轮“只输出 JSON”的纠正请求。
     */
    private suspend fun completeJson(config: AiProviderConfig, request: ChatRequest): JsonObject {
        val client = client(config)
        val first = client.chat(request)
        JsonExtractor.extractObject(first.text)?.let { return it }
        JsonExtractor.extractObject(first.reasoning)?.let { return it }

        logger.log("首次输出无法解析为 JSON，发送纠正请求")
        val correction = "上面的回复不是合法的 JSON。请严格按要求只输出一个 json 对象，不要输出任何其他内容。"
        val retryMessages = if (first.text.isNotBlank()) {
            request.messages + ChatMessage.assistant(first.text.take(4000)) + ChatMessage.user(correction)
        } else {
            request.messages.dropLast(1) +
                request.messages.last().let { it.copy(parts = it.parts + ContentPart.Text(correction)) }
        }
        val second = client.chat(request.copy(messages = retryMessages))
        return JsonExtractor.extractObject(second.text)
            ?: JsonExtractor.extractObject(second.reasoning)
            ?: throw AiException(
                AiException.Kind.PARSE,
                "模型没有返回有效的 JSON：${second.text.take(120)}",
                responseBody = second.text.take(2000),
            )
    }

    companion object {
        /** 数据契约也附在自定义旧模板后，避免“同类仅一件”继续丢失叠穿。 */
        private const val PARTS_CONTRACT = """Final parts contract (takes precedence over any earlier one-per-type rule):
For a full-body outfit photo, list EVERY independently wearable visible item in parts, including layered tops, outerwear, skirts/underskirts when visibly separate, socks/leg warmers, shoes and bags. Several entries may share garment_type. One pair of socks/shoes is one item. A decorative trim or sewn-on panel is part of its garment, not another garment.
Each entry needs garment_type, a distinct Simplified Chinese name, bbox and description. Also return tags for THAT item only (colour, material, details etc.; never copy the main garment's attributes onto accessories), and wearing:{side,quantity,position,coverage}. side is anatomical LEFT/RIGHT/BOTH/CENTER/UNKNOWN; account for the source viewpoint and mirror evidence, use UNKNOWN when uncertain. quantity counts physical pieces (a pair of socks=2). position and coverage describe visible wearing position and sock/boot height in Chinese; do not invent invisible geometry. Hair accessories supply only the objects, never the reference person's hair or hairstyle. Order overlapping garments from inner to outer. Describe actual visible colour blocks, fastening/opening, collars/cuffs, lengths, skirt tier count and contrasting hem, sock/boot heights, and asymmetric placement in the source image. Do not turn partial visibility into a plain generic garment or invent hidden construction. If only one product is presented and other items are incidental styling, list only the product.
"""

        /**
         * 识图结果中的风格：对应到用户的风格，并与模型自己在 tags.style 中的判断保持一致。
         * 模型有时会从用户列表里硬凑一个（例如前卫设计的衣服被选成“复古”），与 tags.style 不符的选择会被去掉；
         * tags.style 中能对应到用户风格的词则补上。tags.style 为空（如自定义的旧模板）时只做名称对应。
         */
        fun resolveStyles(picked: List<String>, judged: List<String>, userStyles: List<String>): List<String> {
            val chosen = picked.flatMap { StyleGuide.match(it, userStyles) }.distinct()
            if (judged.isEmpty()) return chosen.take(MAX_STYLES)
            val supported = judged.flatMap { StyleGuide.match(it, userStyles) }.distinct()
            return (chosen.filter { it in supported } + supported).distinct().take(MAX_STYLES)
        }

        private const val MAX_STYLES = 3

        /** 把模型给出的名称匹配到用户的选项（完全相同 > 忽略大小写 > 互相包含） */
        fun matchOption(value: String?, options: List<String>): String? {
            val v = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            options.firstOrNull { it == v }?.let { return it }
            options.firstOrNull { it.equals(v, ignoreCase = true) }?.let { return it }
            return options
                .filter { it.isNotBlank() && (v.contains(it, ignoreCase = true) || it.contains(v, ignoreCase = true)) }
                .maxByOrNull { it.length }
        }
    }
}
