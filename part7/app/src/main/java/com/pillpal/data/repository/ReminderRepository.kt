package com.pillpal.data.repository

import com.pillpal.data.local.dao.ReminderOccurrenceDao
import com.pillpal.data.local.dao.ReminderResponseDao
import com.pillpal.data.local.dao.ReminderScheduleDao
import com.pillpal.data.local.entity.ReminderOccurrence
import com.pillpal.data.local.entity.ReminderResponse
import com.pillpal.data.local.entity.ReminderSchedule
import com.pillpal.data.local.relation.OccurrenceWithResponse
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepository @Inject constructor(
    private val scheduleDao: ReminderScheduleDao,
    private val occurrenceDao: ReminderOccurrenceDao,
    private val responseDao: ReminderResponseDao
) {
    // ---- 提醒计划 ----
    fun getSchedule(id: Long): Flow<ReminderSchedule?> = scheduleDao.getById(id)

    fun getSchedules(): Flow<List<ReminderSchedule>> = scheduleDao.getAll()

    fun getSchedulesByMedicine(medicineId: Long): Flow<List<ReminderSchedule>> =
        scheduleDao.getByMedicine(medicineId)

    suspend fun addSchedule(schedule: ReminderSchedule): Long = scheduleDao.insert(schedule)

    suspend fun updateSchedule(schedule: ReminderSchedule) = scheduleDao.update(schedule)

    suspend fun deleteSchedule(schedule: ReminderSchedule) = scheduleDao.delete(schedule)

    // ---- 提醒发生记录 ----
    fun getOccurrence(id: Long): Flow<ReminderOccurrence?> = occurrenceDao.getById(id)

    fun getOccurrencesBySchedule(scheduleId: Long): Flow<List<ReminderOccurrence>> =
        occurrenceDao.getBySchedule(scheduleId)

    fun getPendingOccurrences(): Flow<List<ReminderOccurrence>> = occurrenceDao.getPending()

    fun getOccurrenceWithResponse(id: Long): Flow<OccurrenceWithResponse?> =
        occurrenceDao.getOccurrenceWithResponse(id)

    suspend fun addOccurrence(occurrence: ReminderOccurrence): Long = occurrenceDao.insert(occurrence)

    suspend fun updateOccurrence(occurrence: ReminderOccurrence) = occurrenceDao.update(occurrence)

    suspend fun deleteOccurrence(occurrence: ReminderOccurrence) = occurrenceDao.delete(occurrence)

    // ---- 提醒响应 ----
    fun getResponseByOccurrence(occurrenceId: Long): Flow<ReminderResponse?> =
        responseDao.getByOccurrence(occurrenceId)

    suspend fun addResponse(response: ReminderResponse): Long = responseDao.insert(response)

    suspend fun updateResponse(response: ReminderResponse) = responseDao.update(response)

    suspend fun deleteResponse(response: ReminderResponse) = responseDao.delete(response)
}
