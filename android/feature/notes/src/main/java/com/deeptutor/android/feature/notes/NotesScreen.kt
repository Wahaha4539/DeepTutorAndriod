package com.deeptutor.android.feature.notes

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun NotesScreen(uiState: NotesUiState) {
    Column {
        Text("学习笔记")
        Text(uiState.currentContent)
    }
}
