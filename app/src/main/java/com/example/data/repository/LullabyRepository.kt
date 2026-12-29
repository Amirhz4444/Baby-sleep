package com.example.data.repository

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.example.data.local.LullabyDao
import com.example.data.local.LullabySeedData
import com.example.data.local.VoiceProfileDao
import com.example.data.model.Lullaby
import com.example.data.model.VoiceProfile
import com.example.data.model.VoiceSourceType
import com.example.data.service.GeneratedLullabyResult
import com.example.data.service.VoiceService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class LullabyRepository(
    private val context: Context,
    private val voiceDao: VoiceProfileDao,
    private val lullabyDao: LullabyDao,
    val voiceService: VoiceService,
) {
    val allVoices: Flow<List<VoiceProfile>> = voiceDao.getAllVoices()
    val allLullabies: Flow<List<Lullaby>> = lullabyDao.getAllLullabies()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (voiceDao.count() == 0) {
            voiceDao.insertAllIgnore(LullabySeedData.defaultVoices)
        }
        if (lullabyDao.count() == 0) {
            lullabyDao.insertAllIgnore(LullabySeedData.defaultLullabies)
        }
    }

    suspend fun saveClonedVoice(
        audioFile: File?,
        name: String,
        roleLabel: String,
        sourceType: VoiceSourceType,
        durationMs: Long,
    ): Result<VoiceProfile> = withContext(Dispatchers.IO) {
        val cloneResult = voiceService.cloneVoice(
            audioFile = audioFile,
            name = name,
            roleLabel = roleLabel,
        )
        cloneResult.map { result ->
            val measuredDuration = if (durationMs > 0L) durationMs else readAudioDurationMs(audioFile)
            val profile = VoiceProfile(
                id = result.voiceId,
                name = result.name,
                roleLabel = roleLabel,
                sourceType = sourceType.storageValue,
                sampleFilePath = result.sampleFilePath,
                durationMs = measuredDuration,
                pitchFactor = result.pitchFactor,
                createdAt = System.currentTimeMillis(),
                isPreset = false,
            )
            voiceDao.insertVoice(profile)
            profile
        }
    }

    suspend fun importAudioUriToInternalStorage(uri: Uri): Result<Pair<File, Long>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val mimeType = context.contentResolver.getType(uri).orEmpty()
                val extension = when {
                    mimeType.contains("wav", ignoreCase = true) -> "wav"
                    mimeType.contains("mpeg", ignoreCase = true) ||
                        mimeType.contains("mp3", ignoreCase = true) -> "mp3"
                    mimeType.contains("mp4", ignoreCase = true) ||
                        mimeType.contains("m4a", ignoreCase = true) -> "m4a"
                    else -> "mp3"
                }
                val dir = File(context.filesDir, "voices").apply { mkdirs() }
                val dest = File(dir, "upload_${UUID.randomUUID().toString().take(8)}.$extension")
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: error("امکان خواندن فایل صوتی انتخاب‌شده وجود ندارد.")
                inputStream.use { input ->
                    FileOutputStream(dest).use { output ->
                        input.copyTo(output)
                    }
                }
                val duration = readAudioDurationMs(dest)
                dest to duration
            }
        }

    suspend fun deleteVoice(profile: VoiceProfile) = withContext(Dispatchers.IO) {
        voiceDao.deleteVoiceById(profile.id)
        profile.sampleFilePath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists() && file.absolutePath.startsWith(context.filesDir.absolutePath)) {
                    file.delete()
                }
            }
        }
    }

    suspend fun addCustomLullaby(title: String, lyrics: String): Result<Lullaby> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanTitle = title.trim()
                val cleanLyrics = lyrics.trim()
                require(cleanTitle.isNotEmpty()) { "لطفاً نام لالایی را وارد کنید." }
                require(cleanLyrics.isNotEmpty()) { "لطفاً متن لالایی را وارد کنید." }

                val lullaby = Lullaby(
                    id = "custom_${UUID.randomUUID().toString().take(8)}",
                    title = cleanTitle,
                    subtitle = "سروده و انتخاب دلخواه شما",
                    lyrics = cleanLyrics,
                    melodySeed = (cleanTitle.hashCode().and(0x7fffffff)) % 5,
                    isCustom = true,
                    createdAt = System.currentTimeMillis(),
                )
                lullabyDao.insertLullaby(lullaby)
                lullaby
            }
        }

    suspend fun deleteLullaby(lullaby: Lullaby) = withContext(Dispatchers.IO) {
        if (lullaby.isCustom) {
            lullabyDao.deleteLullabyById(lullaby.id)
        }
    }

    suspend fun generateLullabyAudio(
        voice: VoiceProfile,
        lullaby: Lullaby,
    ): Result<GeneratedLullabyResult> {
        return voiceService.generateLullaby(
            voiceId = voice.id,
            text = lullaby.lyrics,
            melodySeed = lullaby.melodySeed,
            pitchFactor = voice.pitchFactor,
        )
    }

    private fun readAudioDurationMs(file: File?): Long {
        if (file == null || !file.exists()) return 0L
        return runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(file.absolutePath)
            val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            retriever.release()
            ms
        }.getOrDefault(0L)
    }
}
