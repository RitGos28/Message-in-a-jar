package com.ritwikg.messageinajar.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

// Must stay "app_settings": "settings" is the legacy v1.9 store.
private val Context.appSettingsStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

class SettingsRepository(context: Context) {

    private val store: DataStore<Preferences> = context.applicationContext.appSettingsStore

    val settings: Flow<AppSettings> = store.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toSettings() }
        .distinctUntilChanged()

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        store.edit { prefs ->
            val next = transform(prefs.toSettings())
            prefs[Keys.SYNC_TO_CLOUD] = next.syncToCloud
            prefs[Keys.DAILY_REMINDER] = next.dailyReminder
            prefs[Keys.REMINDER_MINUTE] = next.reminderMinuteOfDay.coerceIn(0, 24 * 60 - 1)
            prefs[Keys.DAILY_PROMPTS] = next.dailyPrompts
            prefs[Keys.BOTTLE_ALERTS] = next.bottleAlerts
            prefs[Keys.APP_LOCK] = next.appLock
        }
    }

    private object Keys {
        val SYNC_TO_CLOUD = booleanPreferencesKey("sync_to_cloud")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute_of_day")
        val DAILY_PROMPTS = booleanPreferencesKey("daily_prompts")
        val BOTTLE_ALERTS = booleanPreferencesKey("bottle_alerts")
        val APP_LOCK = booleanPreferencesKey("app_lock")
    }

    private fun Preferences.toSettings(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            syncToCloud = this[Keys.SYNC_TO_CLOUD] ?: d.syncToCloud,
            dailyReminder = this[Keys.DAILY_REMINDER] ?: d.dailyReminder,
            reminderMinuteOfDay = (this[Keys.REMINDER_MINUTE] ?: d.reminderMinuteOfDay).coerceIn(0, 24 * 60 - 1),
            dailyPrompts = this[Keys.DAILY_PROMPTS] ?: d.dailyPrompts,
            bottleAlerts = this[Keys.BOTTLE_ALERTS] ?: d.bottleAlerts,
            appLock = this[Keys.APP_LOCK] ?: d.appLock,
        )
    }
}
