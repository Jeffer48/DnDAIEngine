package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val campaignId: String,
    val characterId: String,
    val name: String? = null,
    val createdAt: String = java.time.Instant.now().toString(),
    val turnCount: Int = 0,
    val gameDay: Int = 1
)
