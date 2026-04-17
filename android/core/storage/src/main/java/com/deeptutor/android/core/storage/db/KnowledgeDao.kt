package com.deeptutor.android.core.storage.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KnowledgeDao {
    @Query("SELECT * FROM knowledge_bases ORDER BY createdAtEpochMs DESC")
    fun observeKnowledgeBases(): Flow<List<KnowledgeBaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKnowledgeBase(knowledgeBase: KnowledgeBaseEntity)
}
