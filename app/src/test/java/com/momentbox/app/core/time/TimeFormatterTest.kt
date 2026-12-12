package com.momentbox.app.core.time

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatterTest {

    private val now = 1_700_000_000_000L

    @Test
    fun `永久保存返回 Permanent`() {
        assertEquals(Remaining.Permanent, TimeFormatter.remaining(null, now))
    }

    @Test
    fun `已过期返回 Archived`() {
        assertEquals(Remaining.Archived, TimeFormatter.remaining(now - 1L, now))
        assertEquals(Remaining.Archived, TimeFormatter.remaining(now, now))
    }

    @Test
    fun `不足一分钟返回 Soon`() {
        assertEquals(Remaining.Soon, TimeFormatter.remaining(now + 30_000L, now))
    }

    @Test
    fun `分钟档位`() {
        assertEquals(Remaining.Minutes(10), TimeFormatter.remaining(now + 10 * 60_000L, now))
        assertEquals(Remaining.Minutes(59), TimeFormatter.remaining(now + 59 * 60_000L, now))
    }

    @Test
    fun `小时档位`() {
        assertEquals(Remaining.Hours(1), TimeFormatter.remaining(now + 3_600_000L, now))
        assertEquals(Remaining.Hours(23), TimeFormatter.remaining(now + 23 * 3_600_000L, now))
    }

    @Test
    fun `天档位`() {
        assertEquals(Remaining.Days(1), TimeFormatter.remaining(now + 86_400_000L, now))
        assertEquals(Remaining.Days(7), TimeFormatter.remaining(now + 7 * 86_400_000L, now))
    }

    @Test
    fun `已归档标记优先于时间判断`() {
        assertEquals(
            Remaining.Archived,
            TimeFormatter.remaining(now + 86_400_000L, now, archived = true),
        )
    }

    @Test
    fun `问候语按小时切换`() {
        // 用本地时间构造，避免 CI 的 UTC 时区导致断言失败
        assertEquals(Greeting.MORNING, TimeFormatter.greeting(localMillis(8, 0)))
        assertEquals(Greeting.NOON, TimeFormatter.greeting(localMillis(12, 0)))
        assertEquals(Greeting.AFTERNOON, TimeFormatter.greeting(localMillis(15, 0)))
        assertEquals(Greeting.EVENING, TimeFormatter.greeting(localMillis(21, 0)))
    }

    private fun localMillis(hour: Int, minute: Int): Long =
        java.time.LocalDateTime.of(2023, 11, 14, hour, minute)
            .atZone(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
}
