package com.deeptutor.android.core.network

import com.deeptutor.android.core.model.ChatCompletionMessage
import com.deeptutor.android.core.model.ChatCompletionRequest
import com.deeptutor.android.core.storage.settings.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface LlmGateway {
    fun streamChat(
        preferences: AppPreferences,
        messages: List<ChatCompletionMessage>,
    ): Flow<String>
}

data class GatewayStreamRequest(
    val baseUrl: String,
    val apiKey: String,
    val body: ChatCompletionRequest,
)

class FakeLlmGateway : LlmGateway {
    var lastRequest: GatewayStreamRequest? = null
        private set

    override fun streamChat(
        preferences: AppPreferences,
        messages: List<ChatCompletionMessage>,
    ): Flow<String> = flow {
        val request = GatewayStreamRequest(
            baseUrl = preferences.llmBaseUrl,
            apiKey = preferences.llmApiKey,
            body = ChatCompletionRequest(
                model = preferences.llmModel,
                messages = messages,
            ),
        )
        lastRequest = request
        emit("stub:${request.body.model}:${messages.joinToString(separator = " ") { it.content }}")
    }
}
