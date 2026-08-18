package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameId: String,
    val agent: String,
    val role: String,
    val content: String? = null,
    val toolCalls: String? = null,
    val createdAt: String = java.time.Instant.now().toString()
)
