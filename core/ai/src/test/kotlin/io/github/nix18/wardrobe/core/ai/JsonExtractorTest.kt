package io.github.nix18.wardrobe.core.ai

import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JsonExtractorTest {

    private fun value(text: String, key: String = "a") = JsonExtractor.extractObject(text)?.get(key)?.jsonPrimitive?.content

    @Test
    fun plainJson() = assertEquals("1", value("""{"a": 1}"""))

    @Test
    fun fencedJson() = assertEquals("x", value("这是结果：\n```json\n{\"a\": \"x\"}\n```\n希望有帮助"))

    @Test
    fun thinkBlockRemoved() = assertEquals("2", value("<think>先想想 {\"a\": 9}</think>\n{\"a\": 2}"))

    @Test
    fun truncatedThinkStart() = assertEquals("3", value("推理过程…… {\"a\": 8}</think>{\"a\": 3}"))

    @Test
    fun embeddedInProse_withBracesInsideStrings() =
        assertEquals("b}c", value("好的，输出如下 {\"a\": \"b}c\", \"n\": {\"x\": 1}} 以上"))

    @Test
    fun trailingCommaAndComments() = assertEquals("1", value("{\"a\": 1, // 注释\n}"))

    @Test
    fun skipsInvalidCandidate() = assertEquals("ok", value("{bad json here} {\"a\": \"ok\"}"))

    @Test
    fun noJson() {
        assertNull(JsonExtractor.extractObject("没有 JSON"))
        assertNull(JsonExtractor.extractObject(""))
        assertNull(JsonExtractor.extractObject(null))
    }
}
