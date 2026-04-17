package com.deeptutor.android.core.model

data class KnowledgeBase(
    val id: String,
    val name: String,
    val createdAtEpochMs: Long,
)

data class KnowledgeDocument(
    val id: String,
    val knowledgeBaseId: String,
    val displayName: String,
    val status: String,
)

data class RetrievedChunk(
    val chunkId: String,
    val documentId: String,
    val snippet: String,
    val score: Double,
)
