package com.deeptutor.android.feature.knowledge

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun KnowledgeScreen(uiState: KnowledgeUiState) {
    Column {
        uiState.importStatus?.let { status ->
            Text(status)
        }

        LazyColumn {
            items(uiState.items) { item ->
                Text(item)
            }
        }
    }
}
