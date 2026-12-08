package com.example.speakmicclean.cleaning

import org.junit.Assert.assertEquals
import org.junit.Test

class CleaningProfileTest {

    @Test
    fun presetDurationsMatchTheDocumentation() {
        val defaults = CustomCleaning()
        assertEquals(30_000L, CleaningProfile.create(CleaningMode.WATER_EJECT, defaults).durationMs)
        assertEquals(20_000L, CleaningProfile.create(CleaningMode.DUST_CLEAN, defaults).durationMs)
        assertEquals(60_000L, CleaningProfile.create(CleaningMode.DEEP_CLEAN, defaults).durationMs)
    }

    @Test
    fun customProfileIsClampedToSafeRanges() {
        val profile = CleaningProfile.create(
            CleaningMode.CUSTOM,
            CustomCleaning(frequencyHz = 5f, durationSeconds = 999, intensityPercent = 0),
        )
        assertEquals(100f, profile.tonesHz.single(), 0f)
        assertEquals(120_000L, profile.durationMs)
        assertEquals(0.1f, profile.intensity, 0.0001f)
    }

    @Test
    fun formatsDurationsAsMinutesAndSeconds() {
        assertEquals("0:00", formatDuration(0L))
        assertEquals("0:01", formatDuration(1L))
        assertEquals("0:30", formatDuration(30_000L))
        assertEquals("1:05", formatDuration(65_000L))
    }
}
