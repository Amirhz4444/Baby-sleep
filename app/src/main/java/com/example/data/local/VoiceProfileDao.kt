package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.VoiceProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceProfileDao {
    @Query("SELECT * FROM voice_profiles ORDER BY isPreset ASC, createdAt DESC")
    fun getAllVoices(): Flow<List<VoiceProfile>>

    @Query("SELECT * FROM voice_profiles WHERE id = :id LIMIT 1")
    suspend fun getVoiceById(id: String): VoiceProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoice(profile: VoiceProfile)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(profiles: List<VoiceProfile>)

    @Query("DELETE FROM voice_profiles WHERE id = :id")
    suspend fun deleteVoiceById(id: String)

    @Query("SELECT COUNT(*) FROM voice_profiles")
    suspend fun count(): Int
}
