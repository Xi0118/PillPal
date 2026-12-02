package com.pillpal.domain

import com.pillpal.domain.model.RecurrenceType
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * 提醒计划时间计算（纯 Kotlin，无 Android 依赖，便于 JUnit 测试）。
 * FR08：根据提醒时间与重复类型计算下一次提醒时刻。
 */
object ReminderPlanner {

    /**
     * 计算严格晚于 [after] 的下一次提醒时刻。
     *
     * - ONCE：今天（或明天）的 [time]
     * - DAILY：之后每天的 [time]
     * - WEEKLY：之后每 7 天的 [time]
     * - MONTHLY：之后每月同一天的 [time]（月末溢出自动收敛，如 1/31 -> 2/28）
     */
    fun nextOccurrence(
        time: LocalTime,
        recurrence: RecurrenceType,
        after: Instant,
        zone: ZoneId
    ): Instant {
        var candidate = after.atZone(zone)
            .withHour(time.hour)
            .withMinute(time.minute)
            .withSecond(0)
            .withNano(0)

        while (!candidate.toInstant().isAfter(after)) {
            candidate = advance(candidate, recurrence)
        }
        return candidate.toInstant()
    }

    private fun advance(current: ZonedDateTime, recurrence: RecurrenceType): ZonedDateTime =
        when (recurrence) {
            RecurrenceType.ONCE,
            RecurrenceType.DAILY -> current.plusDays(1)
            RecurrenceType.WEEKLY -> current.plusWeeks(1)
            RecurrenceType.MONTHLY -> current.plusMonths(1)
        }
}
