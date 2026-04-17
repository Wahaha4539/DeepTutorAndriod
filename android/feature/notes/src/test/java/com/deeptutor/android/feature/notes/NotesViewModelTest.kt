package com.deeptutor.android.feature.notes

import org.junit.Assert.assertEquals
import org.junit.Test

class NotesViewModelTest {
    @Test
    fun `save from chat creates note draft`() {
        val viewModel = NotesViewModel()
        viewModel.saveFromChat("Key physics summary")

        assertEquals("Key physics summary", viewModel.uiState.value.currentContent)
    }
}
