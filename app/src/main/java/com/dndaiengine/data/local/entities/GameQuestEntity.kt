package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_quests",
    primaryKeys = ["gameId", "questId"]
)
data class GameQuestEntity(
    val gameId: String,
    val questId: String,
    val data: String
)
