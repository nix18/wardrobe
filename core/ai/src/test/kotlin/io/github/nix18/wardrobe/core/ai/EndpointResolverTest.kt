package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.ApiFormat
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class EndpointResolverTest {

    @Test
    fun chatCompletions_appendsPath() {
        assertEquals(
            "https://api.openai.com/v1/chat/completions",
            EndpointResolver.chatEndpoint("https://api.openai.com/v1", ApiFormat.CHAT_COMPLETIONS),
        )
        assertEquals(
            "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions",
            EndpointResolver.chatEndpoint("https://dashscope.aliyuncs.com/compatible-mode/v1/", ApiFormat.CHAT_COMPLETIONS),
        )
    }

    @Test
    fun hostOnly_getsV1() {
        assertEquals(
            "https://api.deepseek.com/v1/chat/completions",
            EndpointResolver.chatEndpoint("https://api.deepseek.com", ApiFormat.CHAT_COMPLETIONS),
        )
        assertEquals(
            "http://192.168.1.2:11434/v1/responses",
            EndpointResolver.chatEndpoint("http://192.168.1.2:11434/", ApiFormat.RESPONSES),
        )
    }

    @Test
    fun fullEndpoint_keptAsIs() {
        assertEquals(
            "https://gw.example.com/openai/chat/completions",
            EndpointResolver.chatEndpoint("https://gw.example.com/openai/chat/completions", ApiFormat.CHAT_COMPLETIONS),
        )
        assertEquals(
            "https://gw.example.com/custom/path",
            EndpointResolver.chatEndpoint("https://gw.example.com/custom/path#", ApiFormat.CHAT_COMPLETIONS),
        )
    }

    @Test
    fun anthropicMessages() {
        assertEquals(
            "https://api.anthropic.com/v1/messages",
            EndpointResolver.chatEndpoint("https://api.anthropic.com", ApiFormat.ANTHROPIC_MESSAGES),
        )
        assertEquals(
            "https://api.deepseek.com/anthropic/v1/messages",
            EndpointResolver.chatEndpoint("https://api.deepseek.com/anthropic", ApiFormat.ANTHROPIC_MESSAGES),
        )
        assertEquals(
            "https://proxy.example.com/v1/messages",
            EndpointResolver.chatEndpoint("https://proxy.example.com/v1", ApiFormat.ANTHROPIC_MESSAGES),
        )
    }

    @Test
    fun modelsEndpoint() {
        assertEquals("https://api.openai.com/v1/models", EndpointResolver.modelsEndpoint("https://api.openai.com/v1", ApiFormat.RESPONSES))
        assertEquals("https://api.anthropic.com/v1/models", EndpointResolver.modelsEndpoint("https://api.anthropic.com", ApiFormat.ANTHROPIC_MESSAGES))
        assertEquals(
            "https://x.com/v1/models",
            EndpointResolver.modelsEndpoint("https://x.com/v1/chat/completions", ApiFormat.CHAT_COMPLETIONS),
        )
    }

    @Test
    fun imageEndpoints() {
        assertEquals(
            "https://ark.cn-beijing.volces.com/api/v3/images/generations",
            EndpointResolver.imageEndpoint("https://ark.cn-beijing.volces.com/api/v3", ApiFormat.ARK_IMAGES, "m", hasImages = true),
        )
        assertEquals(
            "https://api.openai.com/v1/images/edits",
            EndpointResolver.imageEndpoint("https://api.openai.com", ApiFormat.OPENAI_IMAGES, "gpt-image-1", hasImages = true),
        )
        assertEquals(
            "https://api.openai.com/v1/images/generations",
            EndpointResolver.imageEndpoint("https://api.openai.com/v1/images/edits", ApiFormat.OPENAI_IMAGES, "gpt-image-1", hasImages = false),
        )
        assertEquals(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-image:generateContent",
            EndpointResolver.imageEndpoint("https://generativelanguage.googleapis.com", ApiFormat.GEMINI_IMAGE, "models/gemini-2.5-flash-image", true),
        )
        assertEquals(
            "https://proxy.example.com/gemini/v1beta/models/g:generateContent",
            EndpointResolver.imageEndpoint("https://proxy.example.com/gemini/v1beta/", ApiFormat.GEMINI_IMAGE, "g", true),
        )
        val dashScope = "https://dashscope.aliyuncs.com/api/v1/services/aigc/multimodal-generation/generation"
        assertEquals(dashScope, EndpointResolver.imageEndpoint("https://dashscope.aliyuncs.com/api/v1", ApiFormat.DASHSCOPE_IMAGE, "m", true))
        assertEquals(dashScope, EndpointResolver.imageEndpoint("https://dashscope.aliyuncs.com", ApiFormat.DASHSCOPE_IMAGE, "m", true))
        // 用户填了对话用的兼容模式地址，也能换算到原生接口
        assertEquals(dashScope, EndpointResolver.imageEndpoint("https://dashscope.aliyuncs.com/compatible-mode/v1", ApiFormat.DASHSCOPE_IMAGE, "m", true))
        assertEquals(
            "https://openrouter.ai/api/v1/chat/completions",
            EndpointResolver.imageEndpoint("https://openrouter.ai/api/v1", ApiFormat.CHAT_IMAGE, "m", true),
        )
        assertEquals("https://gw.example.com/x", EndpointResolver.imageEndpoint("https://gw.example.com/x#", ApiFormat.ARK_IMAGES, "m", true))
        assertEquals(
            "https://generativelanguage.googleapis.com/v1beta/models",
            EndpointResolver.modelsEndpoint("https://generativelanguage.googleapis.com", ApiFormat.GEMINI_IMAGE),
        )
        assertNull(EndpointResolver.modelsEndpoint("https://dashscope.aliyuncs.com/api/v1", ApiFormat.DASHSCOPE_IMAGE))
    }

    @Test
    fun validate() {
        assertNull(EndpointResolver.validate("https://api.openai.com/v1"))
        assertNotNull(EndpointResolver.validate(""))
        assertNotNull(EndpointResolver.validate("ftp://x.com"))
        assertNotNull(EndpointResolver.validate("api.openai.com"))
    }
}
