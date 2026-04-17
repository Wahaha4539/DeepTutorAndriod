package com.deeptutor.android.feature.persona

import org.junit.Assert.assertTrue
import org.junit.Test

class PersonaPromptDecoratorTest {
    @Test
    fun `decorator prefixes tutoring style instructions`() {
        val prompt = PersonaPromptDecorator().decorate(
            basePrompt = "Explain inertia",
            personaLabel = "Patient Tutor",
        )

        assertTrue(prompt.contains("Patient Tutor"))
    }
}
