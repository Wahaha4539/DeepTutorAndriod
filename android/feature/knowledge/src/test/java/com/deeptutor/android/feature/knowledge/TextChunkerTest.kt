package com.deeptutor.android.feature.knowledge

import org.junit.Assert.assertEquals
import org.junit.Test

class TextChunkerTest {
    @Test
    fun `chunker splits long text into bounded chunks`() {
        val chunker = TextChunker(maxChars = 10)
        val chunks = chunker.chunk("abcdefghij12345")

        assertEquals(listOf("abcdefghij", "12345"), chunks)
    }
}
