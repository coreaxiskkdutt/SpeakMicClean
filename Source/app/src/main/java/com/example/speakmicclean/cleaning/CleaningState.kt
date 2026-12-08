package com.example.speakmicclean.cleaning

sealed interface CleaningState {

    data object Idle : CleaningState

    data class Running(
        val profile: CleaningProfile,
        val elapsedMs: Long,
    ) : CleaningState {

        val remainingMs: Long
            get() = (profile.durationMs - elapsedMs).coerceAtLeast(0L)

        val progress: Float
            get() = (elapsedMs.toFloat() / profile.durationMs).coerceIn(0f, 1f)
    }
}
