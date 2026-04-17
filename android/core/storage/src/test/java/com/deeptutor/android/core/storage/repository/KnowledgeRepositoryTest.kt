package com.deeptutor.android.core.storage.repository

import com.deeptutor.android.core.model.KnowledgeBase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class KnowledgeRepositoryTest {
    @Test
    fun `upserted knowledge base appears in stream`() = runTest {
        val repository = InMemoryKnowledgeRepository()
        repository.upsertKnowledgeBase(KnowledgeBase("kb1", "Physics", 1L))

        assertEquals("Physics", repository.observeKnowledgeBases().first().single().name)
    }
}
