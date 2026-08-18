package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_events",
    primaryKeys = ["gameId", "eventId"]
)
data class GameEventEntity(
    val gameId: String,
    val eventId: String,
    val eventType: String? = null,
    val data: String
)
