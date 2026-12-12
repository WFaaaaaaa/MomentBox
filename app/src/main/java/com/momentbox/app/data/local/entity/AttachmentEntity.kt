package com.momentbox.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 附件表。
 *
 * [relativePath] 是相对 filesDir 的路径，绝不存绝对路径：
 * 应用被系统迁移或重装后，绝对路径会失效，相对路径仍可还原。
 */
@Entity(
    tableName = "attachment",
    foreignKeys = [
        ForeignKey(
            entity = MemoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["memoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["memoryId", "sortOrder"])],
)
data class AttachmentEntity(
    @PrimaryKey val id: String,
    val memoryId: String,
    /** IMAGE / AUDIO */
    val kind: String,
    val relativePath: String,
    val mimeType: String,
    val sizeBytes: Long,
    val width: Int?,
    val height: Int?,
    val durationMs: Long?,
    val caption: String,
    val sortOrder: Int,
    /** READY / PENDING（录制或拷贝中的临时态，启动时可清理） */
    val state: String,
    val createdAt: Long,
)
