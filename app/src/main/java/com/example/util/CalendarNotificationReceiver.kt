package com.example.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.prefs.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CalendarNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferences(appContext)
                val settings = prefs.settingsFlow.first()
                val now = System.currentTimeMillis()

                when (action) {
                    CalendarNotificationHelper.ACTION_SHOW_AFTER_EVENT -> {
                        if (!settings.calendarNotificationEnabled) return@launch
                        val eventKey = intent.getStringExtra(CalendarNotificationHelper.EXTRA_EVENT_KEY)
                            ?: settings.trackedEventKey
                        val eventTitle = intent.getStringExtra(CalendarNotificationHelper.EXTRA_EVENT_TITLE)
                            ?: settings.trackedEventTitle.ifBlank { "Acara Kalender" }
                        val preTemplateId = intent.getStringExtra(CalendarNotificationHelper.EXTRA_PRE_TEMPLATE_ID)
                            ?: settings.preEventTemplateId

                        if (eventKey.isBlank() || settings.handledAfterEventKey == eventKey) {
                            return@launch
                        }

                        val expiresAt = now + CalendarNotificationHelper.ONE_DAY_MILLIS
                        prefs.markPostEventNotificationShown(
                            eventKey = eventKey,
                            eventTitle = eventTitle,
                            shownAtMillis = now,
                            expiresAtMillis = expiresAt
                        )
                        CalendarNotificationHelper.showAfterEventNotification(
                            context = appContext,
                            eventKey = eventKey,
                            eventTitle = eventTitle,
                            preEventTemplateId = preTemplateId,
                            expiresAtMillis = expiresAt
                        )
                    }

                    CalendarNotificationHelper.ACTION_DISMISS_AFTER_EVENT -> {
                        val eventKey = intent.getStringExtra(CalendarNotificationHelper.EXTRA_EVENT_KEY)
                            ?: settings.postEventNotifEventKey
                        CalendarNotificationHelper.cancelAfterEventNotification(appContext)
                        prefs.dismissPostEventNotification(markHandledKey = eventKey.takeIf { it.isNotBlank() })
                    }

                    CalendarNotificationHelper.ACTION_RESTORE_PRE_THEME -> {
                        CalendarNotificationHelper.cancelAfterEventNotification(appContext)
                        prefs.restorePreEventTemplateAndDismiss()
                    }

                    CalendarNotificationHelper.ACTION_KEEP_EVENT_THEME -> {
                        val eventKey = intent.getStringExtra(CalendarNotificationHelper.EXTRA_EVENT_KEY)
                            ?: settings.postEventNotifEventKey
                        CalendarNotificationHelper.cancelAfterEventNotification(appContext)
                        prefs.dismissPostEventNotification(markHandledKey = eventKey.takeIf { it.isNotBlank() })
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class CalendarBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferences(appContext)
                val settings = prefs.settingsFlow.first()
                if (!settings.calendarNotificationEnabled) return@launch

                val now = System.currentTimeMillis()
                // 1. Jika notifikasi pasca-acara sedang tampil, pastikan jadwal hapus 1 hari tetap aktif
                if (settings.postEventNotifEventKey.isNotBlank()) {
                    if (now >= settings.postEventNotifExpiresAtMillis) {
                        CalendarNotificationHelper.cancelAfterEventNotification(appContext)
                        prefs.dismissPostEventNotification(settings.postEventNotifEventKey)
                    } else {
                        CalendarNotificationHelper.scheduleDismissAlarm(
                            context = appContext,
                            eventKey = settings.postEventNotifEventKey,
                            expiresAtMillis = settings.postEventNotifExpiresAtMillis
                        )
                    }
                    return@launch
                }

                // 2. Jika sedang memperingati acara kalender dan belum ditangani, jadwalkan ulang notifikasi +1 hari
                if (settings.trackedEventKey.isNotBlank() &&
                    settings.trackedEventStartMillis > 0L &&
                    settings.handledAfterEventKey != settings.trackedEventKey
                ) {
                    val triggerAt = settings.trackedEventStartMillis + CalendarNotificationHelper.ONE_DAY_MILLIS
                    if (now >= triggerAt) {
                        val expiresAt = now + CalendarNotificationHelper.ONE_DAY_MILLIS
                        prefs.markPostEventNotificationShown(
                            eventKey = settings.trackedEventKey,
                            eventTitle = settings.trackedEventTitle.ifBlank { "Acara Kalender" },
                            shownAtMillis = now,
                            expiresAtMillis = expiresAt
                        )
                        CalendarNotificationHelper.showAfterEventNotification(
                            context = appContext,
                            eventKey = settings.trackedEventKey,
                            eventTitle = settings.trackedEventTitle.ifBlank { "Acara Kalender" },
                            preEventTemplateId = settings.preEventTemplateId,
                            expiresAtMillis = expiresAt
                        )
                    } else {
                        CalendarNotificationHelper.scheduleShowAlarm(
                            context = appContext,
                            eventKey = settings.trackedEventKey,
                            eventTitle = settings.trackedEventTitle.ifBlank { "Acara Kalender" },
                            preEventTemplateId = settings.preEventTemplateId,
                            triggerAtMillis = triggerAt
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
