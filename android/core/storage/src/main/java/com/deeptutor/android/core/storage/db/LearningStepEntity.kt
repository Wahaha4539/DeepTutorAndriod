package com.deeptutor.android.core.storage.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learning_steps")
data class LearningStepEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val stepIndex: Int,
    val title: String,
    val summary: String,
    val isCompleted: Boolean,
)
