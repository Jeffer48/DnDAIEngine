package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_world_state")
data class GameWorldStateEntity(
    @PrimaryKey
    val gameId: String,
    val currentLocation: String? = null,
    val timeDay: Int = 1,
    val timeHour: Int = 12,
    val timePeriod: String = "morning",
    val weather: String = "clear",
    val companions: String = "[]",
    val flags: String = "{}",
    val economy: String = "{}"
)
