package com.deeptutor.android.core.model

data class LearningStep(
    val id: String,
    val index: Int,
    val title: String,
    val summary: String,
    val isCompleted: Boolean,
)

data class LearningSession(
    val id: String,
    val topic: String,
    val currentStepIndex: Int,
)
