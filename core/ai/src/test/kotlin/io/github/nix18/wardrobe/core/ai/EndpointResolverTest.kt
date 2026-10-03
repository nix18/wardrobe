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
    fun validate() {
        assertNull(EndpointResolver.validate("https://api.openai.com/v1"))
        assertNotNull(EndpointResolver.validate(""))
        assertNotNull(EndpointResolver.validate("ftp://x.com"))
        assertNotNull(EndpointResolver.validate("api.openai.com"))
    }
}
