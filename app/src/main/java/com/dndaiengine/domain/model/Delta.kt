package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class Delta(
    val turn: Int = 0,
    val timestamp: String = "",
    val playerInput: String = "",
    val changes: Map<String, JsonElement> = emptyMap(),
    val agentsUsed: List<String> = emptyList()
)
