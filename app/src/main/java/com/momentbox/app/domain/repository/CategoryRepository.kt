package com.momentbox.app.domain.repository

import com.momentbox.app.domain.model.AppSettings
import com.momentbox.app.domain.model.Category
import com.momentbox.app.domain.model.ExpiryOption
import com.momentbox.app.domain.model.ReminderOption
import com.momentbox.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(): Flow<List<Category>>
    suspend fun getById(id: String): Category?
    /** 首次启动时写入 6 个系统分类；已存在则什么都不做。 */
    suspend fun ensureSeeded()
}

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDefaultCategoryId(id: String)
    suspend fun setDefaultExpiry(option: ExpiryOption)
    suspend fun setDefaultReminder(option: ReminderOption)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setOnboardingDone(done: Boolean)
}
