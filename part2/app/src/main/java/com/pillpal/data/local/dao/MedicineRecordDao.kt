package com.pillpal.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.pillpal.data.local.entity.MedicineRecord
import com.pillpal.data.local.relation.MedicineWithSchedules
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicine: MedicineRecord): Long

    @Update
    suspend fun update(medicine: MedicineRecord)

    @Delete
    suspend fun delete(medicine: MedicineRecord)

    @Query("SELECT * FROM medicine_records WHERE id = :id")
    fun getById(id: Long): Flow<MedicineRecord?>

    @Query("SELECT * FROM medicine_records WHERE profileId = :profileId ORDER BY name")
    fun getByProfile(profileId: Long): Flow<List<MedicineRecord>>

    @Query("SELECT * FROM medicine_records ORDER BY expiryDate")
    fun getAll(): Flow<List<MedicineRecord>>

    @Transaction
    @Query("SELECT * FROM medicine_records WHERE id = :id")
    fun getMedicineWithSchedules(id: Long): Flow<MedicineWithSchedules?>
}
