package com.example.speakmicclean.cleaning

data class FrequencySweep(
    val startHz: Float,
    val endHz: Float,
)

data class CleaningProfile(
    val mode: CleaningMode,
    val tonesHz: List<Float>,
    val sweep: FrequencySweep?,
    val durationMs: Long,
    val pulseOnMs: Long,
    val pulseOffMs: Long,
    val intensity: Float,
) {

    companion object {

        fun create(mode: CleaningMode, custom: CustomCleaning): CleaningProfile = when (mode) {
            CleaningMode.WATER_EJECT -> CleaningProfile(
                mode = mode,
                tonesHz = listOf(165f),
                sweep = null,
                durationMs = 30_000L,
                pulseOnMs = 0L,
                pulseOffMs = 0L,
                intensity = 1f,
            )
            CleaningMode.DUST_CLEAN -> CleaningProfile(
                mode = mode,
                tonesHz = emptyList(),
                sweep = FrequencySweep(startHz = 300f, endHz = 800f),
                durationMs = 20_000L,
                pulseOnMs = 100L,
                pulseOffMs = 100L,
                intensity = 1f,
            )
            CleaningMode.DEEP_CLEAN -> CleaningProfile(
                mode = mode,
                tonesHz = listOf(165f, 440f),
                sweep = FrequencySweep(startHz = 200f, endHz = 2000f),
                durationMs = 60_000L,
                pulseOnMs = 500L,
                pulseOffMs = 200L,
                intensity = 1f,
            )
            CleaningMode.CUSTOM -> {
                val settings = custom.normalized()
                CleaningProfile(
                    mode = mode,
                    tonesHz = listOf(settings.frequencyHz),
                    sweep = null,
                    durationMs = settings.durationSeconds * 1_000L,
                    pulseOnMs = 0L,
                    pulseOffMs = 0L,
                    intensity = settings.intensityPercent / 100f,
                )
            }
        }
    }
}
