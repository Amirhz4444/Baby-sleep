package com.example.data.service

import android.content.Context
import com.example.audio.LullabyMelodyGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

data class VoiceCloneResult(
    val voiceId: String,
    val name: String,
    val provider: String,
    val pitchFactor: Float,
    val sampleFilePath: String?,
)

data class GeneratedLullabyResult(
    val audioFile: File,
    val usedRecordedSample: Boolean,
    val voiceId: String,
    val provider: String,
    val isSimulated: Boolean,
)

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
 * سرویس واقعی شبیه‌سازی صدا و تولید لالایی فارسی با ElevenLabs
 */
class ElevenLabsVoiceService(
    private val context: Context,
    private val apiKey: String,
) : VoiceService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun cloneVoice(
        audioFile: File?,
        name: String,
        roleLabel: String,
    ): Result<VoiceCloneResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "کلید API سایت ElevenLabs تنظیم نشده است." }
            val cleanName = name.trim()
            require(cleanName.isNotEmpty()) { "لطفاً نامی برای صدا وارد کنید." }
            require(audioFile != null && audioFile.exists() && audioFile.length() > 0L) {
                "فایل صوتی معتبری برای شبیه‌سازی پیدا نشد."
            }

            val mediaType = when (audioFile.extension.lowercase()) {
                "mp3" -> "audio/mpeg"
                "wav" -> "audio/wav"
                else -> "audio/mp4"
            }.toMediaType()

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("name", "$cleanName ($roleLabel)")
                .addFormDataPart("description", "صدای شبیه‌سازی شده برای لالایی کودک")
                .addFormDataPart("files", audioFile.name, audioFile.asRequestBody(mediaType))
                .build()

            val request = Request.Builder()
                .url("https://api.elevenlabs.io/v1/voices/add")
                .addHeader("xi-api-key", apiKey)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("خطا در شبیه‌سازی صدا (${response.code}): $bodyStr")
                }

                val voiceId = JSONObject(bodyStr).getString("voice_id")

                VoiceCloneResult(
                    voiceId = voiceId,
                    name = cleanName,
                    provider = "elevenlabs",
                    pitchFactor = 1.0f,
                    sampleFilePath = audioFile.absolutePath,
                )
            }
        }
    }

    override suspend fun generateLullaby(
        voiceId: String,
        text: String,
        melodySeed: Int,
        pitchFactor: Float,
    ): Result<GeneratedLullabyResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "کلید API سایت ElevenLabs تنظیم نشده است." }
            require(text.isNotBlank()) { "متن لالایی خالی است." }

            val cacheDir = File(context.cacheDir, "generated_lullabies").apply { mkdirs() }
            val safeKey = "el_${voiceId}_${text.hashCode()}"
            val outputFile = File(cacheDir, "$safeKey.mp3")

            // اگر قبلاً همین لالایی با همین صدا ساخته شده، دوباره از اعتبار API کم نشود
            if (!outputFile.exists() || outputFile.length() == 0L) {
                val jsonBody = JSONObject().apply {
                    put("text", text)
                    put("model_id", "eleven_multilingual_v2")
                    put("voice_settings", JSONObject().apply {
                        put("stability", 0.55)
                        put("similarity_boost", 0.85)
                        put("style", 0.35)
                        put("use_speaker_boost", true)
                    })
                }.toString()

                val request = Request.Builder()
                    .url("https://api.elevenlabs.io/v1/text-to-speech/$voiceId")
                    .addHeader("xi-api-key", apiKey)
                    .addHeader("Accept", "audio/mpeg")
                    .post(jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        val err = response.body?.string().orEmpty()
                        error("خطا در ساخت لالایی (${response.code}): $err")
                    }

                    val audioBytes = response.body?.bytes()
                        ?: error("فایل صوتی از سرور دریافت نشد.")
                    outputFile.writeBytes(audioBytes)
                }
            }

            GeneratedLullabyResult(
                audioFile = outputFile,
                usedRecordedSample = true,
                voiceId = voiceId,
                provider = "elevenlabs",
                isSimulated = false,
            )
        }
    }
}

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
