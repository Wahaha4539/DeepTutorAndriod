package com.deeptutor.android.feature.knowledge

import org.junit.Assert.assertEquals
import org.junit.Test

class KnowledgeSearchServiceTest {
    @Test
    fun `search ranks chunks containing the query higher`() {
        val service = KnowledgeSearchService()
        val results = service.search(
            query = "force",
            chunks = listOf("mass and force", "banana and apple"),
        )

        assertEquals("mass and force", results.first().snippet)
    }
}
