package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HistoryMessage(
    val agent: String = "",
    val role: String = "",
    val content: String = "",
    val toolCalls: List<ToolCallData>? = null
)

@Serializable
data class ToolCallData(
    val id: String = "",
    val type: String = "function",
    val function: FunctionCallData = FunctionCallData()
)

@Serializable
data class FunctionCallData(
    val name: String = "",
    val arguments: String = ""
)
