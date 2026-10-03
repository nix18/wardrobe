package io.github.nix18.wardrobe.core.ai

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject

/** 宽松的 JSON 配置：容忍注释、尾逗号、未加引号的键（模型输出常见问题） */
@OptIn(ExperimentalSerializationApi::class)
val LenientJson: Json = Json {
    isLenient = true
    ignoreUnknownKeys = true
    allowTrailingComma = true
    allowComments = true
    coerceInputValues = true
    explicitNulls = false
}

internal fun JsonElement?.asObjectOrNull(): JsonObject? = this as? JsonObject

internal fun JsonElement?.asArrayOrNull(): JsonArray? = this as? JsonArray

/** 取字符串（数字/布尔也转为字符串），null/对象/数组返回 null */
internal fun JsonElement?.asStringOrNull(): String? = when (this) {
    null, JsonNull -> null
    is JsonPrimitive -> content
    else -> null
}

internal fun JsonElement?.asIntOrNull(): Int? = (this as? JsonPrimitive)?.let { it.intOrNull ?: it.doubleOrNull?.toInt() }

internal fun JsonElement?.asDoubleOrNull(): Double? = (this as? JsonPrimitive)?.let { p ->
    p.doubleOrNull ?: p.content.trim().removeSuffix("%").toDoubleOrNull()?.let { v ->
        if (p.content.trim().endsWith("%")) v / 100.0 else v
    }
}

internal fun JsonElement?.asBooleanOrNull(): Boolean? {
    val p = this as? JsonPrimitive ?: return null
    p.booleanOrNull?.let { return it }
    return when (p.content.trim().lowercase()) {
        "true", "yes", "y", "1", "是", "相同", "一致", "同一件", "same" -> true
        "false", "no", "n", "0", "否", "不同", "不一致", "不是", "different" -> false
        else -> null
    }
}

/** 按候选键名依次查找（大小写不敏感） */
internal fun JsonObject.firstOf(vararg keys: String): JsonElement? {
    for (k in keys) {
        this[k]?.let { if (it != JsonNull) return it }
    }
    val lowered = entries.associateBy({ it.key.lowercase() }, { it.value })
    for (k in keys) {
        lowered[k.lowercase()]?.let { if (it != JsonNull) return it }
    }
    return null
}

/** 把字符串或数组统一为字符串列表；字符串会按常见分隔符拆分 */
internal fun JsonElement?.asStringList(): List<String> = when (this) {
    null, JsonNull -> emptyList()
    is JsonArray -> flatMap { el ->
        when (el) {
            is JsonPrimitive -> listOf(el.content)
            is JsonObject -> listOfNotNull(el.firstOf("name", "value", "label").asStringOrNull())
            else -> emptyList()
        }
    }
    is JsonPrimitive -> content.split(',', '，', '、', '/', ';', '；', '|').map { it.trim() }
    is JsonObject -> emptyList()
}.map { it.trim() }.filter { it.isNotEmpty() && !it.equals("null", true) && it != "无" && it != "未知" && it != "-" }

internal object ErrorMessages {
    /** 从各家服务的错误体里提取可读信息 */
    fun extract(body: String): String {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return ""
        val obj = runCatching { LenientJson.parseToJsonElement(trimmed).jsonObject }.getOrNull()
            ?: return trimmed.take(300)
        val error = obj["error"]
        val fromError = when (error) {
            is JsonObject -> error.firstOf("message", "msg", "detail").asStringOrNull()
                ?: error.firstOf("code", "type").asStringOrNull()
            is JsonPrimitive -> error.content
            else -> null
        }
        return fromError
            ?: obj.firstOf("message", "msg", "detail", "error_msg").asStringOrNull()
            ?: trimmed.take(300)
    }
}
