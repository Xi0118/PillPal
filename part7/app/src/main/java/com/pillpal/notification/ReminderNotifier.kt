package com.pillpal.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pillpal.MainActivity
import com.pillpal.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 提醒通知：创建通知渠道，发送锁屏可见、带 Taken/Snooze 动作的高优先级通知。
 */
@Singleton
class ReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_ID = "pillpal_reminders"
        const val CHANNEL_NAME = "用药提醒"
    }

    fun ensureChannel() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "家庭成员的用药提醒"
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun notify(occurrenceId: Long, title: String, text: String) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannel()

        val takenPi = actionPendingIntent(occurrenceId, ReminderActionReceiver.ACTION_TAKEN)
        val snoozePi = actionPendingIntent(occurrenceId, ReminderActionReceiver.ACTION_SNOOZE)

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_action_taken, "已服用", takenPi)
            .addAction(R.drawable.ic_action_snooze, "稍后提醒", snoozePi)
            .build()

        NotificationManagerCompat.from(context).notify(occurrenceId.toInt(), notification)
    }

    fun cancel(occurrenceId: Long) {
        NotificationManagerCompat.from(context).cancel(occurrenceId.toInt())
    }

    private fun actionPendingIntent(occurrenceId: Long, action: String): PendingIntent {
        val intent = Intent(context, ReminderActionReceiver::class.java).apply {
            this.action = action
            putExtra(ReminderActionReceiver.EXTRA_OCCURRENCE_ID, occurrenceId)
        }
        return PendingIntent.getBroadcast(
            context,
            (occurrenceId.toInt() + (if (action == ReminderActionReceiver.ACTION_TAKEN) 0 else 1_000_000)),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
