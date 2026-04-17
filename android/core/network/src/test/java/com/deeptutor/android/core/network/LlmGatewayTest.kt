package com.deeptutor.android.core.network

import com.deeptutor.android.core.model.ChatCompletionMessage
import com.deeptutor.android.core.storage.settings.AppPreferences
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LlmGatewayTest {
    @Test
    fun `streamChat emits request from preferences and prompt`() = runTest {
        val gateway = FakeLlmGateway()
        val preferences = AppPreferences(
            llmBaseUrl = "https://example.com/v1/",
            llmApiKey = "test-key",
            llmModel = "gpt-4o-mini",
        )

        val responses = gateway.streamChat(
            preferences = preferences,
            messages = listOf(ChatCompletionMessage(role = "user", content = "你好")),
        ).toList()

        assertEquals(1, responses.size)
        assertEquals("https://example.com/v1/", gateway.lastRequest?.baseUrl)
        assertEquals("test-key", gateway.lastRequest?.apiKey)
        assertEquals("gpt-4o-mini", gateway.lastRequest?.body?.model)
        assertEquals("你好", gateway.lastRequest?.body?.messages?.single()?.content)
        assertEquals("stub:gpt-4o-mini:你好", responses.single())
    }
}
