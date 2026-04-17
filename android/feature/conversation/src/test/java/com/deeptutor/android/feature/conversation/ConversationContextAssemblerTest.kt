package com.deeptutor.android.feature.conversation

import com.deeptutor.android.core.model.RetrievedChunk
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationContextAssemblerTest {
    @Test
    fun `assembler embeds retrieved snippets into prompt context`() {
        val prompt = ConversationContextAssembler().buildKnowledgePrompt(
            userInput = "Explain force",
            chunks = listOf(
                RetrievedChunk(
                    chunkId = "c1",
                    documentId = "d1",
                    snippet = "Force equals mass times acceleration",
                    score = 1.0,
                ),
            ),
        )

        assertTrue(prompt.contains("Force equals mass times acceleration"))
    }
}
