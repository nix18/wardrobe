package io.github.nix18.wardrobe.core.ai.prompt

import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.core.model.PromptTemplate
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import java.util.Locale

/**
 * 图像生成任务（AI 试穿、生成模特、脸部修复）的内置提示词与变量。
 *
 * 图像模型没有 system 角色，模板只使用 user 段；用户若填写了 system，会拼接在前面一起发送。
 * GPT / Gemini / 开源模型（FLUX 等）用英文，国产模型（Seedream、通义千问图像、万相）用中文。
 * 参考图按发送顺序称为“图1、图2…”（英文为 Image 1、Image 2…），与各家多图编辑模型的文档写法一致。
 */
object ImagePrompts {

    const val VIEW = "view"
    const val VIEW_RULE = "view_rule"
    const val POSE_RULE = "pose_rule"
    const val IMAGES = "images"
    const val PERSON = "person"
    const val BODY = "body"
    const val NOTE = "note"

    val documentation: Map<AiTask, List<Pair<String, String>>> = mapOf(
        AiTask.TRY_ON to listOf(
            VIEW to "要生成的视角（正面/侧面/背面）",
            VIEW_RULE to "该视角的具体要求",
            POSE_RULE to "动作要求（未选择动作时为“姿势与图1保持一致，只更换衣物”）",
            IMAGES to "参考图清单（图1 为模特，选择了动作时图2 为动作骨骼，其后为衣物，最后可能有正面效果与模特最初的形象）",
            NOTE to "用户补充要求（可能为空）",
        ),
        AiTask.MODEL_CREATE to listOf(
            PERSON to "模特性别与外貌描述",
            BODY to "身高体重三围等身材描述",
            NOTE to "用户补充要求（可能为空）",
        ),
        AiTask.MODEL_CLEANUP to listOf(
            PERSON to "模特性别与外貌描述",
            BODY to "身材描述（仅供参考）",
            NOTE to "用户补充要求（可能为空）",
        ),
        AiTask.MODEL_VIEWS to listOf(
            VIEW to "要生成的视角（侧面/背面）",
            VIEW_RULE to "该视角的姿势要求",
            NOTE to "用户补充要求（可能为空）",
        ),
        AiTask.FACE_FIX to listOf(
            VIEW to "头部特写的视角（正面/侧面）",
            VIEW_RULE to "该视角下脸的角度要求",
        ),
    )

    fun isEnglish(family: ModelFamily): Boolean =
        family == ModelFamily.GPT || family == ModelFamily.GEMINI || family == ModelFamily.CLAUDE || family == ModelFamily.OPEN_SOURCE

    fun template(family: ModelFamily, task: AiTask): PromptTemplate {
        val en = isEnglish(family)
        val user = when (task) {
            AiTask.TRY_ON -> if (en) EN_TRY_ON else ZH_TRY_ON
            AiTask.MODEL_CREATE -> if (en) EN_MODEL_CREATE else ZH_MODEL_CREATE
            AiTask.MODEL_CLEANUP -> if (en) EN_MODEL_CLEANUP else ZH_MODEL_CLEANUP
            AiTask.MODEL_VIEWS -> if (en) EN_MODEL_VIEWS else ZH_MODEL_VIEWS
            AiTask.FACE_FIX -> if (en) EN_FACE_FIX else ZH_FACE_FIX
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
    class GarmentImage(val items: List<GarmentInfo>)

    /**
     * 一件衣物：[slot] 为位置，[description] 为描述。同一位置叠穿多件时，[layer] 为由内到外的层次（1 起），
     * [layers] 为该位置的总件数；只有一件时不标层次。
     */
    class GarmentInfo(val slot: TryOnSlot, val description: String, val layer: Int = 1, val layers: Int = 1)

    /**
     * 试穿动作。[imageView] 非空时动作骨骼图紧跟在图1之后发送，值为骨骼所画的视角
     * （正面骨骼，或由带深度的骨骼推算出的侧面/背面骨骼）；参考图数量不够时只用文字说明 [description]。
     */
    class PoseHint(val imageView: TryOnView?, val description: String) {
        val hasImage: Boolean get() = imageView != null
    }

    /**
     * @param baseView 图1（模特底图）实际的视角；与 [view] 不同时（模特缺少该视角的底图）要求模型自行转身
     * @param hasReference 衣物之后是否附带已生成的正面试穿效果
     * @param pose 选择的动作；null 表示保持模特底图的姿势（默认）
     * @param baseIsResult 图1 是已经穿好衣物、摆好动作的正面试穿结果（选择了动作时生成侧面、背面用）：
     *   以它为准转换视角，而不是在模特的侧面/背面站姿底图上换装——否则编辑模型会沿用底图的站姿
     * @param referenceHeadless 正面效果已裁掉头部：只用来保持衣物细节，脸不再从上一轮的生成结果传下去
     * @param hasIdentity 最后附带模特最初的正面形象，人物的脸、发型、肤色以它为准（图1 是生成结果或由正面生成的侧面形象时用）
     */
    fun forTryOn(
        view: TryOnView,
        baseView: TryOnView,
        garments: List<GarmentImage>,
        hasReference: Boolean,
        note: String,
        english: Boolean,
        pose: PoseHint? = null,
        baseIsResult: Boolean = false,
        referenceHeadless: Boolean = false,
        hasIdentity: Boolean = false,
    ): Map<String, String> {
        val lines = mutableListOf<String>()
        val label = if (english) "Image" else "图"
        val sep = if (english) ": " else "："
        lines += label + (if (english) " 1" else "1") + sep + if (baseIsResult) {
            resultRole(view, english)
        } else {
            baseRole(view, baseView, english, posed = pose != null)
        }
        var index = 2
        val poseIndex = if (pose?.imageView != null) index++ else null
        if (poseIndex != null) {
            lines += label + (if (english) " $poseIndex" else "$poseIndex") + sep + skeletonRole(pose!!.imageView!!, english)
        }
        garments.forEach { image ->
            val n = if (english) " $index" else "$index"
            lines += if (image.items.size == 1) {
                label + n + sep + garmentLine(image.items.single(), english)
            } else {
                val intro = if (english) "a collage of ${image.items.size} items, left to right, top to bottom" else "拼图，共 ${image.items.size} 件，按从左到右、从上到下的顺序"
                label + n + sep + intro + "\n" + image.items.mapIndexed { i, item -> "   ${i + 1}. " + garmentLine(item, english) }.joinToString("\n")
            }
            index++
        }
        val referenceIndex = if (hasReference) index else null
        if (referenceIndex != null) {
            val n = if (english) " $referenceIndex" else "$referenceIndex"
            lines += label + n + sep + if (english) {
                "the same model already wearing these items, front view" + (if (referenceHeadless) " (cropped below the head)" else "") +
                    ". Use it only to keep the garment details" + (if (pose != null) " and the pose" else "") + " consistent; do not copy its viewpoint"
            } else {
                "同一模特穿着这些衣物的正面效果" + (if (referenceHeadless) "（已裁掉头部）" else "") +
                    "，只用于保持衣物细节" + (if (pose != null) "与动作" else "") + "一致，不要照搬它的视角"
            }
            index++
        }
        if (hasIdentity) {
            val n = if (english) " $index" else "$index"
            lines += label + n + sep + if (english) {
                "the model's original front-view portrait. Follow it for the face, facial features, hairstyle and skin tone; ignore its clothing, pose and viewpoint"
            } else {
                "模特最初的正面形象，人物的脸、五官、发型和肤色以它为准；不要参考它的衣着、姿势和视角"
            }
        }
        return mapOf(
            VIEW to viewName(view, english),
            VIEW_RULE to tryOnViewRule(view, baseView, english, posed = pose != null),
            POSE_RULE to poseRule(view, pose, poseIndex, referenceIndex, english, baseIsResult),
            IMAGES to lines.joinToString("\n"),
            NOTE to noteLine(note, english),
        )
    }

    private fun resultRole(view: TryOnView, english: Boolean): String = if (english) {
        "the same model already wearing these items in the requested pose, front view. Identity, body, clothing and pose all come from this image; " +
            "only the viewpoint changes to the ${viewName(view, true)} view"
    } else {
        "同一模特已经穿好这些衣物、摆好动作的正面效果：人物外貌、身材、衣物和动作都以它为准，只把视角转到${view.label}"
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

    /** 动作要求；未选择动作时保持模特底图的姿势、只更换衣物（与之前的默认行为一致） */
    fun poseRule(
        view: TryOnView,
        pose: PoseHint?,
        poseIndex: Int?,
        referenceIndex: Int?,
        english: Boolean,
        baseIsResult: Boolean = false,
    ): String {
        if (pose == null) return if (english) "Keep the pose of Image 1 and only change the clothes." else "姿势与图1保持一致，只更换衣物。"
        val description = pose.description.trim()
        val skeletonView = pose.imageView
        // 图像模型很容易把动作左右做反：说明里明确左右以画面位置还是以人物自身为准
        val sides = sideRule(view, hasSkeleton = poseIndex != null, english = english)
        val descNote = when {
            description.isEmpty() -> ""
            english -> " \"Left\" and \"right\" in the description mean the model's own left and right."
            else -> "动作说明里的“左、右”指人物自身的左右。"
        }
        val rule = if (english) {
            val desc = if (description.isNotEmpty()) " ($description)" else ""
            val v = viewName(view, true)
            val noLines = " The skeleton is only a guide: no skeleton lines, coloured dots or black background may appear in the photo, and it says nothing about the face or its lighting."
            when {
                baseIsResult && poseIndex != null ->
                    "Pose: exactly the same pose as in Image 1$desc. Seen from the $v view it looks like the skeleton in Image $poseIndex: " +
                        "the torso, arms, hands, legs and feet must match the skeleton, not a neutral standing pose.$noLines"
                baseIsResult ->
                    "Pose: exactly the same pose as in Image 1$desc, only seen from the $v view. Keep where the arms, hands, legs and head are relative to the body; do not change it into a neutral standing pose."
                view != TryOnView.FRONT && referenceIndex != null ->
                    "Pose: the same pose as the model in Image $referenceIndex$desc, shown from the $v view."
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
                baseIsResult && poseIndex != null ->
                    "动作与图1完全相同$desc；转到${view.label}视角后的样子如图${poseIndex}骨骼所示：躯干、手臂、手、腿和脚的位置必须与骨骼一致，不要变回普通站姿。$noLines"
                baseIsResult ->
                    "动作与图1完全相同$desc，只是视角转到${view.label}：手臂、手、腿和头部相对身体的位置保持不变，不要变回普通站姿。"
                view != TryOnView.FRONT && referenceIndex != null ->
                    "动作与图${referenceIndex}（正面效果）中模特的姿势一致$desc，按${view.label}视角呈现同一个姿势。"
                poseIndex != null && skeletonView == view ->
                    "动作改为图${poseIndex}骨骼所示的姿势$desc：头部、手臂、手和腿的位置与朝向尽量与骨骼一致，人物大小和位置与骨骼相近。$noLines"
                poseIndex != null ->
                    "动作参考图${poseIndex}骨骼（正面视角）所示的姿势$desc，按${view.label}视角呈现同一个姿势。$noLines"
                else -> "动作：$description" + if (view != TryOnView.FRONT) "，按${view.label}视角呈现。" else "。"
            }
        }
        return rule + (if (english && sides.isNotEmpty()) " " else "") + sides + descNote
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

    fun forModelCreate(profile: BodyProfile, note: String, english: Boolean): Map<String, String> = mapOf(
        PERSON to person(profile, english),
        BODY to body(profile, english),
        NOTE to noteLine(note, english),
    )

    fun forModelCleanup(profile: BodyProfile, note: String, english: Boolean): Map<String, String> = mapOf(
        PERSON to person(profile, english),
        BODY to body(profile, english),
        NOTE to noteLine(note, english),
    )

    fun forModelView(view: TryOnView, note: String, english: Boolean): Map<String, String> = mapOf(
        VIEW to viewName(view, english),
        VIEW_RULE to modelViewRule(view, english),
        NOTE to noteLine(note, english),
    )

    /** 脸部修复：[view] 为头部特写的视角（只修复看得到脸的正面、侧面） */
    fun forFaceFix(view: TryOnView, english: Boolean): Map<String, String> = mapOf(
        VIEW to viewName(view, english),
        VIEW_RULE to faceViewRule(view, english),
    )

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
        view == baseView && english -> "the model (${viewName(view, true)} view, full body). Keep this person's appearance and body" + if (posed) "" else " and pose"
        view == baseView -> "模特（${view.label}全身照），保持此人的外貌、身材" + if (posed) "" else "与姿势"
        english -> "front full-body photo of the model, for identity and body shape only"
        else -> "模特的正面全身照，只用于确认人物外貌与身材"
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

    private fun tryOnViewRule(view: TryOnView, baseView: TryOnView, english: Boolean, posed: Boolean): String {
        val turned = view != baseView
        return if (english) {
            when (view) {
                TryOnView.FRONT -> "Front view: the model faces the camera and the front of every garment is fully visible."
                TryOnView.SIDE -> when {
                    posed -> "Side view: the model's body is turned 90° to the right, facing the left of the image. "
                    turned -> "Side view: turn the model 90° to the right (facing the left of the image) into a standard profile stance. "
                    else -> "Side view: keep the profile stance of Image 1. "
                } + "Show the side silhouette of the clothes, the sleeves and the side of the trousers or skirt."
                TryOnView.BACK -> when {
                    posed -> "Back view: the model's back faces the camera. "
                    turned -> "Back view: turn the model around so their back faces the camera. "
                    else -> "Back view: keep the back-facing stance of Image 1. "
                } + "Show the back of the clothes; infer back details that the references do not show from the style (front prints, text and buttons usually do not appear on the back)."
            }
        } else {
            when (view) {
                TryOnView.FRONT -> "正面视角：模特面向镜头，完整展示每件衣物的正面。"
                TryOnView.SIDE -> when {
                    posed -> "侧面视角：模特身体向右转 90 度、面朝画面左侧，"
                    turned -> "侧面视角：把模特转为身体向右转 90 度（面朝画面左侧）的标准侧身站姿，"
                    else -> "侧面视角：保持图1中的侧身站姿，"
                } + "展示衣物的侧面轮廓、袖子以及裤腿或裙摆的侧面形态。"
                TryOnView.BACK -> when {
                    posed -> "背面视角：模特背对镜头，"
                    turned -> "背面视角：让模特转身背对镜头，"
                    else -> "背面视角：保持图1中背对镜头的站姿，"
                } + "展示衣物背面；参考图中看不到的背面细节请按该款式的常见做法合理推断（正面的印花、文字、纽扣一般不会出现在背面）。"
            }
        }
    }

    private fun modelViewRule(view: TryOnView, english: Boolean): String = if (english) {
        when (view) {
            TryOnView.FRONT -> "Front view: the person faces the camera, standing naturally."
            TryOnView.SIDE -> "Side view: the whole body turned 90° to the right in a standard profile stance, arms hanging naturally."
            TryOnView.BACK -> "Back view: the person stands with their back to the camera (face not visible), arms hanging naturally slightly away from the body."
        }
    } else {
        when (view) {
            TryOnView.FRONT -> "正面视角：人物面向镜头自然站立。"
            TryOnView.SIDE -> "侧面视角：人物整个身体向右转 90 度，呈标准侧身站姿，双臂自然下垂。"
            TryOnView.BACK -> "背面视角：人物转身背对镜头站立，看不到脸部，双臂自然下垂并与身体略微分开。"
        }
    }

    private fun faceViewRule(view: TryOnView, english: Boolean): String = if (english) {
        when (view) {
            TryOnView.SIDE -> "The person in Image 1 is in profile, facing the left of the image: keep this profile angle and outline and draw the face from Image 2 as seen from this angle; do not turn it into a front view."
            else -> "The person in Image 1 faces the camera: keep this front-facing angle."
        }
    } else {
        when (view) {
            TryOnView.SIDE -> "图1中人物是侧脸、面朝画面左侧：保持侧脸的角度和轮廓，按这个角度画出图2中的这张脸，不要转成正脸。"
            else -> "图1中人物面向镜头：保持正脸的角度。"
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

    fun defaultAppearance(gender: BodyGender, english: Boolean): String = when (gender) {
        BodyGender.FEMALE -> if (english) "an East Asian woman in her mid-20s with long black hair, soft features and natural makeup" else "25 岁左右的东亚女性，黑色长发，五官柔和，自然淡妆"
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
     * 光线：图像模型容易把“摄影棚”“写实、细节清晰”理解成反差强烈的硬光，脸部阴影过重、显得怪异。
     * 这里具体写出光源（大面积柔光箱 + 补光，类似阴天的自然光），并放在提示词靠前的位置（Seedream 等模型更看重前面的内容）。
     * 只做正面描述：图像模型不擅长理解否定，“眼窝、鼻翼、下巴下方不要有阴影”反而会让这些部位出现斜向的阴影纹理，
     * “真实的皮肤质感”会让模型在脸上画出细碎的网格状纹理，因此都不写。四个图像任务共用同一段，保证模特形象与试穿结果一致。
     * 光源与脸同高：从上方照射时鼻子、嘴角和下颌下方背光，多轮生成后下半张脸会越来越暗、偏黄发灰；
     * 同样只正面要求“整张脸直到脖子是同一种肤色”，不点名要避免的部位。
     */
    private const val ZH_LIGHT = "光线：柔和均匀的漫射光，像明亮阴天的自然光，或大面积柔光箱在正前方与脸同高处照射并有补光；" +
        "整张脸受光均匀、明亮干净，整张脸直到脖子都是同一种均匀自然的肤色，明暗过渡平缓自然，肤色自然通透，眼睛有自然的眼神光；" +
        "画面整体低反差，不要电影感或戏剧化的光影。"

    private const val EN_LIGHT = "Lighting: soft, even, diffused light, like bright overcast daylight or a large softbox directly in front at face height with fill light. " +
        "The whole face is evenly and brightly lit and clean, and the whole face, down to the neck, has one even, natural skin tone, " +
        "with smooth, gradual tonal transitions and natural catchlights in the eyes. " +
        "Low overall contrast; no cinematic or dramatic lighting."

    /** 画面风格：电商服装模特照，皮肤干净细腻（不写“皮肤质感”“不要磨皮”，以免模型在脸上加细碎纹理） */
    private const val ZH_STYLE = "写实的电商服装模特照片风格，画质清晰自然，皮肤干净细腻、平滑自然"
    private const val EN_STYLE = "a photorealistic e-commerce fashion catalogue photo with clear, natural detail and clean, smooth, natural-looking skin"

    private val ZH_TRY_ON = """虚拟试穿：让图1中的模特换上参考图中的衣物，生成一张{{view}}全身照。

{{images}}

${ZH_LIGHT}无论图1和衣物参考图的光线如何，都按这个光线呈现，脸部保持明亮、干净、均匀。

要求：
1. 保持模特的五官特征、发型、肤色和身材比例不变（必须是同一个人），背景与画面构图和图1一致；
2. {{pose_rule}}
3. 衣物的款式、颜色、图案、文字、材质纹理、长度和版型要忠实于参考图，按真实尺码自然穿在身上，褶皱与明暗随身体姿态自然变化；
4. 参考图中如果有人物、衣架、背景或其他物品，只提取衣物本身；
5. 多件衣物层叠穿着：同一位置标了层次的按由内到外的顺序穿（第 1 层贴身，后面的依次套在外面，外层不要完全遮住内层，领口、下摆或袖口能看出层次），外套在最外层；参考图中没有提供的部位（如未提供下装或鞋子）保留模特原有的衣着；
6. {{view_rule}}
7. 头顶到鞋底完整入画，竖版 3:4 构图，${ZH_STYLE}；不要添加文字、水印或边框，不要拼图，画面中只有一个人。
{{note}}"""

    private val EN_TRY_ON = """Virtual try-on: dress the model from Image 1 in the clothing from the reference images and produce one full-body {{view}} photo.

{{images}}

${EN_LIGHT} Whatever the lighting in Image 1 or the garment references, render it with this lighting and keep the face bright, clean and even.

Requirements:
1. Keep the model's facial features, hairstyle, skin tone and body proportions (it must clearly be the same person), and keep the background and framing of Image 1.
2. {{pose_rule}}
3. Reproduce each garment faithfully: style, colour, pattern, printed text, fabric texture, length and fit. It must be worn naturally at a realistic size, with folds and soft shading that follow the body.
4. If a reference image contains a person, hanger, background or other objects, take only the garment itself.
5. Layer multiple items: items marked with layers are worn from the inside out (layer 1 next to the body, each following layer over it, with the inner layers still visible at the collar, hem or cuffs), and outerwear goes outermost. Keep the model's original clothing for anything not provided (e.g. bottoms or shoes).
6. {{view_rule}}
7. Show the whole body from head to feet, portrait 3:4, ${EN_STYLE}. No text, watermark, border or collage; exactly one person in the image.
{{note}}"""

    private val ZH_MODEL_CREATE = """生成一张用于虚拟试衣的模特全身照（正面）。

模特：{{person}}
身材：{{body}}
${ZH_LIGHT}

要求：
1. 模特面向镜头自然站立，身体挺直，双臂自然下垂并与身体略微分开，双脚与肩同宽，表情自然放松；
2. 穿简洁贴身的浅灰色短袖T恤、黑色修身长裤和白色低帮运动鞋，不戴帽子、围巾、包等配饰，方便之后换装；
3. 纯浅灰色无缝背景，画面中没有其他人物和物品；
4. 头顶到鞋底完整入画并留有少量边距，人物居中，竖版 3:4 构图，${ZH_STYLE}，不要文字和水印。
{{note}}"""

    private val EN_MODEL_CREATE = """Create a full-body front-view photo of a model for virtual try-on.

Model: {{person}}
Body: {{body}}
${EN_LIGHT}

Requirements:
1. The model faces the camera and stands naturally upright, arms hanging slightly away from the body, feet shoulder-width apart, relaxed natural expression.
2. Outfit: a plain fitted light-grey short-sleeve T-shirt, slim black trousers and white low-top sneakers; no hat, scarf, bag or other accessories, so the clothes can be swapped later.
3. Plain seamless light-grey background; no other people or objects.
4. Whole body from head to feet with a small margin, centred, portrait 3:4, ${EN_STYLE}, no text or watermark.
{{note}}"""

    private val ZH_MODEL_CLEANUP = """把图1中的人物处理成一张用于虚拟试衣的干净全身照（正面）。

模特：{{person}}
参考身材（以照片中人物的实际身材为准）：{{body}}
${ZH_LIGHT}

要求：
1. 保持人物的五官特征、发型、肤色和身材比例不变，必须是同一个人；
2. 改为面向镜头自然站立，身体挺直，双臂自然下垂并与身体略微分开，双脚与肩同宽；
3. 衣着换成简洁贴身的浅灰色短袖T恤、黑色修身长裤和白色低帮运动鞋，去掉帽子、包、围巾等配饰；
4. 背景换成纯浅灰色无缝背景，按上面的光线要求重新打光（去掉原照片的逆光和偏色），去掉其他人物、物品和文字；
5. 如果原图只拍到半身或身体被遮挡，按人物的身材比例合理补全为完整全身；
6. 头顶到鞋底完整入画并留有少量边距，人物居中，竖版 3:4 构图，${ZH_STYLE}。
{{note}}"""

    private val EN_MODEL_CLEANUP = """Turn the person in Image 1 into a clean full-body front-view photo for virtual try-on.

Model: {{person}}
Reference body (the person's actual figure in the photo takes priority): {{body}}
${EN_LIGHT}

Requirements:
1. Keep the person's facial features, hairstyle, skin tone and body proportions; it must clearly be the same person.
2. Standing naturally upright facing the camera, arms hanging slightly away from the body, feet shoulder-width apart.
3. Change the outfit to a plain fitted light-grey short-sleeve T-shirt, slim black trousers and white low-top sneakers; remove hats, bags, scarves and other accessories.
4. Replace the background with a plain seamless light-grey backdrop and relight the person with the lighting above (removing backlight and colour casts from the original photo); remove other people, objects and text.
5. If the original shows only part of the body or it is occluded, complete the full body plausibly according to the person's proportions.
6. Whole body from head to feet with a small margin, centred, portrait 3:4, ${EN_STYLE}.
{{note}}"""

    private val ZH_MODEL_VIEWS = """图1是一位模特的正面全身照。请生成同一位模特的{{view}}全身照。
${ZH_LIGHT}

要求：
1. 人物身份、发型、肤色、身材比例和衣着（款式、颜色、细节）与图1完全一致；
2. {{view_rule}}
3. 背景、画面比例、人物大小和镜头距离与图1一致，头顶到鞋底完整入画；
4. ${ZH_STYLE}，画面中只有一个人，不要拼图、文字或水印。
{{note}}"""

    private val EN_MODEL_VIEWS = """Image 1 is a full-body front-view photo of a model. Generate a full-body {{view}}-view photo of the same model.
${EN_LIGHT}

Requirements:
1. Same identity, hairstyle, skin tone, body proportions and clothing (style, colours, details) as Image 1.
2. {{view_rule}}
3. Same background, aspect ratio, figure size and camera distance as Image 1; whole body from head to feet.
4. ${EN_STYLE}; exactly one person, no collage, text or watermark.
{{note}}"""

    /*
     * 脸部修复：模型只看到放大的头部特写，脸的细节更好；结果由应用对齐后只把脸部贴回原图，
     * 所以要求构图与图1完全一致。与其他任务一样只做正面描述，不点名要去掉的伪影（模型会反而画出来）。
     */
    private val ZH_FACE_FIX = """脸部修复：图1是从一张全身照中裁出的头部特写（{{view}}），图2是同一位模特最初的形象。请只重新绘制图1中人物的脸，输出一张与图1构图完全相同的正方形图片。

{{view_rule}}
${ZH_LIGHT}

要求：
1. 脸型、五官、眉眼、唇形和肤色与图2一致，必须是同一个人；表情与图1一致；
2. 写实照片，画质清晰自然，皮肤干净细腻、平滑自然，整张脸的肤色均匀一致、与图1的脖子自然衔接，脸部明暗过渡平缓；
3. 头部的位置、大小、朝向和角度，以及发型、头发轮廓、耳朵、脖子、衣领和背景都与图1完全一致，不要移动、缩放或裁切画面；
4. 只从图2中参考这张脸，不要照搬图2的发型、衣着、角度和背景；
5. 画面中只有这一个人，不要文字、水印或边框。"""

    private val EN_FACE_FIX = """Face repair: Image 1 is a close-up of the head cropped from a full-body photo ({{view}} view), and Image 2 is the original portrait of the same model. Redraw only the face in Image 1 and output one square image with exactly the same framing as Image 1.

{{view_rule}}
${EN_LIGHT}

Requirements:
1. Face shape, facial features, eyes, brows, lips and skin tone match Image 2; it must clearly be the same person. Keep the expression of Image 1.
2. A photorealistic photo with clear, natural detail and clean, smooth, natural-looking skin; one even skin tone across the whole face that blends naturally into the neck in Image 1, with smooth, gradual tonal transitions across the face.
3. Keep the position, size, direction and angle of the head, the hairstyle and hair outline, the ears, neck, collar and background exactly as in Image 1; do not move, zoom or crop.
4. Take only the face from Image 2; do not copy its hairstyle, clothing, angle or background.
5. Exactly one person; no text, watermark or border."""
}
