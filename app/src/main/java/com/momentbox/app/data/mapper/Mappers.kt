package com.momentbox.app.data.mapper

import com.momentbox.app.core.text.TextUtils
import com.momentbox.app.data.local.MemoryRow
import com.momentbox.app.data.local.entity.CategoryEntity
import com.momentbox.app.data.local.entity.MemoryEntity
import com.momentbox.app.domain.model.Category
import com.momentbox.app.domain.model.Memory
import com.momentbox.app.domain.model.MemoryStatus
import com.momentbox.app.domain.model.RecordType

fun MemoryEntity.toDomain(coverPath: String? = null): Memory = Memory(
    id = id,
    title = title,
    content = content,
    recordType = RecordType.fromStorage(recordType),
    categoryId = categoryId,
    status = MemoryStatus.fromStorage(status),
    isPinned = isPinned,
    createdAt = createdAt,
    updatedAt = updatedAt,
    expiresAt = expiresAt,
    archivedAt = archivedAt,
    reminderAt = reminderAt,
    reminderEnabled = reminderEnabled,
    trashedAt = trashedAt,
    summary = summary,
    coverPath = coverPath,
)

fun MemoryRow.toDomain(): Memory = memory.toDomain(coverPath)

/** 搜索聚合列由调用方先算好传入，因为需要分类名与标签。 */
fun Memory.toEntity(searchText: String): MemoryEntity = MemoryEntity(
    id = id,
    title = title,
    content = content,
    recordType = recordType.name,
    categoryId = categoryId,
    status = status.name,
    isPinned = isPinned,
    createdAt = createdAt,
    updatedAt = updatedAt,
    expiresAt = expiresAt,
    archivedAt = archivedAt,
    reminderAt = reminderAt,
    reminderEnabled = reminderEnabled,
    trashedAt = trashedAt,
    searchText = searchText,
    summary = summary.ifBlank { TextUtils.summaryOf(content.ifBlank { title }) },
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    iconKey = iconKey,
    colorKey = colorKey,
    sortOrder = sortOrder,
    isSystem = isSystem,
)
