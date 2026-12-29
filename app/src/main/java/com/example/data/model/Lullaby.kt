package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lullabies")
data class Lullaby(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val lyrics: String,
    val melodySeed: Int = 0,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
