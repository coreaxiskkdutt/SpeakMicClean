package com.example.speakmicclean.data

import com.example.speakmicclean.cleaning.CleaningMode
import org.json.JSONObject

data class SessionRecord(
    val mode: CleaningMode,
    val startedAtMillis: Long,
    val elapsedMs: Long,
    val completed: Boolean,
)

internal fun SessionRecord.toJson(): JSONObject = JSONObject()
    .put(KEY_MODE, mode.name)
    .put(KEY_STARTED_AT, startedAtMillis)
    .put(KEY_ELAPSED_MS, elapsedMs)
    .put(KEY_COMPLETED, completed)

internal fun JSONObject.toSessionRecord(): SessionRecord? = runCatching {
    SessionRecord(
        mode = CleaningMode.valueOf(getString(KEY_MODE)),
        startedAtMillis = getLong(KEY_STARTED_AT),
        elapsedMs = getLong(KEY_ELAPSED_MS),
        completed = getBoolean(KEY_COMPLETED),
    )
}.getOrNull()

private const val KEY_MODE = "mode"
private const val KEY_STARTED_AT = "startedAt"
private const val KEY_ELAPSED_MS = "elapsedMs"
private const val KEY_COMPLETED = "completed"
