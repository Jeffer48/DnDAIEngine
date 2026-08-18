package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_locations",
    primaryKeys = ["gameId", "locationId"]
)
data class GameLocationEntity(
    val gameId: String,
    val locationId: String,
    val name: String? = null,
    val data: String
)
