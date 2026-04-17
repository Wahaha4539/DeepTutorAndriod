package com.deeptutor.android.feature.conversation

import com.deeptutor.android.core.model.ChatMessage

data class ConversationUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isStreaming: Boolean = false,
)
