package com.momentbox.app.domain.model

/** 新建记忆的输入参数（UI -> UseCase -> Repository）。 */
data class NewMemory(
    val title: String,
    val content: String,
    val recordType: RecordType,
    val categoryId: String,
    /** null = 永久保存 */
    val expiresAt: Long?,
    val tags: List<String> = emptyList(),
    val reminderAt: Long? = null,
    val reminderEnabled: Boolean = true,
)
