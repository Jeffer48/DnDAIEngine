package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_deltas")
data class GameDeltaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameId: String,
    val turn: Int,
    val timestamp: String = java.time.Instant.now().toString(),
    val playerInput: String? = null,
    val changes: String? = null,
    val agentsUsed: String? = null
)
