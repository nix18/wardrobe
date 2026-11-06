package io.github.nix18.wardrobe.core.ai.prompt

import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.PromptTemplate
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import java.util.Locale

/**
 * 图像生成任务（AI 试穿、生成模特）的内置提示词与变量。
 *
 * 图像模型没有 system 角色，模板只使用 user 段；用户若填写了 system，会拼接在前面一起发送。
 * GPT / Gemini / 开源模型（FLUX 等）用英文，国产模型（Seedream、通义千问图像、万相）用中文。
 * 参考图按发送顺序称为“图1、图2…”（英文为 Image 1、Image 2…），与各家多图编辑模型的文档写法一致。
 *
 * 每个视角只经过两代生成：生成模特时一次画出设定图（头肩特写 + 正、侧、背三个全身视角，由 ModelSheet 切开），
 * 试穿时以该视角的模特图为底图、头肩特写为长相参考。几个视角可以分别生成（[forTryOn]），也可以一起生成
 * （[forTryOnTogether]：并排画在一张图里，或一次返回一组图），一起生成时穿法、动作共享上下文。
 * 分别生成时各视角互相看不到，参考图没交代的穿法（内搭、外套敞开还是扣上、上衣下摆）由 [stylingRule] 写死，
 * 每个视角写同样的内容。光线、妆容与表情见 [LookPrompts]。
 */
object ImagePrompts {

    const val VIEW = "view"
    const val VIEW_RULE = "view_rule"
    const val POSE_RULE = "pose_rule"
    const val IMAGES = "images"
    const val PERSON = "person"
    const val BODY = "body"
    const val NOTE = "note"
    const val LOOK = "look"
    const val LIGHTING = "lighting"
    const val LAYOUT = "layout"
    const val OUTPUT = "output"
    const val STYLING = "styling"
    const val SCENE = "scene"
    const val WARDROBE = "wardrobe"

    val documentation: Map<AiTask, List<Pair<String, String>>> = mapOf(
        AiTask.TRY_ON to listOf(
            OUTPUT to "要生成什么：一张某个视角的竖版全身照；几个视角一起生成时为并排画在一张横版图里，或一次返回一组图",
            VIEW to "要生成的视角（正面/侧面/背面；一起生成时为“正面、侧面、背面”）",
            VIEW_RULE to "各视角的具体要求",
            POSE_RULE to "动作要求（未选择动作时为“姿势与模特底图保持一致，只更换衣物”）",
            SCENE to "背景与相机：未选择时保持模特底图，选择时各视角使用同一场景、固定相机，只让人物转身",
            WARDROBE to "逐件衣物清单与跨视角结构约束：不合并、不漏件，保持层次与不对称细节",
            STYLING to "穿法：层次、外套敞开还是扣上、上衣下摆、没有提供的部位保留模特原来的衣服，每个视角都一样",
            IMAGES to "参考图清单（先是模特底图，选择了动作时其后为动作骨骼，再后为衣物，最后可能有模特的头肩特写）",
            LIGHTING to "光线与色调（按画面风格）",
            LOOK to "妆容、皮肤与表情（模特的默认外观，或试穿时临时调整的）",
            NOTE to "用户补充要求（可能为空）",
        ),
        AiTask.MODEL_CREATE to listOf(
            LAYOUT to "设定图排版（四列：头肩特写、正面、侧面、背面），应用按它把图切成四张",
            PERSON to "模特性别与外貌描述",
            BODY to "身高体重三围等身材描述",
            LIGHTING to "光线与色调（按画面风格）",
            LOOK to "妆容、皮肤与表情",
            NOTE to "用户补充要求（可能为空）",
        ),
        AiTask.MODEL_CLEANUP to listOf(
            LAYOUT to "设定图排版（四列：头肩特写、正面、侧面、背面），应用按它把图切成四张",
            PERSON to "模特性别与外貌描述",
            BODY to "身材描述（仅供参考）",
            LIGHTING to "光线与色调（按画面风格）",
            LOOK to "妆容、皮肤与表情",
            NOTE to "用户补充要求（可能为空）",
        ),
    )

    /**
     * 用户自定义的模板里没有这些变量时，把值追加在提示词末尾：动作、排版和外观缺了会直接影响结果
     * （例如旧版的生成模特模板没有排版，模型只会画一张全身照，切不出四个视角）。光线不追加，旧模板自带光线描述。
     */
    val appendIfMissing: Map<AiTask, List<String>> = mapOf(
        AiTask.TRY_ON to listOf(POSE_RULE, SCENE, STYLING, LOOK, WARDROBE),
        AiTask.MODEL_CREATE to listOf(LAYOUT, LOOK),
        AiTask.MODEL_CLEANUP to listOf(LAYOUT, LOOK),
    )

    fun isEnglish(family: ModelFamily): Boolean =
        family == ModelFamily.GPT || family == ModelFamily.GEMINI || family == ModelFamily.CLAUDE || family == ModelFamily.OPEN_SOURCE

    fun template(family: ModelFamily, task: AiTask): PromptTemplate {
        val en = isEnglish(family)
        val user = when (task) {
            AiTask.TRY_ON -> if (en) EN_TRY_ON else ZH_TRY_ON
            AiTask.MODEL_CREATE -> if (en) EN_MODEL_CREATE else ZH_MODEL_CREATE
            AiTask.MODEL_CLEANUP -> if (en) EN_MODEL_CLEANUP else ZH_MODEL_CLEANUP
            else -> error("$task 不是图像任务")
        }
        return PromptTemplate(system = "", user = user)
    }

    /** 图像接口只有一段提示词：system（若有）+ user */
    fun render(template: PromptTemplate, variables: Map<String, String>): String = listOf(template.system, template.user)
        .map { TemplateRenderer.render(it, variables) }
        .filter { it.isNotBlank() }
        .joinToString("\n\n")

    // ---------------------------------------------------------------- 变量

    /** 一张衣物参考图；[items] 多于一件时是拼图，按从左到右、从上到下的顺序排列 */
    class GarmentImage(val items: List<GarmentInfo>, val sharedPhoto: Boolean = false)

    /**
     * 一件衣物：[slot] 为位置，[description] 为描述。同一位置叠穿多件时，[layer] 为由内到外的层次（1 起），
     * [layers] 为该位置的总件数；只有一件时不标层次。
     */
    class GarmentInfo(val slot: TryOnSlot, val description: String, val layer: Int = 1, val layers: Int = 1, val sourceBox: NormalizedRect? = null)

    /**
     * 试穿动作。[imageView] 非空时动作骨骼图紧跟在图1之后发送，值为骨骼所画的视角
     * （正面骨骼，或由带深度的骨骼推算出的侧面/背面骨骼）；参考图数量不够时只用文字说明 [description]。
     */
    class PoseHint(val imageView: TryOnView?, val description: String, val photo: Boolean = false, val backGuide: Boolean = false) {
        val hasImage: Boolean get() = imageView != null
    }

    /** 最后附带的长相参考：设定图切出的头肩特写，或旧模特（没有特写）的正面全身照 */
    enum class Identity { HEAD, FRONT }

    /** 几个视角一起生成的方式 */
    enum class Together {
        /** 并排画在一张横版图里，由应用切开（任何接口都能用；画布按视角平分，每个视角的像素少一些） */
        GRID,

        /** 一次请求返回一组独立的图（Seedream 4.0 / 4.5 / 5.0-lite 的组图），每张都是完整的竖版 */
        SET,
    }

    /**
     * 一个视角的试穿。
     * @param baseView 图1（模特底图）实际的视角；与 [view] 不同时（模特缺少该视角的底图）要求模型自行转身
     * @param pose 选择的动作；null 表示保持模特底图的姿势（默认）
     * @param look 这次试穿的外观；[lookChanged] 为 true 表示试穿时临时调整过，与模特形象不同
     * @param identity 最后附带的长相参考；null 表示不附带
     */
    fun forTryOn(
        view: TryOnView,
        baseView: TryOnView,
        garments: List<GarmentImage>,
        note: String,
        english: Boolean,
        pose: PoseHint? = null,
        look: ModelLook = ModelLook(),
        gender: BodyGender = BodyGender.FEMALE,
        lookChanged: Boolean = false,
        identity: Identity? = null,
        scene: String? = null,
    ): Map<String, String> {
        val lines = mutableListOf(imageLine(1, baseRole(view, baseView, english, posed = pose != null), english))
        var index = 2
        val poseIndex = if (pose?.imageView != null) index++ else null
        if (poseIndex != null) lines += imageLine(poseIndex, if (pose!!.photo) photoPoseRole(english, pose.backGuide) else skeletonRole(pose.imageView!!, english), english)
        val sceneIndex = if (scene != null) index++ else null
        if (sceneIndex != null) lines += imageLine(sceneIndex, ScenePrompts.role(english), english)
        index = garmentLines(lines, garments, index, english)
        if (identity != null) lines += imageLine(index, identityRole(identity, english), english)
        return mapOf(
            OUTPUT to output(view, english),
            VIEW to viewName(view, english),
            VIEW_RULE to tryOnViewRule(view, baseView, english, posed = pose != null, baseRef = imageRef(1, english)),
            POSE_RULE to poseRule(view, pose, poseIndex, english),
            SCENE to ScenePrompts.rule(sceneIndex, scene.orEmpty(), english),
        ) + shared(lines, garments, note, english, look, gender, lookChanged, faceVisible = view != TryOnView.BACK, scene = scene != null, views = listOf(view))
    }

    /**
     * 几个视角一起生成（[views] 按正面、侧面、背面排序，每个视角都有自己的模特底图）：
     * [together] 为 GRID 时图1 是各视角底图并排拼成的横版图，要求画出同样排版的多视角试穿图，由应用切开；
     * 为 SET 时图1～图N 依次是各视角的底图，要求一次返回 N 张独立的图。
     * [pose] 的 [PoseHint.imageView] 不为空时，底图之后是各视角骨骼并排拼成的一张骨骼图（顺序与 [views] 相同）。
     */
    fun forTryOnTogether(
        together: Together,
        views: List<TryOnView>,
        garments: List<GarmentImage>,
        note: String,
        english: Boolean,
        pose: PoseHint? = null,
        look: ModelLook = ModelLook(),
        gender: BodyGender = BodyGender.FEMALE,
        lookChanged: Boolean = false,
        identity: Identity? = null,
        scene: String? = null,
    ): Map<String, String> {
        require(views.size >= 2) { "一起生成至少要两个视角" }
        val posed = pose != null
        val lines = mutableListOf<String>()
        var index = 1
        when (together) {
            Together.GRID -> lines += imageLine(index++, gridBaseRole(views, english, posed), english)
            Together.SET -> views.forEachIndexed { i, view -> lines += imageLine(index++, setBaseRole(view, i + 1, english, posed), english) }
        }
        val poseIndex = if (pose?.imageView != null) index++ else null
        if (poseIndex != null) lines += imageLine(poseIndex, if (pose!!.photo) photoPoseRole(english, pose.backGuide) else skeletonSheetRole(views, english), english)
        val sceneIndex = if (scene != null) index++ else null
        if (sceneIndex != null) lines += imageLine(sceneIndex, ScenePrompts.role(english), english)
        index = garmentLines(lines, garments, index, english)
        if (identity != null) lines += imageLine(index, identityRole(identity, english), english)
        val viewRules = views.mapIndexed { i, view ->
            val baseRef = when (together) {
                Together.GRID -> if (english) "the ${viewName(view, true)} column of Image 1" else "图1的${view.label}那一列"
                Together.SET -> imageRef(i + 1, english)
            }
            tryOnViewRule(view, TryOnView.FRONT, english, posed, baseRef)
        }
        return mapOf(
            OUTPUT to outputTogether(together, views, english, posed),
            VIEW to views.joinToString(if (english) ", " else "、") { viewName(it, english) },
            VIEW_RULE to viewRules.joinToString(if (english) " " else ""),
            POSE_RULE to poseRuleTogether(together, views, pose, poseIndex, english),
            SCENE to ScenePrompts.rule(sceneIndex, scene.orEmpty(), english),
        ) + shared(lines, garments, note, english, look, gender, lookChanged, faceVisible = views.any { it != TryOnView.BACK }, scene = scene != null, views = views)
    }

    /** 各种生成方式共用的变量：参考图清单、光线、外观、穿法与补充要求 */
    private fun shared(
        lines: List<String>,
        garments: List<GarmentImage>,
        note: String,
        english: Boolean,
        look: ModelLook,
        gender: BodyGender,
        lookChanged: Boolean,
        faceVisible: Boolean,
        scene: Boolean = false,
        views: List<TryOnView> = TryOnView.entries,
    ): Map<String, String> {
        val lookText = LookPrompts.look(look, gender, english, faceVisible)
        return mapOf(
            IMAGES to lines.joinToString("\n"),
            WARDROBE to wardrobeRule(garments.flatMap { it.items }, views, english),
            LIGHTING to LookPrompts.lighting(look.style, english, scene),
            LOOK to when {
                !lookChanged -> lookText
                english -> "Restyle the makeup and expression as follows; the face itself stays the same person. $lookText"
                else -> "妆容和表情按以下要求调整，长相仍是同一个人。$lookText"
            },
            STYLING to stylingRule(garments.flatMap { it.items }.map { it.slot }.toSet(), english, followNote = note.isNotBlank()),
            NOTE to noteLine(note, english),
        )
    }

    private fun wardrobeRule(items: List<GarmentInfo>, views: List<TryOnView>, english: Boolean): String {
        val list = items.mapIndexed { i, item -> "${i + 1}. ${garmentLine(item, english)}" }.joinToString("\n")
        return if (english) {
            "Selected wardrobe: exactly ${items.size} separate items, worn in EVERY requested view (occlusion may hide them):\n$list\n" +
                "Treat each accessory as its own physical object and body location, not as interchangeable alternatives. A pair of socks stays on BOTH calves at the specified height; exposed skin must not replace visible sock fabric in another view. " +
                "Hair accessories transfer ONLY the clips/band/tie: preserve the model's hair length, colour including ends, parting, ponytail count and tie positions from the canonical model reference. Never borrow hair from clothing/accessory photos. " +
                "No unselected accessories or socks from clothing photos. Keep any retained base clothing from the SAME canonical front source in every view. " +
                "Use this SAME inventory and inside-to-outside order for all views. Do not merge same-slot items, substitute one for another, or drop a cardigan, inner top, underskirt, sock/leg warmer or bag. " +
                "Overlapping crops can show other selected garments; each crop supplies ONLY its named item. Treat these as separate layers, never as alternative outfit options. " +
                "Preserve the reference construction and styling: skirt tier count and contrasting ruffle/underskirt hem, openings/ties, sleeve/cuff length, sock height and boot colour blocks. " +
                "A layer can be occluded but must not disappear or change construction between views. Image directions in an item description refer to its SOURCE photo, not the output view. Preserve asymmetric features on the SAME anatomical side when turning; front image-left becomes back image-right. " +
                "Front openings, front ties and their bows, and front ornaments remain on the FRONT of the body; do not copy or move them onto the back to make them visible. " +
                "Infer only unseen surfaces conservatively; no new tiers, bows or decorations.\n" + garmentPlacements(items, views, english)
        } else {
            "本次选定共 ${items.size} 件独立衣物，每个视角都必须穿齐（允许正确遮挡）：\n$list\n" +
                "配饰是不同身体位置的独立物品，不是备选。成对袜子在双小腿保持相同袜高，可见袜面不能在其他视角变成裸腿。" +
                "发饰只迁移物品本身：发长、发色及发尾颜色、分缝、发束数量和扎点遵循同一权威模特图，不采用配饰照片里人物的头发。未选的袜子和配饰不从衣物图附带复制；保留的底图穿着也始终来自同一正面基准。" +
                "所有视角沿用同一份清单和由内到外的层次。同部位的多件不是备选，不能合并、互相替换或漏掉外搭、内搭、衬裙、袜子/腿套和包。" +
                "裁剪图可能含有重叠衣物，每张只提供标注的那件。保留原图的裙摆层数及异色花边/衬裙边、开合与系带、袖口长度、袜高和靴子的拼色。" +
                "遮挡可随视角改变，但衣物结构不变。各单品描述中的画面方向均指来源照片，不是当前输出画面。不对称特征固定在人物同一身体侧，正面画面左转到背面画面右；仅保守补全看不到的表面，不添加层数、蝴蝶结或装饰。" +
                "前襟开口、前系带与蝴蝶结、正面装饰始终在身体前面，不能为了可见而复制或移到背后。\n" + garmentPlacements(items, views, english)
        }
    }

    /** 将识别说明中以来源照片为准的位置，转换为当前输出视角的明确位置，不再让独立请求自行猜镜像。 */
    private fun garmentPlacements(items: List<GarmentInfo>, views: List<TryOnView>, english: Boolean): String {
        val clauses = items.filterNot { it.description.contains("身体侧：") }.flatMap { item ->
            item.description.split(Regex("[，,。；;]"))
                .filter { it.contains("画面左侧") || it.contains("画面右侧") || it.contains("image-left", true) || it.contains("image-right", true) || it.contains("left side of the image", true) || it.contains("right side of the image", true) }
        }.distinct()
        if (clauses.isEmpty()) return ""
        val directions = views.joinToString("\n") { view ->
            val left = when (view) {
                TryOnView.FRONT -> "画面左侧（人物右侧）"
                TryOnView.SIDE -> "远侧（人物右侧）"
                TryOnView.BACK -> "画面右侧（人物右侧）"
            }
            val right = when (view) {
                TryOnView.FRONT -> "画面右侧（人物左侧）"
                TryOnView.SIDE -> "近侧（人物左侧）"
                TryOnView.BACK -> "画面左侧（人物左侧）"
            }
            val projected = clauses.map { clause ->
                clause.replace(Regex("(?i)(?:the )?left side of the image|image-left|画面左侧|左侧"), "\u0001")
                    .replace(Regex("(?i)(?:the )?right side of the image|image-right|画面右侧|右侧"), "\u0002")
                    .replace("\u0001", left).replace("\u0002", right)
            }
            "${viewName(view, english)}: ${projected.joinToString("；")}."
        }
        return (if (english) "Mandatory positions as seen in each OUTPUT view (already converted from the source; do not mirror again):\n" else "当前输出视角的位置要求（已从原照片换算，不能再次镜像）：\n") + directions
    }

    private fun imageRef(n: Int, english: Boolean) = if (english) "Image $n" else "图$n"

    private fun imageLine(n: Int, text: String, english: Boolean) = imageRef(n, english) + (if (english) ": " else "：") + text

    /** 衣物参考图的说明，从 [start] 开始编号；返回下一个编号 */
    private fun garmentLines(lines: MutableList<String>, garments: List<GarmentImage>, start: Int, english: Boolean): Int {
        var index = start
        garments.forEach { image ->
            lines += if (image.items.size == 1) {
                imageLine(index, garmentLine(image.items.single(), english), english)
            } else {
                val intro = when {
                    image.sharedPhoto && english -> "one ORIGINAL outfit photo containing ${image.items.size} selected items; keep their real overlap and construction, not a collage or alternative options"
                    image.sharedPhoto -> "同一张原始穿搭照片，共选中 ${image.items.size} 件，保留真实的重叠关系和结构；不是拼图或备选款式"
                    english -> "a collage of ${image.items.size} items, left to right, top to bottom"
                    else -> "拼图，共 ${image.items.size} 件，按从左到右、从上到下的顺序"
                }
                imageLine(index, intro, english) + "\n" + image.items.mapIndexed { i, item -> "   ${i + 1}. " + garmentLine(item, english) + if (image.sharedPhoto) sourceRegion(item.sourceBox, english) else "" }.joinToString("\n")
            }
            index++
        }
        return index
    }

    private fun sourceRegion(box: NormalizedRect?, english: Boolean): String {
        if (box == null) return ""
        val coordinates = listOf(box.left, box.top, box.right, box.bottom).joinToString(", ") { String.format(Locale.US, "%.3f", it) }
        return if (english) " [source photo normalized box: $coordinates]" else "【原图归一化范围：$coordinates】"
    }

    /** 一个视角：竖版全身照 */
    private fun output(view: TryOnView, english: Boolean): String = if (english) {
        "Produce one full-body ${viewName(view, true)} photo: portrait 3:4, exactly one person, no collage."
    } else {
        "生成一张${view.label}全身照：竖版 3:4 构图，画面中只有一个人，不要拼图。"
    }

    /**
     * 几个视角一起生成。并排时写明画面比例：有些接口不理会请求的尺寸、按提示词决定比例（CLIProxyAPI 转发的 ChatGPT 后端）；
     * 应用按列切开，所以要求排版与图1一致、列间留空白、不要分隔线和文字
     */
    private fun outputTogether(together: Together, views: List<TryOnView>, english: Boolean, posed: Boolean = false): String {
        val n = views.size
        val names = views.joinToString(if (english) ", " else "、") { viewName(it, english) }
        val ratio = if (n == 2) "3:2" else "9:4"
        return when (together) {
            Together.GRID -> if (english) {
                "Produce ONE landscape multi-view try-on image about $ratio wide: $n equal-width columns side by side, from left to right $names, " +
                    "using Image 1 only as the same canonical person/wardrobe baseline repeated in each panel; render the requested DIFFERENT viewpoints. Each column shows one whole person from head to feet at the same size, position and floor line as in Image 1" +
                    (if (posed) " (in the pose required below, not the standing pose of Image 1), " else ", ") +
                    "with a complete environment repeated in each column, no dividing lines, frames or labels. Keep every body and garment wholly inside its own column. " +
                    "The camera, background and lighting are fixed; only the same person in the same outfit turns in place."
            } else {
                "生成一张横版的多视角试穿图，宽高比约 $ratio：画面从左到右分成 $n 个等宽的列，依次是$names，图1各列均为同一正面权威底图，须转成要求的不同视角；" +
                    "每列一个完整的全身人物，大小、位置和地面线与图1相同" + (if (posed) "（姿势按下面的动作要求，不沿用图1的站姿）" else "") +
                    "；每列重复同一个完整场景，不要分隔线、边框和标签，人物和衣物完整处于各自那一列内。" +
                    "相机、背景和光线固定，仅同一位模特穿同一套衣物原地转身。"
            }
            Together.SET -> if (english) {
                val each = views.mapIndexed { i, view -> "image ${i + 1} of the set is the ${viewName(view, true)} view, based on Image ${i + 1}" }.joinToString("; ")
                "Produce a set of $n separate portrait 3:4 full-body photos ($n individual images, not one combined image): $each. " +
                    "Each shows exactly one person. The camera, environment and lighting stay fixed; the same person in the same outfit turns in place."
            } else {
                val each = views.mapIndexed { i, view -> "第 ${i + 1} 张是${view.label}，以图${i + 1}为底图" }.joinToString("；")
                "生成一组共 $n 张独立的竖版 3:4 全身照（$n 张单独的图片，不要拼成一张）：$each。每张画面中只有一个人。" +
                    "这 $n 张相机、场景和光线固定，仅同一位模特穿同一套衣物原地转身。"
            }
        }
    }

    /**
     * 穿法：层次、外套和上衣下摆怎么穿、没有提供的部位保留模特原来的衣服。分别生成的各视角互相看不到，
     * 参考图没交代的地方会各画各的（v1.0.12 用户反馈：只选了外套，正面保留原来的 T 恤，侧面却换成了外套照片里那个人的蕾丝内搭），
     * 所以在每个视角写同样的、明确的穿法：外套默认敞开、上衣下摆默认放在外面；用户想要别的穿法写在补充要求里
     * （[followNote]：有补充要求时说明以它为准，补充要求在每个视角也是一样的）
     */
    fun stylingRule(slots: Set<TryOnSlot>, english: Boolean, followNote: Boolean = false): String {
        val kept = buildList {
            if (TryOnSlot.DRESS !in slots) {
                if (TryOnSlot.TOP !in slots) add(TryOnSlot.TOP)
                if (TryOnSlot.BOTTOM !in slots) add(TryOnSlot.BOTTOM)
            }
            if (TryOnSlot.SHOES !in slots) add(TryOnSlot.SHOES)
        }
        val innerIsOwn = TryOnSlot.OUTER in slots && TryOnSlot.TOP in kept
        val outer = TryOnSlot.OUTER in slots
        val hem = TryOnSlot.TOP in slots && TryOnSlot.DRESS !in slots
        return if (english) {
            buildString {
                append(
                    "Styling, identical in every view: layer multiple items from the inside out (for items marked with layers, layer 1 is next to the body " +
                        "and each following layer goes over it, with the inner layers still visible at the collar, hem or cuffs), and outerwear goes outermost.",
                )
                if (outer) append(" Keep the outerwear opening, buttons, ties and visible underlayers as shown in its reference and description.")
                if (hem) append(" Keep each top's hem length and tucked or untucked state as shown in its reference and description.")
                if (followNote && (outer || hem)) append(" If the additional requirements say how something is worn, follow them instead.")
                if (kept.isNotEmpty()) {
                    append(" Keep the model's own ${kept.joinToString(", ") { keptName(it, true) }} from the model base images unchanged")
                    if (innerIsOwn) append("; the top under the outerwear is the model's own top, not anything the person in a reference photo is wearing")
                    append(".")
                }
                append(" The hairstyle and where the hair falls (in front of or behind the shoulders) stay as in the model base images.")
            }
        } else {
            buildString {
                append("穿法（每个视角都完全一样）：多件衣物层叠穿着，同一位置标了层次的按由内到外的顺序穿（第 1 层贴身，后面的依次套在外面，外层不要完全遮住内层，领口、下摆或袖口能看出层次），外套在最外层")
                if (outer) append("；外套的开合、纽扣、系带与露出的内层遵循原图和逐件说明")
                if (hem) append("；上衣长度与下摆塞入或放出的穿法遵循原图和逐件说明")
                if (followNote && (outer || hem)) append("（补充要求里写了怎么穿的，以补充要求为准）")
                if (kept.isNotEmpty()) {
                    append("；保留模特底图中原来的${kept.joinToString("、") { keptName(it, false) }}不变")
                    if (innerIsOwn) append("，外套里面的内搭就是模特原来的上衣，不要换成参考图里那个人穿的衣服")
                }
                append("；发型和头发的位置（披在肩前还是背后）与模特底图一致。")
            }
        }
    }

    private fun keptName(slot: TryOnSlot, english: Boolean): String = when (slot) {
        TryOnSlot.TOP -> if (english) "top" else "上衣"
        TryOnSlot.BOTTOM -> if (english) "bottoms" else "下装"
        else -> if (english) "shoes" else "鞋子"
    }

    private fun gridBaseRole(views: List<TryOnView>, english: Boolean, posed: Boolean): String = if (english) {
        val names = views.joinToString(", ") { if (it == TryOnView.SIDE) "side (turned 90° to the right, facing the left of the image)" else viewName(it, true) }
        "the model base images: the same canonical FRONT-view model image repeated ${views.size} times; these are not pre-rotated views. Output views must be $names. " +
            "Keep this person's appearance and body" + if (posed) "" else " and the pose in each view"
    } else {
        val names = views.joinToString("、") { if (it == TryOnView.SIDE) "侧面（身体向右转 90 度、面朝画面左侧）" else it.label }
        "模特底图：同一正面模特底图重复 ${views.size} 列，各列共享身份、发型和原有穿着；输出必须转为$names；保持此人的外貌、身材" + if (posed) "" else "与各视角的姿势"
    }

    private fun setBaseRole(view: TryOnView, n: Int, english: Boolean, posed: Boolean): String = if (english) {
        val facing = if (view == TryOnView.SIDE) ", facing the left of the image" else ""
        "the canonical FRONT model reference for output $n (${viewName(view, true)} requested; turn the person to that viewpoint). Keep this person's appearance and body" + if (posed) "" else " and pose"
    } else {
        val facing = if (view == TryOnView.SIDE) "，面朝画面左侧" else ""
        "正面权威模特底图（第 $n 张输出需转为${view.label}），保持此人的外貌、身材" + if (posed) "" else "与姿势"
    }

    private fun skeletonSheetRole(views: List<TryOnView>, english: Boolean): String = if (english) {
        "pose skeletons (OpenPose style: coloured lines join the neck, shoulders, elbows, wrists, hips, knees and ankles, and small dots mark the nose, eyes and ears) " +
            "for the ${views.size} views side by side, from left to right: ${views.joinToString(", ") { viewName(it, true) }}. In the side skeleton the dimmer, thinner lines " +
            "are the arm and leg on the far side (the model's right side); the back skeleton has no face points. They only define the pose"
    } else {
        "动作骨骼图（OpenPose 风格：彩色线条连接颈、肩、肘、腕、髋、膝、踝等关节，小圆点标出鼻子、眼睛和耳朵的位置），${views.size} 个视角的骨骼并排，" +
            "从左到右依次是${views.joinToString("、") { it.label }}；侧面骨骼中颜色较暗、较细的线条是远离镜头一侧（人物右侧）的手臂和腿，背面骨骼没有画五官；只用来确定姿势"
    }

    /**
     * 一起生成时的动作要求：每个视角是同一个动作。动作说明按视角各写一句（[poseTextForView]）：
     * 只写一句的话，背面那一列会把“画面右侧的手”照字面画在画面右侧，与背面骨骼相反，等于换了一只手（实测）
     */
    private fun poseRuleTogether(together: Together, views: List<TryOnView>, pose: PoseHint?, poseIndex: Int?, english: Boolean): String {
        if (pose == null) {
            return if (english) "Use the canonical model pose rotated into each requested viewpoint, keeping the same body configuration and wardrobe baseline." else "同一正面基准的姿态与穿着转到要求的各视角，不把重复正面底图当成已有侧面或背面。"
        }
        if (pose.photo && poseIndex != null) {
            return views.joinToString(if (english) " " else "") { photoPoseRule(it, pose, poseIndex, english) }
        }
        val description = pose.description.trim()
        val sides = views.map { sideRule(it, hasSkeleton = poseIndex != null, english = english) }.filter { it.isNotEmpty() }.joinToString(if (english) " " else "")
        val perView = views.mapIndexed { i, view ->
            val where = when (together) {
                Together.GRID -> if (english) "${viewName(view, true).replaceFirstChar { it.uppercase() }} column" else "${view.label}那一列"
                Together.SET -> if (english) "image ${i + 1} of the set (${viewName(view, true)})" else "第 ${i + 1} 张（${view.label}）"
            }
            where + (if (english) ": " else "：") + poseTextForView(description, view, english)
        }.joinToString(if (english) "; " else "；", postfix = if (english) "." else "。")
        val descNote = when {
            description.isEmpty() -> ""
            english -> " The pose in each view, with \"left/right side of the image\" as seen in that view: $perView \"Left\" and \"right\" alone mean the model's own left and right."
            else -> "各视角的动作说明（“画面左侧/右侧”以该视角的画面为准）：${perView}只写“左、右”时指人物自身的左右。"
        }
        val rule = if (english) {
            if (poseIndex != null) {
                "Pose: in every view, the pose shown by that view's skeleton in Image $poseIndex, instead of the standing pose in the model base images; " +
                    "match the position and direction of the head, arms, hands and legs as closely as possible. " +
                    "The skeletons are only a guide: no skeleton lines, coloured dots or black background may appear in the image."
            } else {
                "Pose: the same pose with the same hand and leg in every view, instead of the standing pose in the model base images."
            }
        } else {
            if (poseIndex != null) {
                "动作改为图${poseIndex}中对应视角的骨骼所示的姿势，不要沿用模特底图中的站姿：头部、手臂、手和腿的位置与朝向尽量与骨骼一致。" +
                    "骨骼图只用来确定姿势，画面中不要出现骨骼线条、彩色圆点或黑色背景。"
            } else {
                "动作：每个视角都是同一个动作、同一只手和同一条腿，不要沿用模特底图中的站姿。"
            }
        }
        return rule + (if (english && sides.isNotEmpty()) " " else "") + sides + descNote
    }

    /**
     * 按视角改写动作说明。说明以正面视角写“画面左侧/右侧”（只写“右手”时图像模型常按观看者的左右理解，动作就会左右颠倒）：
     * 背面是转身 180 度，画面左右与正面相反；侧面人物面朝画面左侧，正面的画面左侧（人物右侧）是远离镜头的一侧，
     * 画面右侧（人物左侧）是靠近镜头的一侧
     */
    fun poseTextForView(text: String, view: TryOnView, english: Boolean): String = when (view) {
        TryOnView.FRONT -> text
        TryOnView.BACK -> if (english) {
            text.replace("left side of the image", SWAP).replace("right side of the image", "left side of the image").replace(SWAP, "right side of the image")
        } else {
            text.replace("画面左侧", SWAP).replace("画面右侧", "画面左侧").replace(SWAP, "画面右侧")
        }
        TryOnView.SIDE -> if (english) {
            text.replace(Regex("(the )?left side of the image"), "the far side (away from the camera)")
                .replace(Regex("(the )?right side of the image"), "the near side (towards the camera)")
        } else {
            text.replace("画面左侧", "远离镜头一侧").replace("画面右侧", "靠近镜头一侧")
        }
    }

    private const val SWAP = "\u0000"

    private fun identityRole(identity: Identity, english: Boolean): String = when (identity) {
        Identity.HEAD -> if (english) {
            "a head-and-shoulders close-up of the same model, where the face is larger and more detailed. Follow it for the face, facial features, " +
                "skin tone and face details; hair length, colour, parting and ponytail arrangement follow the canonical front BODY reference, not this crop. Ignore its framing"
        } else {
            "同一位模特的头肩特写，脸更大、细节更清楚：脸、五官和肤色以它为准；发长、发色、分缝与扎发遵循共同正面全身基准，不采用局部特写的不同发型，也不照搬构图"
        }
        Identity.FRONT -> if (english) {
            "the model's original front-view portrait. Follow it for the face, facial features, hairstyle and skin tone; ignore its clothing, pose and viewpoint"
        } else {
            "模特最初的正面形象，人物的脸、五官、发型和肤色以它为准；不要参考它的衣着、姿势和视角"
        }
    }

    private fun skeletonRole(skeletonView: TryOnView, english: Boolean): String = if (english) {
        val how = when (skeletonView) {
            TryOnView.FRONT -> "front view: the figure faces the camera, so its right side is on the left of the image"
            TryOnView.SIDE -> "side view: the body is turned 90° to the right and faces the left of the image; only the eye and ear facing the camera are drawn; " +
                "the dimmer, thinner lines are the arm and leg on the far side (the model's right side), partly hidden behind the body"
            TryOnView.BACK -> "back view: the figure has its back to the camera, so no face points are drawn and its left side is on the left of the image"
        }
        "pose skeleton (OpenPose style: coloured lines join the neck, shoulders, elbows, wrists, hips, knees and ankles, and small dots mark the nose, eyes and ears; $how). " +
            "It only defines the pose"
    } else {
        val how = when (skeletonView) {
            TryOnView.FRONT -> "正面视角：骨骼面向镜头，画面左侧是人物的右手边"
            TryOnView.SIDE -> "侧面视角：身体向右转 90 度、面朝画面左侧，只画出朝向镜头一侧的眼睛和耳朵；颜色较暗、较细的线条是远离镜头一侧（人物右侧）的手臂和腿，被身体挡住一部分"
            TryOnView.BACK -> "背面视角：人物背对镜头，没有画五官，画面左侧是人物的左手边"
        }
        "动作骨骼图（OpenPose 风格：彩色线条连接颈、肩、肘、腕、髋、膝、踝等关节，小圆点标出鼻子、眼睛和耳朵的位置；$how），只用来确定姿势"
    }

    /** 动作要求；未选择动作时保持模特底图的姿势、只更换衣物 */
    fun poseRule(view: TryOnView, pose: PoseHint?, poseIndex: Int?, english: Boolean): String {
        if (pose == null) return if (english) "Keep the pose of Image 1 and only change the clothes." else "姿势与图1保持一致，只更换衣物。"
        if (pose.photo && poseIndex != null) return photoPoseRule(view, pose, poseIndex, english)
        val description = poseTextForView(pose.description.trim(), view, english)
        val skeletonView = pose.imageView
        // 图像模型很容易把动作左右做反：说明里明确左右以画面位置还是以人物自身为准
        val sides = sideRule(view, hasSkeleton = poseIndex != null, english = english)
        val descNote = when {
            description.isEmpty() -> ""
            english -> " In the description, \"left/right side of the image\" is as seen in this view; \"left\" and \"right\" alone mean the model's own left and right."
            else -> "动作说明里的“画面左侧/右侧”以这个视角的画面为准，只写“左、右”时指人物自身的左右。"
        }
        val rule = if (english) {
            val desc = if (description.isNotEmpty()) " ($description)" else ""
            val v = viewName(view, true)
            val noLines = " The skeleton is only a guide: no skeleton lines, coloured dots or black background may appear in the photo, and it says nothing about the face or its lighting."
            when {
                poseIndex != null && skeletonView == view ->
                    "Pose: change the model's pose to the one shown by the skeleton in Image $poseIndex$desc. Match the position and direction of the head, arms, hands and legs as closely as possible, with the figure at a similar size and position.$noLines"
                poseIndex != null ->
                    "Pose: the pose shown by the front-view skeleton in Image $poseIndex$desc, seen from the $v view.$noLines"
                else -> "Pose: $description" + if (view != TryOnView.FRONT) ", seen from the $v view." else "."
            }
        } else {
            val desc = if (description.isNotEmpty()) "（$description）" else ""
            val noLines = "骨骼图只用来确定姿势，画面中不要出现骨骼线条、彩色圆点或黑色背景，也与脸部的样子和光线无关。"
            when {
                poseIndex != null && skeletonView == view ->
                    "动作改为图${poseIndex}骨骼所示的姿势$desc：头部、手臂、手和腿的位置与朝向尽量与骨骼一致，人物大小和位置与骨骼相近。$noLines"
                poseIndex != null ->
                    "动作参考图${poseIndex}骨骼（正面视角）所示的姿势$desc，按${view.label}视角呈现同一个姿势。$noLines"
                else -> "动作：$description" + if (view != TryOnView.FRONT) "，按${view.label}视角呈现。" else "。"
            }
        }
        return rule + (if (english && sides.isNotEmpty()) " " else "") + sides + descNote
    }

    private fun photoPoseRole(english: Boolean, guided: Boolean): String = (if (guided) {
        if (english) "Two-panel pose reference: LEFT is the source photo; RIGHT is its already-rotated BACK geometry guide (joint identities are unchanged). "
        else "双栏动作参考：左栏是动作原图，右栏是已经转身的背面几何骨骼（关节身份不变）。"
    } else "") + if (english) {
        "pose source photo. Use ONLY the body pose, hand gestures and perspective relationships. " +
            "This is NOT the model identity, clothing or background reference; those follow the model, garment and scene references."
    } else {
        "动作来源照片：只参考身体姿势、手指动作和透视关系；长相、发型、衣物和背景遵循模特、衣物与场景各自的参考。"
    }

    private fun photoPoseRule(view: TryOnView, pose: PoseHint, index: Int, english: Boolean): String {
        val note = poseTextForView(pose.description.trim(), view, english)
        return if (english) {
            "Pose for the ${viewName(view, true)} view: reproduce the pose in Image $index, " +
                "viewing that SAME body configuration from the requested angle. The source photo is the authority for pose; " +
                "preserve the torso lean, bend and relative height of EACH knee, leg separation, arm bends, wrist positions and finger gestures. " +
                "Preserve asymmetry and foreshortening; do not turn a lunge, raised knee or crouch into a symmetric seated or standing pose. " +
                "Extend only body parts outside the source frame naturally; do not invent a chair or other support absent from the source. " +
                "Keep the same anatomical hand and leg doing each movement across views. " +
                (when (view) {
                    TryOnView.FRONT -> (if (pose.backGuide) "Use the LEFT PHOTO panel for the front view; the RIGHT panel is only for the back view. " else "") + "A limb on the source photo's image-left stays image-left; source image-right stays image-right. "
                    TryOnView.SIDE -> (if (pose.backGuide) "Derive the side pose from the LEFT PHOTO panel. " else "") + "The model's LEFT side faces the camera and the face points image-left; the model's RIGHT arm and leg are on the FAR side. "
                    TryOnView.BACK -> if (pose.backGuide) "Match the RIGHT panel BACK geometry AS IS: it has ALREADY been turned 180 degrees. Do NOT mirror it again or swap the left/right joint identities. Use the LEFT photo only for hand gestures and body-relative occlusion. " else "Turn the WHOLE body 180 degrees, including arms and legs: the model's RIGHT hand/leg (image-left in the front source) must appear on IMAGE-RIGHT; the model's LEFT hand/leg appears on IMAGE-LEFT. "
                }) +
                "Respect occlusion: a hand held in front of the chest remains in front of the chest and can be hidden in the back view. " +
                "Never move a hand behind the back just to show its gesture; never swap the raised knee or supporting leg. " +
                "Use the model base for identity, hair and body proportions, the garment references for clothing, and the scene rule for the background. " +
                "Ignore the source person's identity, hair, outfit and scene. " +
                (if (view == TryOnView.FRONT) "Preserve the source pose's visible perspective and limb directions. " else "") +
                (if (note.isNotEmpty()) "User pose note: $note." else "")
        } else {
            "${view.label}动作：按图${index}的动作原图，从当前要求的角度呈现同一个身体姿势。原图是动作依据：" +
                "保持躯干倾斜、每条腿各自的屈膝程度与膝盖高低、双腿间距、手肘角度、手腕位置和手指动作。" +
                "保留不对称姿态与透视缩短，不要把弓步、抬膝或蹲姿改成对称坐姿或站姿。" +
                "仅自然补全原图画外的肢体，不凭空添加椅子或支撑物。" +
                (when (view) {
                    TryOnView.FRONT -> (if (pose.backGuide) "正面只参考左栏照片，右栏骨骼仅用于背面。" else "") + "正面保持原图的画面左右，不要镜像。"
                    TryOnView.SIDE -> (if (pose.backGuide) "侧面从左栏原照片理解动作。" else "") + "侧面由人物左侧朝镜头、脸朝画面左侧，人物右手和右腿在远侧。"
                    TryOnView.BACK -> if (pose.backGuide) "直接采用右栏背面几何，已转身180度，不能再次镜像或交换左右关节身份。左栏原图仅补充手指细节与身体前后的遮挡关系。" else "背面是整个身体连手脚一起转180度：正面画面左侧的右手/右腿在背面必须位于画面右侧，人物左手/左腿在画面左侧。"
                }) +
                "尊重遮挡：胸前的手转身后仍在胸前，可以被身体挡住，不能为了展示手势把手挪到背后；不能交换抬膝腿与支撑腿。" +
                "长相、发型和身材取模特底图，衣服取衣物参考图，背景遵循场景要求，不采用动作照片中人物的外貌、穿搭或场景。" +
                (if (view == TryOnView.FRONT) "保持原动作可见的透视关系和肢体朝向。" else "") +
                (if (note.isNotEmpty()) "用户动作说明：$note。" else "")
        }
    }

    /** 各视角的左右说明 */
    private fun sideRule(view: TryOnView, hasSkeleton: Boolean, english: Boolean): String = if (english) {
        when (view) {
            TryOnView.FRONT -> if (hasSkeleton) {
                "Left and right follow the positions in the image; do not mirror the pose: an arm or leg on the left side of the skeleton image " +
                    "must also be on the left side of the photo (that is the model's right side)."
            } else {
                ""
            }
            TryOnView.SIDE -> "The model faces the left of the image with their left side towards the camera. The arm and leg doing the movement must be " +
                "the same ones as in the front view (in the skeleton the far-side limbs are drawn dimmer); do not swap left and right."
            TryOnView.BACK -> "The back view is the front view turned around 180°, so left and right swap in the image: an arm or leg that is on the " +
                "left side of the image in the front view (the model's right side) appears on the right side of the image in the back view" +
                if (hasSkeleton) ", exactly as in the back-view skeleton." else "."
        }
    } else {
        when (view) {
            TryOnView.FRONT -> if (hasSkeleton) "左右以画面位置为准、不要镜像：骨骼在画面左侧的手臂和腿，生成后也在画面左侧（即人物的右侧）。" else ""
            TryOnView.SIDE -> "人物面朝画面左侧，身体左侧朝向镜头；做动作的是哪只手、哪条腿要与正面一致（骨骼中较暗的是远离镜头的人物右侧肢体），不要左右颠倒。"
            TryOnView.BACK -> "背面是正面转身 180 度后的样子，左右在画面中与正面相反：正面图中在画面左侧的手臂和腿（人物的右侧），在背面图中位于画面右侧" +
                if (hasSkeleton) "，与背面骨骼一致。" else "。"
        }
    }

    fun forModelCreate(profile: BodyProfile, note: String, english: Boolean): Map<String, String> = modelVars(profile, note, english)

    fun forModelCleanup(profile: BodyProfile, note: String, english: Boolean): Map<String, String> = modelVars(profile, note, english)

    private fun modelVars(profile: BodyProfile, note: String, english: Boolean): Map<String, String> = mapOf(
        LAYOUT to sheetLayout(english),
        PERSON to person(profile, english),
        BODY to body(profile, english),
        LIGHTING to LookPrompts.lighting(profile.look.style, english),
        LOOK to LookPrompts.look(profile.look, profile.gender, english),
        NOTE to noteLine(note, english),
    )

    /**
     * 设定图排版：应用按四个等宽的列切开（ModelSheet），列之间要留空白，不能有分隔线和文字。
     * 写明 2:1 的画面比例：有些接口不理会请求的尺寸、按提示词决定画面比例（CLIProxyAPI 转发的 ChatGPT 后端）
     */
    private fun sheetLayout(english: Boolean): String = if (english) {
        "Layout: one landscape reference sheet about twice as wide as it is tall (2:1), with four equal-width columns side by side, from left to right: " +
            "(1) a head-and-shoulders close-up facing the camera, the face large and detailed; (2) full body, front view; " +
            "(3) full body, side view, the body turned 90° to the right so the person faces the left of the image; (4) full body, back view. " +
            "It is the same person in the same outfit and lighting in all four. The three full-body figures are the same size at the same camera distance, " +
            "standing on the same floor line, each shown whole from head to feet with a small margin. Leave plain empty background between the columns " +
            "so that nothing overlaps; no dividing lines, frames, labels or text."
    } else {
        "排版：一张横版的模特设定图，宽约为高的两倍（2:1），从左到右并排四个等宽的列：(1) 面向镜头的头肩特写，脸部大而清晰；(2) 正面全身；" +
            "(3) 侧面全身，身体向右转 90 度、面朝画面左侧；(4) 背面全身。四个是同一个人、同一身衣服、同样的光线；" +
            "三个全身人物大小相同、镜头距离相同、脚踩在同一条地面线上，头顶到鞋底完整入画并留少量边距。列与列之间留出纯色的空白背景，" +
            "人物互不重叠；不要分隔线、边框、标签或文字。"
    }

    private fun viewName(view: TryOnView, english: Boolean) = if (english) {
        when (view) {
            TryOnView.FRONT -> "front"
            TryOnView.SIDE -> "side"
            TryOnView.BACK -> "back"
        }
    } else {
        view.label
    }

    private fun baseRole(view: TryOnView, baseView: TryOnView, english: Boolean, posed: Boolean): String = when {
        view == baseView && english -> "the model base image (${viewName(view, true)} view, full body). Keep this person's appearance and body" + if (posed) "" else " and pose"
        view == baseView -> "模特底图（${view.label}全身照），保持此人的外貌、身材" + if (posed) "" else "与姿势"
        english -> "the model base image: a front full-body photo of the model, for identity and body shape only"
        else -> "模特底图：模特的正面全身照，只用于确认人物外貌与身材"
    }

    private fun garmentLine(item: GarmentInfo, english: Boolean): String {
        val slot = if (english) slotName(item.slot) else item.slot.label
        val layer = when {
            item.layers <= 1 -> ""
            english -> " (layer ${item.layer} of ${item.layers}, inside to outside)"
            else -> "（第 ${item.layer} 层，共 ${item.layers} 层，由内到外）"
        }
        return slot + layer + (if (english) " — " else "——") + item.description
    }

    private fun slotName(slot: TryOnSlot): String = when (slot) {
        TryOnSlot.TOP -> "top"
        TryOnSlot.OUTER -> "outerwear"
        TryOnSlot.BOTTOM -> "bottoms"
        TryOnSlot.DRESS -> "dress"
        TryOnSlot.SHOES -> "shoes"
        TryOnSlot.HAT -> "hat"
        TryOnSlot.ACCESSORY -> "accessory"
        TryOnSlot.NONE -> "item"
    }

    /** [baseRef] 为该视角模特底图的称呼（图1、图2，或“图1中侧面那一列”） */
    private fun tryOnViewRule(view: TryOnView, baseView: TryOnView, english: Boolean, posed: Boolean, baseRef: String): String {
        val turned = view != baseView
        return if (english) {
            when (view) {
                TryOnView.FRONT -> "Front view: the model faces the camera and the visible front surfaces of the selected garments retain the reference overlap."
                TryOnView.SIDE -> when {
                    posed -> "Side view: the model's body is turned 90° to the right, facing the left of the image. "
                    turned -> "Side view: turn the model 90° to the right (facing the left of the image) into a standard profile stance. "
                    else -> "Side view: keep the profile stance of $baseRef. "
                } + "Show the side silhouette of the clothes, the sleeves and the side of the trousers or skirt."
                TryOnView.BACK -> when {
                    posed -> "Back view: the model's back faces the camera. "
                    turned -> "Back view: turn the model around so their back faces the camera. "
                    else -> "Back view: keep the back-facing stance of $baseRef. "
                } + "Show the back of the clothes; infer back details that the references do not show from the style (front prints, text and buttons usually do not appear on the back)."
            }
        } else {
            when (view) {
                TryOnView.FRONT -> "正面视角：模特面向镜头，保留原图各件衣物的重叠与可见部分。"
                TryOnView.SIDE -> when {
                    posed -> "侧面视角：模特身体向右转 90 度、面朝画面左侧，"
                    turned -> "侧面视角：把模特转为身体向右转 90 度（面朝画面左侧）的标准侧身站姿，"
                    else -> "侧面视角：保持${baseRef}中的侧身站姿，"
                } + "展示衣物的侧面轮廓、袖子以及裤腿或裙摆的侧面形态。"
                TryOnView.BACK -> when {
                    posed -> "背面视角：模特背对镜头，"
                    turned -> "背面视角：让模特转身背对镜头，"
                    else -> "背面视角：保持${baseRef}中背对镜头的站姿，"
                } + "展示衣物背面；参考图中看不到的背面细节请按该款式的常见做法合理推断（正面的印花、文字、纽扣一般不会出现在背面）。"
            }
        }
    }

    fun person(profile: BodyProfile, english: Boolean): String {
        val appearance = profile.appearance.trim()
        return if (english) {
            val gender = when (profile.gender) {
                BodyGender.FEMALE -> "female model"
                BodyGender.MALE -> "male model"
                BodyGender.NEUTRAL -> "model"
            }
            "$gender, " + appearance.ifEmpty { defaultAppearance(profile.gender, true) }
        } else {
            val gender = when (profile.gender) {
                BodyGender.FEMALE -> "女性模特"
                BodyGender.MALE -> "男性模特"
                BodyGender.NEUTRAL -> "模特"
            }
            "$gender，" + appearance.ifEmpty { defaultAppearance(profile.gender, false) }
        }
    }

    /** 未填写外貌时的默认描述；妆容由外观选项决定，这里不写 */
    fun defaultAppearance(gender: BodyGender, english: Boolean): String = when (gender) {
        BodyGender.FEMALE -> if (english) "an East Asian woman in her mid-20s with long black hair and soft features" else "25 岁左右的东亚女性，黑色长发，五官柔和"
        BodyGender.MALE -> if (english) "an East Asian man in his mid-20s with short black hair and clean features" else "25 岁左右的东亚男性，黑色短发，五官干净"
        BodyGender.NEUTRAL -> if (english) "an East Asian young adult in their mid-20s with short black hair and an androgynous look" else "25 岁左右的东亚青年，黑色短发，中性气质"
    }

    /** 身材描述：数字 + 按 BMI（中国成人标准）给出的体型词，图像模型对体型词比对数字更敏感 */
    fun body(profile: BodyProfile, english: Boolean): String {
        val bmi = profile.bmi
        val h = profile.heightCm.cm()
        val w = profile.weightKg.cm()
        return if (english) {
            val build = when {
                bmi < 18.5f -> "slim build"
                bmi < 24f -> "average, well-proportioned build"
                bmi < 28f -> "slightly heavy build"
                else -> "plus-size build"
            }
            "height ${h}cm, weight ${w}kg, bust/waist/hip ${profile.bustCm.cm()}/${profile.waistCm.cm()}/${profile.hipCm.cm()}cm, shoulder width ${profile.shoulderCm.cm()}cm, $build"
        } else {
            val build = when {
                bmi < 18.5f -> "体型偏瘦"
                bmi < 24f -> "体型匀称"
                bmi < 28f -> "体型微胖"
                else -> "体型丰满"
            }
            "身高 ${h}cm，体重 ${w}kg，胸围 ${profile.bustCm.cm()}cm、腰围 ${profile.waistCm.cm()}cm、臀围 ${profile.hipCm.cm()}cm，肩宽 ${profile.shoulderCm.cm()}cm，$build"
        }
    }

    private fun noteLine(note: String, english: Boolean): String {
        val n = note.trim()
        if (n.isEmpty()) return ""
        return if (english) "Additional requirements: $n" else "补充要求：$n"
    }

    private fun Float.cm(): String = if (this % 1f == 0f) toInt().toString() else String.format(Locale.ROOT, "%.1f", this)

    // ---------------------------------------------------------------- 模板

    /*
     * 光线（{{lighting}}）、妆容与表情（{{look}}）随模特外观变化，写法见 LookPrompts；放在提示词靠前的位置
     * （Seedream 等模型更看重前面的内容）。镜头写法两个任务共用，保证模特形象与试穿结果的画面一致。
     */
    private val ZH_CAMERA = LookPrompts.camera(english = false)
    private val EN_CAMERA = LookPrompts.camera(english = true)

    private val ZH_TRY_ON = """虚拟试穿：让模特换上参考图中的衣物。{{output}}

{{images}}

{{lighting}}
{{look}}

要求：
1. 保持模特的长相、五官、发型（包括头发的长短）、肤色和身材比例不变（必须是同一个人）；{{scene}}
2. {{pose_rule}}
3. {{wardrobe}}
衣物的款式、颜色（不随光线和画面风格偏色）、图案、文字、材质纹理、长度和版型要忠实于参考图，按真实尺码自然穿在身上，褶皱与明暗随身体姿态自然变化；
4. 参考图中如果有人物、衣架、背景或其他物品，只提取清单标注的各件衣物本身；参考图里的人身上穿的其他衣服、鞋子和配饰（例如外套照片里的内搭、裙子、裤子）不要穿到模特身上；
5. {{styling}}
6. {{view_rule}}
7. 人物从头顶到鞋底完整入画，${ZH_CAMERA}；不要添加文字、水印或边框。
{{note}}"""

    private val EN_TRY_ON = """Virtual try-on: dress the model in the clothing from the reference images. {{output}}

{{images}}

{{lighting}}
{{look}}

Requirements:
1. Keep the model's face, facial features, hairstyle and hair length, skin tone and body proportions (it must clearly be the same person), {{scene}}
2. {{pose_rule}}
3. {{wardrobe}}
Reproduce each garment faithfully: style, colour (with no colour cast from the lighting or photo style), pattern, printed text, fabric texture, length and fit. It must be worn naturally at a realistic size, with folds and soft shading that follow the body.
4. If a reference image contains a person, hanger, background or other objects, take every selected labelled garment; do not put anything else the person in the reference is wearing (e.g. the top, skirt or trousers under a jacket, shoes, accessories) on the model.
5. {{styling}}
6. {{view_rule}}
7. Show each person whole from head to feet, ${EN_CAMERA}. No text, watermark or border.
{{note}}"""

    private val ZH_MODEL_CREATE = """生成一张用于虚拟试衣的模特设定图。

{{layout}}

模特：{{person}}
身材：{{body}}
{{lighting}}
{{look}}

要求：
1. 全身视角自然站立，身体挺直，双臂自然下垂并与身体略微分开，双脚与肩同宽；侧面是标准的侧身站姿，背面看不到脸；
2. 穿简洁贴身的浅灰色短袖T恤、黑色修身长裤和白色低帮运动鞋，不戴帽子、围巾、包等配饰，方便之后换装；
3. 整张图是同一块纯浅灰色无缝背景，画面中没有其他人物和物品，不要文字和水印；
4. ${ZH_CAMERA}。
{{note}}"""

    private val EN_MODEL_CREATE = """Create a model reference sheet for virtual try-on.

{{layout}}

Model: {{person}}
Body: {{body}}
{{lighting}}
{{look}}

Requirements:
1. In the full-body views the model stands naturally upright, arms hanging slightly away from the body, feet shoulder-width apart; the side view is a standard profile stance and the back view shows no face.
2. Outfit: a plain fitted light-grey short-sleeve T-shirt, slim black trousers and white low-top sneakers; no hat, scarf, bag or other accessories, so the clothes can be swapped later.
3. One continuous plain seamless light-grey background across the whole image; no other people or objects; no text or watermark.
4. Style: ${EN_CAMERA}.
{{note}}"""

    private val ZH_MODEL_CLEANUP = """把图1中的人物做成一张用于虚拟试衣的模特设定图。

{{layout}}

模特：{{person}}
参考身材（以照片中人物的实际身材为准）：{{body}}
{{lighting}}
{{look}}

要求：
1. 保持人物的长相、五官、发型、肤色和身材比例不变，必须是同一个人；
2. 全身视角自然站立，身体挺直，双臂自然下垂并与身体略微分开，双脚与肩同宽；侧面是标准的侧身站姿，背面看不到脸；
3. 衣着换成简洁贴身的浅灰色短袖T恤、黑色修身长裤和白色低帮运动鞋，去掉帽子、包、围巾等配饰；
4. 背景换成整张图同一块纯浅灰色无缝背景，按上面的光线要求重新打光（去掉原照片的逆光和偏色），去掉其他人物、物品和文字；
5. 如果原图只拍到半身或身体被遮挡，按人物的身材比例合理补全为完整全身；
6. ${ZH_CAMERA}。
{{note}}"""

    private val EN_MODEL_CLEANUP = """Turn the person in Image 1 into a model reference sheet for virtual try-on.

{{layout}}

Model: {{person}}
Reference body (the person's actual figure in the photo takes priority): {{body}}
{{lighting}}
{{look}}

Requirements:
1. Keep the person's face, facial features, hairstyle, skin tone and body proportions; it must clearly be the same person.
2. In the full-body views the person stands naturally upright, arms hanging slightly away from the body, feet shoulder-width apart; the side view is a standard profile stance and the back view shows no face.
3. Change the outfit to a plain fitted light-grey short-sleeve T-shirt, slim black trousers and white low-top sneakers; remove hats, bags, scarves and other accessories.
4. Replace the background with one continuous plain seamless light-grey backdrop and relight the person with the lighting above (removing backlight and colour casts from the original photo); remove other people, objects and text.
5. If the original shows only part of the body or it is occluded, complete the full body plausibly according to the person's proportions.
6. Style: ${EN_CAMERA}.
{{note}}"""
}
