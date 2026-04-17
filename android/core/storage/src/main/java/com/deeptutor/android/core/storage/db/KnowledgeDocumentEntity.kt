package com.deeptutor.android.core.storage.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "knowledge_documents",
    foreignKeys = [
        ForeignKey(
            entity = KnowledgeBaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["knowledgeBaseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("knowledgeBaseId")],
)
data class KnowledgeDocumentEntity(
    @PrimaryKey val id: String,
    val knowledgeBaseId: String,
    val displayName: String,
    val status: String,
)
