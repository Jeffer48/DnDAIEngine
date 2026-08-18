package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_items")
data class GameItemEntity(
    @PrimaryKey val id: String,
    val name: String? = null,
    val data: String
)
