package io.github.nix18.wardrobe.experiment

import android.app.Application
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.ai.prompt.ImagePrompts
import io.github.nix18.wardrobe.core.ai.prompt.PromptResolver
import io.github.nix18.wardrobe.core.domain.BackgroundPresets
import io.github.nix18.wardrobe.data.background.BackgroundRenderer
import io.github.nix18.wardrobe.core.domain.ModelPresets
import io.github.nix18.wardrobe.core.domain.ModelSheet
import io.github.nix18.wardrobe.core.domain.PoseFitter
import kotlinx.serialization.json.*
import io.github.nix18.wardrobe.core.domain.PosePresets
import io.github.nix18.wardrobe.core.domain.PoseViews
import io.github.nix18.wardrobe.core.domain.ReferenceCleaner
import io.github.nix18.wardrobe.core.domain.toGuide
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Expression
import io.github.nix18.wardrobe.core.model.LookOverride
import io.github.nix18.wardrobe.core.model.Makeup
import io.github.nix18.wardrobe.core.model.PhotoStyle
import io.github.nix18.wardrobe.core.model.PoseGuide
import io.github.nix18.wardrobe.core.model.PoseJoint
import io.github.nix18.wardrobe.core.model.PosePoint
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.PoseTemplate
import io.github.nix18.wardrobe.core.model.Retouch
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.pose.PoseRenderer
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 出图链路实验（会真实调用图像接口并产生费用，约 6 次生图）：生成一张模特设定图并切开，用切出的视角试穿正面、侧面、背面，
 * 再加两组外观（韩系清透 + 甜美、朴素的电商棚拍）的正面，拼成一张总览图。用于调整提示词、切分阈值与请求尺寸。
 *
 * 默认跳过；设置环境变量 WARDROBE_EXPERIMENT=1、且仓库外有接口配置文件 ~/.wardrobe-poc.env
 * （API_BASE / API_KEY / API_MODEL，可选 API_FORMAT，默认 OPENAI_IMAGES）时运行：
 *   WARDROBE_EXPERIMENT=1 ./gradlew :app:testDebugUnitTest --tests '*SheetExperiment.generate'
 * 结果写到仓库根目录的 build/sheet-experiment/<时间>/（git 忽略），密钥不写入任何输出。
 * WARDROBE_MODEL_DIR=<上次的结果目录>：沿用那次切出的 model_*.png，不再生成设定图（只调整试穿提示词时省一次生图）。
 * 报告里记下每张图背景两角的色调（R-G、R-B），用来检查试穿有没有把背景调色。
 * 与应用相同，三个视角各自独立、并行生成；WARDROBE_TOGETHER=1 时改为并排画在一张图里一起生成（1 次生图），在本机切开。
 * WARDROBE_GARMENTS=coat：只试穿一件外套，参考图是穿在人身上的照片（里面是酒红连衣裙），检查别的视角会不会把照片里的内搭穿上；
 * WARDROBE_GARMENTS=outfit-pants：参考图是一整套穿搭的照片，只穿其中的长裤，检查会不会把照片里的上衣也穿上；
 * WARDROBE_VARIANTS=0：不生成两组外观的正面；WARDROBE_POSE=<内置动作 id>：按动作试穿（与应用相同，发送各视角的骨骼图和文字说明）。
 * WARDROBE_POSE_PHOTO=old|new：把该内置动作当作照片识别的结果（ML Kit 式深度、没有说明），old 为修复前直接投影，new 为现在的处理。
 * v1.0.12 与旧链路的对比结论见 docs/architecture.md 的“AI 试穿 → 流程”。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class)
class SheetExperiment {

    private val envFile = File(System.getProperty("user.home"), ".wardrobe-poc.env")
    private val log: MutableList<String> = Collections.synchronizedList(mutableListOf())

    @Test
    fun generate() {
        assumeTrue("设置 WARDROBE_EXPERIMENT=1 才运行", System.getenv("WARDROBE_EXPERIMENT") == "1")
        assumeTrue("缺少 ${envFile.path}", envFile.isFile)
        val env = envFile.readLines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") && '=' in it }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim().removeSurrounding("\"") }
        val config = AiProviderConfig(
            id = "experiment",
            name = "experiment",
            apiFormat = env["API_FORMAT"]?.let { ApiFormat.valueOf(it) } ?: ApiFormat.OPENAI_IMAGES,
            baseUrl = env.getValue("API_BASE"),
            apiKey = env.getValue("API_KEY"),
            model = env.getValue("API_MODEL"),
            maxConcurrency = 4,
            timeoutSeconds = 480,
        )
        val out = File("../build/sheet-experiment/" + SimpleDateFormat("yyyyMMdd-HHmmss").format(Date())).apply { mkdirs() }
        val http = OkHttpClient.Builder().connectTimeout(30, TimeUnit.SECONDS).readTimeout(10, TimeUnit.MINUTES)
            .writeTimeout(2, TimeUnit.MINUTES).callTimeout(15, TimeUnit.MINUTES).build()
        val service = TryOnAiService(http, PromptResolver())
        val profile = ModelPresets.toProfile(ModelPresets.all.first())
        val garments = if (System.getenv("WARDROBE_GARMENTS") == "coat") {
            listOf(garment("look2.jpg", TryOnSlot.OUTER, "camel double-breasted long wool coat, notch lapels, worn open"))
        } else if (System.getenv("WARDROBE_GARMENTS") == "outfit-pants") {
            // 一张照片里有几类衣物、只穿其中的长裤（与 TryOnGenerator 写法相同，不裁剪，整张照片发送）
            listOf(garment("look1.jpg", TryOnSlot.BOTTOM, "蓝色直筒牛仔裤（这张照片里有多件衣物，只取其中的长裤）"))
        } else {
            listOf(
                garment("shirt.jpg", TryOnSlot.TOP, "light blue oxford button-down shirt, long sleeves, chest pocket, cotton"),
                garment("jeans.jpg", TryOnSlot.BOTTOM, "dark indigo straight-leg jeans, five pockets, denim"),
            )
        }
        runBlocking(Dispatchers.IO) {
            runCatching { chain(service, config, profile, garments, out) }.onFailure { note("失败：$it") }
        }
        collage(out)
        File(out, "report.md").writeText(log.joinToString("\n", prefix = "# 出图链路实验\n\n模型：${config.model}\n\n"))
        println("实验结果：${out.canonicalPath}")
        check(out.listFiles().orEmpty().any { it.name.startsWith("tryon_") && it.extension == "png" }) { "没有生成试穿结果，详见实验报告" }
    }

    /** 只重新切分一张已保存的设定图（不调用接口）：WARDROBE_SHEET=<设定图 png>，结果写在同一目录的 resplit_*.png */
    @Test
    fun resplitSavedSheet() {
        val path = System.getenv("WARDROBE_SHEET")
        assumeTrue("设置 WARDROBE_SHEET 才运行", !path.isNullOrBlank())
        val file = File(path!!)
        val split = ModelSheet.split(toImage(ImageIO.read(file))) ?: error("切分失败")
        mapOf("head" to split.head, "front" to split.front, "side" to split.side, "back" to split.back).forEach { (name, image) ->
            writePng(image, File(file.parentFile, "resplit_$name.png"))
            println("$name ${image.width}x${image.height}")
        }
    }

    // ---------------------------------------------------------------- 设定图 + 各视角试穿

    private suspend fun chain(service: TryOnAiService, config: AiProviderConfig, profile: BodyProfile, garments: List<Garment>, out: File) {
        val split = System.getenv("WARDROBE_MODEL_DIR")?.takeIf { it.isNotBlank() }?.let { dir ->
            fun load(name: String) = toImage(ImageIO.read(File(dir, "model_$name.png"))).also { writePng(it, File(out, "model_$name.png")) }
            note("沿用 $dir 的模特图")
            ModelSheet.Split(load("head"), load("front"), load("side"), load("back"), evenly = false)
        } ?: generateSheet(service, config, profile, out) ?: return
        val background = System.getenv("WARDROBE_BACKGROUND")?.let { key ->
            val preset = BackgroundPresets.get(key)
            val payload = when {
                preset != null -> BackgroundRenderer.forAi(preset)
                System.getenv("WARDROBE_EXTRACT_BACKGROUND") == "1" -> {
                    val original = payload(toImage(ImageIO.read(File(key))))
                    val result = service.extractBackground(config, original)
                    File(out, "background_extracted.png").writeBytes(result.bytes)
                    payload(decode(result.bytes))
                }
                else -> payload(toImage(ImageIO.read(File(key))))
            }
            File(out, "input_background.png").writeBytes(payload.bytes)
            TryOnAiService.BackgroundInput(payload, preset?.description.orEmpty())
        }
        val head = TryOnAiService.IdentityInput(payload(split.head, maxSide = 1024), ImagePrompts.Identity.HEAD)
        val bases = mapOf(TryOnView.FRONT to split.front, TryOnView.SIDE to split.side, TryOnView.BACK to split.back).mapValues { payload(it.value) }
        val refs = garments.map { TryOnAiService.GarmentReference(it.payload, listOf(ImagePrompts.GarmentInfo(it.slot, it.description))) }
        val variants = listOf(
            "korean" to LookOverride(makeup = Makeup.GLOW, expression = Expression.SWEET, style = PhotoStyle.KOREAN),
            "catalog" to LookOverride(makeup = Makeup.NATURAL, retouch = Retouch.LIGHT, style = PhotoStyle.CATALOG),
        )
        // WARDROBE_FRONT_ONLY=1：只试穿正面（调整妆容、表情时省几次生图）
        val views = System.getenv("WARDROBE_VIEWS")?.split(",")?.map { TryOnView.valueOf(it.uppercase()) }
            ?: if (System.getenv("WARDROBE_FRONT_ONLY") == "1") listOf(TryOnView.FRONT) else TryOnView.entries
        // 动作：与 TryOnGenerator 相同，各视角的骨骼由带深度的正面骨骼推算，画成骨骼图发送
        // WARDROBE_POSE_PHOTO=old|new：把内置动作当作照片识别的结果（深度改成 ML Kit 那样：幅度偏大、带噪声、脸部没有深度，没有文字说明），
        // old 按 v1.0.13 之前直接投影，new 按现在的 toGuide（重建深度、补上按骨骼写出的说明）
        val preset = PosePresets.get(System.getenv("WARDROBE_POSE"))
        val presetGuide = when (val photo = System.getenv("WARDROBE_POSE_PHOTO")) {
            null -> preset
            else -> preset?.let { p ->
                val face = setOf(PoseJoint.NOSE, PoseJoint.RIGHT_EYE, PoseJoint.LEFT_EYE, PoseJoint.RIGHT_EAR, PoseJoint.LEFT_EAR)
                val raw = PoseSkeleton(PoseJoint.entries.mapIndexed { i, j ->
                    p.skeleton[j]?.let { q -> PosePoint(q.x, q.y, if (j in face) 0f else (q.z ?: 0f) * 4f + if (i % 2 == 0) 0.012f else -0.012f) }
                })
                val template = PoseTemplate("photo", "照片动作", "", raw, 0, 0)
                if (photo == "old") PoseGuide(template.id, template.name, "", "", raw, isPreset = false) else template.toGuide()
            }
        }
        // Replay actual ML Kit output without requiring a device for each generation.
        val detected = System.getenv("WARDROBE_POSE_LANDMARKS")?.let { path ->
            val json = Json.parseToJsonElement(File(path).readText()).jsonObject
            val landmarks = json.getValue("landmarks").jsonArray.map { item ->
                if (item == JsonNull) null else item.jsonObject.let {
                    PoseFitter.Landmark(it.getValue("x").jsonPrimitive.float, it.getValue("y").jsonPrimitive.float,
                        it.getValue("confidence").jsonPrimitive.float, it["z"]?.jsonPrimitive?.floatOrNull)
                }
            }
            val skeleton = requireNotNull(PoseFitter.fromBlazePose(landmarks))
            val baseline = System.getenv("WARDROBE_POSE_BASELINE") == "1"
            val source = System.getenv("WARDROBE_POSE_SOURCE").takeUnless { baseline }
            val g = PoseTemplate("real-photo", "真实照片动作", "", skeleton, 0, 0, sourceImage = source).toGuide()
            if (baseline) g.copy(promptText = json.getValue("description").jsonPrimitive.content,
                promptTextEn = json.getValue("descriptionEn").jsonPrimitive.content) else g
        }
        val guide = detected ?: presetGuide
        val sourcePhoto = guide?.sourceImage?.let { payload(toImage(ImageIO.read(File(it)))) }
        sourcePhoto?.let { File(out, "input_pose_photo.jpg").writeBytes(it.bytes) }
        guide?.let { note("动作说明：${it.promptText}｜${it.promptTextEn}") }
        val projections = guide?.let { g ->
            TryOnView.entries.mapNotNull { v -> PoseViews.project(g.skeleton, v)?.let { v to (it to PoseViews.farJoints(v)) } }.toMap()
        }.orEmpty()
        val skeletons = projections.mapValues { (_, p) -> PoseRenderer.renderForAi(p.first, p.second) }
        skeletons.forEach { (view, image) -> File(out, "input_skeleton_${view.name.lowercase()}.png").writeBytes(image.bytes) }
        fun poseFor(view: TryOnView) = guide?.let { g ->
            val skeletonView = if (skeletons.containsKey(view)) view else TryOnView.FRONT
            TryOnAiService.PoseInput(skeletons[skeletonView], g.promptText, g.promptTextEn, skeletonView, photo = sourcePhoto)
        }
        val together = System.getenv("WARDROBE_TOGETHER") == "1" && views.size > 1
        coroutineScope {
            val tryOns = if (together) {
                // 与 TryOnGenerator 的“一张图同时生成”相同：各视角底图并排拼成一张，画好后切开
                listOf(
                    async {
                        runCatching {
                            val sheet = sideBySide(views.map { split.view(it) })
                            writePng(sheet, File(out, "input_sheet.png"))
                            val bytes = timed("一起生成 ${views.size} 个视角") {
                                val pose = guide?.let { g ->
                                    val sheetSkeleton = if (views.all { it in projections }) PoseRenderer.renderSheetForAi(views.map { projections.getValue(it) }) else null
                                    sheetSkeleton?.let { File(out, "input_skeleton.png").writeBytes(it.bytes) }
                                    TryOnAiService.PoseInput(sheetSkeleton, g.promptText, g.promptTextEn, photo = sourcePhoto)
                                }
                                service.tryOnTogether(
                                    config, ImagePrompts.Together.GRID, views, listOf(payload(sheet, maxSide = 4096)), refs,
                                    pose = pose, look = TryOnAiService.LookInput(profile.look, profile.gender), identity = head, background = background,
                                ).first().bytes
                            }
                            save(bytes, out, "tryon_sheet")
                            val panels = ModelSheet.splitViews(decode(bytes), views.size, preserveScene = background != null) ?: error("切不开")
                            views.zip(panels).forEach { (view, panel) -> writePng(panel, File(out, "tryon_${view.name.lowercase()}.png")) }
                        }.onFailure { note("一起生成失败：$it") }
                    },
                )
            } else {
                views.map { view ->
                    async {
                        runCatching {
                            timed("试穿${view.label}") {
                                service.tryOn(
                                    config, view, bases.getValue(view), view, refs,
                                    pose = poseFor(view),
                                    background = background,
                                    look = TryOnAiService.LookInput(profile.look, profile.gender),
                                    identity = head.takeIf { view != TryOnView.BACK },
                                ).bytes
                            }.also { save(it, out, "tryon_${view.name.lowercase()}") }
                        }.onFailure { note("试穿${view.label} 失败：$it") }
                    }
                }
            }
            val looks = variants.filter { System.getenv("WARDROBE_VARIANTS") != "0" }.map { (name, override) ->
                async {
                    runCatching {
                        val look = profile.look.with(override)
                        timed("试穿正面（$name）") {
                            service.tryOn(
                                config, TryOnView.FRONT, bases.getValue(TryOnView.FRONT), TryOnView.FRONT, refs,
                                look = TryOnAiService.LookInput(look, profile.gender, changed = true), identity = head,
                            ).bytes
                        }.also { save(it, out, "tryon_front_$name") }
                    }.onFailure { note("试穿正面（$name）失败：$it") }
                }
            }
            (tryOns + looks).awaitAll()
        }
        out.listFiles { f -> f.name.startsWith("model_") || f.name.startsWith("tryon_") }!!.sortedBy { it.name }.forEach {
            note("背景色调 ${it.nameWithoutExtension}：${backdropTone(toImage(ImageIO.read(it)))}")
        }
    }

    private fun ModelSheet.Split.view(view: TryOnView) = when (view) {
        TryOnView.FRONT -> front
        TryOnView.SIDE -> side
        TryOnView.BACK -> back
    }

    /** 几张 3:4 的图按同样的高度并排（与 ImageStore.viewSheetForAi 相同） */
    private fun sideBySide(images: List<ReferenceCleaner.Image>): ReferenceCleaner.Image {
        val h = images.first().height
        val w = h * 3 / 4
        val scaled = images.map { if (it.width == w && it.height == h) it else ReferenceCleaner.resize(it, w, h) }
        return ReferenceCleaner.Image(IntArray(w * images.size * h) { k ->
            val x = k % (w * images.size)
            scaled[x / w].pixels[(k / (w * images.size)) * w + x % w]
        }, w * images.size, h)
    }

    /** 生成设定图并切开，切出的四张存为 model_*.png；切分失败时返回 null */
    private suspend fun generateSheet(service: TryOnAiService, config: AiProviderConfig, profile: BodyProfile, out: File): ModelSheet.Split? {
        val sheetBytes = timed("设定图") { service.createSheet(config, profile).bytes }
        save(sheetBytes, out, "sheet")
        val sheet = decode(sheetBytes)
        note("设定图尺寸 ${sheet.width}x${sheet.height}")
        val split = ModelSheet.split(sheet) ?: run {
            note("设定图切分失败")
            return null
        }
        note("切分：" + if (split.evenly) "没有明显空隙，按四等分" else "按空隙切开")
        mapOf("head" to split.head, "front" to split.front, "side" to split.side, "back" to split.back).forEach { (name, image) ->
            // 与 ImageStore.saveGenerated 相同：去格纹、不去颗粒
            writePng(ReferenceCleaner.clean(image, 2048, grain = false).image, File(out, "model_$name.png"))
            note("切出的 $name：${image.width}x${image.height}")
        }
        return split
    }

    /** 背景色调：左上、右上两角（宽 12%、高 10%）的平均 RGB 与 R-G、R-B；中性灰两者都接近 0，偏粉时都变大 */
    private fun backdropTone(image: ReferenceCleaner.Image): String {
        val pw = image.width * 12 / 100
        val ph = image.height * 10 / 100
        var r = 0L
        var g = 0L
        var b = 0L
        var n = 0L
        for (x0 in listOf(0, image.width - pw)) for (y in 0 until ph) for (x in x0 until x0 + pw) {
            val p = image.pixels[y * image.width + x]
            r += (p shr 16) and 255
            g += (p shr 8) and 255
            b += p and 255
            n++
        }
        return "rgb(${r / n}, ${g / n}, ${b / n})，R-G ${(r - g) / n}，R-B ${(r - b) / n}"
    }

    // ---------------------------------------------------------------- 拼图

    /** 第一行模特形象，第二行试穿（含两组外观） */
    private fun collage(out: File) {
        val rows = listOf(
            "model" to listOf("model_head", "model_front", "model_side", "model_back"),
            "try-on" to listOf("tryon_front", "tryon_side", "tryon_back", "tryon_front_korean", "tryon_front_catalog"),
        )
        val cellW = 360
        val cellH = 480
        val labelW = 90
        val canvas = BufferedImage(labelW + cellW * 5, cellH * rows.size, BufferedImage.TYPE_INT_RGB)
        val g = canvas.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.color = Color.WHITE
        g.fillRect(0, 0, canvas.width, canvas.height)
        g.font = Font(Font.SANS_SERIF, Font.BOLD, 18)
        rows.forEachIndexed { r, (label, names) ->
            g.color = Color.DARK_GRAY
            g.drawString(label, 10, r * cellH + cellH / 2)
            names.forEachIndexed { c, name ->
                val file = File(out, "$name.png")
                if (!file.isFile) return@forEachIndexed
                val img = ImageIO.read(file)
                val scale = minOf(cellW.toFloat() / img.width, cellH.toFloat() / img.height)
                val w = (img.width * scale).toInt()
                val h = (img.height * scale).toInt()
                g.drawImage(img, labelW + c * cellW + (cellW - w) / 2, r * cellH + (cellH - h) / 2, w, h, null)
            }
        }
        g.dispose()
        ImageIO.write(canvas, "jpg", File(out, "overview.jpg"))
    }

    // ---------------------------------------------------------------- 工具

    private class Garment(val slot: TryOnSlot, val description: String, val payload: ImagePayload)

    /** 衣物照片取截图测试用的示例图（test/resources/screens） */
    private fun garment(file: String, slot: TryOnSlot, description: String): Garment {
        val image = ReferenceCleaner.resize(toImage(javaClass.getResourceAsStream("/screens/$file")!!.use { ImageIO.read(it) }), 1024)
        return Garment(slot, description, ImagePayload(jpeg(image, 0.85f), "image/jpeg", image.width, image.height))
    }

    private suspend fun <T> timed(name: String, block: suspend () -> T): T {
        val start = System.currentTimeMillis()
        val result = block()
        note("$name：${(System.currentTimeMillis() - start) / 1000} 秒")
        return result
    }

    private fun note(text: String) {
        log += "- $text"
        println(text)
    }

    private fun decode(bytes: ByteArray): ReferenceCleaner.Image = toImage(ImageIO.read(ByteArrayInputStream(bytes)))

    /** 与 ImageStore.readForAi 相同：AI 生成的图片去格纹、去颗粒后缩放，按高质量 JPEG 发送 */
    private fun payload(image: ReferenceCleaner.Image, maxSide: Int = 1536): ImagePayload {
        val cleaned = ReferenceCleaner.clean(image, maxSide, grain = true).image
        return ImagePayload(jpeg(cleaned, 0.95f), "image/jpeg", cleaned.width, cleaned.height)
    }

    private fun save(bytes: ByteArray, out: File, name: String) = writePng(decode(bytes), File(out, "$name.png"))

    private fun toImage(img: BufferedImage): ReferenceCleaner.Image {
        val pixels = IntArray(img.width * img.height)
        img.getRGB(0, 0, img.width, img.height, pixels, 0, img.width)
        return ReferenceCleaner.Image(pixels, img.width, img.height)
    }

    private fun toBuffered(image: ReferenceCleaner.Image): BufferedImage =
        BufferedImage(image.width, image.height, BufferedImage.TYPE_INT_RGB).apply { setRGB(0, 0, image.width, image.height, image.pixels, 0, image.width) }

    private fun writePng(image: ReferenceCleaner.Image, file: File) {
        ImageIO.write(toBuffered(image), "png", file)
    }

    private fun jpeg(image: ReferenceCleaner.Image, quality: Float): ByteArray {
        val writer = ImageIO.getImageWritersByFormatName("jpg").next()
        val bytes = ByteArrayOutputStream()
        ImageIO.createImageOutputStream(bytes).use { stream ->
            writer.output = stream
            val param = writer.defaultWriteParam.apply {
                compressionMode = ImageWriteParam.MODE_EXPLICIT
                compressionQuality = quality
            }
            writer.write(null, IIOImage(toBuffered(image), null, null), param)
        }
        writer.dispose()
        return bytes.toByteArray()
    }
}
