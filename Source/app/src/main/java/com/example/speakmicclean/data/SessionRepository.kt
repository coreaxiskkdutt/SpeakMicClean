package com.example.speakmicclean.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.sessionStore: DataStore<Preferences> by preferencesDataStore(name = "sessions")

class SessionRepository(context: Context) {

    private val dataStore = context.applicationContext.sessionStore

    val sessions: Flow<List<SessionRecord>> = dataStore.data.map { prefs -> decode(prefs[SESSIONS_KEY]) }

    suspend fun add(record: SessionRecord) {
        dataStore.edit { prefs ->
            prefs[SESSIONS_KEY] = encode((listOf(record) + decode(prefs[SESSIONS_KEY])).take(MAX_SESSIONS))
        }
    }

    suspend fun clear() {
        dataStore.edit { prefs -> prefs.remove(SESSIONS_KEY) }
    }

    private companion object {
        const val MAX_SESSIONS = 100
        val SESSIONS_KEY = stringPreferencesKey("sessions")

        fun encode(records: List<SessionRecord>): String {
            val array = JSONArray()
            records.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun decode(raw: String?): List<SessionRecord> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val array = JSONArray(raw)
                List(array.length()) { index -> array.optJSONObject(index)?.toSessionRecord() }.filterNotNull()
            }.getOrDefault(emptyList())
        }
    }
}
