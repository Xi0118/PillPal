package com.pillpal.domain

import com.pillpal.domain.model.OccurrenceStatus
import com.pillpal.domain.model.ReminderActionResult
import com.pillpal.domain.model.ResponseAction
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * 提醒状态机（FR09）：PENDING -> TAKEN / SNOOZED，SNOOZE +10 分钟。
 */
object ReminderStateMachine {

    const val SNOOZE_MINUTES = 10L

    /**
     * 计算 snooze 后的重新提醒时间（now + 10 分钟）。
     */
    fun snoozeTime(from: Instant): Instant = from.plus(SNOOZE_MINUTES, ChronoUnit.MINUTES)

    /**
     * 执行一次转换。
     * 仅当 status == PENDING 时允许；否则 Rejected。
     */
    fun apply(
        status: OccurrenceStatus,
        action: ResponseAction,
        now: Instant
    ): ReminderActionResult {
        if (status != OccurrenceStatus.PENDING) {
            return ReminderActionResult.Rejected
        }
        return when (action) {
            ResponseAction.TAKEN -> ReminderActionResult.Success(OccurrenceStatus.TAKEN)
            ResponseAction.SNOOZED -> ReminderActionResult.Success(
                OccurrenceStatus.SNOOZED,
                snoozeTime(now)
            )
        }
    }
}
