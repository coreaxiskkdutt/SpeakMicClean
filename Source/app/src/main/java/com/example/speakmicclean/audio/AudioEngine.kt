package com.example.speakmicclean.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import com.example.speakmicclean.cleaning.CleaningProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

/** Plays a [CleaningProfile] through the media stream and restores the previous volume afterwards. */
class AudioEngine(context: Context) {

    private val audioManager = context.getSystemService(AudioManager::class.java)

    suspend fun play(profile: CleaningProfile) {
        val generator = ToneGenerator(profile, SAMPLE_RATE)
        val track = createTrack()
        val previousVolume = raiseMediaVolume()
        try {
            track.play()
            val chunk = ShortArray(CHUNK_FRAMES * CHANNELS)
            while (true) {
                coroutineContext.ensureActive()
                val frames = generator.nextChunk(chunk)
                if (frames == 0) break
                if (track.write(chunk, 0, frames * CHANNELS) < 0) break
            }
            delay(DRAIN_MS)
        } finally {
            track.pause()
            track.flush()
            track.release()
            // Do Not Disturb can block volume changes; never crash while restoring.
            runCatching { audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, previousVolume, 0) }
        }
    }

    private fun createTrack(): AudioTrack {
        val minBuffer = AudioTrack.getMinBufferSize(SAMPLE_RATE, CHANNEL_MASK, ENCODING)
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(ENCODING)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(CHANNEL_MASK)
                    .build(),
            )
            .setBufferSizeInBytes(maxOf(minBuffer, BUFFER_BYTES))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    private fun raiseMediaVolume(): Int {
        val previous = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maximum = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        runCatching { audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maximum, 0) }
        return previous
    }

    private companion object {
        const val SAMPLE_RATE = 44_100
        const val CHANNELS = 2
        const val CHUNK_FRAMES = 1_024
        const val BUFFER_BYTES = CHUNK_FRAMES * CHANNELS * 2 * 4
        const val DRAIN_MS = 100L
        val CHANNEL_MASK = AudioFormat.CHANNEL_OUT_STEREO
        val ENCODING = AudioFormat.ENCODING_PCM_16BIT
    }
}
