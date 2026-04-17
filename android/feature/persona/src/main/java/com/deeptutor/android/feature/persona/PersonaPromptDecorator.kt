package com.deeptutor.android.feature.persona

class PersonaPromptDecorator {
    fun decorate(basePrompt: String, personaLabel: String): String {
        return "Tutor style: $personaLabel\n\n$basePrompt"
    }
}
