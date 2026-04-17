package com.deeptutor.android.feature.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class LearningViewModelTest {
    @Test
    fun `view model exposes generated step titles`() {
        val viewModel = LearningViewModel()

        assertEquals(
            listOf(
                "Foundations of Newtonian mechanics",
                "Applying Newtonian mechanics",
                "Reviewing Newtonian mechanics",
            ),
            viewModel.uiState.value.steps.map { it.title },
        )
    }
}
