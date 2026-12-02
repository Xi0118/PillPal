package com.pillpal.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.pillpal.data.local.entity.ReminderOccurrence
import com.pillpal.data.local.relation.OccurrenceWithResponse
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderOccurrenceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(occurrence: ReminderOccurrence): Long

    @Update
    suspend fun update(occurrence: ReminderOccurrence)

    @Delete
    suspend fun delete(occurrence: ReminderOccurrence)

    @Query("SELECT * FROM reminder_occurrences WHERE id = :id")
    fun getById(id: Long): Flow<ReminderOccurrence?>

    @Query("SELECT * FROM reminder_occurrences WHERE scheduleId = :scheduleId ORDER BY scheduledAt")
    fun getBySchedule(scheduleId: Long): Flow<List<ReminderOccurrence>>

    @Query("SELECT * FROM reminder_occurrences WHERE status = 'PENDING' ORDER BY scheduledAt")
    fun getPending(): Flow<List<ReminderOccurrence>>

    @Transaction
    @Query("SELECT * FROM reminder_occurrences WHERE id = :id")
    fun getOccurrenceWithResponse(id: Long): Flow<OccurrenceWithResponse?>
}
