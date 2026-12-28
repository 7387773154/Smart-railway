package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object TatkalNotificationConstants {
    const val CHANNEL_ID = "tatkal_reminders_channel"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_TRAIN_LABEL = "extra_train_label"
    const val EXTRA_CLASS_CODE = "extra_class_code"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.tatkal_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.tatkal_channel_description)
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }
}

class TatkalReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        TatkalNotificationConstants.ensureChannel(context)
        val reminderId = intent.getIntExtra(TatkalNotificationConstants.EXTRA_REMINDER_ID, 0)
        val trainLabel = intent.getStringExtra(TatkalNotificationConstants.EXTRA_TRAIN_LABEL) ?: "Train"
        val classCode = intent.getStringExtra(TatkalNotificationConstants.EXTRA_CLASS_CODE) ?: "AC"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            reminderId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val windowText = if (classCode == "AC") "AC Tatkal (10:00 AM IST)" else "Non-AC Tatkal (11:00 AM IST)"
        val notification = NotificationCompat.Builder(context, TatkalNotificationConstants.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.tatkal_notification_title, trainLabel))
            .setContentText(context.getString(R.string.tatkal_notification_body, windowText))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(context.getString(R.string.tatkal_notification_body, windowText)),
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(reminderId, notification)
    }
}
