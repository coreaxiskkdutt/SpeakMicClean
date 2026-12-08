package com.example.speakmicclean.cleaning

data class CustomCleaning(
    val frequencyHz: Float = DEFAULT_FREQUENCY_HZ,
    val durationSeconds: Int = DEFAULT_DURATION_SECONDS,
    val intensityPercent: Int = DEFAULT_INTENSITY_PERCENT,
) {

    fun normalized(): CustomCleaning = CustomCleaning(
        frequencyHz = frequencyHz.coerceIn(MIN_FREQUENCY_HZ, MAX_FREQUENCY_HZ),
        durationSeconds = durationSeconds.coerceIn(MIN_DURATION_SECONDS, MAX_DURATION_SECONDS),
        intensityPercent = intensityPercent.coerceIn(MIN_INTENSITY_PERCENT, MAX_INTENSITY_PERCENT),
    )

    companion object {
        const val MIN_FREQUENCY_HZ = 100f
        const val MAX_FREQUENCY_HZ = 2000f
        const val DEFAULT_FREQUENCY_HZ = 165f
        const val MIN_DURATION_SECONDS = 10
        const val MAX_DURATION_SECONDS = 120
        const val DEFAULT_DURATION_SECONDS = 30
        const val MIN_INTENSITY_PERCENT = 10
        const val MAX_INTENSITY_PERCENT = 100
        const val DEFAULT_INTENSITY_PERCENT = 80
    }
}
