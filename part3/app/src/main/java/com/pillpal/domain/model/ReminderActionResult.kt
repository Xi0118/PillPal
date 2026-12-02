package com.pillpal.domain.model

import java.time.Instant

/**
 * 提醒状态机的一次转换结果。
 */
sealed class ReminderActionResult {

    /**
     * 转换成功。newStatus 为 TAKEN 或 SNOOZED；
     * SNOOZED 时 snoozedUntil 为重新提醒时间（+10 分钟）。
     */
    data class Success(
        val newStatus: OccurrenceStatus,
        val snoozedUntil: Instant? = null
    ) : ReminderActionResult()

    /**
     * 非法转换（当前状态不是 PENDING）。
     */
    object Rejected : ReminderActionResult()
}
