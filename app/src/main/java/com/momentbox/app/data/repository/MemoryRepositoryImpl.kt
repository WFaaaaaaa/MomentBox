package com.momentbox.app.data.repository

import androidx.room.withTransaction
import com.momentbox.app.core.text.TextUtils
import com.momentbox.app.core.time.Clock
import com.momentbox.app.data.local.MomentBoxDatabase
import com.momentbox.app.data.local.entity.MemoryEntity
import com.momentbox.app.data.local.entity.MemoryTagCrossRef
import com.momentbox.app.data.local.entity.TagEntity
import com.momentbox.app.data.mapper.toDomain
import com.momentbox.app.data.mapper.toEntity
import com.momentbox.app.domain.model.Memory
import com.momentbox.app.domain.model.MemoryStatus
import com.momentbox.app.domain.model.NewMemory
import com.momentbox.app.domain.repository.MemoryRepository
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MemoryRepositoryImpl(
    private val db: MomentBoxDatabase,
    private val clock: Clock,
) : MemoryRepository {

    private val memoryDao get() = db.memoryDao()
    private val tagDao get() = db.tagDao()
    private val categoryDao get() = db.categoryDao()

    override fun observeActive(): Flow<List<Memory>> =
        memoryDao.observeActive().map { rows -> rows.map { it.toDomain() } }

    override fun observeById(id: String): Flow<Memory?> =
        memoryDao.observeById(id).map { rows -> rows.firstOrNull()?.toDomain() }

    override suspend fun countActive(now: Long): Int = memoryDao.countActive(now)

    override suspend fun create(new: NewMemory): String = db.withTransaction {
        val now = clock.now()
        val id = UUID.randomUUID().toString()
        val categoryName = categoryDao.findById(new.categoryId)?.name.orEmpty()
        val tagText = new.tags.joinToString(" ") { it.trim() }

        val entity = MemoryEntity(
            id = id,
            title = new.title.trim(),
            content = new.content.trim(),
            recordType = new.recordType.name,
            categoryId = new.categoryId,
            status = MemoryStatus.ACTIVE.name,
            isPinned = false,
            createdAt = now,
            updatedAt = now,
            expiresAt = new.expiresAt,
            archivedAt = null,
            reminderAt = new.reminderAt,
            reminderEnabled = new.reminderEnabled,
            trashedAt = null,
            searchText = TextUtils.buildSearchText(new.title, new.content, tagText, categoryName),
            summary = TextUtils.summaryOf(new.content.ifBlank { new.title }),
        )
        memoryDao.insert(entity)

        new.tags.asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .forEach { raw ->
                val tag = tagDao.upsert(
                    TagEntity(
                        id = UUID.randomUUID().toString(),
                        name = raw,
                        normalized = raw.lowercase(),
                        usageCount = 1,
                        createdAt = now,
                    ),
                )
                tagDao.link(MemoryTagCrossRef(memoryId = id, tagId = tag.id))
            }

        id
    }

    override suspend fun update(memory: Memory) = db.withTransaction {
        val now = clock.now()
        val categoryName = categoryDao.findById(memory.categoryId)?.name.orEmpty()
        val updated = memory.copy(updatedAt = now)
        memoryDao.update(
            updated.toEntity(
                searchText = TextUtils.buildSearchText(
                    updated.title,
                    updated.content,
                    categoryName,
                ),
            ),
        )
    }

    override suspend fun archiveExpired(now: Long): Int = memoryDao.archiveExpired(now)

    override suspend fun trash(id: String, now: Long) = memoryDao.trash(id, now)

    override suspend fun restore(id: String) = memoryDao.restore(id, clock.now())

    override suspend fun deletePermanently(id: String) = memoryDao.deleteById(id)

    override suspend fun setPinned(id: String, pinned: Boolean) =
        memoryDao.setPinned(id, pinned, clock.now())

    override suspend fun extendExpiry(id: String, newExpiresAt: Long?, now: Long) =
        memoryDao.updateExpiry(id, newExpiresAt, now)

    override suspend fun clearAllForDebug() {
        db.clearAllTables()
    }
}
