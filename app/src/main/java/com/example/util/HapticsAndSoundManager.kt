package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class HapticsAndSoundManager(context: Context) {
    private val appContext = context.applicationContext
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun triggerJoinMatch(settings: FeedbackSettings) {
        if (settings.vibrationEnabled) {
            vibratePattern(longArrayOf(0L, 45L, 40L, 95L), intArrayOf(0, 190, 0, 255))
        }
        if (settings.soundEnabled) {
            playToneSequence(doubleArrayOf(587.33, 783.99, 1046.50), noteMs = 75)
        }
    }

    fun triggerRoomUpdate(settings: FeedbackSettings) {
        if (settings.vibrationEnabled) {
            vibratePattern(longArrayOf(0L, 70L, 55L, 70L, 55L, 110L), intArrayOf(0, 200, 0, 220, 0, 255))
        }
        if (settings.soundEnabled) {
            playToneSequence(doubleArrayOf(659.25, 880.0, 659.25, 1174.66), noteMs = 70)
        }
    }

    fun triggerMatchStarting(settings: FeedbackSettings) {
        if (settings.vibrationEnabled) {
            vibratePattern(longArrayOf(0L, 120L, 60L, 140L), intArrayOf(0, 230, 0, 255))
        }
        if (settings.soundEnabled) {
            playToneSequence(doubleArrayOf(440.0, 554.37, 659.25, 880.0), noteMs = 80)
        }
    }

    fun triggerRewardOrResult(settings: FeedbackSettings) {
        if (settings.vibrationEnabled) {
            vibratePattern(longArrayOf(0L, 50L, 35L, 50L, 35L, 120L), intArrayOf(0, 180, 0, 210, 0, 255))
        }
        if (settings.soundEnabled) {
            playToneSequence(doubleArrayOf(987.77, 1318.51, 1567.98), noteMs = 85)
        }
    }

    fun triggerCoinTap(settings: FeedbackSettings) {
        if (settings.vibrationEnabled) {
            vibratePattern(longArrayOf(0L, 28L), intArrayOf(0, 150))
        }
        if (settings.soundEnabled) {
            playToneSequence(doubleArrayOf(1174.66, 1567.98), noteMs = 45)
        }
    }

    private fun vibratePattern(timings: LongArray, amplitudes: IntArray) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (vib.hasAmplitudeControl()) {
                    vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    vib.vibrate(VibrationEffect.createWaveform(timings, -1))
                }
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(timings, -1)
            }
        } catch (_: SecurityException) {
        } catch (_: Exception) {
        }
    }

    private fun playToneSequence(freqsHz: DoubleArray, noteMs: Int) {
        ioScope.launch {
            val sampleRate = 22050
            val samplesPerNote = (sampleRate * noteMs) / 1000
            val totalSamples = samplesPerNote * freqsHz.size
            val buffer = ShortArray(totalSamples)

            freqsHz.forEachIndexed { idx, freq ->
                val offset = idx * samplesPerNote
                for (i in 0 until samplesPerNote) {
                    val t = i.toDouble() / sampleRate
                    val progress = i.toDouble() / samplesPerNote
                    val envelope = exp(-3.8 * progress)
                    val fundamental = sin(2.0 * PI * freq * t)
                    val overtone = 0.25 * sin(4.0 * PI * freq * t)
                    val sample = ((fundamental + overtone) * envelope * 0.28 * Short.MAX_VALUE).toInt()
                    buffer[offset + i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }

            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufSize = maxOf(minBuf, totalSamples * 2)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                kotlinx.coroutines.delay((noteMs * freqsHz.size + 120).toLong())
            } catch (_: Exception) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }
}
