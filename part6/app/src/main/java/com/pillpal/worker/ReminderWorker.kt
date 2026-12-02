package com.pillpal.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pillpal.data.repository.MedicineRepository
import com.pillpal.data.repository.ProfileRepository
import com.pillpal.data.repository.ReminderRepository
import com.pillpal.domain.model.OccurrenceStatus
import com.pillpal.domain.model.RecurrenceType
import com.pillpal.notification.ReminderNotifier
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * 提醒 Worker：到点后发送锁屏通知；周期计划自动排期下一次。
 */
@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val reminderRepository: ReminderRepository,
    private val medicineRepository: MedicineRepository,
    private val profileRepository: ProfileRepository,
    private val reminderScheduler: ReminderScheduler,
    private val notifier: ReminderNotifier
) : CoroutineWorker(appContext, params) {

    companion object {
        const val TAG = "pillpal_reminder"
        const val KEY_OCCURRENCE_ID = "occurrence_id"
        const val KEY_SCHEDULE_ID = "schedule_id"

        fun uniqueName(occurrenceId: Long): String = "reminder_occurrence_$occurrenceId"
    }

    override suspend fun doWork(): Result {
        val occurrenceId = inputData.getLong(KEY_OCCURRENCE_ID, -1L)
        val scheduleId = inputData.getLong(KEY_SCHEDULE_ID, -1L)
        if (occurrenceId <= 0 || scheduleId <= 0) return Result.success()

        val occurrence = reminderRepository.getOccurrence(occurrenceId).first() ?: return Result.success()
        // 已被 Taken / Snooze 处理或已失效，跳过
        if (occurrence.status != OccurrenceStatus.PENDING) return Result.success()

        val schedule = reminderRepository.getSchedule(scheduleId).first() ?: return Result.success()
        val medicine = medicineRepository.getMedicine(schedule.medicineId).first()
        val profile = medicine?.let { profileRepository.getProfile(it.profileId).first() }

        val text = "${profile?.name ?: "成员"} · ${medicine?.name ?: "药品"} · ${schedule.time}"
        notifier.notify(
            occurrenceId = occurrenceId,
            title = "用药提醒",
            text = text
        )

        // 周期提醒：排期下一次发生
        if (schedule.recurrence != RecurrenceType.ONCE) {
            reminderScheduler.scheduleNext(schedule)
        }

        return Result.success()
    }
}
