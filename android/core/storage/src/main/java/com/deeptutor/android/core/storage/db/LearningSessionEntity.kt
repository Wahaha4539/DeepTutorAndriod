package com.deeptutor.android.core.storage.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learning_sessions")
data class LearningSessionEntity(
    @PrimaryKey val id: String,
    val topic: String,
    val currentStepIndex: Int,
)
