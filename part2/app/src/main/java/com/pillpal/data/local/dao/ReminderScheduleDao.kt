package com.pillpal.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pillpal.data.local.entity.ReminderSchedule
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderScheduleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: ReminderSchedule): Long

    @Update
    suspend fun update(schedule: ReminderSchedule)

    @Delete
    suspend fun delete(schedule: ReminderSchedule)

    @Query("SELECT * FROM reminder_schedules WHERE id = :id")
    fun getById(id: Long): Flow<ReminderSchedule?>

    @Query("SELECT * FROM reminder_schedules WHERE medicineId = :medicineId ORDER BY time")
    fun getByMedicine(medicineId: Long): Flow<List<ReminderSchedule>>

    @Query("SELECT * FROM reminder_schedules")
    fun getAll(): Flow<List<ReminderSchedule>>
}
