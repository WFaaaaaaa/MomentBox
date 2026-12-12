package com.momentbox.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.momentbox.app.data.local.entity.AttachmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttachmentDao {

    @Query("SELECT * FROM attachment WHERE memoryId = :memoryId ORDER BY sortOrder ASC")
    fun observeByMemory(memoryId: String): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachment WHERE memoryId = :memoryId ORDER BY sortOrder ASC")
    suspend fun getByMemory(memoryId: String): List<AttachmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AttachmentEntity>)

    @Query("DELETE FROM attachment WHERE memoryId = :memoryId")
    suspend fun deleteByMemory(memoryId: String)

    @Query("DELETE FROM attachment WHERE id = :id")
    suspend fun deleteById(id: String)
}
