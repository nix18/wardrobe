package io.github.nix18.wardrobe.core.ai.image

import io.github.nix18.wardrobe.core.ai.ImagePayload

/**
 * 与具体接口无关的图像生成请求。
 * [images] 为参考图（按顺序对应提示词中的“图1、图2…”），为空时是文生图。
 * [count] 大于 1 时要求一次返回一组相互一致的图（只有支持组图的接口能用，见 TryOnAiService.supportsImageSets）。
 */
class ImageGenRequest(
    val prompt: String,
    val images: List<ImagePayload> = emptyList(),
    val aspect: ImageAspect = ImageAspect.PORTRAIT,
    val count: Int = 1,
)

/** 期望的画面形状，各接口的具体尺寸见 [ImageSizes]（不支持指定尺寸的接口靠提示词描述） */
enum class ImageAspect {
    /** 竖版全身照（3:4） */
    PORTRAIT,
    SQUARE,
    /** 横版模特设定图：四个视角并排（约 2:1） */
    SHEET,
    /** 两个视角的试穿图并排（两个 3:4，即 3:2） */
    TWO_VIEWS,
    /** 三个视角的试穿图并排（三个 3:4，即 9:4） */
    THREE_VIEWS,
    ;

    companion object {
        /** [count] 个竖版视角并排的画面 */
        fun views(count: Int): ImageAspect = when (count) {
            2 -> TWO_VIEWS
            3 -> THREE_VIEWS
            else -> throw IllegalArgumentException("不支持 $count 个视角并排")
        }
    }
}

class GeneratedImage(val bytes: ByteArray, val mimeType: String) {
    override fun toString(): String = "GeneratedImage($mimeType, ${bytes.size} bytes)"
}

class ImageGenResult(
    val images: List<GeneratedImage>,
    /** 模型同时返回的文字（Gemini、Chat 接口可能附带说明） */
    val text: String?,
    val latencyMs: Long,
) {
    val first: GeneratedImage get() = images.first()
}

/** 根据文件头判断图片类型，未知时按 JPEG 处理 */
internal fun sniffImageMime(bytes: ByteArray): String = when {
    bytes.size >= 8 && bytes[0] == 0x89.toByte() && bytes[1] == 'P'.code.toByte() && bytes[2] == 'N'.code.toByte() -> "image/png"
    bytes.size >= 12 && String(bytes, 0, 4, Charsets.US_ASCII) == "RIFF" && String(bytes, 8, 4, Charsets.US_ASCII) == "WEBP" -> "image/webp"
    bytes.size >= 3 && bytes[0] == 'G'.code.toByte() && bytes[1] == 'I'.code.toByte() && bytes[2] == 'F'.code.toByte() -> "image/gif"
    else -> "image/jpeg"
}
