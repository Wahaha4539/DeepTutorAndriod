package com.deeptutor.android.feature.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deeptutor.android.core.model.ChatCompletionMessage
import com.deeptutor.android.core.model.ChatMessage
import com.deeptutor.android.core.model.MessageRole
import com.deeptutor.android.core.model.MessageStatus
import com.deeptutor.android.core.model.RetrievedChunk
import com.deeptutor.android.core.network.LlmGateway
import com.deeptutor.android.core.storage.settings.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConversationViewModel(
    private val llmGateway: LlmGateway,
    private val knowledgeRetriever: suspend (String) -> List<RetrievedChunk> = { emptyList() },
    private val contextAssembler: ConversationContextAssembler = ConversationContextAssembler(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    fun sendMessage(input: String) {
        viewModelScope.launch {
            val knowledgePrompt = contextAssembler.buildKnowledgePrompt(
                userInput = input,
                chunks = knowledgeRetriever(input),
            )

            val assistantMessage = ChatMessage(
                id = "assistant-1",
                sessionId = "session-1",
                role = MessageRole.ASSISTANT,
                content = "",
                status = MessageStatus.STREAMING,
                createdAtEpochMs = 1L,
            )

            _uiState.value = ConversationUiState(
                messages = listOf(assistantMessage),
                isStreaming = true,
            )

            llmGateway.streamChat(
                preferences = AppPreferences(),
                messages = listOf(ChatCompletionMessage(role = "user", content = knowledgePrompt)),
            ).collect { chunk ->
                _uiState.update { state ->
                    val lastMessage = state.messages.last()
                    state.copy(
                        messages = state.messages.dropLast(1) + lastMessage.copy(
                            content = lastMessage.content + chunk,
                        ),
                    )
                }
            }

            _uiState.update { state ->
                val lastMessage = state.messages.last()
                state.copy(
                    isStreaming = false,
                    messages = state.messages.dropLast(1) + lastMessage.copy(
                        status = MessageStatus.COMPLETE,
                    ),
                )
            }
        }
    }
}
