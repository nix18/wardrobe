package io.github.nix18.wardrobe.experiment

import io.github.nix18.wardrobe.core.ai.GarmentAiService
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.ai.prompt.TaxonomyContext
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.DefaultTaxonomy
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import kotlinx.serialization.json.Json
import javax.imageio.ImageIO
import java.io.ByteArrayInputStream
import java.util.concurrent.TimeUnit

/**
 * 识别实验：用真实的识别模型看示例照片（test/resources/screens）识别出的类别与各件衣物，
 * 检查整套穿搭的照片会不会把每一件都选上、只展示一件衣物的照片会不会把陪衬的衣服也算进来。
 * 只在设置 WARDROBE_EXPERIMENT=1 且用户目录下有 .wardrobe-poc.env（API_BASE / API_KEY）时运行：
 *   WARDROBE_EXPERIMENT=1 WARDROBE_ANALYZE_MODEL=<视觉模型> ./gradlew :app:testDebugUnitTest --tests '*AnalyzeExperiment*' -i
 * 结果只打印到测试输出，密钥不写入任何输出。
 */
class AnalyzeExperiment {

    private val envFile = File(System.getProperty("user.home"), ".wardrobe-poc.env")

    @Test
    fun analyze() {
        assumeTrue("设置 WARDROBE_EXPERIMENT=1 才运行", System.getenv("WARDROBE_EXPERIMENT") == "1")
        assumeTrue("缺少 ${envFile.path}", envFile.isFile)
        val env = envFile.readLines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") && '=' in it }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim().removeSurrounding("\"") }
        val config = AiProviderConfig(
            id = "experiment",
            name = "experiment",
            apiFormat = ApiFormat.CHAT_COMPLETIONS,
            baseUrl = env.getValue("API_BASE"),
            apiKey = env.getValue("API_KEY"),
            model = System.getenv("WARDROBE_ANALYZE_MODEL") ?: "gpt-6.1-sol",
            timeoutSeconds = 180,
        )
        val http = OkHttpClient.Builder().connectTimeout(30, TimeUnit.SECONDS).readTimeout(3, TimeUnit.MINUTES).build()
        val service = GarmentAiService(http, PromptResolver())
        val taxonomy = DefaultTaxonomy.all(0)
        val context = TaxonomyContext(
            categories = taxonomy.filter { it.kind == TaxonomyKind.CATEGORY }.map { it.name },
            styles = taxonomy.filter { it.kind == TaxonomyKind.STYLE }.map { it.name },
        )
        val files = (System.getenv("WARDROBE_PHOTOS") ?: "look1.jpg,look2.jpg,look3.jpg,coat.jpg,jeans.jpg,tee.jpg").split(',')
        val results = runBlocking {
            files.map { file ->
                async {
                    val bytes = File(file).takeIf { it.isFile }?.readBytes() ?: javaClass.getResourceAsStream("/screens/$file")!!.use { it.readBytes() }
                    val image = ImageIO.read(ByteArrayInputStream(bytes))
                    file to runCatching { service.analyze(config, ImagePayload(bytes, "image/jpeg", image.width, image.height), context) }
                }
            }.awaitAll()
        }
        check(results.all { it.second.isSuccess }) { "真实识别请求失败，详见输出" }
        results.forEach { (file, result) ->
            result.onSuccess { a ->
                System.getenv("WARDROBE_ANALYSIS_OUTPUT")?.let { path ->
                    File(path).apply { parentFile?.mkdirs() }.writeText(Json { prettyPrint = true; encodeDefaults = true }.encodeToString(GarmentAnalysis.serializer(), a))
                }
                println("$file：${a.name}｜类别 ${a.categories}｜试穿类别 ${a.garmentType}｜各件衣物 " +
                    a.parts.joinToString("、") { "${it.type.label}「${it.name}」" + if (it.bbox != null) "（有位置）" else "" })
            }.onFailure { println("$file：识别失败 ${it.message?.take(200)}") }
        }
    }
}
