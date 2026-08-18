package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.model.Config
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BardAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "bard",
    systemPrompt = Prompts.BARD_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["bard"] ?: 1.5,
    tools = Tools.BARD_TOOLS
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun narrate(
        snapshot: String,
        intent: String = "scene_description",
        tone: String = "neutral",
        context: Map<String, Any>? = null
    ): AgentResponse {
        resetConversation()
        val userInput = "Intent: $intent\nTone: $tone\n\nSnapshot:\n$snapshot"
        return getResponse(userInput, context)
    }

    suspend fun narrateMechanicalResult(
        result: String,
        narrativeHint: String,
        context: Map<String, Any>? = null
    ): AgentResponse {
        resetConversation()
        val userInput = "Resultado mecanico:\n$result\n\nNarrative hint: $narrativeHint\n\nNarra este resultado para el jugador."
        return getResponse(userInput, context)
    }

    fun parseResponse(response: AgentResponse): BardParsedResponse {
        var action: String? = null
        var escalateData: Map<String, Any>? = null
        val toolCalls = mutableListOf<Map<String, Any>>()

        response.toolCalls?.forEach { tc ->
            toolCalls.add(mapOf("name" to tc.name, "arguments" to tc.arguments))

            when (tc.name) {
                "escalate_to_actor" -> {
                    action = "escalate"
                    escalateData = tc.arguments
                }
                "end_narration" -> {
                    action = "end"
                }
            }
        }

        return BardParsedResponse(
            content = response.content,
            toolCalls = toolCalls,
            action = action,
            escalateData = escalateData
        )
    }
}

data class BardParsedResponse(
    val content: String,
    val toolCalls: List<Map<String, Any>>,
    val action: String?,
    val escalateData: Map<String, Any>?
)
