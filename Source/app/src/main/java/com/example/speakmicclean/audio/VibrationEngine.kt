package com.example.speakmicclean.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.speakmicclean.cleaning.CleaningProfile
import kotlin.math.roundToInt

class VibrationEngine(context: Context) {

    private val vibrator: Vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            context.getSystemService(Vibrator::class.java)
        }

    fun start(profile: CleaningProfile) {
        if (profile.intensity <= 0f || !vibrator.hasVibrator()) return
        val amplitude = (profile.intensity * MAX_AMPLITUDE).roundToInt().coerceIn(1, MAX_AMPLITUDE)
        vibrator.vibrate(buildEffect(profile, amplitude))
    }

    fun stop() {
        vibrator.cancel()
    }

    private fun buildEffect(profile: CleaningProfile, amplitude: Int): VibrationEffect {
        if (profile.pulseOnMs <= 0L || profile.pulseOffMs <= 0L) {
            return VibrationEffect.createOneShot(profile.durationMs, amplitude)
        }
        val period = profile.pulseOnMs + profile.pulseOffMs
        val cycles = (profile.durationMs / period).toInt().coerceAtLeast(1)
        val timings = LongArray(1 + cycles * 2)
        val amplitudes = IntArray(1 + cycles * 2)
        for (cycle in 0 until cycles) {
            val index = 1 + cycle * 2
            timings[index] = profile.pulseOnMs
            amplitudes[index] = amplitude
            timings[index + 1] = profile.pulseOffMs
        }
        return VibrationEffect.createWaveform(timings, amplitudes, NO_REPEAT)
    }

    private companion object {
        const val MAX_AMPLITUDE = 255
        const val NO_REPEAT = -1
    }
}
