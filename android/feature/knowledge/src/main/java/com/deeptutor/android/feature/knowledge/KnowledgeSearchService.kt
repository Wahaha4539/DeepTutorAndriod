package com.deeptutor.android.feature.knowledge

import com.deeptutor.android.core.model.RetrievedChunk

class KnowledgeSearchService {
    fun search(query: String, chunks: List<String>): List<RetrievedChunk> {
        return chunks
            .mapIndexed { index, chunk ->
                RetrievedChunk(
                    chunkId = "chunk-$index",
                    documentId = "doc-1",
                    snippet = chunk,
                    score = if (chunk.contains(query, ignoreCase = true)) 1.0 else 0.0,
                )
            }
            .sortedByDescending { it.score }
    }
}
