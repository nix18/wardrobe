package io.github.nix18.wardrobe.core.ai

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

/**
 * 从模型的自由文本中稳健地提取 JSON 对象。依次尝试：
 * 1. 去掉 `<think>...</think>` 推理段落；
 * 2. 整段文本直接解析；
 * 3. Markdown 代码块 ```json ... ```；
 * 4. 扫描第一个配平的 `{...}`（正确处理字符串中的括号与转义）。
 */
object JsonExtractor {

    private val thinkBlock = Regex("(?s)<think>.*?</think>")
    private val fence = Regex("(?s)```(?:json|JSON)?\\s*(.*?)```")

    fun extractObject(text: String?): JsonObject? {
        if (text.isNullOrBlank()) return null
        val cleaned = stripThinking(text).trim()
        if (cleaned.isEmpty()) return null

        tryParse(cleaned)?.let { return it }
        fence.findAll(cleaned).forEach { match ->
            tryParse(match.groupValues[1].trim())?.let { return it }
        }
        var start = cleaned.indexOf('{')
        while (start >= 0) {
            val end = findMatchingBrace(cleaned, start)
            if (end > start) {
                tryParse(cleaned.substring(start, end + 1))?.let { return it }
            }
            start = cleaned.indexOf('{', start + 1)
        }
        return null
    }

    internal fun stripThinking(text: String): String {
        var result = thinkBlock.replace(text, "")
        // 只有结束标签（开头被截断）的情况
        val endTag = result.indexOf("</think>")
        if (endTag >= 0) result = result.substring(endTag + "</think>".length)
        return result
    }

    private fun tryParse(candidate: String): JsonObject? {
        if (!candidate.startsWith("{")) return null
        return runCatching { LenientJson.parseToJsonElement(candidate).jsonObject }.getOrNull()
    }

    /** 返回与 [start] 处 `{` 配对的 `}` 下标，找不到返回 -1 */
    internal fun findMatchingBrace(text: String, start: Int): Int {
        var depth = 0
        var inString = false
        var quote = '"'
        var escaped = false
        for (i in start until text.length) {
            val c = text[i]
            if (inString) {
                when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == quote -> inString = false
                }
                continue
            }
            when (c) {
                '"', '\'' -> {
                    inString = true
                    quote = c
                }
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }
}
