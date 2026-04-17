package com.deeptutor.android.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SessionModelsTest {
    @Test
    fun `pending assistant message exposes incomplete status`() {
        val message = ChatMessage(
            id = "m1",
            sessionId = "s1",
            role = MessageRole.ASSISTANT,
            content = "partial",
            status = MessageStatus.STREAMING,
            createdAtEpochMs = 1L,
        )

        assertEquals(MessageStatus.STREAMING, message.status)
    }
}
