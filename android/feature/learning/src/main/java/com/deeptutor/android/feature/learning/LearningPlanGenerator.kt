package com.deeptutor.android.feature.learning

import com.deeptutor.android.core.model.LearningStep

class LearningPlanGenerator {
    fun generate(topic: String): List<LearningStep> = listOf(
        LearningStep("step-1", 1, "Foundations of $topic", "Learn the core ideas.", false),
        LearningStep("step-2", 2, "Applying $topic", "Work through examples.", false),
        LearningStep("step-3", 3, "Reviewing $topic", "Summarize and self-check.", false),
    )
}
