package io.github.nix18.wardrobe.experiment

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.domain.*
import io.github.nix18.wardrobe.core.model.*
import io.github.nix18.wardrobe.data.background.BackgroundRenderer
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.pose.PoseRenderer
import io.github.nix18.wardrobe.data.repo.*
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import javax.imageio.ImageIO
import java.awt.image.BufferedImage
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import okhttp3.OkHttpClient
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Opt-in regression: use an external source photo + production analysis, crop/store, pose and prompt code. Never commit source photos. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class)
class LayeredTryOnExperiment {
    @Test fun generate() = runBlocking {
        assumeTrue(System.getenv("WARDROBE_EXPERIMENT") == "1" && System.getenv("WARDROBE_LAYERED_PHOTO") != null)
        val json = Json { ignoreUnknownKeys = true; prettyPrint = true; encodeDefaults = true }
        val env = File(System.getProperty("user.home"), ".wardrobe-poc.env").readLines().map { it.trim() }
            .filter { !it.startsWith("#") && '=' in it }.associate { it.substringBefore('=').trim() to it.substringAfter('=').trim().removeSurrounding("\"") }
        val config = AiProviderConfig("experiment", "experiment", apiFormat = env["API_FORMAT"]?.let { ApiFormat.valueOf(it) } ?: ApiFormat.OPENAI_IMAGES,
            baseUrl = env.getValue("API_BASE"), apiKey = env.getValue("API_KEY"), model = env.getValue("API_MODEL"), timeoutSeconds = 480)
        val http = OkHttpClient.Builder().connectTimeout(30, TimeUnit.SECONDS).readTimeout(10, TimeUnit.MINUTES).writeTimeout(2, TimeUnit.MINUTES).callTimeout(15, TimeUnit.MINUTES).build()
        val service = TryOnAiService(http, PromptResolver())
        val store = ImageStore(ApplicationProvider.getApplicationContext())
        val out = File("../build/layered-experiment/" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))).apply { mkdirs() }
        val photo = store.importBytes(File(requireNotNull(System.getenv("WARDROBE_LAYERED_PHOTO"))).readBytes())
        val analysis = json.decodeFromString<GarmentAnalysis>(File(requireNotNull(System.getenv("WARDROBE_ANALYSIS_OUTPUT"))).readText())
        val taxonomy = TaxonomySnapshot(DefaultTaxonomy.all(0))
        val draft = AnalysisMerger.apply(GarmentDraft(images = listOf(DraftImage.New(photo))), analysis, taxonomy, true)
        val parts = TryOnResolver.resolveParts(draft.tryOn, taxonomy.garmentTypesOf(draft.categoryIds), draft.tags)
        check(parts.count { it.type == GarmentType.TOP } >= 2) { "同类别叠穿必须至少保留内搭与外搭" }
        val totals = parts.groupingBy { it.type.slot }.eachCount()
        val seen = mutableMapOf<TryOnSlot, Int>()
        val infos = parts.map { part ->
            val layer = (seen[part.type.slot] ?: 0) + 1
            seen[part.type.slot] = layer
            ImagePrompts.GarmentInfo(part.type.slot, "${part.name}；${part.description}", layer, if (part.type.slot == TryOnSlot.ACCESSORY) 1 else totals.getValue(part.type.slot), sourceBox = part.bbox)
        }
        val garmentImage = store.readGarmentForAi(photo.fileName, null, 1536)
        File(out, "input_outfit.jpg").writeBytes(garmentImage.bytes)
        val refs = listOf(TryOnAiService.GarmentReference(garmentImage, infos, sharedPhoto = true))
        val pose = System.getenv("WARDROBE_POSE_LANDMARKS")?.let { path ->
            val raw = json.parseToJsonElement(File(path).readText()).jsonObject.getValue("landmarks").jsonArray.map { item ->
                if (item == JsonNull) null else item.jsonObject.let {
                    PoseFitter.Landmark(it.getValue("x").jsonPrimitive.float, it.getValue("y").jsonPrimitive.float, it.getValue("confidence").jsonPrimitive.float, it["z"]?.jsonPrimitive?.floatOrNull)
                }
            }
            val skeleton = requireNotNull(PoseFitter.fromBlazePose(raw))
            val poseImage = PoseRenderer.photoGuideForAi(store.readPoseForAi(photo.fileName, false), skeleton)
            File(out, "input_pose.png").writeBytes(poseImage.bytes)
            TryOnAiService.PoseInput(null, "", photo = poseImage, backGuide = true)
        }
        val modelDir = File(requireNotNull(System.getenv("WARDROBE_MODEL_DIR")))
        val bases = TryOnView.entries.associateWith { store.importBytes(File(modelDir, "model_${it.name.lowercase()}.png").readBytes()).fileName }
        val head = store.importBytes(File(modelDir, "model_head.png").readBytes())
        val identity = TryOnAiService.IdentityInput(store.readForAi(head.fileName, 1024), ImagePrompts.Identity.HEAD)
        val scene = BackgroundPresets.get("background-window")!!
        val background = TryOnAiService.BackgroundInput(BackgroundRenderer.forAi(scene), scene.description)
        val only = System.getenv("WARDROBE_LAYERED_VIEW")?.let { TryOnView.valueOf(it) }
        if (only == null) {
            val base = store.viewSheetForAi(TryOnView.entries.map { bases.getValue(it) }, 1536)
            val generated = service.tryOnTogether(config, ImagePrompts.Together.GRID, TryOnView.entries, listOf(base), refs,
                pose = pose, identity = identity, background = background).first()
            File(out, "tryon_sheet.png").writeBytes(generated.bytes)
            val panels = requireNotNull(ModelSheet.splitViews(store.decodeSheet(generated.bytes), 3, preserveScene = true))
            TryOnView.entries.zip(panels).forEach { (view, image) ->
                val buffered = BufferedImage(image.width, image.height, BufferedImage.TYPE_INT_RGB)
                buffered.setRGB(0, 0, image.width, image.height, image.pixels, 0, image.width)
                ImageIO.write(buffered, "png", File(out, "tryon_${view.name.lowercase()}.png"))
            }
        } else {
            val generated = service.tryOn(config, only, store.readForAi(bases.getValue(only), 1536), only, refs, pose = pose,
                identity = identity.takeIf { only != TryOnView.BACK }, background = background)
            File(out, "tryon_${only.name.lowercase()}.png").writeBytes(generated.bytes)
        }
        File(out, "inventory.json").writeText(json.encodeToString(GarmentAnalysis.serializer(), analysis))
        println("Layered regression: ${parts.size} independent pieces, two TOPs retained; output ${out.canonicalPath}")
    }
}
