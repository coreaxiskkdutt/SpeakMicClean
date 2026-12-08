package com.example.speakmicclean.audio

import com.example.speakmicclean.cleaning.CleaningProfile
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Produces interleaved stereo PCM for a [CleaningProfile].
 * Fixed tones and an optional sweep are mixed with equal weight and kept
 * below [HEADROOM] of full scale so the mix never clips.
 */
internal class ToneGenerator(
    profile: CleaningProfile,
    private val sampleRate: Int,
) {
    private val totalFrames: Long = profile.durationMs * sampleRate / 1_000L
    private val sweep = profile.sweep
    private val toneIncrements = DoubleArray(profile.tonesHz.size) { TWO_PI * profile.tonesHz[it] / sampleRate }
    private val tonePhases = DoubleArray(profile.tonesHz.size)
    private var sweepPhase = 0.0
    private var framesGenerated = 0L
    private val gain: Double = run {
        val components = profile.tonesHz.size + if (sweep != null) 1 else 0
        if (components == 0) 0.0 else HEADROOM / components
    }

    /** Fills [out] with stereo frames and returns how many frames were written (0 when finished). */
    fun nextChunk(out: ShortArray): Int {
        val frames = minOf((out.size / CHANNELS).toLong(), totalFrames - framesGenerated).toInt()
        if (frames <= 0) return 0
        for (i in 0 until frames) {
            val progress = (framesGenerated + i).toDouble() / totalFrames
            var mix = 0.0
            for (t in tonePhases.indices) {
                mix += sin(tonePhases[t])
                tonePhases[t] = wrap(tonePhases[t] + toneIncrements[t])
            }
            if (sweep != null) {
                val hz = sweep.startHz + (sweep.endHz - sweep.startHz) * progress
                mix += sin(sweepPhase)
                sweepPhase = wrap(sweepPhase + TWO_PI * hz / sampleRate)
            }
            val sample = (mix * gain * Short.MAX_VALUE).roundToInt().toShort()
            out[i * CHANNELS] = sample
            out[i * CHANNELS + 1] = sample
        }
        framesGenerated += frames
        return frames
    }

    private fun wrap(phase: Double): Double = if (phase >= TWO_PI) phase - TWO_PI else phase

    private companion object {
        const val CHANNELS = 2
        const val HEADROOM = 0.95
        const val TWO_PI = 2 * PI
    }
}
