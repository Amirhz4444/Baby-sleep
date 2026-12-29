package com.example.audio

import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates gentle, warm, music-box & velvet-pad lullaby WAV files locally
 * so the mock VoiceService delivers genuinely soothing audible bedtime playback.
 */
object LullabyMelodyGenerator {
    private const val SAMPLE_RATE = 22_050

    // Soft Iranian-inspired lullaby note sequences (in Hz, D-minor/Bayat-like gentle intervals)
    private val melodies: List<List<Pair<Double, Double>>> = listOf(
        // 0: لالا لالا گل پونه (gentle rocking 6/8 feel)
        listOf(
            329.63 to 0.70, 293.66 to 0.50, 261.63 to 0.90, 293.66 to 0.50,
            329.63 to 0.70, 392.00 to 0.70, 349.23 to 1.20, 0.0 to 0.30,
            349.23 to 0.65, 329.63 to 0.50, 293.66 to 0.85, 261.63 to 0.55,
            246.94 to 0.75, 261.63 to 0.65, 293.66 to 1.35, 0.0 to 0.35,
            293.66 to 0.65, 329.63 to 0.55, 349.23 to 0.85, 329.63 to 0.55,
            293.66 to 0.75, 261.63 to 0.75, 220.00 to 1.50, 0.0 to 0.50,
        ),
        // 1: لالا لالا گل لاله
        listOf(
            293.66 to 0.75, 349.23 to 0.75, 392.00 to 0.95, 349.23 to 0.55,
            329.63 to 0.80, 293.66 to 0.70, 261.63 to 1.30, 0.0 to 0.35,
            261.63 to 0.70, 293.66 to 0.65, 329.63 to 0.90, 293.66 to 0.65,
            261.63 to 0.75, 246.94 to 0.70, 220.00 to 1.50, 0.0 to 0.45,
        ),
        // 2: لالا لالا گل زیره
        listOf(
            261.63 to 0.65, 329.63 to 0.65, 392.00 to 1.00, 349.23 to 0.60,
            329.63 to 0.80, 293.66 to 0.60, 261.63 to 1.25, 0.0 to 0.35,
            349.23 to 0.65, 329.63 to 0.65, 293.66 to 0.85, 261.63 to 0.65,
            293.66 to 0.70, 329.63 to 0.60, 261.63 to 1.50, 0.0 to 0.45,
        ),
        // 3: لالا لالا گل شب‌بو
        listOf(
            392.00 to 0.80, 349.23 to 0.60, 329.63 to 0.90, 293.66 to 0.60,
            261.63 to 0.85, 293.66 to 0.65, 329.63 to 1.25, 0.0 to 0.35,
            293.66 to 0.70, 261.63 to 0.65, 246.94 to 0.85, 220.00 to 0.70,
            246.94 to 0.75, 261.63 to 1.45, 0.0 to 0.50,
        ),
        // 4: لالا لالا گل پسته
        listOf(
            329.63 to 0.60, 349.23 to 0.60, 392.00 to 0.95, 440.00 to 0.75,
            392.00 to 0.85, 349.23 to 0.65, 329.63 to 1.25, 0.0 to 0.30,
            293.66 to 0.65, 329.63 to 0.65, 349.23 to 0.85, 329.63 to 0.60,
            293.66 to 0.75, 261.63 to 1.45, 0.0 to 0.50,
        ),
    )

    fun generateWav(
        outputFile: File,
        melodySeed: Int,
        pitchFactor: Float = 1.0f,
    ): File {
        val sequence = melodies[melodySeed.coerceAtLeast(0) % melodies.size]
        val clampedPitch = pitchFactor.coerceIn(0.78f, 1.18f).toDouble()
        val droneFreq = (sequence.firstOrNull { it.first > 0.0 }?.first ?: 261.63) * 0.5 * clampedPitch

        val totalDurationSec = sequence.sumOf { it.second }
        val totalSamples = (totalDurationSec * SAMPLE_RATE).toInt().coerceAtLeast(SAMPLE_RATE)
        val pcm = ShortArray(totalSamples)

        var cursor = 0
        for ((baseFreq, durationSec) in sequence) {
            val noteSamples = (durationSec * SAMPLE_RATE).toInt()
            val freq = baseFreq * clampedPitch
            for (i in 0 until noteSamples) {
                val sampleIdx = cursor + i
                if (sampleIdx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val globalT = sampleIdx.toDouble() / SAMPLE_RATE

                // Gentle velvet background drone (very subtle warm hum)
                val droneEnv = globalFadeEnvelope(globalT, totalDurationSec)
                val drone = (sin(2.0 * PI * droneFreq * globalT) * 0.08 +
                    sin(2.0 * PI * droneFreq * 1.5 * globalT) * 0.03) * droneEnv

                // Soft music-box chime envelope with gentle rounded attack
                val noteVal = if (freq > 0.0) {
                    val attack = (t / 0.035).coerceIn(0.0, 1.0)
                    val decay = exp(-t * 2.2)
                    val tailFade = ((durationSec - t) / 0.08).coerceIn(0.0, 1.0)
                    val env = attack * decay * tailFade
                    val fundamental = sin(2.0 * PI * freq * t)
                    val softHarmonic = sin(2.0 * PI * freq * 2.0 * t) * 0.22 * exp(-t * 4.5)
                    val sparkle = sin(2.0 * PI * freq * 3.0 * t) * 0.07 * exp(-t * 7.0)
                    (fundamental + softHarmonic + sparkle) * env * 0.42
                } else {
                    0.0
                }

                val mixed = (noteVal + drone).coerceIn(-0.95, 0.95)
                pcm[sampleIdx] = (mixed * Short.MAX_VALUE).toInt().toShort()
            }
            cursor += noteSamples
        }

        outputFile.parentFile?.mkdirs()
        writeWavFile(outputFile, pcm, SAMPLE_RATE)
        return outputFile
    }

    private fun globalFadeEnvelope(t: Double, totalDuration: Double): Double {
        val fadeIn = (t / 0.8).coerceIn(0.0, 1.0)
        val fadeOut = ((totalDuration - t) / 1.2).coerceIn(0.0, 1.0)
        return fadeIn * fadeOut
    }

    private fun writeWavFile(file: File, pcmData: ShortArray, sampleRate: Int) {
        val dataSize = pcmData.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16) // PCM chunk size
        header.putShort(1) // PCM format
        header.putShort(1) // Mono
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2) // Byte rate
        header.putShort(2) // Block align
        header.putShort(16) // Bits per sample
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(dataSize)

        val pcmBuffer = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (sample in pcmData) {
            pcmBuffer.putShort(sample)
        }

        FileOutputStream(file).use { out ->
            out.write(header.array())
            out.write(pcmBuffer.array())
        }
    }
}
