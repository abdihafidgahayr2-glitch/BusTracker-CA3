package com.example.bustracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class DarkMode(val label: String) {
    SYSTEM("Follow phone setting"),
    LIGHT("Light"),
    DARK("Dark")
}

/** Change this in Settings to the address of your own buses.json (for example on GitHub). */
const val DEFAULT_SERVER_URL = "https://example.com/bustracker/"

data class AppSettings(
    val darkMode: DarkMode = DarkMode.SYSTEM,
    val fullAtPercent: Int = 80,
    val serverUrl: String = DEFAULT_SERVER_URL,
    val liveSimulation: Boolean = false
)

/** One DataStore file for the whole app. */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "bus_tracker_settings")

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val FULL_AT_PERCENT = intPreferencesKey("full_at_percent")
        val SERVER_URL = stringPreferencesKey("server_url")
        val LIVE_SIMULATION = booleanPreferencesKey("live_simulation")
    }

    val settings: Flow<AppSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            AppSettings(
                darkMode = DarkMode.entries.firstOrNull { it.name == prefs[Keys.DARK_MODE] } ?: DarkMode.SYSTEM,
                fullAtPercent = prefs[Keys.FULL_AT_PERCENT] ?: 80,
                serverUrl = prefs[Keys.SERVER_URL] ?: DEFAULT_SERVER_URL,
                liveSimulation = prefs[Keys.LIVE_SIMULATION] ?: false
            )
        }

    suspend fun setDarkMode(mode: DarkMode) {
        dataStore.edit { it[Keys.DARK_MODE] = mode.name }
    }

    suspend fun setFullAtPercent(percent: Int) {
        dataStore.edit { it[Keys.FULL_AT_PERCENT] = percent }
    }

    suspend fun setServerUrl(url: String) {
        dataStore.edit { it[Keys.SERVER_URL] = url.trim() }
    }

    suspend fun setLiveSimulation(on: Boolean) {
        dataStore.edit { it[Keys.LIVE_SIMULATION] = on }
    }
}
