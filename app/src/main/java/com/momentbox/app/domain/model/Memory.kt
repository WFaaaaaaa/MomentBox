package com.momentbox.app.domain.model

/** 记录的主类型。附件可以有多个，但主类型决定卡片图标与筛选。 */
enum class RecordType {
    TEXT, IMAGE, AUDIO;

    companion object {
        fun fromStorage(raw: String?): RecordType =
            RecordType.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TEXT
    }
}

/**
 * 记录状态。
 *
 * ACTIVE / ARCHIVED / TRASHED 三态是"生命周期"的载体：
 * 到期只是改成 ARCHIVED，用户数据永远不会因为过期而丢失。
 */
enum class MemoryStatus {
    ACTIVE, ARCHIVED, TRASHED;

    companion object {
        fun fromStorage(raw: String?): MemoryStatus =
            MemoryStatus.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

/**
 * 业务层使用的记忆模型（不含 Room 注解）。
 *
 * @param expiresAt null 表示永久保存；这是"是否过期"的唯一依据
 * @param coverPath 第一张图片的相对路径，用于列表缩略图
 */
data class Memory(
    val id: String,
    val title: String,
    val content: String,
    val recordType: RecordType,
    val categoryId: String,
    val status: MemoryStatus,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val expiresAt: Long?,
    val archivedAt: Long?,
    val reminderAt: Long?,
    val reminderEnabled: Boolean,
    val trashedAt: Long?,
    val summary: String,
    val coverPath: String? = null,
) {

    val isPermanent: Boolean get() = expiresAt == null

    /** 读时判定：是否已过期（不看 status，只看时间）。 */
    fun isExpiredAt(now: Long): Boolean = expiresAt != null && expiresAt <= now

    /** 是否应出现在首页有效列表里。 */
    fun isActiveAt(now: Long): Boolean = status == MemoryStatus.ACTIVE && !isExpiredAt(now)
}
