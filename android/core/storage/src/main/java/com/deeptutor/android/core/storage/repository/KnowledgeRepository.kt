package com.deeptutor.android.core.storage.repository

import com.deeptutor.android.core.model.KnowledgeBase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface KnowledgeRepository {
    fun observeKnowledgeBases(): Flow<List<KnowledgeBase>>

    suspend fun upsertKnowledgeBase(knowledgeBase: KnowledgeBase)
}

class InMemoryKnowledgeRepository : KnowledgeRepository {
    private val knowledgeBases = MutableStateFlow<List<KnowledgeBase>>(emptyList())

    override fun observeKnowledgeBases(): Flow<List<KnowledgeBase>> = knowledgeBases.asStateFlow()

    override suspend fun upsertKnowledgeBase(knowledgeBase: KnowledgeBase) {
        knowledgeBases.value = knowledgeBases.value.filterNot { it.id == knowledgeBase.id } + knowledgeBase
    }
}
