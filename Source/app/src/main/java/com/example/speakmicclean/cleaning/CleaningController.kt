package com.example.speakmicclean.cleaning

import android.os.SystemClock
import android.util.Log
import com.example.speakmicclean.audio.AudioEngine
import com.example.speakmicclean.audio.VibrationEngine
import com.example.speakmicclean.data.SessionRecord
import com.example.speakmicclean.data.SessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Owns the single active cleaning session and publishes its progress. */
class CleaningController(
    private val audio: AudioEngine,
    private val vibration: VibrationEngine,
    private val sessions: SessionRepository,
) {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate + CoroutineExceptionHandler { _, error ->
            Log.e(TAG, "Cleaning session failed", error)
        },
    )
    private val mutableState = MutableStateFlow<CleaningState>(CleaningState.Idle)
    val state: StateFlow<CleaningState> = mutableState.asStateFlow()
    private var session: Job? = null

    /** Starts [profile] unless a session is already running. Returns false in that case. */
    fun start(profile: CleaningProfile): Boolean {
        if (session?.isActive == true) return false
        mutableState.value = CleaningState.Running(profile, elapsedMs = 0L)
        session = scope.launch { runSession(profile) }
        return true
    }

    fun stop() {
        session?.cancel()
    }

    private suspend fun runSession(profile: CleaningProfile) {
        val startedAt = System.currentTimeMillis()
        val clockStart = SystemClock.elapsedRealtime()
        var elapsedMs = 0L
        vibration.start(profile)
        try {
            coroutineScope {
                launch(Dispatchers.IO) { playAudio(profile) }
                while (true) {
                    elapsedMs = (SystemClock.elapsedRealtime() - clockStart).coerceAtMost(profile.durationMs)
                    mutableState.value = CleaningState.Running(profile, elapsedMs)
                    if (elapsedMs >= profile.durationMs) break
                    delay(TICK_INTERVAL_MS)
                }
            }
        } finally {
            vibration.stop()
            mutableState.value = CleaningState.Idle
            val record = SessionRecord(
                mode = profile.mode,
                startedAtMillis = startedAt,
                elapsedMs = elapsedMs,
                completed = elapsedMs >= profile.durationMs,
            )
            scope.launch { sessions.add(record) }
        }
    }

    private suspend fun playAudio(profile: CleaningProfile) {
        try {
            audio.play(profile)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.e(TAG, "Audio playback failed", error)
        }
    }

    private companion object {
        const val TAG = "CleaningController"
        const val TICK_INTERVAL_MS = 250L
    }
}
