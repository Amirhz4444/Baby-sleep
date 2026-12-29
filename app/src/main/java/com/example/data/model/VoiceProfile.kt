package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class VoiceSourceType(val storageValue: String) {
    MIC("MIC"),
    UPLOAD("UPLOAD"),
    PRESET("PRESET");

    companion object {
        fun fromStorage(value: String): VoiceSourceType =
            entries.firstOrNull { it.storageValue == value } ?: PRESET
    }
}

@Entity(tableName = "voice_profiles")
data class VoiceProfile(
    @PrimaryKey val id: String,
    val name: String,
    val roleLabel: String,
    val sourceType: String,
    val sampleFilePath: String?,
    val durationMs: Long = 0L,
    val pitchFactor: Float = 1.0f,
    val createdAt: Long = System.currentTimeMillis(),
    val isPreset: Boolean = false,
) {
    val source: VoiceSourceType
        get() = VoiceSourceType.fromStorage(sourceType)
}
