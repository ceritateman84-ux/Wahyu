package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppTemplates
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dompetku_prefs")

data class UserSettings(
    val userName: String = "Sobat Kaya",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val privacyMode: Boolean = false,
    val goldPricePerGram: Long = 1_550_000L,
    val hasSeededDefaults: Boolean = false,
    // Disimpan di DataStore terpisah dari database Room — TIDAK ikut terhapus saat Reset Semua Data!
    val activeTemplateId: String = AppTemplates.DEFAULT_ID,
    val unlockedTemplateIds: Set<String> = setOf(AppTemplates.DEFAULT_ID),
    val templateAdProgress: Map<String, Int> = emptyMap()
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PRIVACY_MODE = booleanPreferencesKey("privacy_mode")
        val GOLD_PRICE = longPreferencesKey("gold_price_per_gram")
        val SEEDED_DEFAULTS = booleanPreferencesKey("seeded_defaults")
        val ACTIVE_TEMPLATE = stringPreferencesKey("active_template_id")
        val UNLOCKED_TEMPLATES = stringSetPreferencesKey("unlocked_template_ids")
        val TEMPLATE_AD_PROGRESS = stringPreferencesKey("template_ad_progress_json")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val theme = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.SYSTEM
        val unlocked = (prefs[Keys.UNLOCKED_TEMPLATES] ?: emptySet()) + AppTemplates.DEFAULT_ID
        val progressMap = decodeProgressMap(prefs[Keys.TEMPLATE_AD_PROGRESS])
        val activeId = prefs[Keys.ACTIVE_TEMPLATE]
            ?.takeIf { it in unlocked }
            ?: AppTemplates.DEFAULT_ID

        UserSettings(
            userName = prefs[Keys.USER_NAME]?.takeIf { it.isNotBlank() } ?: "Sobat Kaya",
            themeMode = theme,
            privacyMode = prefs[Keys.PRIVACY_MODE] ?: false,
            goldPricePerGram = prefs[Keys.GOLD_PRICE] ?: 1_550_000L,
            hasSeededDefaults = prefs[Keys.SEEDED_DEFAULTS] ?: false,
            activeTemplateId = activeId,
            unlockedTemplateIds = unlocked,
            templateAdProgress = progressMap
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
        context.dataStore.edit { prefs ->
            val unlocked = (prefs[Keys.UNLOCKED_TEMPLATES] ?: emptySet()) + AppTemplates.DEFAULT_ID
            if (templateId in unlocked) {
                prefs[Keys.ACTIVE_TEMPLATE] = templateId
            }
        }
    }

    /**
     * Tambah progres tonton iklan untuk template tertentu.
     * Mengembalikan Pair(sudahTerbukaSekarang, totalIklanDitonton).
     */
    suspend fun recordAdWatched(templateId: String, requiredAds: Int): Pair<Boolean, Int> {
        var unlockedNow = false
        var newCount = 0
        context.dataStore.edit { prefs ->
            val currentUnlocked = (prefs[Keys.UNLOCKED_TEMPLATES] ?: emptySet()) + AppTemplates.DEFAULT_ID
            val currentProgress = decodeProgressMap(prefs[Keys.TEMPLATE_AD_PROGRESS]).toMutableMap()
            newCount = (currentProgress[templateId] ?: 0) + 1
            currentProgress[templateId] = newCount.coerceAtMost(requiredAds.coerceAtLeast(1))
            prefs[Keys.TEMPLATE_AD_PROGRESS] = encodeProgressMap(currentProgress)

            if (newCount >= requiredAds) {
                prefs[Keys.UNLOCKED_TEMPLATES] = currentUnlocked + templateId
                prefs[Keys.ACTIVE_TEMPLATE] = templateId
                unlockedNow = true
            }
        }
        return unlockedNow to newCount
    }

    private fun decodeProgressMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val out = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                out[k] = obj.optInt(k, 0)
            }
            out
        }.getOrDefault(emptyMap())
    }

    private fun encodeProgressMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }
}
