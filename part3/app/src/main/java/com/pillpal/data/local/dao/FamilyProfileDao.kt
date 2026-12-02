package com.pillpal.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.pillpal.data.local.entity.FamilyProfile
import com.pillpal.data.local.relation.FamilyProfileWithMedicines
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: FamilyProfile): Long

    @Update
    suspend fun update(profile: FamilyProfile)

    @Delete
    suspend fun delete(profile: FamilyProfile)

    @Query("SELECT * FROM family_profiles WHERE id = :id")
    fun getById(id: Long): Flow<FamilyProfile?>

    @Query("SELECT * FROM family_profiles ORDER BY name")
    fun getAll(): Flow<List<FamilyProfile>>

    @Transaction
    @Query("SELECT * FROM family_profiles ORDER BY name")
    fun getProfilesWithMedicines(): Flow<List<FamilyProfileWithMedicines>>
}
