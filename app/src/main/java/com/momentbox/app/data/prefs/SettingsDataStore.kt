package com.momentbox.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.momentbox.app.domain.model.AppSettings
import com.momentbox.app.domain.model.ExpiryOption
import com.momentbox.app.domain.model.ReminderOption
import com.momentbox.app.domain.model.ThemeMode
import com.momentbox.app.domain.repository.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.momentBoxDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "momentbox_settings",
)

/**
 * 设置项存储。
 * 读取时对坏数据做了兜底（fromStorage 都有默认值），损坏文件也只当作空设置，不闪退。
 */
class SettingsDataStore(private val context: Context) : SettingsRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_CATEGORY_ID = stringPreferencesKey("default_category_id")
        val DEFAULT_EXPIRY = stringPreferencesKey("default_expiry")
        val DEFAULT_REMINDER = stringPreferencesKey("default_reminder")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    override val settings: Flow<AppSettings> = context.momentBoxDataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { prefs ->
            val defaults = AppSettings()
            AppSettings(
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { ThemeMode.fromStorage(it) }
                    ?: defaults.themeMode,
                defaultCategoryId = prefs[Keys.DEFAULT_CATEGORY_ID]
                    ?: defaults.defaultCategoryId,
                defaultExpiry = prefs[Keys.DEFAULT_EXPIRY]
                    ?.let { ExpiryOption.fromStorage(it) }
                    ?: defaults.defaultExpiry,
                defaultReminder = prefs[Keys.DEFAULT_REMINDER]
                    ?.let { ReminderOption.fromStorage(it) }
                    ?: defaults.defaultReminder,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED]
                    ?: defaults.notificationsEnabled,
                onboardingDone = prefs[Keys.ONBOARDING_DONE]
                    ?: defaults.onboardingDone,
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.momentBoxDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setDefaultCategoryId(id: String) {
        context.momentBoxDataStore.edit { it[Keys.DEFAULT_CATEGORY_ID] = id }
    }

    override suspend fun setDefaultExpiry(option: ExpiryOption) {
        context.momentBoxDataStore.edit { it[Keys.DEFAULT_EXPIRY] = option.name }
    }

    override suspend fun setDefaultReminder(option: ReminderOption) {
        context.momentBoxDataStore.edit { it[Keys.DEFAULT_REMINDER] = option.name }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.momentBoxDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    override suspend fun setOnboardingDone(done: Boolean) {
        context.momentBoxDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }
}
