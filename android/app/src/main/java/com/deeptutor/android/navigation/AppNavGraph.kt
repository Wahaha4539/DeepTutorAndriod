package com.deeptutor.android.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.deeptutor.android.feature.conversation.ConversationScreen
import com.deeptutor.android.feature.knowledge.KnowledgeScreen
import com.deeptutor.android.feature.knowledge.KnowledgeUiState
import com.deeptutor.android.feature.learning.LearningScreen
import com.deeptutor.android.feature.learning.LearningViewModel
import com.deeptutor.android.feature.notes.NotesScreen
import com.deeptutor.android.feature.notes.NotesUiState
import com.deeptutor.android.feature.persona.PersonaScreen

@Composable
fun AppNavGraph() {
    val learningViewModel = LearningViewModel()

    Column {
        ConversationScreen()
        KnowledgeScreen(uiState = KnowledgeUiState())
        LearningScreen(uiState = learningViewModel.uiState.value)
        NotesScreen(uiState = NotesUiState(currentContent = "来自聊天的学习摘记"))
        PersonaScreen()
    }
}
