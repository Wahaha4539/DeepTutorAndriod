package com.deeptutor.android.core.storage.repository

import com.deeptutor.android.core.model.ChatSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SessionRepository {
    fun observeSessions(): Flow<List<ChatSession>>

    suspend fun upsertSession(session: ChatSession)
}

class InMemorySessionRepository : SessionRepository {
    private val sessions = MutableStateFlow<List<ChatSession>>(emptyList())

    override fun observeSessions(): Flow<List<ChatSession>> = sessions.asStateFlow()

    override suspend fun upsertSession(session: ChatSession) {
        sessions.value = sessions.value.filterNot { it.id == session.id } + session
    }
}
