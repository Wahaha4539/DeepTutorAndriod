package com.deeptutor.android.feature.knowledge

import com.deeptutor.android.core.model.KnowledgeBase
import com.deeptutor.android.core.storage.repository.InMemoryKnowledgeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KnowledgeViewModelTest {
    @Test
    fun `knowledge bases from repository appear in ui state`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        try {
            val repository = InMemoryKnowledgeRepository()
            val viewModel = KnowledgeViewModel(repository)

            repository.upsertKnowledgeBase(KnowledgeBase("kb1", "Physics", 1L))
            advanceUntilIdle()

            assertEquals(listOf("Physics"), viewModel.uiState.value.items)
            assertNull(viewModel.uiState.value.importStatus)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
