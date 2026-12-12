package com.momentbox.app.domain.model

/**
 * 有效期选项。[millis] 为 null 表示永久保存；CUSTOM 表示由用户选择具体时刻，
 * 实际 expiresAt 由调用方算好后传入。
 */
enum class ExpiryOption(val millis: Long?) {
    HOUR_1(3_600_000L),
    HOUR_6(21_600_000L),
    HOUR_12(43_200_000L),
    DAY_1(86_400_000L),
    DAY_3(259_200_000L),
    DAY_7(604_800_000L),
    DAY_30(2_592_000_000L),
    FOREVER(null),
    CUSTOM(-1L);

    val isPreset: Boolean get() = this != CUSTOM

    companion object {
        val PRESETS: List<ExpiryOption> = ExpiryOption.entries.filter { it.isPreset }
        val DEFAULT: ExpiryOption = DAY_7

        fun fromStorage(raw: String?): ExpiryOption =
            ExpiryOption.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DEFAULT
    }
}

/** 到期提醒选项。[offsetBeforeExpiry] 为相对到期时间的提前量。 */
enum class ReminderOption(val offsetBeforeExpiry: Long?) {
    NONE(null),
    HOUR_1_BEFORE(3_600_000L),
    DAY_1_BEFORE(86_400_000L),
    AT_EXPIRY(0L);

    companion object {
        fun fromStorage(raw: String?): ReminderOption =
            ReminderOption.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: HOUR_1_BEFORE
    }
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromStorage(raw: String?): ThemeMode =
            ThemeMode.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

/** 用户设置（DataStore 的领域模型）。 */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultCategoryId: String = Category.FALLBACK_ID,
    val defaultExpiry: ExpiryOption = ExpiryOption.DEFAULT,
    val defaultReminder: ReminderOption = ReminderOption.HOUR_1_BEFORE,
    val notificationsEnabled: Boolean = true,
    val onboardingDone: Boolean = false,
)
