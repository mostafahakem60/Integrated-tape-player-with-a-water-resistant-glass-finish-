package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.exp

object WaterMorphSoundSynth {
    private const val SAMPLE_RATE = 44100

    var isSoundEnabled: Boolean = true
    var uiSoundVolume: Float = 0.8f

    private fun playProceduralTone(
        context: Context,
        durationMs: Int,
        startFreq: Float,
        endFreq: Float,
        volume: Float,
        exponentialDecay: Boolean = true
    ) {
        if (!isSoundEnabled) {
            return
        }

        // Respect system silent / vibrate ringer settings
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audioManager != null) {
            val ringerMode = audioManager.ringerMode
            if (ringerMode == AudioManager.RINGER_MODE_SILENT || ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
                return
            }
        }

        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val samples = FloatArray(numSamples)

        val startFreqD = startFreq.toDouble()
        val endFreqD = endFreq.toDouble()
        val volumeD = (volume * uiSoundVolume).toDouble()

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / numSamples

            // Frequency sweep transitions
            val currentFreq = startFreqD + (endFreqD - startFreqD) * progress
            val angle = 2.0 * PI * currentFreq * t
            val sineVal = sin(angle)

            // Dynamic volume envelope
            val amplitude = if (exponentialDecay) {
                exp(-4.5 * progress) * volumeD
            } else {
                val fade = if (progress < 0.2) {
                    progress / 0.2
                } else if (progress > 0.8) {
                    (1.0 - progress) / 0.2
                } else {
                    1.0
                }
                fade * volumeD
            }

            samples[i] = (sineVal * amplitude).toFloat()
        }

        // Convert sound floats to 16-bit PCM shorts for maximum compatibility
        val buffer = ShortArray(numSamples)
        for (i in samples.indices) {
            val shortVal = (samples[i] * Short.MAX_VALUE).toInt()
            buffer[i] = shortVal.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val minBufferSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            val bufferSize = maxOf(numSamples * 2, minBufferSize)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(audioAttributes)
                    .setAudioFormat(audioFormat)
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                // Auto-recycle resources on playback completion background thread
                Thread {
                    try {
                        Thread.sleep(durationMs.toLong() + 60L)
                        track.stop()
                        track.release()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }.start()
            } else {
                @Suppress("DEPRECATION")
                val track = AudioTrack(
                    audioAttributes,
                    audioFormat,
                    bufferSize,
                    AudioTrack.MODE_STATIC,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                )
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread {
                    try {
                        Thread.sleep(durationMs.toLong() + 60L)
                        track.stop()
                        track.release()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Gentle upward frequency sweeping lift sound
    suspend fun playLift(context: Context) = withContext(Dispatchers.IO) {
        playProceduralTone(
            context = context,
            durationMs = 45,
            startFreq = 680f,
            endFreq = 980f,
            volume = 0.04f,
            exponentialDecay = false
        )
    }

    // Light sound following the sliding path transit
    suspend fun playTravel(context: Context) = withContext(Dispatchers.IO) {
        playProceduralTone(
            context = context,
            durationMs = 50,
            startFreq = 850f,
            endFreq = 810f,
            volume = 0.02f,
            exponentialDecay = true
        )
    }

    // Classic rich upward frequency sweep mimicking water drop bubble landing
    suspend fun playLanding(context: Context) = withContext(Dispatchers.IO) {
        playProceduralTone(
            context = context,
            durationMs = 110,
            startFreq = 410f,
            endFreq = 1420f,
            volume = 0.15f,
            exponentialDecay = true
        )
    }

    // Deep sub-surface water elastic ripple resonance fading sound
    suspend fun playRipple(context: Context) = withContext(Dispatchers.IO) {
        playProceduralTone(
            context = context,
            durationMs = 260,
            startFreq = 180f,
            endFreq = 90f,
            volume = 0.08f,
            exponentialDecay = true
        )
    }
}
