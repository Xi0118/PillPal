package com.pillpal.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pillpal.data.local.entity.ReminderOccurrence
import com.pillpal.data.local.entity.ReminderResponse
import com.pillpal.data.repository.ReminderRepository
import com.pillpal.domain.ReminderStateMachine
import com.pillpal.domain.model.OccurrenceStatus
import com.pillpal.domain.model.ResponseAction
import com.pillpal.worker.ReminderScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

/**
 * 处理锁屏通知上的 Taken / Snooze 动作（FR09 / 可选 FR10）。
 * 通过状态机转换发生记录，并写入响应记录；Snooze 重新排期 +10 分钟。
 */
@AndroidEntryPoint
class ReminderActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var reminderRepository: ReminderRepository

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var notifier: ReminderNotifier

    companion object {
        const val ACTION_TAKEN = "com.pillpal.action.TAKEN"
        const val ACTION_SNOOZE = "com.pillpal.action.SNOOZE"
        const val EXTRA_OCCURRENCE_ID = "extra_occurrence_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val occurrenceId = intent.getLongExtra(EXTRA_OCCURRENCE_ID, -1L)
        if (occurrenceId <= 0) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_TAKEN -> markTaken(occurrenceId)
                    ACTION_SNOOZE -> snooze(occurrenceId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun markTaken(occurrenceId: Long) {
        val occurrence = reminderRepository.getOccurrence(occurrenceId).first() ?: return
        if (occurrence.status != OccurrenceStatus.PENDING) return

        val now = Instant.now()
        reminderRepository.updateOccurrence(occurrence.copy(status = OccurrenceStatus.TAKEN))
        reminderRepository.addResponse(
            ReminderResponse(
                occurrenceId = occurrence.id,
                action = ResponseAction.TAKEN,
                respondedAt = now
            )
        )
        notifier.cancel(occurrenceId)
    }

    private suspend fun snooze(occurrenceId: Long) {
        val occurrence = reminderRepository.getOccurrence(occurrenceId).first() ?: return
        if (occurrence.status != OccurrenceStatus.PENDING) return

        val now = Instant.now()
        val snoozedUntil = ReminderStateMachine.snoozeTime(now)

        reminderRepository.updateOccurrence(occurrence.copy(status = OccurrenceStatus.SNOOZED))
        reminderRepository.addResponse(
            ReminderResponse(
                occurrenceId = occurrence.id,
                action = ResponseAction.SNOOZED,
                respondedAt = now,
                snoozedUntil = snoozedUntil
            )
        )

        // 新建一次后续提醒并排期（状态机 PENDING 不可复用，需新记录）
        val followUpId = reminderRepository.addOccurrence(
            ReminderOccurrence(
                scheduleId = occurrence.scheduleId,
                scheduledAt = snoozedUntil,
                status = OccurrenceStatus.PENDING
            )
        )
        reminderScheduler.enqueue(
            ReminderOccurrence(
                id = followUpId,
                scheduleId = occurrence.scheduleId,
                scheduledAt = snoozedUntil
            )
        )
        notifier.cancel(occurrenceId)
    }
}
