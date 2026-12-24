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
    // Semua 26 level tema otomatis terbuka gratis & tetap aman saat Reset Semua Data!
    val activeTemplateId: String = AppTemplates.DEFAULT_ID,
    val unlockedTemplateIds: Set<String> = AppTemplates.allIds,
    val autoCalendarThemeEnabled: Boolean = true,
    val lastAutoAppliedEventKey: String = ""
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
            lastAutoAppliedEventKey = prefs[Keys.LAST_AUTO_EVENT_KEY] ?: ""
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

    suspend fun applyAutoEventTemplate(eventKey: String, templateId: String) {
        if (templateId in AppTemplates.allIds) {
            context.dataStore.edit { prefs ->
                prefs[Keys.ACTIVE_TEMPLATE] = templateId
                prefs[Keys.LAST_AUTO_EVENT_KEY] = eventKey
            }
        }
    }
}
