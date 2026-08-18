package com.dndaiengine.domain.model

data class DungeonState(
    val dungeonId: String = "",
    val dungeonName: String = "",
    val currentRoomId: String = "",
    val currentRoomNumber: Int = 1,
    val maxRooms: Int = 8,
    val rooms: Map<String, DungeonRoom> = emptyMap(),
    val exploredRooms: Set<String> = emptySet(),
    val defeatedRooms: Set<String> = emptySet(),
    val lootedRooms: Set<String> = emptySet(),
    val isActive: Boolean = false
)
