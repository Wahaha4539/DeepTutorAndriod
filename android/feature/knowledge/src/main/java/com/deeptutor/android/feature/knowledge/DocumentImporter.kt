package com.deeptutor.android.feature.knowledge

data class ImportedDocument(
    val displayName: String,
    val text: String,
)

class DocumentImporter {
    fun importPlainText(displayName: String, text: String): ImportedDocument {
        return ImportedDocument(
            displayName = displayName,
            text = text.trim(),
        )
    }
}
