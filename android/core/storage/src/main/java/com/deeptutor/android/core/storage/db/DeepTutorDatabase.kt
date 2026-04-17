package com.deeptutor.android.core.storage.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SessionEntity::class,
        MessageEntity::class,
        KnowledgeBaseEntity::class,
        KnowledgeDocumentEntity::class,
        DocumentChunkEntity::class,
        LearningSessionEntity::class,
        LearningStepEntity::class,
        NoteEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class DeepTutorDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao

    abstract fun messageDao(): MessageDao

    abstract fun knowledgeDao(): KnowledgeDao
}
