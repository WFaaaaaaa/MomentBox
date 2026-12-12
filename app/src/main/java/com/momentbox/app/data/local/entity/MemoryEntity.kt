package com.momentbox.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 记忆表。
 *
 * 索引说明：
 * - (status, expiresAt)：归档扫描与有效列表
 * - (createdAt)：时间线倒序
 * - (categoryId)：分类筛选
 * - (isPinned, createdAt)：首页排序
 */
@Entity(
    tableName = "memory",
    indices = [
        Index(value = ["status", "expiresAt"]),
        Index(value = ["createdAt"]),
        Index(value = ["categoryId"]),
        Index(value = ["isPinned", "createdAt"]),
    ],
)
data class MemoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    @ColumnInfo(name = "recordType") val recordType: String,
    val categoryId: String,
    val status: String,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val expiresAt: Long?,
    val archivedAt: Long?,
    val reminderAt: Long?,
    val reminderEnabled: Boolean,
    val trashedAt: Long?,
    /** 冗余的搜索聚合列，见 docs/phase1-design.md §4.1 */
    val searchText: String,
    val summary: String,
)
