package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.TatkalReminderEntity
import java.util.Calendar
import java.util.TimeZone

object TatkalTimeCalculator {
    private val istZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    /**
     * Given a journey date (millis), calculates the official Tatkal booking opening timestamp (IST)
     * which is 1 day prior to the journey date at 10:00 AM IST (AC) or 11:00 AM IST (Non-AC/SL).
     */
    fun calculateWindowOpenMillis(journeyDateMillis: Long, isAcClass: Boolean): Long {
        val cal = Calendar.getInstance(istZone).apply {
            timeInMillis = journeyDateMillis
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, if (isAcClass) 10 else 11)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Calculates milliseconds remaining until the next upcoming AC or Non-AC Tatkal window in IST.
     */
    fun millisUntilNextWindow(nowMillis: Long, isAcClass: Boolean): Long {
        val cal = Calendar.getInstance(istZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, if (isAcClass) 10 else 11)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (cal.timeInMillis - nowMillis).coerceAtLeast(0L)
    }

    fun currentIstHourMinuteSecond(nowMillis: Long): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance(istZone).apply { timeInMillis = nowMillis }
        return Triple(
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            cal.get(Calendar.SECOND),
        )
    }

    fun tomorrowIstStartMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance(istZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}

class TatkalAlarmScheduler(private val context: Context) {
    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun schedule(reminder: TatkalReminderEntity) {
        if (!reminder.isEnabled) return
        val manager = alarmManager ?: return
        val now = System.currentTimeMillis()
        if (reminder.triggerAtMillis <= now) return

        val pendingIntent = buildPendingIntent(reminder)
        manager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reminder.triggerAtMillis,
            pendingIntent,
        )
    }

    fun cancel(reminderId: Int) {
        val manager = alarmManager ?: return
        val intent = Intent(context, TatkalReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        manager.cancel(pendingIntent)
    }

    private fun buildPendingIntent(reminder: TatkalReminderEntity): PendingIntent {
        val intent = Intent(context, TatkalReminderReceiver::class.java).apply {
            putExtra(TatkalNotificationConstants.EXTRA_REMINDER_ID, reminder.id)
            putExtra(
                TatkalNotificationConstants.EXTRA_TRAIN_LABEL,
                "${reminder.trainNumber} ${reminder.trainName}",
            )
            putExtra(TatkalNotificationConstants.EXTRA_CLASS_CODE, reminder.tatkalClassCode)
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
