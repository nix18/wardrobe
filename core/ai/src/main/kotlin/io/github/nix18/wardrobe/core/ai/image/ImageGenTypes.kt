package io.github.nix18.wardrobe.core.ai.image

import io.github.nix18.wardrobe.core.ai.ImagePayload

/**
 * 与具体接口无关的图像生成请求。
 * [images] 为参考图（按顺序对应提示词中的“图1、图2…”），为空时是文生图。
 */
class ImageGenRequest(
    val prompt: String,
    val images: List<ImagePayload> = emptyList(),
    val aspect: ImageAspect = ImageAspect.PORTRAIT,
)

/** 期望的画面比例，各接口按自身支持的写法换算（不支持指定尺寸的接口靠提示词描述） */
enum class ImageAspect(val ratio: String, val openAiSize: String, val dashScopeSize: String) {
    /** 竖版全身照 */
    PORTRAIT("3:4", "1024x1536", "1104*1472"),
    SQUARE("1:1", "1024x1024", "1328*1328"),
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
