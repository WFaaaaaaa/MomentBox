package com.momentbox.app.core.time

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * 剩余时间的语义化结果。
 *
 * 不直接返回字符串：文案属于 UI 层（走 strings.xml），这样以后加英文不用改逻辑。
 */
sealed interface Remaining {
    data object Permanent : Remaining
    data object Archived : Remaining
    data object Soon : Remaining
    data class Days(val value: Int) : Remaining
    data class Hours(val value: Int) : Remaining
    data class Minutes(val value: Int) : Remaining
}

/** 时间线分组用的自然日桶。 */
enum class DayBucket { TODAY, YESTERDAY, LAST_7_DAYS, EARLIER }

enum class Greeting { MORNING, NOON, AFTERNOON, EVENING }

object TimeFormatter {

    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    private val locale: Locale = Locale.SIMPLIFIED_CHINESE

    private val monthDay: DateTimeFormatter =
        DateTimeFormatter.ofPattern("M月d日", locale)

    private val monthDayTime: DateTimeFormatter =
        DateTimeFormatter.ofPattern("M月d日 HH:mm", locale)

    private val timeOnly: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", locale)

    private fun zone(): ZoneId = ZoneId.systemDefault()

    private fun localDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone()).toLocalDate()

    /**
     * 计算剩余时间。数据库里的 expiresAt 是唯一依据，这里只做换算。
     * @param expiresAt null 表示永久保存
     * @param archived 已归档的记录直接返回 Archived，避免显示负数
     */
    fun remaining(expiresAt: Long?, now: Long, archived: Boolean = false): Remaining {
        if (archived) return Remaining.Archived
        if (expiresAt == null) return Remaining.Permanent

        val diff = expiresAt - now
        if (diff <= 0L) return Remaining.Archived

        val minutes = diff / MINUTE
        return when {
            minutes < 1L -> Remaining.Soon
            minutes < 60L -> Remaining.Minutes(minutes.toInt())
            minutes < 60L * 24L -> Remaining.Hours((minutes / 60L).toInt())
            else -> Remaining.Days((minutes / (60L * 24L)).toInt())
        }
    }

    fun greeting(now: Long): Greeting {
        val hour = Instant.ofEpochMilli(now).atZone(zone()).hour
        return when {
            hour < 5 -> Greeting.EVENING
            hour < 11 -> Greeting.MORNING
            hour < 13 -> Greeting.NOON
            hour < 18 -> Greeting.AFTERNOON
            else -> Greeting.EVENING
        }
    }

    /** 「12月12日 周五」 */
    fun todayLabel(now: Long): String {
        val date = localDate(now)
        val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
        return "${monthDay.format(date)} $weekday"
    }

    /** 「12月12日」 */
    fun date(epochMillis: Long): String = monthDay.format(localDate(epochMillis))

    /** 「12月12日 19:30」 */
    fun dateTime(epochMillis: Long): String =
        monthDayTime.format(Instant.ofEpochMilli(epochMillis).atZone(zone()))

    /** 「19:30」 */
    fun time(epochMillis: Long): String =
        timeOnly.format(Instant.ofEpochMilli(epochMillis).atZone(zone()))

    fun dayBucket(epochMillis: Long, now: Long): DayBucket {
        val target = localDate(epochMillis)
        val today = localDate(now)
        val days = java.time.temporal.ChronoUnit.DAYS.between(target, today)
        return when {
            days <= 0L -> DayBucket.TODAY
            days == 1L -> DayBucket.YESTERDAY
            days <= 7L -> DayBucket.LAST_7_DAYS
            else -> DayBucket.EARLIER
        }
    }

    fun dayOfWeek(epochMillis: Long): DayOfWeek = localDate(epochMillis).dayOfWeek

    /** 常量暴露给上层计算有效期用，避免各处重复写字面量。 */
    fun durationOfDays(days: Long): Long = days * DAY

    fun durationOfHours(hours: Long): Long = hours * HOUR
}
