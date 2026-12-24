package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.theme.AppTemplates

object CalendarNotificationHelper {

    const val ONE_DAY_MILLIS: Long = 24L * 60L * 60L * 1000L
    const val CHANNEL_ID = "dompetku_calendar_events"
    const val NOTIFICATION_ID = 2801

    private const val REQ_SHOW_ALARM = 2810
    private const val REQ_DISMISS_ALARM = 2811
    private const val REQ_OPEN_APP = 2812
    private const val REQ_RESTORE_THEME = 2813
    private const val REQ_KEEP_THEME = 2814

    const val ACTION_SHOW_AFTER_EVENT = "com.example.action.SHOW_AFTER_EVENT_CALENDAR_NOTIF"
    const val ACTION_DISMISS_AFTER_EVENT = "com.example.action.DISMISS_AFTER_EVENT_CALENDAR_NOTIF"
    const val ACTION_RESTORE_PRE_THEME = "com.example.action.RESTORE_PRE_EVENT_THEME"
    const val ACTION_KEEP_EVENT_THEME = "com.example.action.KEEP_EVENT_THEME"

    const val EXTRA_EVENT_KEY = "extra_event_key"
    const val EXTRA_EVENT_TITLE = "extra_event_title"
    const val EXTRA_PRE_TEMPLATE_ID = "extra_pre_template_id"
    const val EXTRA_EXPIRES_AT_MILLIS = "extra_expires_at_millis"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Pengingat Acara Kalender",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notifikasi setelah 1 hari memperingati acara kalender dan hilang otomatis setelah 1 hari."
                    setShowBadge(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun showAfterEventNotification(
        context: Context,
        eventKey: String,
        eventTitle: String,
        preEventTemplateId: String,
        expiresAtMillis: Long
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val now = System.currentTimeMillis()
        val remainingMillis = (expiresAtMillis - now).coerceAtLeast(1_000L)
        if (now >= expiresAtMillis) {
            cancelAfterEventNotification(context)
            return false
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            REQ_OPEN_APP,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val keepIntent = Intent(context, CalendarNotificationReceiver::class.java).apply {
            action = ACTION_KEEP_EVENT_THEME
            putExtra(EXTRA_EVENT_KEY, eventKey)
        }
        val keepPendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_KEEP_THEME,
            keepIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val hasValidPreTheme = preEventTemplateId.isNotBlank() && preEventTemplateId in AppTemplates.allIds
        val preThemeName = if (hasValidPreTheme) AppTemplates.byId(preEventTemplateId).name else null

        val bodyText = if (preThemeName != null) {
            "1 hari memperingati $eventTitle telah selesai. Kembali ke tema $preThemeName atau tetap pakai tema saat ini? Notifikasi ini akan hilang otomatis dalam ${formatRemainingShort(remainingMillis)}."
        } else {
            "1 hari memperingati $eventTitle telah selesai. Tema tetap bisa diganti kapan saja di DompetKu. Notifikasi ini akan hilang otomatis dalam ${formatRemainingShort(remainingMillis)}."
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calendar_notification)
            .setContentTitle("Peringatan Kalender • $eventTitle")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPendingIntent)
            // Otomatis hilang dari panel notifikasi Android setelah 1 hari (API 26+)
            .setTimeoutAfter(remainingMillis)
            .setDeleteIntent(keepPendingIntent)

        if (hasValidPreTheme) {
            val restoreIntent = Intent(context, CalendarNotificationReceiver::class.java).apply {
                action = ACTION_RESTORE_PRE_THEME
                putExtra(EXTRA_EVENT_KEY, eventKey)
                putExtra(EXTRA_PRE_TEMPLATE_ID, preEventTemplateId)
            }
            val restorePendingIntent = PendingIntent.getBroadcast(
                context,
                REQ_RESTORE_THEME,
                restoreIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Tema Awal", restorePendingIntent)
        }

        builder.addAction(0, "Tetap Pakai", keepPendingIntent)

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())

        // Cadangan AlarmManager agar notifikasi juga otomatis hilang di API 24-25 & OEM tertentu
        scheduleDismissAlarm(context, eventKey, expiresAtMillis)
        return true
    }

    fun cancelAfterEventNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        cancelDismissAlarm(context)
    }

    fun scheduleShowAlarm(
        context: Context,
        eventKey: String,
        eventTitle: String,
        preEventTemplateId: String,
        triggerAtMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CalendarNotificationReceiver::class.java).apply {
            action = ACTION_SHOW_AFTER_EVENT
            putExtra(EXTRA_EVENT_KEY, eventKey)
            putExtra(EXTRA_EVENT_TITLE, eventTitle)
            putExtra(EXTRA_PRE_TEMPLATE_ID, preEventTemplateId)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_SHOW_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val safeTrigger = triggerAtMillis.coerceAtLeast(System.currentTimeMillis() + 5_000L)
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pi)
        }
    }

    fun cancelShowAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CalendarNotificationReceiver::class.java).apply {
            action = ACTION_SHOW_AFTER_EVENT
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_SHOW_ALARM,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }

    fun scheduleDismissAlarm(
        context: Context,
        eventKey: String,
        expiresAtMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CalendarNotificationReceiver::class.java).apply {
            action = ACTION_DISMISS_AFTER_EVENT
            putExtra(EXTRA_EVENT_KEY, eventKey)
            putExtra(EXTRA_EXPIRES_AT_MILLIS, expiresAtMillis)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_DISMISS_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val safeTrigger = expiresAtMillis.coerceAtLeast(System.currentTimeMillis() + 5_000L)
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pi)
        }
    }

    fun cancelDismissAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CalendarNotificationReceiver::class.java).apply {
            action = ACTION_DISMISS_AFTER_EVENT
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_DISMISS_ALARM,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }

    fun formatRemainingShort(remainingMillis: Long): String {
        if (remainingMillis <= 0L) return "sebentar lagi"
        val totalMinutes = (remainingMillis / 60_000L).coerceAtLeast(1L)
        val hours = totalMinutes / 60L
        return when {
            hours >= 24L -> "1 hari"
            hours >= 1L -> "$hours jam"
            else -> "$totalMinutes menit"
        }
    }
}
