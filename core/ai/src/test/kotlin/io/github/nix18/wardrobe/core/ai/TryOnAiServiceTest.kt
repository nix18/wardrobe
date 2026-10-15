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

    /** 侧面：正面效果裁掉头部只作衣物参考，模特最初的形象放在最后，脸以它为准 */
    @Test
    fun tryOn_headlessReferenceAndIdentityGoLast() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
            config = config(),
            view = TryOnView.SIDE,
            base = ImagePayload(byteArrayOf(1)),
            baseView = TryOnView.SIDE,
            garments = listOf(garment(TryOnSlot.TOP, "白色衬衫")),
            reference = ImagePayload(byteArrayOf(2)),
            referenceHeadless = true,
            identity = ImagePayload(byteArrayOf(3)),
        )
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        val images = body["image"]!!.jsonArray.map { it.jsonPrimitive.content }
        assertEquals(4, images.size)
        assertEquals("data:image/jpeg;base64," + Base64.getEncoder().encodeToString(byteArrayOf(3)), images[3], "模特最初的形象是最后一张")
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("图3：同一模特穿着这些衣物的正面效果（已裁掉头部），只用于保持衣物细节一致"))
        assertTrue(prompt.contains("图4：模特最初的正面形象，人物的脸、五官、发型和肤色以它为准"))

        val english = ImagePrompts.forTryOn(
            view = TryOnView.SIDE,
            baseView = TryOnView.FRONT,
            garments = listOf(ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "white shirt")))),
            hasReference = false,
            note = "",
            english = true,
            pose = ImagePrompts.PoseHint(imageView = null, description = "waving"),
            baseIsResult = true,
            hasIdentity = true,
        )
        assertTrue(english.getValue(ImagePrompts.IMAGES).contains("Image 3: the model's original front-view portrait. Follow it for the face"))
    }

    @Test
    fun identityImageCountsTowardsTheLimit() = runTest {
        val e = assertFailsWith<AiException> {
            TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
                config = config(model = "qwen-image-edit-plus").copy(apiFormat = ApiFormat.DASHSCOPE_IMAGE),
                view = TryOnView.SIDE,
                base = ImagePayload(byteArrayOf(1)),
                baseView = TryOnView.SIDE,
                garments = listOf(garment(TryOnSlot.TOP, "a")),
                reference = ImagePayload(byteArrayOf(2)),
                identity = ImagePayload(byteArrayOf(3)),
            )
        }
        assertEquals(AiException.Kind.UNSUPPORTED, e.kind)
        assertEquals(0, server.requestCount)
    }

    /** 脸部修复：头部特写在前、模特最初形象的特写在后，要求构图不变、按侧脸角度重画 */
    @Test
    fun repairFace_sendsHeadThenReference() = runTest {
        server.enqueue(okImage())
        val result = TryOnAiService(OkHttpClient(), PromptResolver()).repairFace(
            config(), head = ImagePayload(byteArrayOf(1)), reference = ImagePayload(byteArrayOf(2)), view = TryOnView.SIDE,
        )
        assertEquals("image/png", result.mimeType)
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        val images = body["image"]!!.jsonArray.map { it.jsonPrimitive.content }
        assertEquals(listOf(byteArrayOf(1), byteArrayOf(2)).map { "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(it) }, images)
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.startsWith("脸部修复：图1是从一张全身照中裁出的头部特写（侧面），图2是同一位模特最初的形象"))
        assertTrue(prompt.contains("保持侧脸的角度和轮廓"))
        assertTrue(prompt.contains("与图1完全一致，不要移动、缩放或裁切画面"))
        assertFalse(prompt.contains("{{"))

        val en = ImagePrompts.render(ImagePrompts.template(ModelFamily.GPT, AiTask.FACE_FIX), ImagePrompts.forFaceFix(TryOnView.FRONT, english = true))
        assertTrue(en.contains("(front view)"))
        assertTrue(en.contains("keep this front-facing angle"))
    }

    private fun okImage() = MockResponse.Builder().code(200).body("""{"data":[{"b64_json":"${Base64.getEncoder().encodeToString(png)}"}]}""").build()

    @Test
    fun tryOn_withoutPoseKeepsTheModelsPose() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
            config(), TryOnView.FRONT, ImagePayload(byteArrayOf(1)), TryOnView.FRONT, listOf(garment(TryOnSlot.TOP, "白T")),
        )
        val prompt = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("2. 姿势与图1保持一致，只更换衣物。"))
        assertTrue(prompt.contains("保持此人的外貌、身材与姿势"))
        assertFalse(prompt.contains("骨骼"))
    }

    @Test
    fun tryOn_sendsPoseSkeletonRightAfterTheModel() = runTest {
        server.enqueue(okImage())
        val skeleton = ImagePayload(byteArrayOf(7), "image/png")
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
            config = config(),
            view = TryOnView.FRONT,
            base = ImagePayload(byteArrayOf(1)),
            baseView = TryOnView.FRONT,
            garments = listOf(garment(TryOnSlot.TOP, "白色衬衫")),
            pose = TryOnAiService.PoseInput(skeleton, "右手叉腰", "right hand on the hip"),
        )
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        val images = body["image"]!!.jsonArray.map { it.jsonPrimitive.content }
        assertEquals(3, images.size)
        assertTrue(images[1].startsWith("data:image/png;base64,"), "骨骼图是第 2 张")
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("图2：动作骨骼图"))
        assertTrue(prompt.contains("图3：上装——白色衬衫"))
        assertTrue(prompt.contains("动作改为图2骨骼所示的姿势（右手叉腰）"))
        assertTrue(prompt.contains("左右以画面位置为准、不要镜像"), "正面要求按骨骼在画面中的位置摆放")
        assertTrue(prompt.contains("动作说明里的“左、右”指人物自身的左右"))
        assertFalse(prompt.contains("姿势与图1保持一致"))
        assertFalse(prompt.contains("保持此人的外貌、身材与姿势"), "选择了动作时不能再要求保持原姿势")
    }

    @Test
    fun sideViewFollowsThePoseOfTheFrontResult() {
        val vars = ImagePrompts.forTryOn(
            view = TryOnView.SIDE,
            baseView = TryOnView.FRONT,
            garments = listOf(ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "white shirt")))),
            hasReference = true,
            note = "",
            english = true,
            pose = ImagePrompts.PoseHint(imageView = null, description = "arms crossed"),
        )
        val prompt = ImagePrompts.render(ImagePrompts.template(ModelFamily.GPT, AiTask.TRY_ON), vars)
        assertTrue(prompt.contains("Image 3: the same model already wearing these items, front view. Use it only to keep the garment details and the pose consistent"))
        assertTrue(prompt.contains("Pose: the same pose as the model in Image 3 (arms crossed), shown from the side view."))
        assertFalse(prompt.contains("standard profile stance"), "有动作时不要求标准侧身站姿")
    }

    /** 选择了动作时，侧面以正面结果为图1、附带侧面骨骼，避免沿用侧面底图的站姿 */
    @Test
    fun posedSideViewStartsFromTheFrontResultWithASideSkeleton() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
            config = config(),
            view = TryOnView.SIDE,
            base = ImagePayload(byteArrayOf(5)),
            baseView = TryOnView.FRONT,
            garments = listOf(garment(TryOnSlot.TOP, "白色衬衫")),
            pose = TryOnAiService.PoseInput(ImagePayload(byteArrayOf(7), "image/png"), "行走", skeletonView = TryOnView.SIDE),
            baseIsResult = true,
        )
        val body = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject
        assertEquals(3, body["image"]!!.jsonArray.size)
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("图1：同一模特已经穿好这些衣物、摆好动作的正面效果"))
        assertTrue(prompt.contains("图2：动作骨骼图（OpenPose 风格"))
        assertTrue(prompt.contains("侧面视角：身体向右转 90 度、面朝画面左侧"))
        assertTrue(prompt.contains("动作与图1完全相同（行走）；转到侧面视角后的样子如图2骨骼所示"))
        assertTrue(prompt.contains("较暗的是远离镜头的人物右侧肢体"))
        assertFalse(prompt.contains("只更换衣物"), "转换视角时不能要求只更换衣物")
        assertFalse(prompt.contains("标准侧身站姿"))
    }

    @Test
    fun posedBackViewWithoutSkeletonStillKeepsThePose() {
        val vars = ImagePrompts.forTryOn(
            view = TryOnView.BACK,
            baseView = TryOnView.FRONT,
            garments = listOf(ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "white shirt")))),
            hasReference = false,
            note = "",
            english = true,
            pose = ImagePrompts.PoseHint(imageView = null, description = "hands on hips"),
            baseIsResult = true,
        )
        val prompt = ImagePrompts.render(ImagePrompts.template(ModelFamily.GEMINI, AiTask.TRY_ON), vars)
        assertTrue(prompt.contains("Image 1: the same model already wearing these items in the requested pose"))
        assertTrue(prompt.contains("Pose: exactly the same pose as in Image 1 (hands on hips), only seen from the back view."))
        assertTrue(prompt.contains("left and right swap in the image"), "背面要说明左右在画面中与正面相反")
        assertTrue(prompt.contains("Image 2: top — white shirt"))
    }

    @Test
    fun legacyCustomTemplateGetsThePoseRuleAppended() = runTest {
        server.enqueue(okImage())
        val overrides = PromptOverrides { _, task -> if (task == AiTask.TRY_ON) PromptTemplate("", "换装：{{images}}") else null }
        TryOnAiService(OkHttpClient(), PromptResolver(overrides)).tryOn(
            config = config(),
            view = TryOnView.FRONT,
            base = ImagePayload(byteArrayOf(1)),
            baseView = TryOnView.FRONT,
            garments = listOf(garment(TryOnSlot.TOP, "白T")),
            pose = TryOnAiService.PoseInput(ImagePayload(byteArrayOf(7), "image/png"), "挥手"),
        )
        val prompt = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.startsWith("换装：图1："))
        // 动作要求追加在末尾（含“不要画出骨骼”和左右说明）
        val appended = prompt.substringAfter("换装：").substringAfter("\n")
        assertTrue(appended.contains("骨骼图只用来确定姿势，画面中不要出现骨骼线条、彩色圆点或黑色背景，也与脸部的样子和光线无关。"))
        assertTrue(prompt.trimEnd().endsWith("动作说明里的“左、右”指人物自身的左右。"))
    }

    @Test
    fun poseImageCountsTowardsTheLimit() = runTest {
        val service = TryOnAiService(OkHttpClient(), PromptResolver())
        val e = assertFailsWith<AiException> {
            service.tryOn(
                config = config(model = "qwen-image-edit-plus").copy(apiFormat = ApiFormat.DASHSCOPE_IMAGE),
                view = TryOnView.FRONT,
                base = ImagePayload(byteArrayOf(1)),
                baseView = TryOnView.FRONT,
                garments = listOf(garment(TryOnSlot.TOP, "a"), garment(TryOnSlot.BOTTOM, "b")),
                pose = TryOnAiService.PoseInput(ImagePayload(byteArrayOf(7), "image/png"), "挥手"),
            )
        }
        assertEquals(AiException.Kind.UNSUPPORTED, e.kind)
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
    fun layeredGarments_areNumberedInsideOut() {
        val vars = ImagePrompts.forTryOn(
            view = TryOnView.FRONT,
            baseView = TryOnView.FRONT,
            garments = listOf(
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "白色T恤", layer = 1, layers = 2))),
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "格子衬衫", layer = 2, layers = 2))),
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.BOTTOM, "牛仔裤"))),
            ),
            hasReference = false,
            note = "",
            english = false,
        )
        val prompt = ImagePrompts.render(ImagePrompts.template(ModelFamily.DOUBAO, AiTask.TRY_ON), vars)
        assertTrue(prompt.contains("图2：上装（第 1 层，共 2 层，由内到外）——白色T恤"))
        assertTrue(prompt.contains("图3：上装（第 2 层，共 2 层，由内到外）——格子衬衫"))
        assertTrue(prompt.contains("图4：下装——牛仔裤"))
        assertTrue(prompt.contains("第 1 层贴身"))

        val english = ImagePrompts.forTryOn(
            view = TryOnView.FRONT,
            baseView = TryOnView.FRONT,
            garments = listOf(ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.OUTER, "trench coat", layer = 2, layers = 2)))),
            hasReference = false,
            note = "",
            english = true,
        )
        assertTrue(english.getValue(ImagePrompts.IMAGES).contains("outerwear (layer 2 of 2, inside to outside) — trench coat"))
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

    /**
     * 所有图像任务都要求柔和均匀、与脸同高的漫射光，整张脸直到脖子是同一种肤色，光线要求在“要求”列表之前（模型更看重靠前的内容）；
     * 脸部只做正面描述：不点名眼窝、鼻翼、下巴等部位的阴影，也不要求“皮肤质感”（模型会在这些地方画出斜向的网格状纹理）
     */
    @Test
    fun imagePrompts_askForSoftEvenLighting() {
        val tasks = listOf(AiTask.TRY_ON, AiTask.MODEL_CREATE, AiTask.MODEL_CLEANUP, AiTask.MODEL_VIEWS, AiTask.FACE_FIX)
        for (task in tasks) {
            val zh = ImagePrompts.template(ModelFamily.DOUBAO, task).user
            assertTrue(zh.contains("柔和均匀的漫射光"), "$task zh")
            assertTrue(zh.contains("整张脸受光均匀"), "$task zh")
            assertTrue(zh.contains("皮肤干净细腻"), "$task zh")
            assertTrue(zh.contains("整张脸直到脖子都是同一种均匀自然的肤色"), "$task zh")
            assertTrue(zh.contains("与脸同高") && !zh.contains("略高"), "$task zh: 光源与脸同高")
            assertTrue(zh.indexOf("光线：") < zh.indexOf("要求："), "$task zh order")
            listOf("摄影棚", "眼窝", "鼻翼", "下巴", "阴影", "质感", "磨皮").forEach { assertFalse(zh.contains(it), "$task zh: $it") }

            val en = ImagePrompts.template(ModelFamily.GPT, task).user
            assertTrue(en.contains("soft, even, diffused light"), "$task en")
            assertTrue(en.contains("evenly and brightly lit"), "$task en")
            assertTrue(en.contains("clean, smooth, natural-looking skin"), "$task en")
            assertTrue(en.contains("down to the neck, has one even, natural skin tone"), "$task en")
            assertTrue(en.contains("at face height") && !en.contains("slightly above"), "$task en: light at face height")
            assertTrue(en.indexOf("Lighting:") < en.indexOf("Requirements:"), "$task en order")
            listOf("studio", "eye socket", "under the nose", "chin", "shadow", "skin texture", "retouch").forEach {
                assertFalse(en.contains(it), "$task en: $it")
            }
        }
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
