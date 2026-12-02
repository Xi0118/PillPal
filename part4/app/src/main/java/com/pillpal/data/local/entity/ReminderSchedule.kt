package com.pillpal.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pillpal.domain.model.RecurrenceType
import java.time.LocalTime

/**
 * 提醒计划。
 * 关系：多条提醒计划属于一种药品（medicineId -> MedicineRecord.id）。
 */
@Entity(
    tableName = "reminder_schedules",
    foreignKeys = [
        ForeignKey(
            entity = MedicineRecord::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicineId")]
)
data class ReminderSchedule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicineId: Long,
    val time: LocalTime,
    val recurrence: RecurrenceType = RecurrenceType.ONCE,
    val daysOfWeek: String? = null,
    val active: Boolean = true
)
