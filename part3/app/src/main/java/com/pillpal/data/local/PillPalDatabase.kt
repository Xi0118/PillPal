package com.pillpal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pillpal.data.local.dao.FamilyProfileDao
import com.pillpal.data.local.dao.MedicineRecordDao
import com.pillpal.data.local.dao.ReminderOccurrenceDao
import com.pillpal.data.local.dao.ReminderResponseDao
import com.pillpal.data.local.dao.ReminderScheduleDao
import com.pillpal.data.local.entity.FamilyProfile
import com.pillpal.data.local.entity.MedicineRecord
import com.pillpal.data.local.entity.ReminderOccurrence
import com.pillpal.data.local.entity.ReminderResponse
import com.pillpal.data.local.entity.ReminderSchedule

@Database(
    entities = [
        FamilyProfile::class,
        MedicineRecord::class,
        ReminderSchedule::class,
        ReminderOccurrence::class,
        ReminderResponse::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PillPalDatabase : RoomDatabase() {
    abstract fun familyProfileDao(): FamilyProfileDao
    abstract fun medicineRecordDao(): MedicineRecordDao
    abstract fun reminderScheduleDao(): ReminderScheduleDao
    abstract fun reminderOccurrenceDao(): ReminderOccurrenceDao
    abstract fun reminderResponseDao(): ReminderResponseDao
}
