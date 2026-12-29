package com.example.data.service

import android.content.Context
import com.example.audio.LullabyMelodyGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Result returned after cloning a voice sample via [VoiceService.cloneVoice].
 */
data class VoiceCloneResult(
    val voiceId: String,
    val name: String,
    val provider: String,
    val pitchFactor: Float,
    val sampleFilePath: String?,
)

/**
 * Result returned after synthesizing a lullaby via [VoiceService.generateLullaby].
 */
data class GeneratedLullabyResult(
    val audioFile: File,
    val usedRecordedSample: Boolean,
    val voiceId: String,
    val provider: String,
    val isSimulated: Boolean,
)

/**
 * Modular voice cloning & TTS service boundary.
 *
 * To integrate a real provider such as ElevenLabs later:
 * 1. Add your key in AI Studio Secrets (exposed via `BuildConfig.ELEVENLABS_API_KEY`).
 * 2. Create `ElevenLabsVoiceService : VoiceService` using Retrofit/OkHttp:
 *    - `cloneVoice` -> `POST https://api.elevenlabs.io/v1/voices/add`
 *      (multipart form: `name`, `files`, header `xi-api-key`).
 *    - `generateLullaby` -> `POST https://api.elevenlabs.io/v1/text-to-speech/{voiceId}`
 *      (JSON body: `text`, `model_id: "eleven_multilingual_v2"`, `voice_settings`).
 * 3. Swap `MockVoiceService` with `ElevenLabsVoiceService` in `MainActivity`.
 */
interface VoiceService {
    suspend fun cloneVoice(
        audioFile: File?,
        name: String,
        roleLabel: String = "مادر",
    ): Result<VoiceCloneResult>

    suspend fun generateLullaby(
        voiceId: String,
        text: String,
        melodySeed: Int = 0,
        pitchFactor: Float = 1.0f,
    ): Result<GeneratedLullabyResult>
}

/**
 * Mock implementation of [VoiceService] for testing the complete end-to-end UX
 * without requiring an external API key yet.
 *
 * Generates gentle, locally synthesized soothing lullaby melodies tuned subtly
 * to the selected voice's warmth/pitch profile.
 */
class MockVoiceService(
    private val context: Context,
) : VoiceService {

    override suspend fun cloneVoice(
        audioFile: File?,
        name: String,
        roleLabel: String,
    ): Result<VoiceCloneResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanName = name.trim()
            require(cleanName.isNotEmpty()) { "لطفاً نامی برای صدا وارد کنید." }

            // Simulate cloud voice-cloning latency
            delay(1_100L)

            val pitch = when {
                roleLabel.contains("مادربزرگ") -> 0.88f
                roleLabel.contains("پدر") -> 0.82f
                roleLabel.contains("مادر") -> 1.04f
                else -> 0.96f
            }

            VoiceCloneResult(
                voiceId = "mock_voice_${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                provider = "mock-local",
                pitchFactor = pitch,
                sampleFilePath = audioFile?.absolutePath,
            )
        }
    }

    override suspend fun generateLullaby(
        voiceId: String,
        text: String,
        melodySeed: Int,
        pitchFactor: Float,
    ): Result<GeneratedLullabyResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(text.isNotBlank()) { "متن لالایی خالی است." }

            // Simulate TTS generation latency so the user feels the real workflow
            delay(950L)

            val cacheDir = File(context.cacheDir, "generated_lullabies").apply { mkdirs() }
            val safeKey = "${voiceId}_${melodySeed}_${text.hashCode()}"
            val outputFile = File(cacheDir, "lullaby_$safeKey.wav")

            if (!outputFile.exists() || outputFile.length() == 0L) {
                LullabyMelodyGenerator.generateWav(
                    outputFile = outputFile,
                    melodySeed = melodySeed,
                    pitchFactor = pitchFactor,
                )
            }

            GeneratedLullabyResult(
                audioFile = outputFile,
                usedRecordedSample = false,
                voiceId = voiceId,
                provider = "mock-local",
                isSimulated = true,
            )
        }
    }
}
