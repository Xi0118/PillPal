package com.pillpal.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pillpal.domain.model.ResponseAction
import java.time.Instant

/**
 * 用户对某次提醒的响应。
 * 关系：一次提醒最多有一条响应（occurrenceId 唯一，0..1）。
 */
@Entity(
    tableName = "reminder_responses",
    foreignKeys = [
        ForeignKey(
            entity = ReminderOccurrence::class,
            parentColumns = ["id"],
            childColumns = ["occurrenceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["occurrenceId"], unique = true)]
)
data class ReminderResponse(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val occurrenceId: Long,
    val action: ResponseAction,
    val respondedAt: Instant,
    val snoozedUntil: Instant? = null
)
