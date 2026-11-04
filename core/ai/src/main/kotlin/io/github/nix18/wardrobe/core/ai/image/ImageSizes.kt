package io.github.nix18.wardrobe.core.ai.image

/**
 * 各接口实际请求的尺寸（按接口格式与模型名）。全身照里脸只占一小块，画布越大脸上分到的像素越多，
 * 所以支持任意尺寸的模型尽量要大一些；用户的“额外请求参数”最后合并，仍可覆盖这里的值。
 *
 * - gpt-image-2 系列：任意 WIDTHxHEIGHT（16 的倍数、长短边比 ≤ 3:1、最长边 < 3840、0.66～8.3MP，2560×1440 以内最稳定）；
 *   更早的 gpt-image 只支持 1024×1024、1024×1536、1536×1024。
 * - Seedream 4.x / 5.x：WxH，4.5 起至少 3.69MP，5.0 Pro 至多约 4.6MP；更早的模型沿用 “2K”。
 * - 多视角并排的试穿图（TWO_VIEWS / THREE_VIEWS）：每个视角是一个 3:4 的竖格，按格子尽量接近单张竖版的大小。
 * - Gemini：aspectRatio，3 系列图像模型另有 imageSize（1K/2K/4K）。
 * - 百炼文生图按给定尺寸；图像编辑的输出比例跟随输入图（无法指定）。
 */
internal object ImageSizes {

    fun openAi(model: String, aspect: ImageAspect): String = if (isGptImage2(model)) {
        when (aspect) {
            ImageAspect.PORTRAIT -> "1536x2048"
            ImageAspect.SQUARE -> "1024x1024"
            ImageAspect.SHEET -> "3072x1536"
            ImageAspect.TWO_VIEWS -> "2304x1536"
            ImageAspect.THREE_VIEWS -> "3456x1536"
        }
    } else {
        when (aspect) {
            ImageAspect.PORTRAIT -> "1024x1536"
            ImageAspect.SQUARE -> "1024x1024"
            ImageAspect.SHEET, ImageAspect.TWO_VIEWS, ImageAspect.THREE_VIEWS -> "1536x1024"
        }
    }

    fun ark(model: String, aspect: ImageAspect): String = if (seedreamVersion(model) >= 4) {
        when (aspect) {
            ImageAspect.PORTRAIT -> "1728x2304"
            ImageAspect.SQUARE -> "2048x2048"
            ImageAspect.SHEET -> "2944x1472"
            // 4.5 起至少 3.69MP、5.0 Pro 至多约 4.6MP
            ImageAspect.TWO_VIEWS -> "2400x1600"
            ImageAspect.THREE_VIEWS -> "3168x1408"
        }
    } else {
        "2K"
    }

    fun geminiRatio(aspect: ImageAspect): String = when (aspect) {
        ImageAspect.PORTRAIT -> "3:4"
        ImageAspect.SQUARE -> "1:1"
        ImageAspect.SHEET -> "16:9"
        ImageAspect.TWO_VIEWS -> "3:2"
        ImageAspect.THREE_VIEWS -> "21:9"
    }

    /** 3 系列图像模型支持 imageSize；更早的模型传了会报错，不传 */
    fun geminiImageSize(model: String): String? = if (normalized(model).startsWith("gemini-3")) "2K" else null

    fun dashScope(aspect: ImageAspect): String = when (aspect) {
        ImageAspect.PORTRAIT -> "1104*1472"
        ImageAspect.SQUARE -> "1328*1328"
        ImageAspect.SHEET, ImageAspect.THREE_VIEWS -> "1664*928"
        ImageAspect.TWO_VIEWS -> "1472*1140"
    }

    private fun isGptImage2(model: String): Boolean = normalized(model).let { it.startsWith("gpt-image-2") || it.startsWith("gpt-image-3") }

    /** Seedream 的主版本号（doubao-seedream-4-0-250828、seedream-4.5 等）；不是 Seedream 或认不出时为 0 */
    private fun seedreamVersion(model: String): Int =
        Regex("""seedream[-_ ]?(\d+)""").find(normalized(model))?.groupValues?.get(1)?.toIntOrNull() ?: 0

    /** 小写并去掉中转服务常加的厂商前缀（openai/gpt-image-2） */
    private fun normalized(model: String): String = model.trim().lowercase().substringAfterLast('/')
}
