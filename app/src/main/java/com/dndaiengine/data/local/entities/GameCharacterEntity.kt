package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_character")
data class GameCharacterEntity(
    @PrimaryKey
    val gameId: String,
    val data: String
)
