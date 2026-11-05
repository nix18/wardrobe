package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.ai.prompt.LookPrompts
import io.github.nix18.wardrobe.core.ai.prompt.PromptOverrides
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Expression
import io.github.nix18.wardrobe.core.model.Makeup
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.core.model.PhotoStyle
import io.github.nix18.wardrobe.core.model.PromptTemplate
import io.github.nix18.wardrobe.core.model.Retouch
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
import kotlin.test.assertContains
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

    @Test
    fun photoPoseUsesOneReferenceAndDoesNotSendEstimatedSkeleton() = runTest {
        for (together in listOf<ImagePrompts.Together?>(null, ImagePrompts.Together.GRID, ImagePrompts.Together.SET)) {
            server.enqueue(okImage())
            val service = TryOnAiService(OkHttpClient(), PromptResolver())
            val pose = TryOnAiService.PoseInput(ImagePayload(byteArrayOf(2)), "", photo = ImagePayload(byteArrayOf(7)))
            if (together == null) {
                service.tryOn(config(), TryOnView.FRONT, ImagePayload(byteArrayOf(1)), TryOnView.FRONT,
                    listOf(garment(TryOnSlot.TOP, "shirt")), pose = pose)
            } else {
                val bases = List(if (together == ImagePrompts.Together.GRID) 1 else 3) { ImagePayload(byteArrayOf(1)) }
                service.tryOnTogether(config(), together, TryOnView.entries, bases, listOf(garment(TryOnSlot.TOP, "shirt")), pose = pose)
            }
            val body = takeBody()
            val images = body.getValue("image").jsonArray.map { it.jsonPrimitive.content }
            assertEquals(if (together == ImagePrompts.Together.SET) 5 else 3, images.size)
            assertTrue(images.any { it.endsWith("Bw==") })
            assertFalse(images.any { it.endsWith("Ag==") })
            val prompt = body.getValue("prompt").jsonPrimitive.content
            assertContains(prompt, "动作来源照片")
            assertContains(prompt, "每条腿各自的屈膝程度")
            assertFalse(prompt.contains("动作改为图2骨骼"))
        }
    }

    @Test
    fun englishPhotoPoseRoleSeparatesIdentityAndClothes() {
        for (view in TryOnView.entries) {
            val vars = tryOnVars(view = view, pose = ImagePrompts.PoseHint(TryOnView.FRONT, "", photo = true))
            assertContains(vars.getValue(ImagePrompts.IMAGES), "pose source photo")
            assertContains(vars.getValue(ImagePrompts.POSE_RULE), "finger gestures")
            assertContains(vars.getValue(ImagePrompts.POSE_RULE), "Ignore the source person's identity")
        }
    }

    @Test
    fun backPhotoGuideIsAlreadyTurnedAndWardrobeKeepsAllLayers() {
        val pieces = listOf("奶油色衬衫", "薄荷绿针织外搭", "棕色短裙与奶油色花边", "棕色长袜", "薄荷绿包")
        val garments = pieces.map { ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, it))) }
        for (english in listOf(true, false)) {
            val vars = ImagePrompts.forTryOn(TryOnView.BACK, TryOnView.BACK, garments, "", english,
                pose = ImagePrompts.PoseHint(TryOnView.FRONT, "", photo = true, backGuide = true))
            val wardrobe = vars.getValue(ImagePrompts.WARDROBE)
            pieces.forEach { assertContains(wardrobe, it) }
            assertContains(vars.getValue(ImagePrompts.POSE_RULE), if (english) "Do NOT mirror it again" else "不能再次镜像")
            assertContains(wardrobe, if (english) "exactly 5 separate items" else "共 5 件")
        }
        val old = PromptResolver(object : PromptOverrides {
            override fun find(family: ModelFamily, task: AiTask) = PromptTemplate("", "old {{images}} {{output}}")
        })
        val vars = ImagePrompts.forTryOn(TryOnView.FRONT, TryOnView.FRONT, garments, "", true)
        assertContains(TryOnAiService(OkHttpClient(), old).prompt(config(), AiTask.TRY_ON, vars), "Selected wardrobe")
    }

    @Test
    fun independentBackConvertsBagAndAsymmetricSockPositionsOnce() {
        val info = ImagePrompts.GarmentInfo(TryOnSlot.ACCESSORY, "手袋位于画面左侧腰胯旁；画面左侧袜口明显高于右侧")
        val vars = ImagePrompts.forTryOn(TryOnView.BACK, TryOnView.BACK, listOf(ImagePrompts.GarmentImage(listOf(info))), "", true)
        val rules = vars.getValue(ImagePrompts.WARDROBE)
        assertContains(rules, "back: 手袋位于画面右侧（人物右侧）腰胯旁；画面右侧（人物右侧）袜口明显高于画面左侧（人物左侧）")
        assertContains(rules, "front ties and their bows")
    }

    @Test
    fun sceneHasOneExplicitReferenceAndNoPlainBackdropConflict() = runTest {
        for (mode in listOf<ImagePrompts.Together?>(null, ImagePrompts.Together.GRID, ImagePrompts.Together.SET)) {
            server.enqueue(okImage())
            val service = TryOnAiService(OkHttpClient(), PromptResolver())
            val scene = TryOnAiService.BackgroundInput(ImagePayload(byteArrayOf(8)), "stone wall")
            val pose = TryOnAiService.PoseInput(null, "", photo = ImagePayload(byteArrayOf(7)))
            val clothes = listOf(garment(TryOnSlot.TOP, "shirt"))
            if (mode == null) service.tryOn(config(), TryOnView.SIDE, ImagePayload(byteArrayOf(1)), TryOnView.SIDE, clothes,
                pose = pose, background = scene)
            else service.tryOnTogether(config(), mode, TryOnView.entries,
                List(if (mode == ImagePrompts.Together.GRID) 1 else 3) { ImagePayload(byteArrayOf(1)) }, clothes,
                pose = pose, background = scene)
            val body = takeBody(); val images = body.getValue("image").jsonArray.map { it.jsonPrimitive.content }
            val baseCount = if (mode == ImagePrompts.Together.SET) 3 else 1
            assertTrue(images[baseCount].endsWith("Bw==")); assertTrue(images[baseCount + 1].endsWith("CA=="))
            assertEquals(baseCount + 3, images.size)
            val prompt = body.getValue("prompt").jsonPrimitive.content
            assertContains(prompt, "空场景参考图"); assertContains(prompt, "相机和背景在所有视角固定")
            assertFalse(prompt.contains("背景保持均匀受光的中性浅灰色"))
            assertFalse(prompt.contains("同一时刻从不同机位"))
        }
    }

    @Test
    fun englishSceneKeepsSkinAndClothesSeparateFromEnvironment() {
        val vars = ImagePrompts.forTryOn(TryOnView.FRONT, TryOnView.FRONT, emptyList(), "", true, scene = "window studio")
        assertContains(vars.getValue(ImagePrompts.SCENE), "Only the model turns in place")
        assertFalse(vars.getValue(ImagePrompts.LIGHTING).contains("neutral light grey"))
        assertContains(vars.getValue(ImagePrompts.LIGHTING), "clothing keeps its true colours")
        val plain = ImagePrompts.forTryOn(TryOnView.FRONT, TryOnView.FRONT, emptyList(), "", true)
        assertContains(plain.getValue(ImagePrompts.LIGHTING), "neutral light grey")
    }

    private fun config(model: String = "doubao-seedream-4-5-251128") = AiProviderConfig(
        id = "p", name = "Seedream", apiFormat = ApiFormat.ARK_IMAGES, baseUrl = server.url("/api/v3").toString(), apiKey = "k", model = model,
    )

    private fun garment(slot: TryOnSlot, text: String) =
        TryOnAiService.GarmentReference(ImagePayload(byteArrayOf(9)), listOf(ImagePrompts.GarmentInfo(slot, text)))

    private fun head() = TryOnAiService.IdentityInput(ImagePayload(byteArrayOf(3)), ImagePrompts.Identity.HEAD)

    private fun okImage() = MockResponse.Builder().code(200).body("""{"data":[{"b64_json":"${Base64.getEncoder().encodeToString(png)}"}]}""").build()

    private fun takeBody() = LenientJson.parseToJsonElement(server.takeRequest().body!!.utf8()).jsonObject

    private fun tryOnVars(
        view: TryOnView = TryOnView.FRONT,
        baseView: TryOnView = view,
        garments: List<ImagePrompts.GarmentImage> = listOf(ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "white shirt")))),
        english: Boolean = true,
        pose: ImagePrompts.PoseHint? = null,
        look: ModelLook = ModelLook(),
        lookChanged: Boolean = false,
        identity: ImagePrompts.Identity? = null,
    ) = ImagePrompts.forTryOn(view, baseView, garments, "", english, pose, look, BodyGender.FEMALE, lookChanged, identity = identity)

    @Test
    fun tryOn_ordersImagesAndDescribesThem() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
            config = config(),
            view = TryOnView.BACK,
            base = ImagePayload(byteArrayOf(1)),
            baseView = TryOnView.BACK,
            garments = listOf(garment(TryOnSlot.TOP, "白色短款夹克"), garment(TryOnSlot.BOTTOM, "蓝色牛仔裤")),
            note = "外套敞开穿",
            identity = head(),
        )
        val body = takeBody()
        assertEquals(4, body["image"]!!.jsonArray.size)
        assertEquals("1728x2304", body["size"]!!.jsonPrimitive.content, "试穿图按竖版大尺寸请求")
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("生成一张背面全身照"))
        assertTrue(prompt.contains("图2：上装——白色短款夹克"))
        assertTrue(prompt.contains("图3：下装——蓝色牛仔裤"))
        assertTrue(prompt.contains("图4：同一位模特的头肩特写"))
        assertTrue(prompt.contains("保持图1中背对镜头的站姿"))
        assertTrue(prompt.contains("补充要求：外套敞开穿"))
        assertFalse(prompt.contains("表情："), "背面看不到脸，不写表情")
        assertFalse(prompt.contains("{{"))
    }

    /** 头肩特写放在最后，脸以它为准；旧模特没有特写时用正面全身照 */
    @Test
    fun tryOn_identityGoesLast() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
            config = config(),
            view = TryOnView.SIDE,
            base = ImagePayload(byteArrayOf(1)),
            baseView = TryOnView.SIDE,
            garments = listOf(garment(TryOnSlot.TOP, "白色衬衫")),
            identity = head(),
        )
        val body = takeBody()
        val images = body["image"]!!.jsonArray.map { it.jsonPrimitive.content }
        assertEquals(3, images.size)
        assertEquals("data:image/jpeg;base64," + Base64.getEncoder().encodeToString(byteArrayOf(3)), images[2], "头肩特写是最后一张")
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("图3：同一位模特的头肩特写，脸更大、细节更清楚：人物的脸、五官、发型和肤色以它为准"))
        assertTrue(prompt.contains("表情：自然放松"))

        val english = tryOnVars(view = TryOnView.SIDE, baseView = TryOnView.FRONT, identity = ImagePrompts.Identity.FRONT)
        assertTrue(english.getValue(ImagePrompts.IMAGES).contains("Image 3: the model's original front-view portrait. Follow it for the face"))
    }

    /**
     * 穿法写死在每个视角里（分别生成的视角互相看不到，参考图没交代的内搭、外套敞开还是扣上会各画各的）：
     * 只选了外套时内搭就是模特原来的上衣；衣物照片里的人身上其他衣服不能穿到模特身上
     */
    @Test
    fun stylingIsSpelledOutTheSameWayInEveryView() {
        val outer = listOf(ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.OUTER, "白色短款机车夹克"))))
        val rules = TryOnView.entries.map { view -> tryOnVars(view = view, garments = outer, english = false).getValue(ImagePrompts.STYLING) }
        assertEquals(1, rules.distinct().size, "三个视角的穿法一字不差")
        val rule = rules.first()
        assertTrue(rule.startsWith("穿法（每个视角都完全一样）："))
        assertTrue(rule.contains("外套的开合、纽扣、系带与露出的内层遵循原图和逐件说明"))
        assertTrue(rule.contains("保留模特底图中原来的上衣、下装、鞋子不变，外套里面的内搭就是模特原来的上衣，不要换成参考图里那个人穿的衣服"))
        assertFalse(rule.contains("上衣下摆"), "没有选上装时不写下摆")

        val shirtAndJeans = listOf(
            ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "衬衫"))),
            ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.BOTTOM, "牛仔裤"))),
        )
        val shirt = ImagePrompts.stylingRule(setOf(TryOnSlot.TOP, TryOnSlot.BOTTOM), english = false)
        assertTrue(shirt.contains("上衣长度与下摆塞入或放出的穿法遵循原图和逐件说明"))
        assertTrue(shirt.contains("保留模特底图中原来的鞋子不变"))
        assertFalse(shirt.contains("外套敞开"), "没有选外套时不写外套怎么穿")
        assertFalse(shirt.contains("补充要求"), "没有补充要求时不提")
        assertEquals(shirt, ImagePrompts.forTryOn(TryOnView.BACK, TryOnView.BACK, shirtAndJeans, "", false).getValue(ImagePrompts.STYLING))
        // 想要别的穿法写在补充要求里：默认穿法让位给补充要求（补充要求在每个视角也一样）
        val withNote = ImagePrompts.forTryOn(TryOnView.SIDE, TryOnView.SIDE, shirtAndJeans, "衬衫塞进裤子里", false).getValue(ImagePrompts.STYLING)
        assertTrue(withNote.contains("上衣长度与下摆塞入或放出的穿法遵循原图和逐件说明（补充要求里写了怎么穿的，以补充要求为准）"))
        val dress = ImagePrompts.stylingRule(setOf(TryOnSlot.DRESS, TryOnSlot.TOP), english = true)
        assertFalse(dress.contains("hem hangs"), "穿连衣裙时不写上衣下摆")
        assertTrue(dress.contains("Keep the model's own shoes from the model base images unchanged."))
        assertTrue(ImagePrompts.stylingRule(setOf(TryOnSlot.OUTER), english = true).contains("the top under the outerwear is the model's own top"))

        val zh = ImagePrompts.template(ModelFamily.DOUBAO, AiTask.TRY_ON).user
        assertTrue(zh.contains("参考图里的人身上穿的其他衣服、鞋子和配饰（例如外套照片里的内搭、裙子、裤子）不要穿到模特身上"))
        assertTrue(zh.contains("5. {{styling}}"))
        assertTrue(ImagePrompts.template(ModelFamily.GPT, AiTask.TRY_ON).user.contains("do not put anything else the person in the reference is wearing"))
    }

    /** 并排画在一张图里：图1 是各视角底图拼成的横版图，请求横版尺寸，提示词要求同样的排版 */
    @Test
    fun tryOnTogether_gridSendsOneSheetAndAsksForColumns() = runTest {
        server.enqueue(okImage())
        val images = TryOnAiService(OkHttpClient(), PromptResolver()).tryOnTogether(
            config = config(),
            together = ImagePrompts.Together.GRID,
            views = TryOnView.entries,
            bases = listOf(ImagePayload(byteArrayOf(1))),
            garments = listOf(garment(TryOnSlot.OUTER, "驼色长款大衣")),
            identity = head(),
        )
        assertEquals(1, images.size)
        val body = takeBody()
        assertEquals(3, body["image"]!!.jsonArray.size)
        assertEquals("3168x1408", body["size"]!!.jsonPrimitive.content, "三个 3:4 并排")
        assertFalse(body.containsKey("sequential_image_generation"))
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.startsWith("虚拟试穿：让模特换上参考图中的衣物。生成一张横版的多视角试穿图，宽高比约 9:4"))
        assertTrue(prompt.contains("依次是正面、侧面、背面，排版与图1完全一致"))
        assertTrue(prompt.contains("图1：模特底图：同一位模特的 3 个视角全身照并排拼在一起，从左到右依次是正面、侧面（身体向右转 90 度、面朝画面左侧）、背面"))
        assertTrue(prompt.contains("图2：外套——驼色长款大衣"))
        assertTrue(prompt.contains("图3：同一位模特的头肩特写"))
        assertTrue(prompt.contains("每个视角的姿势与对应的模特底图保持一致，只更换衣物。"))
        assertTrue(prompt.contains("侧面视角：保持图1的侧面那一列中的侧身站姿"))
        assertTrue(prompt.contains("背面视角：保持图1的背面那一列中背对镜头的站姿"))
        assertTrue(prompt.contains("表情："), "有能看到脸的视角就写表情")
        assertFalse(prompt.contains("{{"))
        assertFalse(prompt.contains("不要拼图"))
    }

    /**
     * 一起生成并选了动作：动作说明按视角各写一句，背面那一列画面左右与正面相反、侧面写远近；
     * 不沿用底图里的站姿（v1.0.13 实测：只写一句说明时，背面把“画面右侧的手”照字面画在了画面右侧，换成了另一只手）
     */
    @Test
    fun tryOnTogether_posedGridDescribesEveryColumn() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOnTogether(
            config = config(),
            together = ImagePrompts.Together.GRID,
            views = TryOnView.entries,
            bases = listOf(ImagePayload(byteArrayOf(1))),
            garments = listOf(garment(TryOnSlot.OUTER, "驼色长款大衣")),
            pose = TryOnAiService.PoseInput(ImagePayload(byteArrayOf(7), "image/png"), "画面右侧那只手（人物的左手）抬起扶在头侧，画面左侧的手臂自然下垂"),
        )
        val prompt = takeBody()["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("大小、位置和地面线与图1相同（姿势按下面的动作要求，不沿用图1的站姿）"))
        assertTrue(prompt.contains("动作改为图2中对应视角的骨骼所示的姿势，不要沿用模特底图中的站姿"))
        assertTrue(prompt.contains("正面那一列：画面右侧那只手（人物的左手）抬起扶在头侧，画面左侧的手臂自然下垂"))
        assertTrue(prompt.contains("侧面那一列：靠近镜头一侧那只手（人物的左手）抬起扶在头侧，远离镜头一侧的手臂自然下垂"))
        assertTrue(prompt.contains("背面那一列：画面左侧那只手（人物的左手）抬起扶在头侧，画面右侧的手臂自然下垂"))
    }

    @Test
    fun poseTextFollowsTheView() {
        val en = "the hand on the left side of the image (the model's right hand) rests on the hip; weight on the leg on the right side of the image"
        assertEquals(en, ImagePrompts.poseTextForView(en, TryOnView.FRONT, true))
        assertEquals(
            "the hand on the right side of the image (the model's right hand) rests on the hip; weight on the leg on the left side of the image",
            ImagePrompts.poseTextForView(en, TryOnView.BACK, true),
        )
        assertEquals(
            "the hand on the far side (away from the camera) (the model's right hand) rests on the hip; weight on the leg on the near side (towards the camera)",
            ImagePrompts.poseTextForView(en, TryOnView.SIDE, true),
        )
        assertEquals("画面右侧的腿在前", ImagePrompts.poseTextForView("画面左侧的腿在前", TryOnView.BACK, false))
    }

    /** Seedream 组图：图1～图N 是各视角底图，一次请求返回一组独立的竖版图，按顺序对应各视角 */
    @Test
    fun tryOnTogether_setUsesSeedreamImageSets() = runTest {
        val two = Base64.getEncoder().encodeToString(png)
        server.enqueue(MockResponse.Builder().code(200).body("""{"data":[{"b64_json":"$two"},{"b64_json":"$two"}]}""").build())
        val images = TryOnAiService(OkHttpClient(), PromptResolver()).tryOnTogether(
            config = config(),
            together = ImagePrompts.Together.SET,
            views = listOf(TryOnView.SIDE, TryOnView.BACK),
            bases = listOf(ImagePayload(byteArrayOf(1)), ImagePayload(byteArrayOf(2))),
            garments = listOf(garment(TryOnSlot.OUTER, "驼色长款大衣")),
            pose = TryOnAiService.PoseInput(ImagePayload(byteArrayOf(7), "image/png"), "单手扶头"),
            identity = head(),
        )
        assertEquals(2, images.size)
        val body = takeBody()
        assertEquals("auto", body["sequential_image_generation"]!!.jsonPrimitive.content)
        assertEquals(2, body["sequential_image_generation_options"]!!.jsonObject["max_images"]!!.jsonPrimitive.content.toInt())
        assertEquals("1728x2304", body["size"]!!.jsonPrimitive.content, "组图每张都是完整的竖版")
        assertEquals(5, body["image"]!!.jsonArray.size)
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("生成一组共 2 张独立的竖版 3:4 全身照（2 张单独的图片，不要拼成一张）：第 1 张是侧面，以图1为底图；第 2 张是背面，以图2为底图。"))
        assertTrue(prompt.contains("图1：模特底图（第 1 张的底图，侧面全身照，面朝画面左侧），保持此人的外貌、身材\n"))
        assertTrue(prompt.contains("图3：动作骨骼图（OpenPose 风格"))
        assertTrue(prompt.contains("从左到右依次是侧面、背面"))
        assertTrue(prompt.contains("动作改为图3中对应视角的骨骼所示的姿势，不要沿用模特底图中的站姿"))
        assertTrue(prompt.contains("各视角的动作说明（“画面左侧/右侧”以该视角的画面为准）：第 1 张（侧面）：单手扶头；第 2 张（背面）：单手扶头。"))
        assertTrue(prompt.contains("背面是正面转身 180 度后的样子"))
        assertTrue(prompt.contains("图5：同一位模特的头肩特写"))
    }

    @Test
    fun onlySeedreamImageSetModelsReturnSets() {
        fun ark(model: String) = AiProviderConfig(id = "a", name = "a", apiFormat = ApiFormat.ARK_IMAGES, baseUrl = "https://x", apiKey = "k", model = model)
        listOf("doubao-seedream-4-0-250828", "seedream-4-5-251128", "doubao-seedream-5.0-lite", "seedream-5-0-260128").forEach {
            assertTrue(TryOnAiService.supportsImageSets(ark(it)), it)
        }
        listOf("seedream-5-0-pro-260628", "seedream-5-0-flash-260915", "doubao-seedream-3-0-t2i-250415", "doubao-seededit-3-0-i2i").forEach {
            assertFalse(TryOnAiService.supportsImageSets(ark(it)), it)
        }
        assertFalse(TryOnAiService.supportsImageSets(ark("seedream-4-5-251128").copy(apiFormat = ApiFormat.OPENAI_IMAGES)), "组图参数是方舟接口的")
        // 组图：参考图与生成的图合计不超过 15 张
        assertEquals(10, TryOnAiService.maxTogetherInputs(ark("seedream-4-5-251128"), ImagePrompts.Together.SET, 3))
        assertEquals(10, TryOnAiService.maxTogetherInputs(ark("seedream-4-5-251128"), ImagePrompts.Together.GRID, 3))
    }

    /** 用户自定义的旧试穿模板没有 {{output}}：只能分别生成 */
    @Test
    fun customTemplateWithoutOutputCannotGenerateTogether() {
        assertTrue(TryOnAiService(OkHttpClient(), PromptResolver()).supportsTogether(config()))
        val overrides = PromptOverrides { _, task -> if (task == AiTask.TRY_ON) PromptTemplate("", "生成一张{{view}}全身照。{{images}}") else null }
        assertFalse(TryOnAiService(OkHttpClient(), PromptResolver(overrides)).supportsTogether(config()))
    }

    @Test
    fun identityImageCountsTowardsTheLimit() = runTest {
        val e = assertFailsWith<AiException> {
            TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
                config = config(model = "qwen-image-edit-plus").copy(apiFormat = ApiFormat.DASHSCOPE_IMAGE),
                view = TryOnView.SIDE,
                base = ImagePayload(byteArrayOf(1)),
                baseView = TryOnView.SIDE,
                garments = listOf(garment(TryOnSlot.TOP, "a"), garment(TryOnSlot.BOTTOM, "b")),
                identity = head(),
            )
        }
        assertEquals(AiException.Kind.UNSUPPORTED, e.kind)
        assertEquals(0, server.requestCount)
    }

    /** 生成模特：一次文生图画出横版设定图，提示词写清四列排版、光线与外观 */
    @Test
    fun createSheet_asksForALandscapeSheet() = runTest {
        server.enqueue(okImage())
        val look = ModelLook(makeup = Makeup.GLOW, expression = Expression.SMILE, style = PhotoStyle.KOREAN)
        TryOnAiService(OkHttpClient(), PromptResolver()).createSheet(config(), profile.copy(look = look))
        val body = takeBody()
        assertEquals("2944x1472", body["size"]!!.jsonPrimitive.content)
        assertTrue(body["image"] == null, "文生图不带参考图")
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.startsWith("生成一张用于虚拟试衣的模特设定图。"))
        assertTrue(prompt.contains("宽约为高的两倍（2:1）"), "有些接口不理会尺寸、按提示词决定比例")
        assertTrue(prompt.contains("(1) 面向镜头的头肩特写"))
        assertTrue(prompt.contains("(3) 侧面全身，身体向右转 90 度、面朝画面左侧"))
        assertTrue(prompt.contains("不要分隔线、边框、标签或文字"))
        assertTrue(prompt.contains("蚌壳光"))
        assertTrue(prompt.contains("妆容：韩系清透妆"))
        assertTrue(prompt.contains("表情：温暖自然的抿嘴微笑"))
        assertTrue(prompt.contains("85mm 人像镜头"))
        assertFalse(prompt.contains("{{"))
    }

    @Test
    fun cleanupSheet_sendsThePhoto() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).cleanupSheet(config(), ImagePayload(byteArrayOf(4)), profile)
        val body = takeBody()
        assertEquals("2944x1472", body["size"]!!.jsonPrimitive.content)
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.startsWith("把图1中的人物做成一张用于虚拟试衣的模特设定图。"))
        assertTrue(prompt.contains("保持人物的长相、五官、发型、肤色和身材比例不变"))
    }

    @Test
    fun tryOn_withoutPoseKeepsTheModelsPose() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
            config(), TryOnView.FRONT, ImagePayload(byteArrayOf(1)), TryOnView.FRONT, listOf(garment(TryOnSlot.TOP, "白T")),
        )
        val prompt = takeBody()["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("2. 姿势与图1保持一致，只更换衣物。"))
        assertTrue(prompt.contains("保持此人的外貌、身材与姿势"))
        assertTrue(prompt.contains("发型（包括头发的长短）"), "试穿后头发容易变长")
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
            identity = head(),
        )
        val body = takeBody()
        val images = body["image"]!!.jsonArray.map { it.jsonPrimitive.content }
        assertEquals(4, images.size)
        assertTrue(images[1].startsWith("data:image/png;base64,"), "骨骼图是第 2 张")
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("图2：动作骨骼图"))
        assertTrue(prompt.contains("图3：上装——白色衬衫"))
        assertTrue(prompt.contains("图4：同一位模特的头肩特写"))
        assertTrue(prompt.contains("动作改为图2骨骼所示的姿势（右手叉腰）"))
        assertTrue(prompt.contains("左右以画面位置为准、不要镜像"), "正面要求按骨骼在画面中的位置摆放")
        assertTrue(prompt.contains("动作说明里的“画面左侧/右侧”以这个视角的画面为准，只写“左、右”时指人物自身的左右"))
        assertFalse(prompt.contains("姿势与图1保持一致"))
        assertFalse(prompt.contains("保持此人的外貌、身材与姿势"), "选择了动作时不能再要求保持原姿势")
    }

    /** 侧面也从模特的侧面图出发、附带侧面骨骼，与正面互不依赖 */
    @Test
    fun posedSideViewUsesTheSideModelAndSkeleton() = runTest {
        server.enqueue(okImage())
        TryOnAiService(OkHttpClient(), PromptResolver()).tryOn(
            config = config(),
            view = TryOnView.SIDE,
            base = ImagePayload(byteArrayOf(5)),
            baseView = TryOnView.SIDE,
            garments = listOf(garment(TryOnSlot.TOP, "白色衬衫")),
            pose = TryOnAiService.PoseInput(ImagePayload(byteArrayOf(7), "image/png"), "行走", skeletonView = TryOnView.SIDE),
        )
        val body = takeBody()
        assertEquals(3, body["image"]!!.jsonArray.size)
        val prompt = body["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.contains("图1：模特底图（侧面全身照），保持此人的外貌、身材"))
        assertTrue(prompt.contains("图2：动作骨骼图（OpenPose 风格"))
        assertTrue(prompt.contains("侧面视角：模特身体向右转 90 度、面朝画面左侧"))
        assertTrue(prompt.contains("动作改为图2骨骼所示的姿势（行走）"))
        assertTrue(prompt.contains("较暗的是远离镜头的人物右侧肢体"))
        assertFalse(prompt.contains("只更换衣物"), "选择了动作时不能要求只更换衣物")
        assertFalse(prompt.contains("标准侧身站姿"))
    }

    @Test
    fun posedBackViewWithoutSkeletonStillKeepsThePose() {
        val vars = tryOnVars(view = TryOnView.BACK, pose = ImagePrompts.PoseHint(imageView = null, description = "hands on hips"))
        val prompt = ImagePrompts.render(ImagePrompts.template(ModelFamily.GEMINI, AiTask.TRY_ON), vars)
        assertTrue(prompt.contains("Image 1: the model base image (back view, full body). Keep this person's appearance and body\n"))
        assertTrue(prompt.contains("Pose: hands on hips, seen from the back view."))
        assertTrue(prompt.contains("left and right swap in the image"), "背面要说明左右在画面中与正面相反")
        assertTrue(prompt.contains("Image 2: top — white shirt"))
    }

    /** 试穿时临时调整了外观：说明只改妆容和表情，长相不变 */
    @Test
    fun lookOverrideKeepsTheSamePerson() {
        val look = ModelLook(makeup = Makeup.REFINED, expression = Expression.COOL, style = PhotoStyle.EDITORIAL)
        val zh = tryOnVars(english = false, look = look, lookChanged = true)
        assertTrue(zh.getValue(ImagePrompts.LOOK).startsWith("妆容和表情按以下要求调整，长相仍是同一个人。妆容：精致妆容"))
        assertTrue(zh.getValue(ImagePrompts.LOOK).contains("表情：平静从容"))
        assertTrue(zh.getValue(ImagePrompts.LIGHTING).startsWith("光线：时尚杂志的人像光"))

        val unchanged = tryOnVars(english = false, look = look)
        assertTrue(unchanged.getValue(ImagePrompts.LOOK).startsWith("妆容：精致妆容"), "跟随模特时直接描述外观")
    }

    @Test
    fun legacyCustomTemplateGetsMissingRulesAppended() = runTest {
        server.enqueue(okImage())
        server.enqueue(okImage())
        val overrides = PromptOverrides { _, task -> if (task == AiTask.TRY_ON) PromptTemplate("", "换装：{{images}}") else null }
        val service = TryOnAiService(OkHttpClient(), PromptResolver(overrides))
        service.tryOn(
            config = config(),
            view = TryOnView.FRONT,
            base = ImagePayload(byteArrayOf(1)),
            baseView = TryOnView.FRONT,
            garments = listOf(garment(TryOnSlot.TOP, "白T")),
            pose = TryOnAiService.PoseInput(ImagePayload(byteArrayOf(7), "image/png"), "挥手"),
        )
        val prompt = takeBody()["prompt"]!!.jsonPrimitive.content
        assertTrue(prompt.startsWith("换装：图1："))
        // 动作要求（含“不要画出骨骼”和左右说明）与外观追加在末尾
        val appended = prompt.substringAfter("换装：").substringAfter("\n")
        assertTrue(appended.contains("骨骼图只用来确定姿势，画面中不要出现骨骼线条、彩色圆点或黑色背景，也与脸部的样子和光线无关。"))
        // 穿法也追加在后面
        assertTrue(appended.contains("只写“左、右”时指人物自身的左右。"))
        assertTrue(appended.contains("穿法（每个视角都完全一样）："))
        assertTrue(appended.contains("与模特底图一致。\n妆容：甜美的写真妆"))
        assertContains(prompt, "眼睛有神。")
        assertContains(prompt, "本次选定共 1 件独立衣物")

        // 没有选择动作：只追加外观，不追加“保持原姿势”
        service.tryOn(config(), TryOnView.FRONT, ImagePayload(byteArrayOf(1)), TryOnView.FRONT, listOf(garment(TryOnSlot.TOP, "白T")))
        val plain = takeBody()["prompt"]!!.jsonPrimitive.content
        assertFalse(plain.contains("姿势与图1保持一致"))
        assertTrue(plain.contains("\n妆容：甜美的写真妆"))
    }

    /** 旧版的生成模特模板没有排版：追加排版，模型才会画出能切开的四列设定图 */
    @Test
    fun legacyModelTemplateGetsTheLayoutAppended() {
        val overrides = PromptOverrides { _, task -> if (task == AiTask.MODEL_CREATE) PromptTemplate("", "画一位{{person}}") else null }
        val prompt = TryOnAiService(OkHttpClient(), PromptResolver(overrides))
            .prompt(config(), AiTask.MODEL_CREATE, ImagePrompts.forModelCreate(profile, "", english = false))
        val lines = prompt.lines()
        assertTrue(lines[0].startsWith("画一位女性模特"))
        assertTrue(lines[1].startsWith("排版：一张横版的模特设定图"))
        assertTrue(lines[2].startsWith("妆容：甜美的写真妆"))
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
        val vars = tryOnVars(
            view = TryOnView.SIDE,
            baseView = TryOnView.FRONT,
            garments = listOf(
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "white tee"), ImagePrompts.GarmentInfo(TryOnSlot.SHOES, "sneakers"))),
            ),
        )
        val prompt = ImagePrompts.render(ImagePrompts.template(ModelFamily.GEMINI, AiTask.TRY_ON), vars)
        assertTrue(prompt.contains("Image 1: the model base image: a front full-body photo of the model"))
        assertTrue(prompt.contains("Image 2: a collage of 2 items"))
        assertTrue(prompt.contains("1. top — white tee"))
        assertTrue(prompt.contains("turn the model 90° to the right"))
        assertTrue(prompt.contains("Makeup: sweet portrait makeup"))
        assertFalse(prompt.contains("Additional requirements"))
        assertFalse(prompt.contains("{{"))
    }

    @Test
    fun layeredGarments_areNumberedInsideOut() {
        val vars = tryOnVars(
            english = false,
            garments = listOf(
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "白色T恤", layer = 1, layers = 2))),
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.TOP, "格子衬衫", layer = 2, layers = 2))),
                ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.BOTTOM, "牛仔裤"))),
            ),
        )
        val prompt = ImagePrompts.render(ImagePrompts.template(ModelFamily.DOUBAO, AiTask.TRY_ON), vars)
        assertTrue(prompt.contains("图2：上装（第 1 层，共 2 层，由内到外）——白色T恤"))
        assertTrue(prompt.contains("图3：上装（第 2 层，共 2 层，由内到外）——格子衬衫"))
        assertTrue(prompt.contains("图4：下装——牛仔裤"))
        assertTrue(prompt.contains("第 1 层贴身"))

        val english = tryOnVars(garments = listOf(ImagePrompts.GarmentImage(listOf(ImagePrompts.GarmentInfo(TryOnSlot.OUTER, "trench coat", layer = 2, layers = 2)))))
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
        assertFalse(defaultLook.contains("妆"), "妆容由外观选项决定")
    }

    /**
     * 光线写具体光位，保留颧骨、鼻梁、下颌的柔和阴影（之前“正前方与脸同高、整张脸同一肤色、低反差”的写法把脸压平了）；
     * 光线与外观放在“要求”列表之前（模型更看重靠前的内容），所有图像任务都有。
     */
    @Test
    fun imagePrompts_useDirectionalPortraitLighting() {
        for (task in listOf(AiTask.TRY_ON, AiTask.MODEL_CREATE, AiTask.MODEL_CLEANUP)) {
            for (family in listOf(ModelFamily.DOUBAO, ModelFamily.GPT)) {
                val user = ImagePrompts.template(family, task).user
                val requirements = user.indexOf(if (family == ModelFamily.GPT) "Requirements:" else "要求：")
                assertTrue(user.indexOf("{{lighting}}") in 0 until requirements, "$task $family lighting")
                assertTrue(user.indexOf("{{look}}") in 0 until requirements, "$task $family look")
                listOf("整张脸受光均匀", "低反差", "与脸同高", "evenly and brightly lit", "at face height", "Low overall contrast").forEach {
                    assertFalse(user.contains(it), "$task $family: $it")
                }
            }
        }
        val catalog = LookPrompts.lighting(PhotoStyle.CATALOG, english = false)
        assertTrue(catalog.contains("约 45°、略高于眼睛"))
        assertTrue(catalog.contains("颧骨下方、鼻梁侧面和下颌下方有轻柔的阴影"))
        assertTrue(catalog.contains("眼神光"))
        assertTrue(LookPrompts.lighting(PhotoStyle.CATALOG, english = true).contains("catchlights"))
    }

    /** 外观描述只写看得见的样子，不写 beautiful / flawless / perfect 这类会拉向“塑料脸”的形容词 */
    @Test
    fun lookPrompts_avoidGenericBeautyWords() {
        for (gender in BodyGender.entries) for (makeup in Makeup.entries) for (retouch in Retouch.entries) for (expression in Expression.entries) {
            val look = ModelLook(makeup, retouch, expression)
            val en = LookPrompts.look(look, gender, english = true).lowercase()
            listOf("beautiful", "flawless", "perfect").forEach { assertFalse(en.contains(it), "$look $gender: $it") }
        }
        for (style in PhotoStyle.entries) {
            val en = LookPrompts.lighting(style, english = true).lowercase()
            listOf("beautiful", "flawless", "perfect").forEach { assertFalse(en.contains(it), "$style: $it") }
        }
        val male = LookPrompts.look(ModelLook(makeup = Makeup.GLOW), BodyGender.MALE, english = false)
        assertTrue(male.startsWith("仪容：韩系男生妆"), "男模特用仪容描述")
        val back = LookPrompts.look(ModelLook(), BodyGender.FEMALE, english = false, faceVisible = false)
        assertFalse(back.contains("表情"))
    }

    /**
     * 皮肤写哑光、柔雾：写“透亮”“有光泽”“glowing”时 gpt-image 会画出油光，美颜档位越高越油（真机实测）；
     * 表情写清幅度、眼睛自然睁开：写“眼睛弯成月牙”“狡黠地笑”时会画成露齿大笑、眯眼；不写“窗户”（会在背景上画出窗格光影）
     */
    @Test
    fun lookPrompts_keepSkinMatteAndExpressionsSubtle() {
        for (retouch in Retouch.entries) {
            val en = LookPrompts.look(ModelLook(retouch = retouch), BodyGender.FEMALE, english = true)
            val zh = LookPrompts.look(ModelLook(retouch = retouch), BodyGender.FEMALE, english = false)
            assertTrue(en.contains("matte"), "$retouch en")
            assertTrue(zh.contains("哑光"), "$retouch zh")
        }
        // 轻度修饰就要磨皮：毛孔几乎看不见；默认精修美颜看不到毛孔；只有“真实质感”保留毛孔
        assertTrue(LookPrompts.look(ModelLook(retouch = Retouch.LIGHT), BodyGender.FEMALE, english = false).contains("毛孔几乎看不见"))
        assertTrue(LookPrompts.look(ModelLook(retouch = Retouch.LIGHT), BodyGender.FEMALE, english = true).contains("pores barely visible"))
        assertTrue(LookPrompts.look(ModelLook(), BodyGender.FEMALE, english = false).contains("看不到毛孔"))
        for (gender in BodyGender.entries) for (makeup in Makeup.entries) for (retouch in Retouch.entries) for (expression in Expression.entries) {
            val look = ModelLook(makeup, retouch, expression)
            val en = LookPrompts.look(look, gender, english = true).lowercase()
            val zh = LookPrompts.look(look, gender, english = false)
            listOf("glow", "luminous", "dewy", "glossy", "grin", "crescent", "teeth", "laugh").forEach { assertFalse(en.contains(it), "$look $gender: $it") }
            listOf("透亮", "有光泽", "水光", "月牙", "露齿", "大笑", "狡黠").forEach { assertFalse(zh.contains(it), "$look $gender: $it") }
        }
        for (style in PhotoStyle.entries) {
            val en = LookPrompts.lighting(style, english = true).lowercase()
            val zh = LookPrompts.lighting(style, english = false)
            listOf("glow", "luminous", "window").forEach { assertFalse(en.contains(it), "$style: $it") }
            listOf("透亮", "窗").forEach { assertFalse(zh.contains(it), "$style: $it") }
        }
    }

    /** 默认外观是讨喜的甜美写真：柔光暖调、瓷肌磨皮、腮红与卧蚕、轻轻的闭嘴微笑 */
    @Test
    fun defaultLookIsTheSweetPortraitStyle() {
        val look = ModelLook()
        assertEquals(PhotoStyle.DREAMY, look.style)
        val zh = LookPrompts.lighting(look.style, english = false) + LookPrompts.look(look, BodyGender.FEMALE, english = false)
        listOf("蝴蝶光", "蜜桃粉", "瓷肌", "腮红", "卧蚕", "轻轻的闭嘴微笑").forEach { assertTrue(zh.contains(it), it) }
        val en = LookPrompts.lighting(look.style, english = true) + LookPrompts.look(look, BodyGender.FEMALE, english = true)
        listOf("butterfly light", "peach-pink", "porcelain", "aegyo-sal", "closed-mouth smile").forEach { assertTrue(en.contains(it), it) }
    }

    /**
     * 色调、柔焦和美颜只作用在皮肤、脸和头发上，衣服保持真实颜色，背景保持中性浅灰：
     * 写成整张图的调色、柔焦时，试穿会把背景一起调成粉色；写成人物的色调时，衣服跟着偏紫（v1.0.12 实测）
     */
    @Test
    fun colourToneAndSofteningStayOnTheSkin() {
        for (style in PhotoStyle.entries) {
            val en = LookPrompts.lighting(style, english = true)
            val zh = LookPrompts.lighting(style, english = false)
            assertTrue(en.contains("apply only to the skin, face and hair. The clothing keeps its true colours"), "$style en")
            assertTrue(en.endsWith("the backdrop stays a plain, evenly lit, neutral light grey with no colour cast, no haze and no soft focus."), "$style en")
            assertTrue(zh.contains("只作用在皮肤、脸和头发上：衣服保持真实的颜色"), "$style zh")
            assertTrue(zh.endsWith("背景保持均匀受光的中性浅灰色，没有任何偏色，也不加朦胧感和柔焦。"), "$style zh")
            listOf("colour grading", "haze and warm", "on the person", "the person in").forEach { assertFalse(en.contains(it), "$style: $it") }
            listOf("画面带一点柔焦", "色调偏暖", "色调粉嫩", "人物带", "人物的色调", "人物色调", "画面明亮").forEach { assertFalse(zh.contains(it), "$style: $it") }
        }
        val zh = ImagePrompts.template(ModelFamily.DOUBAO, AiTask.TRY_ON).user
        val en = ImagePrompts.template(ModelFamily.GPT, AiTask.TRY_ON).user
        assertTrue(zh.contains("{{lighting}}"))
        assertTrue(en.contains("{{lighting}}"))
        assertTrue(zh.contains("{{scene}}"))
        assertTrue(en.contains("{{scene}}"))
        assertTrue(zh.contains("颜色（不随光线和画面风格偏色）"))
        assertTrue(en.contains("colour (with no colour cast from the lighting or photo style)"))
    }

    @Test
    fun userSystemPromptIsPrepended() {
        val resolver = PromptResolver(PromptOverrides { _, task -> if (task == AiTask.TRY_ON) PromptTemplate("风格：杂志大片", "生成{{view}}") else null })
        val prompt = TryOnAiService(OkHttpClient(), resolver).prompt(config(), AiTask.TRY_ON, mapOf(ImagePrompts.VIEW to "侧面"))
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
