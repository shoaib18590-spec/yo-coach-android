package com.yocoach.android.data.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.yocoach.android.MainActivity
import com.yocoach.android.data.settings.ProfilePreferences
import java.util.Calendar

object CoachReminderScheduler {
    const val ACTION_REMINDER = "com.yocoach.android.action.COACH_REMINDER"
    const val EXTRA_KIND = "reminder_kind"
    private const val CHANNEL_ID = "coach_reminders"
    private const val INTERVAL_DAY = AlarmManager.INTERVAL_DAY

    private data class Reminder(val kind: String, val preference: String, val timeKey: String, val requestCode: Int)

    private val reminders = listOf(
        Reminder("workout", "workout_notifications", "workout_time", 8101),
        Reminder("nutrition", "nutrition_notifications", "nutrition_time", 8102),
        Reminder("recovery", "recovery_notifications", "recovery_time", 8103)
    )

    fun scheduleAll(context: Context) {
        reminders.forEach { reminder ->
            if (ProfilePreferences.readFlag(context, reminder.preference)) {
                schedule(context, reminder)
            } else {
                cancel(context, reminder)
            }
        }
    }

    private fun schedule(context: Context, reminder: Reminder) {
        val time = ProfilePreferences.read(context, reminder.timeKey, defaultTime(reminder.kind))
        val parts = time.split(":")
        if (parts.size != 2) return
        val hour = parts[0].toIntOrNull() ?: return
        val minute = parts[1].toIntOrNull() ?: return
        if (hour !in 0..23 || minute !in 0..59) return

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = pendingIntent(context, reminder)
        alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, INTERVAL_DAY, pendingIntent)
    }

    private fun cancel(context: Context, reminder: Reminder) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, reminder))
    }

    private fun pendingIntent(context: Context, reminder: Reminder): PendingIntent {
        val intent = Intent(context, CoachReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_KIND, reminder.kind)
        }
        return PendingIntent.getBroadcast(
            context, reminder.requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun defaultTime(kind: String) = when (kind) {
        "workout" -> "18:00"
        "nutrition" -> "12:30"
        else -> "21:00"
    }

    fun rescheduleAfterBoot(context: Context) = scheduleAll(context)

    internal fun showReminder(context: Context, kind: String) {
        val title: String
        val message: String
        when (kind) {
            "workout" -> { title = "A moment for movement"; message = "Your workout reminder is here. Check in with your energy and plan your session." }
            "nutrition" -> { title = "Nutrition check-in"; message = "Log what you've eaten whenever it suits you. No meal categories needed." }
            "recovery" -> { title = "Recovery check-in"; message = "How are your energy, sleep and recovery today?" }
            else -> return
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Yo! Coach reminders", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val openApp = PendingIntent.getActivity(
            context, 8200, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val id = when (kind) { "workout" -> 8201; "nutrition" -> 8202; else -> 8203 }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked after scheduling. The app remains usable.
        }
    }
}

class CoachReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.intent.action.TIME_SET" || intent.action == "android.intent.action.TIMEZONE_CHANGED") {
            CoachReminderScheduler.rescheduleAfterBoot(context)
            return
        }
        if (intent.action != CoachReminderScheduler.ACTION_REMINDER) return
        val kind = intent.getStringExtra(CoachReminderScheduler.EXTRA_KIND) ?: return
        val preference = when (kind) {
            "workout" -> "workout_notifications"
            "nutrition" -> "nutrition_notifications"
            "recovery" -> "recovery_notifications"
            else -> return
        }
        if (ProfilePreferences.readFlag(context, preference)) {
            CoachReminderScheduler.showReminder(context, kind)
        }
    }
}
