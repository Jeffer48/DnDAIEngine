package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.model.Config
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DirectorAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "director",
    systemPrompt = Prompts.DIRECTOR_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["director"] ?: 0.7,
    tools = Tools.DIRECTOR_TOOLS
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun processTurn(
        playerInput: String,
        worldState: Map<String, Any>,
        history: List<Map<String, Any>>,
        character: Map<String, Any>,
        companions: List<String>
    ): AgentResponse {
        val weapons = (character["weapons"] as? List<*>)?.mapNotNull { (it as? Map<*, *>)?.get("name") as? String } ?: emptyList()
        val armor = (character["armor"] as? Map<*, *>)?.get("name") as? String ?: ""

        val context = mapOf(
            "world_state" to worldState,
            "character_summary" to mapOf(
                "name" to (character["name"] ?: ""),
                "race" to (character["race"] ?: ""),
                "class" to (character["class"] ?: ""),
                "level" to (character["level"] ?: 1),
                "hp" to (character["stats"] as? Map<*, *>)?.get("hp"),
                "background" to (character["background"] ?: ""),
                "armor_visible" to armor,
                "weapons_visible" to weapons
            ),
            "companions" to companions,
            "recent_history" to history.takeLast(5)
        )

        resetConversation()
        return getResponse(playerInput, context)
    }

    fun parseResponse(response: AgentResponse): DirectorParsedResponse {
        val toolCalls = mutableListOf<Map<String, Any>>()

        response.toolCalls?.forEach { tc ->
            toolCalls.add(mapOf(
                "name" to tc.name,
                "arguments" to tc.arguments
            ))
        }

        return DirectorParsedResponse(
            content = response.content,
            toolCalls = toolCalls,
            hasToolCalls = toolCalls.isNotEmpty()
        )
    }
}

data class DirectorParsedResponse(
    val content: String,
    val toolCalls: List<Map<String, Any>>,
    val hasToolCalls: Boolean
)
