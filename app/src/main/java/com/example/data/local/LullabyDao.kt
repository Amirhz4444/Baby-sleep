package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.Lullaby
import kotlinx.coroutines.flow.Flow

@Dao
interface LullabyDao {
    @Query("SELECT * FROM lullabies ORDER BY isCustom DESC, createdAt ASC")
    fun getAllLullabies(): Flow<List<Lullaby>>

    @Query("SELECT * FROM lullabies WHERE id = :id LIMIT 1")
    suspend fun getLullabyById(id: String): Lullaby?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLullaby(lullaby: Lullaby)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(lullabies: List<Lullaby>)

    @Query("DELETE FROM lullabies WHERE id = :id")
    suspend fun deleteLullabyById(id: String)

    @Query("SELECT COUNT(*) FROM lullabies")
    suspend fun count(): Int
}
