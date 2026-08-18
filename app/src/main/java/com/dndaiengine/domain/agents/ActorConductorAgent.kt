package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.model.Config
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActorConductorAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "actor_conductor",
    systemPrompt = Prompts.ACTOR_CONDUCTOR_PROMPT,
    temperature = Config.TEMPERATURES["actor_conductor"] ?: 1.0,
    tools = Tools.ACTOR_CONDUCTOR_TOOLS
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun manageScene(
        sceneContext: String,
        npcsPresent: String,
        playerInput: String,
        companions: List<String>,
        playerProfile: String = "",
        worldEvents: List<Map<String, Any>>? = null,
        context: Map<String, Any>? = null
    ): AgentResponse {
        resetConversation()

        val eventsStr = if (worldEvents?.isNotEmpty() == true) {
            "\n\nEventos recientes del mundo:\n${worldEvents.joinToString("\n")}"
        } else ""

        val userInput = """
            Escena:
            $sceneContext

            Jugador:
            $playerProfile

            NPCs presentes:
            $npcsPresent

            Companions: ${companions.joinToString(", ").ifEmpty { "ninguno" }}
            $eventsStr

            Jugador dice: $playerInput
        """.trimIndent()

        return getResponse(userInput, context)
    }

    fun parseResponse(response: AgentResponse): ActorConductorParsedResponse {
        var action: String? = null
        var summary: String? = null
        var tension: String? = null
        val delegations = mutableListOf<Map<String, Any>>()
        val toolCalls = mutableListOf<Map<String, Any>>()

        response.toolCalls?.forEach { tc ->
            toolCalls.add(mapOf("name" to tc.name, "arguments" to tc.arguments))

            when (tc.name) {
                "delegate_to_actor" -> {
                    delegations.add(tc.arguments)
                }
                "end_group_conversation" -> {
                    action = "end"
                    summary = tc.arguments["summary"] as? String
                    tension = tc.arguments["tension"] as? String ?: "none"
                }
            }
        }

        return ActorConductorParsedResponse(
            content = response.content,
            toolCalls = toolCalls,
            action = action,
            delegations = delegations,
            summary = summary,
            tension = tension
        )
    }
}

data class ActorConductorParsedResponse(
    val content: String,
    val toolCalls: List<Map<String, Any>>,
    val action: String?,
    val delegations: List<Map<String, Any>>,
    val summary: String?,
    val tension: String?
)
