package io.github.nix18.wardrobe.core.ai.prompt

import io.github.nix18.wardrobe.core.model.BodyGender
import io.github.nix18.wardrobe.core.model.Expression
import io.github.nix18.wardrobe.core.model.Makeup
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.core.model.PhotoStyle
import io.github.nix18.wardrobe.core.model.Retouch

/**
 * 模特外观（妆容、美颜、表情、画面风格）对应的提示词片段，生成模特与试穿共用。
 *
 * 写法参考人像摄影的提示词经验：
 * - 光线写具体的光位（主光方向与高度、补光、发丝光），保留颧骨、鼻梁、下颌下方柔和的阴影，脸才有立体感；
 *   之前“正前方与脸同高的均匀漫射光、整张脸同一肤色、低反差”正是把脸压平的写法；
 * - 镜头写 85mm 人像镜头视角、无广角畸变：全身照里脸小，镜头语言能让模型按人像照的比例和焦点去画；
 * - 不写 beautiful、flawless、perfect 这类形容词，它们会把脸拉向“塑料感”的平均脸；皮肤质感、妆容、表情都写看得见的样子；
 * - 皮肤写哑光、柔雾（像扑过散粉）：写“透亮”“有光泽”“glowing”“luminous”时，gpt-image 会在额头、鼻子、脸颊画出油光，
 *   美颜档位越高越油（v1.0.12 真机实测）。高光只写“小而柔和”；默认（轻度修饰）就是磨过皮的光滑皮肤，毛孔几乎看不见，
 *   只有“真实质感”保留毛孔；
 * - 表情分档写清幅度，眼睛保持自然睁开：写“眼睛弯成月牙”“狡黠地笑”时，模型会画成露齿大笑、眯眼，显得夸张；
 *   反过来全写成“若有若无的笑意”又会变回面无表情的证件照（v1.0.12 实测），所以默认是轻轻的闭嘴微笑，微笑、甜美依次明显一些；
 * - 不写“窗户”：写“像窗户照进来的光”时，模型会在背景上画出窗格的光影；
 * - 默认的“甜美写真”参照 SD / FLUX 社区讨喜的人像写真：正前上方的柔光（蝴蝶光）、高调低反差、轻微柔焦、暖调蜜桃粉，
 *   配瓷肌磨皮、两颊和鼻尖的腮红、卧蚕、纤长睫毛、带柔和光泽的渐变唇，表情是小幅度的浅笑；
 * - 色调、柔焦和美颜只写在皮肤、脸和头发上，每种风格末尾都要求衣服保持真实颜色、背景保持中性浅灰：
 *   写“暖调蜜桃粉的调色”“画面带柔焦”时，试穿会把整张图连背景一起调成粉色（v1.0.12 实测背景 R-G 从 +5 升到 +13～+21）；
 *   写成“人物”的色调时，衣服也跟着偏紫、黑色发灰（浅蓝衬衫色相 220° → 226°～229°，牛仔裤 225° → 233°～237°）。
 */
object LookPrompts {

    /** 光线与色调（按画面风格），放在提示词靠前的位置；末尾都要求色调、柔焦与美颜只作用在皮肤、脸和头发上 */
    fun lighting(style: PhotoStyle, english: Boolean, scene: Boolean = false): String {
        if (!scene) return styleLighting(style, english) + if (english) " $EN_SCOPE" else ZH_SCOPE
        return if (english) "Lighting: match the scene reference's light direction and colour temperature, with soft neutral fill on the face and small diffused highlights. " +
            "Skin, face and hair may receive the selected retouch; clothing keeps its true colours and texture, and the scene is not recoloured or softened."
        else "光线顺应场景参考的光源方向与色温，脸部用柔和的中性补光，高光小而柔和。所选美颜只作用在皮肤、脸和头发上，衣物保留原色与质感，场景不调色、不柔化。"
    }

    private const val EN_SCOPE = "The colour tone, softening and retouching apply only to the skin, face and hair. " +
        "The clothing keeps its true colours, brightness and fabric texture (exactly as in any garment references) with no tint, haze or soft focus, " +
        "and the backdrop stays a plain, evenly lit, neutral light grey with no colour cast, no haze and no soft focus."
    private const val ZH_SCOPE = "色调、柔化和美颜只作用在皮肤、脸和头发上：衣服保持真实的颜色、明暗和面料质感（与衣物参考图一致），" +
        "不偏色，也不加朦胧感和柔焦；背景保持均匀受光的中性浅灰色，没有任何偏色，也不加朦胧感和柔焦。"

    private fun styleLighting(style: PhotoStyle, english: Boolean): String = if (english) {
        when (style) {
            PhotoStyle.DREAMY -> "Lighting: soft, dreamy beauty-portrait lighting. A large diffused light from the front and slightly above (butterfly light) " +
                "with soft fill from below. The face is bright and low in contrast, with a gentle soft focus, warm peach-pink skin tones " +
                "and only light, soft shading under the cheekbones and jaw; large, clear catchlights in the eyes."
            PhotoStyle.CATALOG -> "Lighting: soft studio portrait lighting. A large softbox key light from the front-left at about 45°, slightly above eye level, " +
                "soft fill from the right and a gentle hair light. The face is bright with soft, natural modelling: gentle shadows under the cheekbones, " +
                "beside the nose and under the jaw give it depth, and highlights on the skin stay small and diffused. " +
                "Clear catchlights in both eyes; clean, true-to-life colours."
            PhotoStyle.EDITORIAL -> "Lighting: fashion editorial lighting. A soft key light from the side at about 60°, a little higher than the face, " +
                "with deeper but soft shadows that sculpt the cheekbones and jawline, a subtle rim light separating the hair from the background, " +
                "clear catchlights in the eyes, rich contrast and refined, slightly cool skin tones."
            PhotoStyle.FRESH -> "Lighting: bright, airy, diffused daylight from the side. Soft, low-contrast shading with lifted shadows that still " +
                "show the shape of the face, catchlights in the eyes; clear, soft skin tones with a gentle film-like finish."
            PhotoStyle.KOREAN -> "Lighting: soft beauty lighting. A key light above and in front of the face with a reflector below (clamshell), " +
                "soft, diffused highlights on the upper cheekbones, gentle shading along the jaw, catchlights in the eyes, " +
                "and a light soft focus with warm pink-peach tones on the skin."
        }
    } else {
        when (style) {
            PhotoStyle.DREAMY -> "光线：柔和梦幻的美颜写真光。正前上方的大面积柔光（蝴蝶光），下方柔和补光；脸部明亮、反差低，带一点柔焦感，" +
                "肤色偏暖的蜜桃粉，颧骨下方和下颌只有很轻的柔和阴影；眼睛里有明亮清晰的大眼神光。"
            PhotoStyle.CATALOG -> "光线：柔和的影棚人像光。大面积柔光箱作主光，从镜头左前方约 45°、略高于眼睛处照射，右侧有柔和补光，并有轻微的发丝光；" +
                "脸部明亮，有柔和自然的立体感：颧骨下方、鼻梁侧面和下颌下方有轻柔的阴影，皮肤上的高光小而柔和；双眼有清晰的眼神光；色彩干净真实。"
            PhotoStyle.EDITORIAL -> "光线：时尚杂志的人像光。柔和的主光从侧面约 60°、略高于脸部照射，阴影更深但边缘柔和，勾勒出颧骨和下颌线，" +
                "轻微的轮廓光把头发和背景分开；眼睛有清晰的眼神光；反差丰富，肤色精致、略偏冷。"
            PhotoStyle.FRESH -> "光线：明亮通透的侧面自然散射光。明暗柔和、反差较低，暗部提亮但仍看得出脸的起伏；眼睛有眼神光；" +
                "肤色清透柔和，带一点胶片的柔和质感。"
            PhotoStyle.KOREAN -> "光线：柔和的美妆人像光。主光在脸的前上方，下方有反光板补光（蚌壳光），颧骨上方有柔和弥散的高光，" +
                "下颌线有柔和的阴影；眼睛有眼神光；皮肤带一点柔焦感，肤色粉嫩、偏暖。"
        }
    }

    /** 镜头与画面质感 */
    fun camera(english: Boolean): String = if (english) {
        "a photorealistic fashion lookbook photo taken at eye level with an 85mm portrait-lens look (no wide-angle distortion), the face in sharp focus, clear natural detail"
    } else {
        "写实的时尚模特写真，平视拍摄，85mm 人像镜头的视角（没有广角畸变），脸部对焦清晰，画质清晰自然"
    }

    /** 妆容、皮肤与表情；[faceVisible] 为 false（背面）时只写妆发，不写表情 */
    fun look(look: ModelLook, gender: BodyGender, english: Boolean, faceVisible: Boolean = true): String {
        val parts = listOfNotNull(makeup(look.makeup, gender, english), skin(look.retouch, english), expression(look.expression, english).takeIf { faceVisible })
        return if (english) parts.joinToString("; ", postfix = ".") else parts.joinToString("；", postfix = "。")
    }

    private fun makeup(makeup: Makeup, gender: BodyGender, english: Boolean): String {
        val female = gender != BodyGender.MALE
        return if (english) {
            when (makeup) {
                Makeup.SWEET -> if (female) {
                    "Makeup: sweet portrait makeup with soft straight brows, a smooth matte porcelain base, rosy pink blush across the cheeks " +
                        "and on the tip of the nose, a subtle aegyo-sal under the eyes, long curled lashes and soft eyeliner that make the eyes look " +
                        "large and bright, and pink gradient lips with a soft sheen"
                } else {
                    "Grooming: soft, youthful grooming with clear even skin, a light natural flush on the cheeks, soft straight brows and lightly tinted lips"
                }
                Makeup.BARE -> "Makeup: a bare-faced look with no visible makeup, natural brows and lips"
                Makeup.NATURAL -> if (female) "Makeup: natural light makeup, soft brows, a light matte base, a touch of blush and nude-pink lips" else "Grooming: tidy natural brows, clean skin, no visible makeup"
                Makeup.REFINED -> if (female) "Makeup: polished makeup with a smooth matte base, defined brows, soft brown eyeshadow, fine eyeliner, curled lashes, softly sculpted cheeks and rosy lips" else "Grooming: neatly defined brows and an even skin tone with subtle grooming makeup"
                Makeup.GLOW -> if (female) "Makeup: Korean fresh makeup with a sheer, even base and a soft satin sheen only on the upper cheekbones, straight soft brows, peach-pink blush and softly tinted gradient lips" else "Grooming: Korean-style grooming with clear, even skin, straight soft brows and lightly tinted lips"
                Makeup.SOFT -> if (female) "Makeup: Japanese soft makeup with a soft matte base, rosy blush high on the cheeks just under the eyes, warm brown eyeshadow, soft lashes and coral lips" else "Grooming: soft natural grooming with a healthy flush on the cheeks"
            }
        } else {
            when (makeup) {
                Makeup.SWEET -> if (female) {
                    "妆容：甜美的写真妆，平直柔和的眉形，细腻哑光的瓷肌底妆，两颊和鼻尖带粉嫩的腮红，眼下有自然的卧蚕，" +
                        "睫毛纤长卷翘、眼线柔和，眼睛显得大而明亮，嘴唇是带柔和光泽的粉色渐变唇"
                } else {
                    "仪容：清爽少年感，皮肤干净均匀，脸颊带一点自然的红润，眉形平直柔和，嘴唇带淡淡的血色"
                }
                Makeup.BARE -> "妆容：素颜感，看不出化妆，眉毛和嘴唇保持自然"
                Makeup.NATURAL -> if (female) "妆容：自然淡妆，柔和的眉形、轻薄的哑光底妆、淡淡的腮红和裸粉色唇色" else "仪容：眉形自然整洁，皮肤干净，看不出化妆"
                Makeup.REFINED -> if (female) "妆容：精致妆容，细腻的哑光底妆，眉形清晰，柔和的棕色眼影和细眼线，睫毛卷翘，脸颊轻微修容，玫瑰色唇色" else "仪容：眉形利落，肤色均匀，有低调的修饰"
                Makeup.GLOW -> if (female) "妆容：韩系清透妆，轻薄均匀的底妆，只在颧骨上方有一点柔和的缎面光泽，平直柔和的眉形，蜜桃粉腮红，淡淡的渐变唇" else "仪容：韩系男生妆，皮肤清爽均匀，眉形平直柔和，嘴唇带淡淡的血色"
                Makeup.SOFT -> if (female) "妆容：日系元气妆，柔雾哑光的底妆，眼下脸颊较高处的红润腮红，暖棕色眼影，柔软的睫毛，珊瑚色嘴唇" else "仪容：清爽自然，脸颊带健康的红润"
            }
        }
    }

    private fun skin(retouch: Retouch, english: Boolean): String = if (english) {
        when (retouch) {
            Retouch.NONE -> "skin: natural texture with fine pores and subtle variation in tone, clean and unretouched with a natural matte finish"
            Retouch.LIGHT -> "skin: retouched and smoothed, even-toned and refined with pores barely visible, " +
                "a soft matte finish with minimal shine, like a polished catalogue photo"
            Retouch.STRONG -> "skin: high-end beauty retouch, porcelain-smooth and even with pores invisible, " +
                "a velvety powdered matte finish with minimal shine and a soft-focus look, delicate refined features, like a retouched beauty campaign portrait"
        }
    } else {
        when (retouch) {
            Retouch.NONE -> "皮肤：保留真实质感，看得到细小毛孔和自然的肤色变化，干净不修饰，自然的哑光质感"
            Retouch.LIGHT -> "皮肤：磨过皮，光滑细腻、肤色均匀，毛孔几乎看不见，柔雾哑光质感，几乎没有反光，像修过图的电商模特照"
            Retouch.STRONG -> "皮肤：精修美颜，像瓷器一样光滑细腻、肤色均匀，看不到毛孔，丝绒般的粉雾哑光质感，几乎没有反光，带柔焦感，" +
                "五官精致，像精修过的美妆广告人像"
        }
    }

    private fun expression(expression: Expression, english: Boolean): String = if (english) {
        when (expression) {
            Expression.RELAXED -> "expression: relaxed and natural with a light, gentle closed-mouth smile, facial muscles at ease, lively eyes"
            Expression.SMILE -> "expression: a warm, natural smile with closed lips, the corners of the mouth clearly raised, " +
                "the eyes open and softly smiling"
            Expression.SWEET -> "expression: a sweet, cheerful smile with the lips closed or slightly apart, the cheeks a little lifted, " +
                "the eyes open, bright and gently smiling"
            Expression.COOL -> "expression: calm and composed, lips relaxed and closed, a soft, steady gaze, quietly elegant"
            Expression.PLAYFUL -> "expression: lightly playful and cute, a small pout or a lopsided closed-lip smile, the head tilted very slightly"
        }
    } else {
        when (expression) {
            Expression.RELAXED -> "表情：自然放松，带着轻轻的闭嘴微笑，面部肌肉放松，眼睛有神"
            Expression.SMILE -> "表情：温暖自然的抿嘴微笑，嘴角明显上扬，眼睛自然睁开、带着柔和的笑意"
            Expression.SWEET -> "表情：甜美开朗的笑容，嘴唇闭合或微微分开，苹果肌稍稍抬起，眼睛自然睁开、明亮带笑"
            Expression.COOL -> "表情：平静从容，嘴唇放松地闭合，眼神柔和而坚定，安静优雅"
            Expression.PLAYFUL -> "表情：俏皮可爱，轻轻嘟嘴或嘴角浅浅地歪向一边抿嘴笑，头只微微歪向一侧"
        }
    }
}
