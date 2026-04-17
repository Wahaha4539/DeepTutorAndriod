package com.deeptutor.android.core.storage.settings

data class AppPreferences(
    val llmBaseUrl: String = "https://api.openai.com/v1/",
    val llmApiKey: String = "",
    val llmModel: String = "gpt-4o-mini",
)
