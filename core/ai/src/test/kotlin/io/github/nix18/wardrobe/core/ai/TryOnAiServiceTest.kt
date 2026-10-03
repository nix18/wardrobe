package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.ai.prompt.PromptOverrides
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PromptTemplate
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Base64
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TryOnAiServiceTest {

    private lateinit var server: MockWebServer
    private val png = byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte(), 1, 2, 3, 4)
    private val profile = BodyProfile(
        id = "b", name = "模特", gender = BodyGender.FEMALE, heightCm = 165f, weightKg = 52f, bustCm = 84f, waistCm = 66f,
        hipCm = 90f, shoulderCm = 38.5f, inseamCm = 75f, createdAt = 0, updatedAt = 0,
    )

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun config(model: String = "doubao-seedream-4-5-251128") = AiProviderConfig(
        id = "p", name = "Seedream", apiFormat = ApiFormat.ARK_IMAGES, baseUrl = server.url("/api/v3").toString(), apiKey = "k", model = model,
    )

    private fun garment(slot: TryOnSlot, text: String) =
        TryOnAiService.GarmentReference(ImagePayload(byteArrayOf(9)), listOf(ImagePrompts.GarmentInfo(slot, text)))

    @Test
    fun tryOn_ordersImagesAndDescribesThem() = runTest {
        server.enqueue(
            MockResponse.Builder().code(200).body("""{"data":[{"b64_json":"${Base64.getEncoder().encodeToString(png)}"}]}""").build(),
        )
        val service = TryOnAiService(OkHttpClient(), PromptResolver())
        service.tryOn(
            config = config(),
            view = TryOnView.BACK,
            base = ImagePayload(byteArrayOf(1)),
            baseView = TryOnView.BACK,
            garments = listOf(garment(TryOnSlot.TOP, "白色短款夹克"), garment(TryOnSlot.BOTTOM, "蓝色牛仔裤")),
            reference = ImagePayload(byteArrayOf(2)),
            note = "外套敞开穿",
        )
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        assertEquals(4, body["image"]!!.jsonArray.size)
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("生成一张背面全身照"))
        assertTrue(prompt.contains("图2：上装——白色短款夹克"))
        assertTrue(prompt.contains("图3：下装——蓝色牛仔裤"))
        assertTrue(prompt.contains("图4：同一模特穿着这些衣物的正面效果"))
        assertTrue(prompt.contains("保持图1中背对镜头的站姿"))
        assertTrue(prompt.contains("补充要求：外套敞开穿"))
        assertFalse(prompt.contains("{{"))
    }

    @Test
    fun tryOn_rejectsTooManyImages() = runTest {
        val service = TryOnAiService(OkHttpClient(), PromptResolver())
        val e = assertFailsWith<AiException> {
            service.tryOn(
                config = config(model = "qwen-image-edit-plus").copy(apiFormat = ApiFormat.DASHSCOPE_IMAGE),
                view = TryOnView.FRONT,
                base = ImagePayload(byteArrayOf(1)),
                baseView = TryOnView.FRONT,
                garments = listOf(garment(TryOnSlot.TOP, "a"), garment(TryOnSlot.BOTTOM, "b"), garment(TryOnSlot.SHOES, "c")),
            )
        }
        assertEquals(AiException.Kind.UNSUPPORTED, e.kind)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun englishPrompts_forGeminiAndCollages() {
        val vars = ImagePrompts.forTryOn(
            view = TryOnView.SIDE,
            baseView = TryOnView.FRONT,
            garments = listOf(
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "white tee"), ImagePrompts.GarmentInfo(TryOnSlot.SHOES, "sneakers"))),
            ),
            hasReference = false,
            note = "",
            english = true,
        )
        val prompt = ImagePrompts.render(ImagePrompts.template(ModelFamily.GEMINI, AiTask.TRY_ON), vars)
        assertTrue(prompt.contains("Image 1: front full-body photo of the model"))
        assertTrue(prompt.contains("Image 2: a collage of 2 items"))
        assertTrue(prompt.contains("1. top — white tee"))
        assertTrue(prompt.contains("turn the model 90° to the right"))
        assertFalse(prompt.contains("Additional requirements"))
    }

    @Test
    fun modelPrompts_describeBodyAndAppearance() {
        val vars = ImagePrompts.forModelCreate(profile.copy(appearance = "短发，戴眼镜"), "", english = false)
        val prompt = ImagePrompts.render(ImagePrompts.template(ModelFamily.DOUBAO, AiTask.MODEL_CREATE), vars)
        assertTrue(prompt.contains("女性模特，短发，戴眼镜"))
        assertTrue(prompt.contains("身高 165cm，体重 52kg"))
        assertTrue(prompt.contains("肩宽 38.5cm"))
        assertTrue(prompt.contains("体型匀称"))
        val defaultLook = ImagePrompts.person(profile, english = false)
        assertTrue(defaultLook.contains("东亚女性"))
    }

    @Test
    fun userSystemPromptIsPrepended() {
        val resolver = PromptResolver(PromptOverrides { _, task -> if (task == AiTask.MODEL_VIEWS) PromptTemplate("风格：杂志大片", "生成{{view}}") else null })
        val prompt = TryOnAiService(OkHttpClient(), resolver)
            .prompt(config(), AiTask.MODEL_VIEWS, ImagePrompts.forModelView(TryOnView.SIDE, "", english = false))
        assertEquals("风格：杂志大片\n\n生成侧面", prompt)
    }

    @Test
    fun groupGarments() {
        assertEquals(listOf(listOf(0), listOf(1)), TryOnAiService.groupGarments(2, 9))
        assertEquals(listOf(listOf(0, 1, 2)), TryOnAiService.groupGarments(3, 1))
        assertEquals(listOf(listOf(0), listOf(1, 2, 3)), TryOnAiService.groupGarments(4, 2))
    }

    @Test
    fun inputLimits() {
        assertEquals(3, TryOnAiService.maxInputImages(config("qwen-image-edit-plus")))
        assertEquals(3, TryOnAiService.maxInputImages(config("gemini-2.5-flash-image")))
        assertEquals(10, TryOnAiService.maxInputImages(config("doubao-seedream-4-0-250828")))
        assertEquals(10, TryOnAiService.maxInputImages(config("ep-20250101-xxxx")))
    }
}
