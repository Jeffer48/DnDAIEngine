package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Location(
    val id: String = "",
    val name: String = "",
    val type: String = "town",
    val description: String = "",
    val population: Int = 0,
    val notableFeatures: List<String> = emptyList(),
    val connections: Map<String, String> = emptyMap(),
    val npcsPresent: List<String> = emptyList(),
    val timeDependent: Map<String, TimeVariant> = emptyMap()
)

@Serializable
data class TimeVariant(
    val description: String = "",
    val npcsPresent: List<String> = emptyList()
)

@Serializable
data class DungeonRoom(
    val type: String = "dungeon_room",
    val dungeonId: String = "",
    val dungeonName: String = "",
    val roomNumber: Int = 1,
    val name: String = "",
    val description: String = "",
    val exits: Map<String, String?> = emptyMap(),
    val explored: Boolean = false,
    val features: List<String> = emptyList(),
    val encounter: DungeonEncounter? = null,
    val treasure: LootTable? = null,
    val defeated: Boolean = false,
    val looted: Boolean = false
)

@Serializable
data class DungeonEncounter(
    val type: String = "",
    val count: Int = 1,
    val description: String = ""
)
