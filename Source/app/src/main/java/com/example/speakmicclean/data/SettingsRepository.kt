package com.example.speakmicclean.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.speakmicclean.cleaning.CustomCleaning
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {

    private val dataStore = context.applicationContext.settingsStore

    val themeMode: Flow<ThemeMode> = dataStore.data
        .map { prefs -> ThemeMode.fromStorage(prefs[THEME_MODE_KEY]) }
        .distinctUntilChanged()

    val customCleaning: Flow<CustomCleaning> = dataStore.data
        .map { prefs -> readCustomCleaning(prefs) }
        .distinctUntilChanged()

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs -> prefs[THEME_MODE_KEY] = mode.name }
    }

    suspend fun updateCustomCleaning(transform: (CustomCleaning) -> CustomCleaning) {
        dataStore.edit { prefs ->
            val updated = transform(readCustomCleaning(prefs)).normalized()
            prefs[CUSTOM_FREQUENCY_KEY] = updated.frequencyHz
            prefs[CUSTOM_DURATION_KEY] = updated.durationSeconds
            prefs[CUSTOM_INTENSITY_KEY] = updated.intensityPercent
        }
    }

    private fun readCustomCleaning(prefs: Preferences): CustomCleaning = CustomCleaning(
        frequencyHz = prefs[CUSTOM_FREQUENCY_KEY] ?: CustomCleaning.DEFAULT_FREQUENCY_HZ,
        durationSeconds = prefs[CUSTOM_DURATION_KEY] ?: CustomCleaning.DEFAULT_DURATION_SECONDS,
        intensityPercent = prefs[CUSTOM_INTENSITY_KEY] ?: CustomCleaning.DEFAULT_INTENSITY_PERCENT,
    ).normalized()

    private companion object {
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val CUSTOM_FREQUENCY_KEY = floatPreferencesKey("custom_frequency_hz")
        val CUSTOM_DURATION_KEY = intPreferencesKey("custom_duration_seconds")
        val CUSTOM_INTENSITY_KEY = intPreferencesKey("custom_intensity_percent")
    }
}
