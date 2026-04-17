package com.deeptutor.android.feature.learning

import androidx.lifecycle.ViewModel
import com.deeptutor.android.core.model.LearningStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LearningUiState(
    val topic: String = "Newtonian mechanics",
    val steps: List<LearningStep> = emptyList(),
)

class LearningViewModel(
    private val planGenerator: LearningPlanGenerator = LearningPlanGenerator(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        LearningUiState(
            steps = planGenerator.generate("Newtonian mechanics"),
        ),
    )
    val uiState: StateFlow<LearningUiState> = _uiState.asStateFlow()
}
