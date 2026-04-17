package com.deeptutor.android.feature.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class LearningPlanGeneratorTest {
    @Test
    fun `generator creates three ordered steps`() {
        val generator = LearningPlanGenerator()
        val steps = generator.generate("Newtonian mechanics")

        assertEquals(3, steps.size)
        assertEquals(1, steps.first().index)
    }
}
