package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_temporal_npcs",
    primaryKeys = ["gameId", "npcId"]
)
data class GameTemporalNpcEntity(
    val gameId: String,
    val npcId: String,
    val locationId: String? = null,
    val data: String
)
