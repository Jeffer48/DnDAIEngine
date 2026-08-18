package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class WorldState(
    val currentLocation: String = "",
    val timeDay: Int = 1,
    val timeHour: Int = 12,
    val timePeriod: String = "morning",
    val weather: String = "clear",
    val companions: List<String> = emptyList(),
    val flags: Map<String, JsonElement> = emptyMap(),
    val economy: Map<String, JsonElement> = emptyMap()
)
