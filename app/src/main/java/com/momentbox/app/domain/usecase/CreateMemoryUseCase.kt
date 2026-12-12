package com.momentbox.app.domain.usecase

import com.momentbox.app.core.time.Clock
import com.momentbox.app.domain.model.ExpiryOption
import com.momentbox.app.domain.model.NewMemory
import com.momentbox.app.domain.model.RecordType
import com.momentbox.app.domain.model.ReminderOption
import com.momentbox.app.domain.repository.MemoryRepository
import com.momentbox.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

/**
 * 创建一条记忆。
 *
 * 这里负责把"有效期选项"翻译成绝对的 expiresAt，并把默认设置（分类、提醒）落到记录上。
 * 记录一旦写入，expiresAt 就是它的最终依据，后续不再依赖任何相对计算。
 */
class CreateMemoryUseCase(
    private val memoryRepository: MemoryRepository,
    private val settingsRepository: SettingsRepository,
    private val clock: Clock,
) {

    suspend operator fun invoke(
        content: String,
        title: String = "",
        type: RecordType = RecordType.TEXT,
        categoryId: String? = null,
        expiry: ExpiryOption = ExpiryOption.DEFAULT,
        customExpiresAt: Long? = null,
        reminder: ReminderOption? = null,
    ): String {
        val now = clock.now()
        val settings = settingsRepository.settings.first()

        val resolvedCategory = categoryId ?: settings.defaultCategoryId
        val resolvedExpiresAt: Long? = when {
            customExpiresAt != null -> customExpiresAt
            expiry == ExpiryOption.CUSTOM -> now + ExpiryOption.DAY_1.millis!!
            expiry == ExpiryOption.FOREVER -> null
            else -> expiry.millis?.let { now + it }
        }

        val resolvedReminder = reminder ?: settings.defaultReminder
        val reminderAt = if (settings.notificationsEnabled) {
            resolvedReminder.offsetBeforeExpiry?.let { offset ->
                resolvedExpiresAt?.let { it - offset }
            }
        } else {
            null
        }

        return memoryRepository.create(
            NewMemory(
                title = title,
                content = content,
                recordType = type,
                categoryId = resolvedCategory,
                expiresAt = resolvedExpiresAt,
                reminderAt = reminderAt,
                reminderEnabled = reminderAt != null,
            ),
        )
    }
}
