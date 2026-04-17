package com.deeptutor.android.feature.notes

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NotesUiState(
    val currentContent: String = "",
)

class NotesViewModel {
    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    fun saveFromChat(content: String) {
        _uiState.value = NotesUiState(currentContent = content)
    }
}
