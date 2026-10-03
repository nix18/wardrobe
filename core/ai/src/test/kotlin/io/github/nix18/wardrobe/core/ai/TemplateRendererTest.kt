package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.ai.prompt.TemplateRenderer
import org.junit.Test
import kotlin.test.assertEquals

class TemplateRendererTest {

    @Test
    fun replacesKnownAndBlanksUnknown() {
        val out = TemplateRenderer.render("A={{ a }}, B={{b}}, C={{missing}}", mapOf("a" to "1", "b" to "2"))
        assertEquals("A=1, B=2, C=", out)
    }

    @Test
    fun collapsesBlankLines() {
        val out = TemplateRenderer.render("x\n{{hint}}\n\n\ny", mapOf("hint" to ""))
        assertEquals("x\n\ny", out)
    }

    @Test
    fun placeholders() {
        assertEquals(setOf("a", "b_c"), TemplateRenderer.placeholders("{{a}} {{ b_c }} {single}"))
    }
}
