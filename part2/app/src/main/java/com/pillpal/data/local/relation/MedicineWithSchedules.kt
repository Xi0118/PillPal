package com.pillpal.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.pillpal.data.local.entity.MedicineRecord
import com.pillpal.data.local.entity.ReminderSchedule

/**
 * 药品及其全部提醒计划（1 - N）。
 */
data class MedicineWithSchedules(
    @Embedded val medicine: MedicineRecord,
    @Relation(
        parentColumn = "id",
        entityColumn = "medicineId"
    )
    val schedules: List<ReminderSchedule>
)
