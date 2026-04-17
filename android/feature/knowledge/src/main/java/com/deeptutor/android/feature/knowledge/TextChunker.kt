package com.deeptutor.android.feature.knowledge

class TextChunker(
    private val maxChars: Int,
) {
    fun chunk(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        return text.chunked(maxChars)
    }
}
