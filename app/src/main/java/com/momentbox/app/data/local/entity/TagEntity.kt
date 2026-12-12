package com.momentbox.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tag",
    indices = [Index(value = ["normalized"], unique = true)],
)
data class TagEntity(
    @PrimaryKey val id: String,
    val name: String,
    /** 归一化后的名字，保证「停车位」和「停车位 」不会变成两个标签 */
    val normalized: String,
    val usageCount: Int,
    val createdAt: Long,
)

/** 记忆与标签的多对多关系。 */
@Entity(
    tableName = "memory_tag",
    primaryKeys = ["memoryId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = MemoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["memoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tagId"])],
)
data class MemoryTagCrossRef(
    val memoryId: String,
    val tagId: String,
)
