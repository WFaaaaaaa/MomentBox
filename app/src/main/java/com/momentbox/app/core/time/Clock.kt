package com.momentbox.app.core.time

/**
 * 时间来源统一抽象。
 *
 * 业务代码里禁止直接调用 System.currentTimeMillis()，否则无法测试"到期"这类与时间强相关的逻辑。
 */
interface Clock {
    fun now(): Long
}

class SystemClock : Clock {
    override fun now(): Long = System.currentTimeMillis()
}

/** 测试用：时间可手动推进。 */
class FixedClock(var current: Long) : Clock {
    override fun now(): Long = current

    fun advanceBy(millis: Long) {
        current += millis
    }
}
