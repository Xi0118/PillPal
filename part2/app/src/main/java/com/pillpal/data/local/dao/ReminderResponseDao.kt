package com.pillpal.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pillpal.data.local.entity.ReminderResponse
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderResponseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(response: ReminderResponse): Long

    @Update
    suspend fun update(response: ReminderResponse)

    @Delete
    suspend fun delete(response: ReminderResponse)

    @Query("SELECT * FROM reminder_responses WHERE id = :id")
    fun getById(id: Long): Flow<ReminderResponse?>

    @Query("SELECT * FROM reminder_responses WHERE occurrenceId = :occurrenceId")
    fun getByOccurrence(occurrenceId: Long): Flow<ReminderResponse?>
}
