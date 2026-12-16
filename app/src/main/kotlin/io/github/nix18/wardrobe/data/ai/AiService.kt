package io.github.nix18.wardrobe.data.ai

import android.util.Log
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.AiLogger
import io.github.nix18.wardrobe.core.ai.AiOutfitProposal
import io.github.nix18.wardrobe.core.ai.ClosetStylistItem
import io.github.nix18.wardrobe.core.ai.CompareSubject
import io.github.nix18.wardrobe.core.ai.ConnectionTestResult
import io.github.nix18.wardrobe.core.ai.GarmentAiService
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.RemoteEmbedder
import io.github.nix18.wardrobe.core.ai.image.ImageGenClient
import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.ai.prompt.TaxonomyContext
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ComparisonVerdict
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.core.model.QueryInterpretation
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.PromptRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import okhttp3.OkHttpClient
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/** 最近的 AI 调用日志（内存环形缓冲），用于设置页排查配置问题 */
@Singleton
class AiLogBuffer @Inject constructor() : AiLogger {
    private val _lines = MutableStateFlow<List<String>>(emptyList())
    val lines: StateFlow<List<String>> = _lines.asStateFlow()
    private val format = DateTimeFormatter.ofPattern("HH:mm:ss")

    override fun log(message: String) {
        Log.d("AI", message)
        val line = "${LocalTime.now().format(format)}  $message"
        _lines.update { (it + line).takeLast(MAX_LINES) }
    }

    fun clear() = _lines.update { emptyList() }

    private companion object {
        const val MAX_LINES = 200
    }
}

/**
 * 应用内 AI 能力的统一入口：根据任务选择服务、读取最新提示词与分类上下文，再调用 core:ai。
 */
@Singleton
class AiService @Inject constructor(
    private val http: OkHttpClient,
    private val providers: AiProviderRepository,
    private val prompts: PromptRepository,
    private val taxonomy: TaxonomyRepository,
    private val imageStore: ImageStore,
    private val log: AiLogBuffer,
) {
    suspend fun providerFor(task: AiTask): AiProviderConfig =
        providers.resolveFor(task) ?: throw AiException(
            AiException.Kind.CONFIG,
            if (task.generatesImage) {
                "还没有配置图像生成服务，请到“设置 › AI 服务”添加（如豆包 Seedream、通义千问图像、Gemini）"
            } else {
                "还没有配置 AI 服务，请到“设置 › AI 服务”添加"
            },
        )

    suspend fun isConfigured(): Boolean = providers.getAll().any { !it.apiFormat.generatesImages }

    /** 是否已配置图像生成服务（AI 试穿、生成模特需要） */
    suspend fun hasImageProvider(): Boolean = providers.getAll().any { it.apiFormat.generatesImages }

    private suspend fun service() = GarmentAiService(http, prompts.resolver(), log)

    /** AI 试穿与模特形象生成（每次获取最新的提示词覆盖） */
    suspend fun tryOnService() = TryOnAiService(http, prompts.resolver(), log)

    suspend fun taxonomyContext(): TaxonomyContext {
        val snapshot = taxonomy.current()
        return TaxonomyContext(
            categories = snapshot.categories.map { it.name },
            styles = snapshot.styles.map { it.name },
        )
    }

    /** 识别已入库的图片文件 */
    suspend fun analyzeFile(fileName: String, hint: String? = null): GarmentAnalysis {
        val provider = providerFor(AiTask.ANALYZE)
        val image = imageStore.readForAi(fileName, provider.imageMaxSide)
        log.log("识图打标 → ${provider.name} / ${provider.model}")
        return service().analyze(provider, image, taxonomyContext(), hint)
    }

    suspend fun analyze(image: ImagePayload, hint: String? = null): GarmentAnalysis {
        val provider = providerFor(AiTask.ANALYZE)
        log.log("识图打标 → ${provider.name} / ${provider.model}")
        return service().analyze(provider, image, taxonomyContext(), hint)
    }

    suspend fun compare(a: CompareSubject, b: CompareSubject): ComparisonVerdict {
        val provider = providerFor(AiTask.COMPARE)
        log.log("成对比对 → ${provider.name} / ${provider.model}")
        return service().compare(provider, a, b)
    }

    /** 读取比对所需的图片（按比对服务的图片尺寸设置） */
    suspend fun compareImage(fileName: String): ImagePayload {
        val provider = providerFor(AiTask.COMPARE)
        return imageStore.readForAi(fileName, provider.imageMaxSide)
    }

    suspend fun parseQuery(query: String): QueryInterpretation {
        val provider = providerFor(AiTask.PARSE_QUERY)
        log.log("搜索理解 → ${provider.name} / ${provider.model}")
        return service().parseQuery(provider, query, taxonomyContext())
    }

    suspend fun recommendOutfits(
        items: List<ClosetStylistItem>,
        wish: String,
        pinnedIds: List<String> = emptyList(),
        languageTag: String = "zh-CN",
    ): List<AiOutfitProposal> {
        val provider = providerFor(AiTask.PARSE_QUERY)
        log.log("AI 灵感搭配 → ${provider.name} / ${provider.model}")
        return service().recommendOutfits(
            config = provider,
            items = items,
            wish = wish,
            pinnedIds = pinnedIds,
            languageTag = languageTag,
        )
    }

    suspend fun testConnection(config: AiProviderConfig): ConnectionTestResult {
        log.log("测试连接 → ${config.name} / ${config.model}")
        return service().testConnection(config)
    }

    /** 测试图像生成服务：实际生成一张小图 */
    suspend fun testImageProvider(config: AiProviderConfig): TryOnAiService.TestResult = tryOnService().testConnection(config)

    suspend fun listModels(config: AiProviderConfig): List<String> =
        if (config.apiFormat.generatesImages) ImageGenClient(config, http, log).listModels() else service().client(config).listModels()

    suspend fun probeEmbeddingDimension(config: AiProviderConfig, model: String): Int =
        RemoteEmbedder(config, model, dimension = 1, sendDimensions = false, httpClient = http).probeDimension()
}
