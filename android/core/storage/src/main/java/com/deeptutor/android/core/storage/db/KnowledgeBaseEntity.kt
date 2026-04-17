package com.deeptutor.android.core.storage.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "knowledge_bases")
data class KnowledgeBaseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAtEpochMs: Long,
)
