package com.deeptutor.android.feature.conversation

import com.deeptutor.android.core.model.RetrievedChunk

class ConversationContextAssembler {
    fun buildKnowledgePrompt(userInput: String, chunks: List<RetrievedChunk>): String {
        if (chunks.isEmpty()) {
            return userInput
        }

        val context = chunks.joinToString(separator = "\n") { "- ${it.snippet}" }
        return "Use the following local knowledge base excerpts to answer.\n$context\n\nQuestion: $userInput"
    }
}
