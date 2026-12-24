package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppTemplates
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dompetku_prefs")

data class UserSettings(
    val userName: String = "Sobat Kaya",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val privacyMode: Boolean = false,
    val goldPricePerGram: Long = 1_550_000L,
    val hasSeededDefaults: Boolean = false,
    // Semua 28 level tema otomatis terbuka gratis & tetap aman saat Reset Semua Data!
    val activeTemplateId: String = AppTemplates.DEFAULT_ID,
    val unlockedTemplateIds: Set<String> = AppTemplates.allIds,
    val autoCalendarThemeEnabled: Boolean = true,
    val lastAutoAppliedEventKey: String = "",
    // Notifikasi kalender setelah 1 hari memperingati acara & hilang otomatis setelah 1 hari
    val calendarNotificationEnabled: Boolean = true,
    val trackedEventKey: String = "",
    val trackedEventTitle: String = "",
    val trackedEventTemplateId: String = "",
    val trackedEventStartMillis: Long = 0L,
    val preEventTemplateId: String = "",
    val postEventNotifEventKey: String = "",
    val postEventNotifTitle: String = "",
    val postEventNotifShownAtMillis: Long = 0L,
    val postEventNotifExpiresAtMillis: Long = 0L,
    val handledAfterEventKey: String = ""
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PRIVACY_MODE = booleanPreferencesKey("privacy_mode")
        val GOLD_PRICE = longPreferencesKey("gold_price_per_gram")
        val SEEDED_DEFAULTS = booleanPreferencesKey("seeded_defaults")
        val ACTIVE_TEMPLATE = stringPreferencesKey("active_template_id")
        val AUTO_CALENDAR_THEME = booleanPreferencesKey("auto_calendar_theme")
        val LAST_AUTO_EVENT_KEY = stringPreferencesKey("last_auto_event_key")
        val CALENDAR_NOTIF_ENABLED = booleanPreferencesKey("calendar_notif_enabled")
        val TRACKED_EVENT_KEY = stringPreferencesKey("tracked_event_key")
        val TRACKED_EVENT_TITLE = stringPreferencesKey("tracked_event_title")
        val TRACKED_EVENT_TEMPLATE_ID = stringPreferencesKey("tracked_event_template_id")
        val TRACKED_EVENT_START_MILLIS = longPreferencesKey("tracked_event_start_millis")
        val PRE_EVENT_TEMPLATE_ID = stringPreferencesKey("pre_event_template_id")
        val POST_EVENT_NOTIF_KEY = stringPreferencesKey("post_event_notif_key")
        val POST_EVENT_NOTIF_TITLE = stringPreferencesKey("post_event_notif_title")
        val POST_EVENT_NOTIF_SHOWN_AT = longPreferencesKey("post_event_notif_shown_at")
        val POST_EVENT_NOTIF_EXPIRES_AT = longPreferencesKey("post_event_notif_expires_at")
        val HANDLED_AFTER_EVENT_KEY = stringPreferencesKey("handled_after_event_key")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val theme = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.SYSTEM
        val allUnlocked = AppTemplates.allIds
        val activeId = prefs[Keys.ACTIVE_TEMPLATE]
            ?.takeIf { it in allUnlocked }
            ?: AppTemplates.DEFAULT_ID

        UserSettings(
            userName = prefs[Keys.USER_NAME]?.takeIf { it.isNotBlank() } ?: "Sobat Kaya",
            themeMode = theme,
            privacyMode = prefs[Keys.PRIVACY_MODE] ?: false,
            goldPricePerGram = prefs[Keys.GOLD_PRICE] ?: 1_550_000L,
            hasSeededDefaults = prefs[Keys.SEEDED_DEFAULTS] ?: false,
            activeTemplateId = activeId,
            unlockedTemplateIds = allUnlocked,
            autoCalendarThemeEnabled = prefs[Keys.AUTO_CALENDAR_THEME] ?: true,
            lastAutoAppliedEventKey = prefs[Keys.LAST_AUTO_EVENT_KEY] ?: "",
            calendarNotificationEnabled = prefs[Keys.CALENDAR_NOTIF_ENABLED] ?: true,
            trackedEventKey = prefs[Keys.TRACKED_EVENT_KEY] ?: "",
            trackedEventTitle = prefs[Keys.TRACKED_EVENT_TITLE] ?: "",
            trackedEventTemplateId = prefs[Keys.TRACKED_EVENT_TEMPLATE_ID] ?: "",
            trackedEventStartMillis = prefs[Keys.TRACKED_EVENT_START_MILLIS] ?: 0L,
            preEventTemplateId = prefs[Keys.PRE_EVENT_TEMPLATE_ID] ?: "",
            postEventNotifEventKey = prefs[Keys.POST_EVENT_NOTIF_KEY] ?: "",
            postEventNotifTitle = prefs[Keys.POST_EVENT_NOTIF_TITLE] ?: "",
            postEventNotifShownAtMillis = prefs[Keys.POST_EVENT_NOTIF_SHOWN_AT] ?: 0L,
            postEventNotifExpiresAtMillis = prefs[Keys.POST_EVENT_NOTIF_EXPIRES_AT] ?: 0L,
            handledAfterEventKey = prefs[Keys.HANDLED_AFTER_EVENT_KEY] ?: ""
        )
    }

    suspend fun setUserName(name: String) {
        val clean = name.trim().ifBlank { "Sobat Kaya" }
        context.dataStore.edit { it[Keys.USER_NAME] = clean }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPrivacyMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRIVACY_MODE] = enabled }
    }

    suspend fun setGoldPricePerGram(price: Long) {
        context.dataStore.edit { it[Keys.GOLD_PRICE] = price.coerceAtLeast(100_000L) }
    }

    suspend fun markSeededDefaults() {
        context.dataStore.edit { it[Keys.SEEDED_DEFAULTS] = true }
    }

    suspend fun setActiveTemplate(templateId: String) {
        if (templateId in AppTemplates.allIds) {
            context.dataStore.edit { prefs ->
                prefs[Keys.ACTIVE_TEMPLATE] = templateId
            }
        }
    }

    suspend fun setAutoCalendarThemeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_CALENDAR_THEME] = enabled
        }
    }

    suspend fun setCalendarNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CALENDAR_NOTIF_ENABLED] = enabled
        }
    }

    suspend fun applyAutoEventTemplate(
        eventKey: String,
        eventTitle: String,
        templateId: String,
        startMillis: Long
    ) {
        if (templateId in AppTemplates.allIds) {
            context.dataStore.edit { prefs ->
                val currentActive = prefs[Keys.ACTIVE_TEMPLATE] ?: AppTemplates.DEFAULT_ID
                val existingTrackedKey = prefs[Keys.TRACKED_EVENT_KEY] ?: ""
                if (existingTrackedKey != eventKey) {
                    if (currentActive != templateId) {
                        prefs[Keys.PRE_EVENT_TEMPLATE_ID] = currentActive
                    }
                    prefs[Keys.TRACKED_EVENT_KEY] = eventKey
                    prefs[Keys.TRACKED_EVENT_TITLE] = eventTitle
                    prefs[Keys.TRACKED_EVENT_TEMPLATE_ID] = templateId
                    prefs[Keys.TRACKED_EVENT_START_MILLIS] = startMillis
                }
                prefs[Keys.ACTIVE_TEMPLATE] = templateId
                prefs[Keys.LAST_AUTO_EVENT_KEY] = eventKey
            }
        }
    }

    suspend fun recordTrackedCalendarEvent(
        eventKey: String,
        eventTitle: String,
        templateId: String,
        startMillis: Long
    ) {
        context.dataStore.edit { prefs ->
            val existingKey = prefs[Keys.TRACKED_EVENT_KEY] ?: ""
            if (existingKey != eventKey) {
                val currentActive = prefs[Keys.ACTIVE_TEMPLATE] ?: AppTemplates.DEFAULT_ID
                if (currentActive != templateId && (prefs[Keys.PRE_EVENT_TEMPLATE_ID] ?: "").isBlank()) {
                    prefs[Keys.PRE_EVENT_TEMPLATE_ID] = currentActive
                }
                prefs[Keys.TRACKED_EVENT_KEY] = eventKey
                prefs[Keys.TRACKED_EVENT_TITLE] = eventTitle
                prefs[Keys.TRACKED_EVENT_TEMPLATE_ID] = templateId
                prefs[Keys.TRACKED_EVENT_START_MILLIS] = startMillis
            }
        }
    }

    suspend fun markPostEventNotificationShown(
        eventKey: String,
        eventTitle: String,
        shownAtMillis: Long,
        expiresAtMillis: Long
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POST_EVENT_NOTIF_KEY] = eventKey
            prefs[Keys.POST_EVENT_NOTIF_TITLE] = eventTitle
            prefs[Keys.POST_EVENT_NOTIF_SHOWN_AT] = shownAtMillis
            prefs[Keys.POST_EVENT_NOTIF_EXPIRES_AT] = expiresAtMillis
        }
    }

    suspend fun dismissPostEventNotification(markHandledKey: String? = null) {
        context.dataStore.edit { prefs ->
            val keyToMark = markHandledKey
                ?: prefs[Keys.POST_EVENT_NOTIF_KEY]
                ?: prefs[Keys.TRACKED_EVENT_KEY]
                ?: ""
            if (keyToMark.isNotBlank()) {
                prefs[Keys.HANDLED_AFTER_EVENT_KEY] = keyToMark
            }
            prefs[Keys.POST_EVENT_NOTIF_KEY] = ""
            prefs[Keys.POST_EVENT_NOTIF_TITLE] = ""
            prefs[Keys.POST_EVENT_NOTIF_SHOWN_AT] = 0L
            prefs[Keys.POST_EVENT_NOTIF_EXPIRES_AT] = 0L
        }
    }

    suspend fun revertExpiredEventTheme(fallbackTemplateId: String) {
        val safeId = fallbackTemplateId
            .takeIf { it in AppTemplates.allIds && !AppTemplates.byId(it).isExclusiveCalendarEvent }
            ?: AppTemplates.DEFAULT_ID
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_TEMPLATE] = safeId
            prefs[Keys.PRE_EVENT_TEMPLATE_ID] = ""
        }
    }

    suspend fun restorePreEventTemplateAndDismiss() {
        context.dataStore.edit { prefs ->
            val preId = prefs[Keys.PRE_EVENT_TEMPLATE_ID]
                ?.takeIf { it in AppTemplates.allIds && !AppTemplates.byId(it).isExclusiveCalendarEvent }
                ?: AppTemplates.DEFAULT_ID
            prefs[Keys.ACTIVE_TEMPLATE] = preId
            val keyToMark = prefs[Keys.POST_EVENT_NOTIF_KEY]
                ?: prefs[Keys.TRACKED_EVENT_KEY]
                ?: ""
            if (keyToMark.isNotBlank()) {
                prefs[Keys.HANDLED_AFTER_EVENT_KEY] = keyToMark
            }
            prefs[Keys.POST_EVENT_NOTIF_KEY] = ""
            prefs[Keys.POST_EVENT_NOTIF_TITLE] = ""
            prefs[Keys.POST_EVENT_NOTIF_SHOWN_AT] = 0L
            prefs[Keys.POST_EVENT_NOTIF_EXPIRES_AT] = 0L
            prefs[Keys.PRE_EVENT_TEMPLATE_ID] = ""
        }
    }
}
