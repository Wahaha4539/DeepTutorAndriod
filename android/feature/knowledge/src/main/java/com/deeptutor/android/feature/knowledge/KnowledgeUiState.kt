package com.deeptutor.android.feature.knowledge

data class KnowledgeUiState(
    val items: List<String> = emptyList(),
    val importStatus: String? = null,
)
