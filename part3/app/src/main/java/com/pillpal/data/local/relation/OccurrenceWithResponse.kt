package com.pillpal.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.pillpal.data.local.entity.ReminderOccurrence
import com.pillpal.data.local.entity.ReminderResponse

/**
 * 一次提醒及其可选的响应（0..1）。
 */
data class OccurrenceWithResponse(
    @Embedded val occurrence: ReminderOccurrence,
    @Relation(
        parentColumn = "id",
        entityColumn = "occurrenceId"
    )
    val response: ReminderResponse?
)
