package com.momentbox.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.momentbox.app.data.local.MemoryRow
import com.momentbox.app.data.local.entity.MemoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {

    /**
     * 首页/时间线用的有效记忆。
     * 注意：这里只按 status 过滤，是否真的没过期由上层结合 now 判定，
     * 这样即使归档任务没跑过，界面也不会展示过期记录。
     */
    @Query(
        """
        SELECT m.*,
            (SELECT a.relativePath FROM attachment a
              WHERE a.memoryId = m.id AND a.kind = 'IMAGE'
              ORDER BY a.sortOrder ASC LIMIT 1) AS coverPath
        FROM memory m
        WHERE m.status = 'ACTIVE'
        ORDER BY m.isPinned DESC, m.createdAt DESC
        """,
    )
    fun observeActive(): Flow<List<MemoryRow>>

    @Query(
        """
        SELECT m.*,
            (SELECT a.relativePath FROM attachment a
              WHERE a.memoryId = m.id AND a.kind = 'IMAGE'
              ORDER BY a.sortOrder ASC LIMIT 1) AS coverPath
        FROM memory m
        WHERE m.id = :id
        LIMIT 1
        """,
    )
    fun observeById(id: String): Flow<MemoryRow?>

    @Query("SELECT * FROM memory WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): MemoryEntity?

    @Query(
        """
        SELECT COUNT(*) FROM memory
        WHERE status = 'ACTIVE' AND (expiresAt IS NULL OR expiresAt > :now)
        """,
    )
    suspend fun countActive(now: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: MemoryEntity)

    @Update
    suspend fun update(entity: MemoryEntity)

    /**
     * 归档扫描：幂等。只有 status 仍为 ACTIVE 且确实到期的行会被改动，
     * 重复执行不会刷新已有的 archivedAt。
     */
    @Query(
        """
        UPDATE memory
        SET status = 'ARCHIVED', archivedAt = :now, updatedAt = :now
        WHERE status = 'ACTIVE' AND expiresAt IS NOT NULL AND expiresAt <= :now
        """,
    )
    suspend fun archiveExpired(now: Long): Int

    @Query("UPDATE memory SET status = 'TRASHED', trashedAt = :now, updatedAt = :now WHERE id = :id")
    suspend fun trash(id: String, now: Long)

    @Query("UPDATE memory SET status = 'ACTIVE', trashedAt = NULL, updatedAt = :now WHERE id = :id")
    suspend fun restore(id: String, now: Long)

    @Query("DELETE FROM memory WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE memory SET isPinned = :pinned, updatedAt = :now WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean, now: Long)

    @Query("UPDATE memory SET expiresAt = :expiresAt, status = 'ACTIVE', archivedAt = NULL, updatedAt = :now WHERE id = :id")
    suspend fun updateExpiry(id: String, expiresAt: Long?, now: Long)

    @Query("DELETE FROM memory")
    suspend fun deleteAll()
}
