package com.deeptutor.android.core.storage.repository

import com.deeptutor.android.core.model.ChatSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionRepositoryTest {
    @Test
    fun `created session appears in session stream`() = runTest {
        val repository = InMemorySessionRepository()
        repository.upsertSession(ChatSession("s1", "New Chat", 1L, 1L))

        assertEquals(1, repository.observeSessions().first().size)
    }
}
