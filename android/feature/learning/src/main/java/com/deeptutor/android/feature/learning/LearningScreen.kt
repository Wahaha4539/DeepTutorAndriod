package com.deeptutor.android.feature.learning

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun LearningScreen(uiState: LearningUiState) {
    Column {
        Text("学习主题：${uiState.topic}")

        LazyColumn {
            items(uiState.steps) { step ->
                Text(step.title)
            }
        }
    }
}
