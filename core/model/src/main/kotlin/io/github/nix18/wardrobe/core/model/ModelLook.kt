package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

/** 妆容（选项按此顺序显示） */
enum class Makeup(val label: String) {
    SWEET("甜美妆"),
    BARE("素颜感"),
    NATURAL("自然淡妆"),
    REFINED("精致妆容"),
    GLOW("韩系清透"),
    SOFT("日系元气"),
}

/** 美颜（皮肤与五官的修饰程度） */
enum class Retouch(val label: String) {
    NONE("真实质感"),
    LIGHT("轻度修饰"),
    STRONG("精修美颜"),
}

/** 表情 */
enum class Expression(val label: String) {
    RELAXED("自然放松"),
    SMILE("微笑"),
    SWEET("甜美"),
    COOL("清冷"),
    PLAYFUL("俏皮"),
}

/** 画面风格（光线与色调；背景始终是纯色无缝背景，试穿时各视角的底图才一致） */
enum class PhotoStyle(val label: String) {
    DREAMY("甜美写真"),
    CATALOG("电商棚拍"),
    EDITORIAL("时尚写真"),
    FRESH("日系清新"),
    KOREAN("韩系氛围"),
}

/**
 * 模特的默认外观：生成模特形象时使用，也是试穿的默认值。
 * 默认是讨喜的甜美写真风格（瓷肌磨皮、腮红、柔光暖调、轻轻的微笑），用户想要电商棚拍的朴素效果可以改选。
 */
@Serializable
data class ModelLook(
    val makeup: Makeup = Makeup.SWEET,
    val retouch: Retouch = Retouch.STRONG,
    val expression: Expression = Expression.RELAXED,
    val style: PhotoStyle = PhotoStyle.DREAMY,
) {
    /** 试穿时临时调整：[override] 中为 null 的项沿用模特的设置 */
    fun with(override: LookOverride): ModelLook = ModelLook(
        makeup = override.makeup ?: makeup,
        retouch = override.retouch ?: retouch,
        expression = override.expression ?: expression,
        style = override.style ?: style,
    )
}

/** 试穿时对模特外观的临时调整；各项为 null 表示跟随模特 */
data class LookOverride(
    val makeup: Makeup? = null,
    val retouch: Retouch? = null,
    val expression: Expression? = null,
    val style: PhotoStyle? = null,
) {
    val isEmpty: Boolean get() = makeup == null && retouch == null && expression == null && style == null
}
