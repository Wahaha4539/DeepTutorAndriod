package com.deeptutor.android.feature.knowledge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deeptutor.android.core.storage.repository.KnowledgeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class KnowledgeViewModel(
    private val knowledgeRepository: KnowledgeRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(KnowledgeUiState())
    val uiState: StateFlow<KnowledgeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            knowledgeRepository.observeKnowledgeBases().collect { knowledgeBases ->
                _uiState.update { state ->
                    state.copy(items = knowledgeBases.map { it.name })
                }
            }
        }
    }
}
