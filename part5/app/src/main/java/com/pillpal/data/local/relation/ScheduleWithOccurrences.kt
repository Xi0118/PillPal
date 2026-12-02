package com.pillpal.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.pillpal.data.local.entity.ReminderOccurrence
import com.pillpal.data.local.entity.ReminderSchedule

/**
 * 提醒计划及其全部发生记录（1 - N）。
 */
data class ScheduleWithOccurrences(
    @Embedded val schedule: ReminderSchedule,
    @Relation(
        parentColumn = "id",
        entityColumn = "scheduleId"
    )
    val occurrences: List<ReminderOccurrence>
)
