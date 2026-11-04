package io.github.nix18.wardrobe.core.ai.image

import io.github.nix18.wardrobe.core.ai.AiClient
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.ai.ImagePayload
import io.github.nix18.wardrobe.core.ai.LenientJson
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Base64

/** 响应中的一张图片：内嵌的 base64，或需要下载的地址 */
internal sealed interface ImageRef {
    class Inline(val base64: String, val mimeType: String?) : ImageRef
    class Remote(val url: String) : ImageRef

    companion object {
        /** data URI 或 http(s) 地址；其他内容返回 null */
        fun fromUrl(url: String?): ImageRef? {
            val u = url?.trim().orEmpty()
            return when {
                u.startsWith("data:") -> {
                    val mime = u.substringAfter("data:").substringBefore(';').ifBlank { null }
                    Inline(u.substringAfter("base64,", missingDelimiterValue = ""), mime).takeIf { it.base64.isNotEmpty() }
                }
                u.startsWith("http://") || u.startsWith("https://") -> Remote(u)
                else -> null
            }
        }
    }
}

internal class ParsedImages(
    val refs: List<ImageRef>,
    val text: String? = null,
    /** 没有图片时，服务端给出的原因（安全拦截、单张失败等） */
    val failure: String? = null,
)

/** 图像接口适配器：把统一请求转成具体接口的请求体，并从响应中找出图片 */
internal interface ImageFormatAdapter {
    fun buildBody(config: AiProviderConfig, request: ImageGenRequest): RequestBody
    fun parse(root: JsonObject): ParsedImages

    companion object {
        fun of(format: ApiFormat): ImageFormatAdapter? = when (format) {
            ApiFormat.ARK_IMAGES -> ArkImagesAdapter
            ApiFormat.OPENAI_IMAGES -> OpenAiImagesAdapter
            ApiFormat.GEMINI_IMAGE -> GeminiImageAdapter
            ApiFormat.DASHSCOPE_IMAGE -> DashScopeImageAdapter
            ApiFormat.CHAT_IMAGE -> ChatImageAdapter
            else -> null
        }
    }
}

private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

/** JSON 请求体的接口：合并用户的“额外请求参数”后发送 */
internal abstract class JsonImageAdapter : ImageFormatAdapter {
    abstract fun buildJson(config: AiProviderConfig, request: ImageGenRequest): JsonObject

    override fun buildBody(config: AiProviderConfig, request: ImageGenRequest): RequestBody =
        AiClient.mergeExtraBody(buildJson(config, request), config.extraBody).toString().toRequestBody(JSON_MEDIA_TYPE)
}

internal fun ImagePayload.dataUrl(): String = "data:$mimeType;base64," + Base64.getEncoder().encodeToString(bytes)

private fun ImagePayload.base64(): String = Base64.getEncoder().encodeToString(bytes)

private fun JsonElement?.obj(): JsonObject? = this as? JsonObject

private fun JsonElement?.arr(): JsonArray? = this as? JsonArray

private fun JsonElement?.str(): String? = (this as? JsonPrimitive)?.takeIf { it !is JsonNull }?.content?.takeIf { it.isNotBlank() }

private fun JsonObject.errorMessage(): String? = when (val e = this["error"]) {
    is JsonObject -> e["message"].str() ?: e["code"].str()
    is JsonPrimitive -> e.str()
    else -> null
}

/** OpenAI / 方舟格式：data[].b64_json 或 data[].url，单张失败时 data[] 中带 error */
private fun parseDataArray(root: JsonObject): ParsedImages {
    val items = root["data"].arr().orEmpty().mapNotNull { it.obj() }
    val refs = items.mapNotNull { item ->
        item["b64_json"].str()?.let { ImageRef.Inline(it, null) } ?: ImageRef.fromUrl(item["url"].str())
    }
    val failure = items.mapNotNull { it.errorMessage() }.distinct().joinToString("；").ifBlank { null }
        ?: root.errorMessage()
    return ParsedImages(refs, root["revised_prompt"].str(), failure)
}

/**
 * 火山方舟 Seedream：POST /images/generations，参考图放在 image（单张为字符串、多张为数组，支持 data URI）。
 * Seedream 4 起按 [ImageSizes] 指定宽高，更早的模型用 “2K”，由模型按提示词中的比例描述决定宽高。
 * 要一组图（[ImageGenRequest.count] > 1）时打开组图：sequential_image_generation = auto，并限定张数；
 * 同一次请求画出的几张相互一致，按实际返回的张数计费。
 */
internal object ArkImagesAdapter : JsonImageAdapter() {
    override fun buildJson(config: AiProviderConfig, request: ImageGenRequest): JsonObject = buildJsonObject {
        put("model", config.model)
        put("prompt", request.prompt)
        when (request.images.size) {
            0 -> Unit
            1 -> put("image", request.images[0].dataUrl())
            else -> putJsonArray("image") { request.images.forEach { add(it.dataUrl()) } }
        }
        put("size", ImageSizes.ark(config.model, request.aspect))
        if (request.count > 1) {
            put("sequential_image_generation", "auto")
            putJsonObject("sequential_image_generation_options") { put("max_images", request.count) }
        }
        put("response_format", "b64_json")
        put("watermark", false)
    }

    override fun parse(root: JsonObject) = parseDataArray(root)
}

/**
 * OpenAI Images：无参考图时 JSON 调用 /images/generations；有参考图时 multipart 调用 /images/edits，
 * 多张图片使用 `image[]` 字段（与官方 SDK 一致）。gpt-image 系列总是返回 b64_json。
 */
internal object OpenAiImagesAdapter : ImageFormatAdapter {
    override fun buildBody(config: AiProviderConfig, request: ImageGenRequest): RequestBody {
        if (request.images.isEmpty()) {
            val json = buildJsonObject {
                put("model", config.model)
                put("prompt", request.prompt)
                put("n", 1)
                put("size", ImageSizes.openAi(config.model, request.aspect))
            }
            return AiClient.mergeExtraBody(json, config.extraBody).toString().toRequestBody(JSON_MEDIA_TYPE)
        }
        val fields = linkedMapOf(
            "model" to config.model,
            "prompt" to request.prompt,
            "n" to "1",
            "size" to ImageSizes.openAi(config.model, request.aspect),
        )
        // 额外参数逐项写成表单字段；值为 null 表示删除默认字段
        if (config.extraBody.isNotBlank()) {
            val extra = runCatching { LenientJson.parseToJsonElement(config.extraBody).jsonObject }.getOrElse {
                throw AiException(AiException.Kind.CONFIG, "“额外请求参数”不是合法的 JSON 对象", cause = it)
            }
            extra.forEach { (key, value) ->
                when (value) {
                    JsonNull -> fields.remove(key)
                    is JsonPrimitive -> fields[key] = value.content
                    else -> fields[key] = value.toString()
                }
            }
        }
        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        fields.forEach { (key, value) -> builder.addFormDataPart(key, value) }
        val fieldName = if (request.images.size == 1) "image" else "image[]"
        request.images.forEachIndexed { index, image ->
            val ext = image.mimeType.substringAfter('/').replace("jpeg", "jpg")
            builder.addFormDataPart(fieldName, "image${index + 1}.$ext", image.bytes.toRequestBody(image.mimeType.toMediaType()))
        }
        return builder.build()
    }

    override fun parse(root: JsonObject) = parseDataArray(root)
}

/**
 * Gemini 原生 generateContent：文字与图片作为 parts，要求同时输出文字与图片
 * （部分旧模型只接受 TEXT+IMAGE 组合），画面比例写在 imageConfig.aspectRatio。
 */
internal object GeminiImageAdapter : JsonImageAdapter() {
    override fun buildJson(config: AiProviderConfig, request: ImageGenRequest): JsonObject = buildJsonObject {
        putJsonArray("contents") {
            addJsonObject {
                put("role", "user")
                putJsonArray("parts") {
                    addJsonObject { put("text", request.prompt) }
                    request.images.forEach { image ->
                        addJsonObject {
                            putJsonObject("inlineData") {
                                put("mimeType", image.mimeType)
                                put("data", image.base64())
                            }
                        }
                    }
                }
            }
        }
        putJsonObject("generationConfig") {
            putJsonArray("responseModalities") {
                add("TEXT")
                add("IMAGE")
            }
            putJsonObject("imageConfig") {
                put("aspectRatio", ImageSizes.geminiRatio(request.aspect))
                ImageSizes.geminiImageSize(config.model)?.let { put("imageSize", it) }
            }
        }
    }

    override fun parse(root: JsonObject): ParsedImages {
        val refs = mutableListOf<ImageRef>()
        val texts = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        root["candidates"].arr().orEmpty().mapNotNull { it.obj() }.forEach { candidate ->
            candidate["content"].obj()?.get("parts").arr().orEmpty().mapNotNull { it.obj() }.forEach { part ->
                val inline = part["inlineData"].obj() ?: part["inline_data"].obj()
                val data = inline?.get("data").str()
                if (inline != null && data != null) {
                    refs += ImageRef.Inline(data, inline["mimeType"].str() ?: inline["mime_type"].str())
                } else if (part["thought"].str() != "true") {
                    part["text"].str()?.let { texts += it }
                }
            }
            val finish = candidate["finishReason"].str()
            if (finish != null && finish != "STOP") {
                reasons += listOfNotNull(finish, candidate["finishMessage"].str()).joinToString("：")
            }
        }
        root["promptFeedback"].obj()?.let { feedback ->
            feedback["blockReason"].str()?.let { reasons += "提示词被拦截（$it）" + (feedback["blockReasonMessage"].str()?.let { m -> "：$m" } ?: "") }
        }
        return ParsedImages(refs, texts.joinToString("\n").ifBlank { null }, reasons.joinToString("；").ifBlank { null })
    }
}

/**
 * 阿里云百炼 multimodal-generation（qwen-image 系列、wan 系列）：参考图与文字放在同一条用户消息中，
 * 图片支持 data URI；返回 output.choices[].message.content[].image（24 小时有效的下载地址）。
 * 文生图时传 size，图像编辑时输出比例跟随输入图。
 */
internal object DashScopeImageAdapter : JsonImageAdapter() {
    override fun buildJson(config: AiProviderConfig, request: ImageGenRequest): JsonObject = buildJsonObject {
        put("model", config.model)
        putJsonObject("input") {
            putJsonArray("messages") {
                addJsonObject {
                    put("role", "user")
                    putJsonArray("content") {
                        request.images.forEach { image -> addJsonObject { put("image", image.dataUrl()) } }
                        addJsonObject { put("text", request.prompt) }
                    }
                }
            }
        }
        putJsonObject("parameters") {
            put("n", 1)
            put("watermark", false)
            put("prompt_extend", false)
            if (request.images.isEmpty()) put("size", ImageSizes.dashScope(request.aspect))
        }
    }

    override fun parse(root: JsonObject): ParsedImages {
        val output = root["output"].obj()
        val refs = mutableListOf<ImageRef>()
        val texts = mutableListOf<String>()
        output?.get("choices").arr().orEmpty().mapNotNull { it.obj() }.forEach { choice ->
            choice["message"].obj()?.get("content").arr().orEmpty().mapNotNull { it.obj() }.forEach { part ->
                ImageRef.fromUrl(part["image"].str())?.let { refs += it }
                part["text"].str()?.let { texts += it }
            }
        }
        // 兼容异步 image-synthesis 风格的 output.results[].url
        output?.get("results").arr().orEmpty().mapNotNull { it.obj() }.forEach { result ->
            ImageRef.fromUrl(result["url"].str())?.let { refs += it }
        }
        val failure = output?.get("message").str()
            ?: root["message"].str()?.let { message -> root["code"].str()?.let { "$it：$message" } ?: message }
        return ParsedImages(refs, texts.joinToString("\n").ifBlank { null }, failure)
    }
}

/**
 * 通过 Chat Completions 输出图片（OpenRouter 等）：请求带 modalities=["image","text"]；
 * 图片可能出现在 message.images[]、content 数组的 image_url 片段，或以 Markdown 图片链接写在文字里。
 */
internal object ChatImageAdapter : JsonImageAdapter() {
    private val markdownImage = Regex("""!\[[^\]]*]\((\S+?)\)""")
    private val bareDataUri = Regex("""data:image/[a-zA-Z0-9.+-]+;base64,[A-Za-z0-9+/=]+""")

    override fun buildJson(config: AiProviderConfig, request: ImageGenRequest): JsonObject = buildJsonObject {
        put("model", config.model)
        putJsonArray("messages") {
            addJsonObject {
                put("role", "user")
                putJsonArray("content") {
                    addJsonObject {
                        put("type", "text")
                        put("text", request.prompt)
                    }
                    request.images.forEach { image ->
                        addJsonObject {
                            put("type", "image_url")
                            putJsonObject("image_url") { put("url", image.dataUrl()) }
                        }
                    }
                }
            }
        }
        put("modalities", buildJsonArray { add("image"); add("text") })
    }

    override fun parse(root: JsonObject): ParsedImages {
        val message = root["choices"].arr()?.firstOrNull().obj()?.get("message").obj()
            ?: return ParsedImages(emptyList(), failure = root.errorMessage())
        val refs = mutableListOf<ImageRef>()
        val texts = mutableListOf<String>()
        message["images"].arr().orEmpty().forEach { image -> imageUrlOf(image)?.let { refs += it } }
        when (val content = message["content"]) {
            is JsonArray -> content.mapNotNull { it.obj() }.forEach { part ->
                val type = part["type"].str()
                when {
                    type == "text" || (type == null && part["text"] != null) -> part["text"].str()?.let { texts += it }
                    else -> imageUrlOf(part)?.let { refs += it }
                }
            }
            is JsonPrimitive -> content.str()?.let { text ->
                var rest = text
                markdownImage.findAll(text).forEach { match ->
                    ImageRef.fromUrl(match.groupValues[1])?.let { refs += it }
                    rest = rest.replace(match.value, "")
                }
                bareDataUri.findAll(rest).forEach { match ->
                    ImageRef.fromUrl(match.value)?.let { refs += it }
                    rest = rest.replace(match.value, "")
                }
                rest.trim().takeIf { it.isNotEmpty() }?.let { texts += it }
            }
            else -> Unit
        }
        val failure = message["refusal"].str() ?: root["choices"].arr()?.firstOrNull().obj()?.get("finish_reason").str()
            ?.takeIf { it != "stop" }?.let { "finish_reason=$it" }
        return ParsedImages(refs, texts.joinToString("\n").ifBlank { null }, failure)
    }

    private fun imageUrlOf(element: JsonElement): ImageRef? {
        val obj = element.obj() ?: return ImageRef.fromUrl(element.str())
        val imageUrl = obj["image_url"]
        val url = imageUrl.obj()?.get("url").str() ?: imageUrl.str() ?: obj["url"].str()
        return ImageRef.fromUrl(url) ?: obj["b64_json"].str()?.let { ImageRef.Inline(it, null) }
    }
}
