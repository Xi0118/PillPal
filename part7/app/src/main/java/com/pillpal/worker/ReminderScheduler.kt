package com.pillpal.worker

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.pillpal.data.local.entity.ReminderOccurrence
import com.pillpal.data.local.entity.ReminderSchedule
import com.pillpal.data.repository.ReminderRepository
import com.pillpal.domain.ReminderPlanner
import com.pillpal.domain.model.OccurrenceStatus
import com.pillpal.domain.model.RecurrenceType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 提醒排期器：把一条提醒计划转成「发生记录 + 一次性 WorkManager 任务」。
 * 幂等：以 occurrenceId 为唯一任务名，重复调用只会替换为最新排期。
 */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reminderRepository: ReminderRepository
) {

    private val workManager: WorkManager = WorkManager.getInstance(context)

    /**
     * 为一条提醒计划计算并排期下一次提醒。
     * 一次性计划：已存在待处理记录就不再新建，避免重复提醒。
     */
    suspend fun scheduleNext(schedule: ReminderSchedule) {
        val now = Instant.now()
        val pending = reminderRepository.getOccurrencesBySchedule(schedule.id)
            .first()
            .filter { it.status == OccurrenceStatus.PENDING }

        val target: ReminderOccurrence = when (schedule.recurrence) {
            RecurrenceType.ONCE -> pending.firstOrNull() ?: createOccurrence(schedule, now)
            else -> pending.firstOrNull { it.scheduledAt.isAfter(now) }
                ?: createOccurrence(schedule, now)
        }

        if (target.scheduledAt.isAfter(now)) {
            enqueue(target)
        }
    }

    private suspend fun createOccurrence(
        schedule: ReminderSchedule,
        now: Instant
    ): ReminderOccurrence {
        val next = ReminderPlanner.nextOccurrence(
            time = schedule.time,
            recurrence = schedule.recurrence,
            after = now,
            zone = ZoneId.systemDefault()
        )
        val id = reminderRepository.addOccurrence(
            ReminderOccurrence(
                scheduleId = schedule.id,
                scheduledAt = next,
                status = OccurrenceStatus.PENDING
            )
        )
        return ReminderOccurrence(id = id, scheduleId = schedule.id, scheduledAt = next)
    }

    /**
     * 以给定时刻排期一条提醒任务（被 Taken/Snooze 复用）。
     */
    fun enqueue(occurrence: ReminderOccurrence) {
        val delayMillis = Duration.between(Instant.now(), occurrence.scheduledAt)
            .toMillis()
            .coerceAtLeast(0L)

        val input = workDataOf(
            ReminderWorker.KEY_OCCURRENCE_ID to occurrence.id,
            ReminderWorker.KEY_SCHEDULE_ID to occurrence.scheduleId
        )
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInputData(input)
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .addTag(ReminderWorker.TAG)
            .build()

        workManager.enqueueUniqueWork(
            ReminderWorker.uniqueName(occurrence.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /**
     * 启动时恢复所有有效提醒计划。
     */
    suspend fun rescheduleAll() {
        reminderRepository.getSchedules()
            .first()
            .filter { it.active }
            .forEach { scheduleNext(it) }
    }
}
