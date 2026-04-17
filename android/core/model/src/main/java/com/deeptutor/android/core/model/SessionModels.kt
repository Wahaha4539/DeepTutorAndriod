package com.deeptutor.android.core.model

enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM,
}

enum class MessageStatus {
    COMPLETE,
    STREAMING,
    FAILED,
}

data class ChatSession(
    val id: String,
    val title: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

data class ChatMessage(
    val id: String,
    val sessionId: String,
    val role: MessageRole,
    val content: String,
    val status: MessageStatus,
    val createdAtEpochMs: Long,
)
