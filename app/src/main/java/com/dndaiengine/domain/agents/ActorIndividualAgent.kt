package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.model.Config
import com.dndaiengine.domain.util.JsonParser
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActorIndividualAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "actor_individual",
    systemPrompt = Prompts.ACTOR_INDIVIDUAL_PROMPT,
    temperature = Config.TEMPERATURES["actor_individual"] ?: 1.0,
    tools = Tools.ACTOR_INDIVIDUAL_TOOLS
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun startDialogue(
        npcId: String,
        npcProfile: String,
        conversationContext: String = "",
        worldEvents: List<Map<String, Any>> = emptyList(),
        context: Map<String, Any>? = null
    ): AgentResponse {
        val eventsStr = if (worldEvents.isNotEmpty()) {
            "\n\nEventos previos del mundo (contexto narrativo, NO cosas que acaban de pasar):\n" +
                worldEvents.joinToString("\n") { e ->
                    "[${e["type"] ?: "?"}] dia ${e["day"] ?: "?"} hora ${e["hour"] ?: "?"}: ${e["summary"] ?: ""}"
                }
        } else ""

        val userInput = """
            NPC ID: $npcId

            Perfil del NPC:
            $npcProfile

            Contexto de la conversacion:
            $conversationContext
            $eventsStr
        """.trimIndent()

        resetConversation()
        return getResponse(userInput, context)
    }

    suspend fun continueDialogue(
        playerInput: String,
        context: Map<String, Any>? = null
    ): AgentResponse {
        return getResponse(playerInput, context)
    }

    fun parseResponse(response: AgentResponse): ActorIndividualParsedResponse {
        var action: String? = null
        var npcChanges: Map<String, Any>? = null
        var summary: String = ""
        var important: Boolean = false
        var trade: Map<String, Any>? = null
        var diceExpression: String? = null
        val toolCalls = mutableListOf<Map<String, Any>>()

        response.toolCalls?.forEach { tc ->
            toolCalls.add(mapOf("name" to tc.name, "arguments" to tc.arguments))

            when (tc.name) {
                "update_npc_diff" -> {
                    val changes = normalizeNpcChanges(tc.arguments["changes"])
                    npcChanges = mergeNpcChanges(npcChanges, changes)
                }
                "end_conversation" -> {
                    action = "end"
                    summary = tc.arguments["summary"] as? String ?: ""
                    important = tc.arguments["important"] as? Boolean ?: false
                    val endChanges = tc.arguments["npc_changes"]
                    if (endChanges != null) {
                        val changes = normalizeNpcChanges(endChanges)
                        npcChanges = mergeNpcChanges(npcChanges, changes)
                    }
                }
                "roll_dice" -> {
                    action = "roll_dice"
                    diceExpression = tc.arguments["expression"] as? String ?: "1d20"
                }
                "propose_trade" -> {
                    trade = mapOf(
                        "item_id" to (tc.arguments["item_id"] ?: ""),
                        "item_name" to (tc.arguments["item_name"] ?: ""),
                        "action" to (tc.arguments["action"] ?: "buy"),
                        "quantity" to ((tc.arguments["quantity"] as? Number)?.toInt() ?: 1),
                        "price_gp" to ((tc.arguments["price_gp"] as? Number)?.toInt() ?: 0)
                    )
                }
            }
        }

        return ActorIndividualParsedResponse(
            content = response.content,
            toolCalls = toolCalls,
            action = action,
            npcChanges = npcChanges,
            summary = summary,
            important = important,
            trade = trade,
            diceExpression = diceExpression
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun normalizeNpcChanges(changes: Any?): Map<String, Any> {
        return when (changes) {
            is Map<*, *> -> changes.entries.associate { (k, v) -> k.toString() to (v as Any) }
            is String -> JsonParser.parseMapOrNull(changes) ?: emptyMap()
            else -> emptyMap()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mergeNpcChanges(
        base: Map<String, Any>?,
        new: Map<String, Any>
    ): Map<String, Any> {
        if (base == null) return new

        val merged = base.toMutableMap()
        new.forEach { (key, value) ->
            when {
                merged[key] is Map<*, *> && value is Map<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    merged[key] = (merged[key] as Map<String, Any>) + (value as Map<String, Any>)
                }
                merged[key] is List<*> && value is List<*> -> {
                    @Suppress("UNCHECKED_CAST")
                    val baseList = merged[key] as List<Any>
                    val newList = value as List<Any>
                    merged[key] = baseList + newList.filter { it !in baseList }
                }
                else -> merged[key] = value
            }
        }
        return merged
    }
}

data class ActorIndividualParsedResponse(
    val content: String,
    val toolCalls: List<Map<String, Any>>,
    val action: String?,
    val npcChanges: Map<String, Any>?,
    val summary: String,
    val important: Boolean,
    val trade: Map<String, Any>?,
    val diceExpression: String?
)
