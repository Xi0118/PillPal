package com.pillpal.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pillpal.domain.model.OccurrenceStatus
import java.time.Instant

/**
 * 单次提醒（某条计划在某个具体时间点的实例）。
 * 关系：多条发生记录属于一条计划（scheduleId -> ReminderSchedule.id）。
 */
@Entity(
    tableName = "reminder_occurrences",
    foreignKeys = [
        ForeignKey(
            entity = ReminderSchedule::class,
            parentColumns = ["id"],
            childColumns = ["scheduleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("scheduleId")]
)
data class ReminderOccurrence(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val scheduleId: Long,
    val scheduledAt: Instant,
    val status: OccurrenceStatus = OccurrenceStatus.PENDING
)
