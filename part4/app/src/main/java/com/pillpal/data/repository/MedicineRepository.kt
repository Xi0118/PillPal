package com.pillpal.data.repository

import com.pillpal.data.local.dao.MedicineRecordDao
import com.pillpal.data.local.entity.MedicineRecord
import com.pillpal.data.local.relation.MedicineWithSchedules
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicineRepository @Inject constructor(
    private val dao: MedicineRecordDao
) {
    fun getMedicine(id: Long): Flow<MedicineRecord?> = dao.getById(id)

    fun getMedicines(): Flow<List<MedicineRecord>> = dao.getAll()

    fun getMedicinesByProfile(profileId: Long): Flow<List<MedicineRecord>> =
        dao.getByProfile(profileId)

    fun getMedicineWithSchedules(id: Long): Flow<MedicineWithSchedules?> =
        dao.getMedicineWithSchedules(id)

    suspend fun add(medicine: MedicineRecord): Long = dao.insert(medicine)

    suspend fun update(medicine: MedicineRecord) = dao.update(medicine)

    suspend fun delete(medicine: MedicineRecord) = dao.delete(medicine)
}
