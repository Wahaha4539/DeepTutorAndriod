package com.deeptutor.android.core.model

import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatCompletionMessage>,
    val stream: Boolean = true,
)

@Serializable
data class ChatCompletionMessage(
    val role: String,
    val content: String,
)
