package com.example.speakmicclean.audio

import com.example.speakmicclean.cleaning.CleaningMode
import com.example.speakmicclean.cleaning.CleaningProfile
import com.example.speakmicclean.cleaning.FrequencySweep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ToneGeneratorTest {

    @Test
    fun generatesOneFramePerSampleForTheWholeDuration() {
        val generator = ToneGenerator(profile(durationMs = 1_000L), sampleRate = 8_000)
        val buffer = ShortArray(256)
        var total = 0
        while (true) {
            val frames = generator.nextChunk(buffer)
            if (frames == 0) break
            total += frames
        }
        assertEquals(8_000, total)
    }

    @Test
    fun mixedOutputStaysWithinHeadroom() {
        val generator = ToneGenerator(
            profile(
                durationMs = 500L,
                tonesHz = listOf(165f, 440f),
                sweep = FrequencySweep(startHz = 200f, endHz = 2_000f),
            ),
            sampleRate = 44_100,
        )
        val buffer = ShortArray(512)
        var peak = 0
        while (true) {
            val frames = generator.nextChunk(buffer)
            if (frames == 0) break
            for (i in 0 until frames * 2) {
                peak = maxOf(peak, abs(buffer[i].toInt()))
            }
        }
        assertTrue("peak was $peak", peak in 1..(Short.MAX_VALUE * 0.95).toInt() + 1)
    }

    private fun profile(
        durationMs: Long,
        tonesHz: List<Float> = listOf(440f),
        sweep: FrequencySweep? = null,
    ) = CleaningProfile(
        mode = CleaningMode.CUSTOM,
        tonesHz = tonesHz,
        sweep = sweep,
        durationMs = durationMs,
        pulseOnMs = 0L,
        pulseOffMs = 0L,
        intensity = 1f,
    )
}
