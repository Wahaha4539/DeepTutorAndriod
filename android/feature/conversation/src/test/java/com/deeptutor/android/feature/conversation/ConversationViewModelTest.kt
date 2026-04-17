package com.deeptutor.android.feature.conversation

import com.deeptutor.android.core.model.RetrievedChunk
import com.deeptutor.android.core.network.FakeLlmGateway
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConversationViewModelTest {
    @Test
    fun `send message appends streamed assistant content`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        try {
            val viewModel = ConversationViewModel(FakeLlmGateway())

            viewModel.sendMessage("你好")
            advanceUntilIdle()

            assertEquals("stub:gpt-4o-mini:你好", viewModel.uiState.value.messages.last().content)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `send message injects retrieved knowledge into gateway request`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        try {
            val gateway = FakeLlmGateway()
            val viewModel = ConversationViewModel(
                llmGateway = gateway,
                knowledgeRetriever = {
                    listOf(
                        RetrievedChunk(
                            chunkId = "c1",
                            documentId = "d1",
                            snippet = "Force equals mass times acceleration",
                            score = 1.0,
                        ),
                    )
                },
            )

            viewModel.sendMessage("Explain force")
            advanceUntilIdle()

            val content = gateway.lastRequest?.body?.messages?.single()?.content.orEmpty()
            assertTrue(content.contains("Force equals mass times acceleration"))
            assertTrue(content.contains("Explain force"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}
