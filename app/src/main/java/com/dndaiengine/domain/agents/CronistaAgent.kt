package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.data.repository.NpcRepository
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.model.Config
import com.dndaiengine.domain.util.JsonParser
import com.dndaiengine.domain.util.ToonTranslator
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.buildJsonArray
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CronistaAgent @Inject constructor(
    apiClient: ApiClient,
    private val npcRepository: NpcRepository,
    private val gameRepository: GameRepository
) : BaseAgent(
    name = "cronista",
    systemPrompt = Prompts.CRONISTA_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["cronista"] ?: 0.5,
    tools = emptyList()
) {
    init {
        this.apiClient = apiClient
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        private const val RECENT_WORLD_EVENTS_FLAG = "recent_world_events"
        private const val MAX_MEMORY_ITEMS = 20

        @Suppress("UNCHECKED_CAST")
        fun readRecentWorldEvents(flagsJson: String): List<Map<String, Any>> {
            val flags = try {
                json.decodeFromString<Map<String, JsonElement>>(flagsJson)
            } catch (e: Exception) {
                return emptyList()
            }
            val raw = flags[RECENT_WORLD_EVENTS_FLAG] ?: return emptyList()
            val arr = raw as? JsonArray ?: return emptyList()
            return arr.mapNotNull { item ->
                JsonParser.jsonObjectToMap(item)
            }
        }
    }

    suspend fun processEvent(
        eventType: String,
        eventData: Map<String, Any>,
        npcProfiles: List<Map<String, Any>>? = null,
        worldState: Map<String, Any>? = null
    ): Map<String, Any> {
        val contextParts = mutableListOf("Evento: $eventType")

        if (npcProfiles?.isNotEmpty() == true) {
            contextParts.add("NPCs relevantes:\n${ToonTranslator.translateJson(npcProfiles)}")
        }
        if (worldState?.isNotEmpty() == true) {
            contextParts.add("Estado del mundo:\n${ToonTranslator.translateJson(worldState)}")
        }

        resetConversation()

        val userInput = """
            Evento: $eventType

            Datos del evento:
            ${eventData.entries.joinToString("\n") { "${it.key}: ${it.value}" }}

            ${contextParts.drop(1).joinToString("\n\n")}

            Genera las memorias correspondientes en JSON.
        """.trimIndent()

        val response = getResponse(userInput)
        return parseResponse(response.content)
    }

    // ── Post-dialogue persistence ────────────────────────────────────────

    suspend fun applyToWorld(gameId: String, npcId: String, result: Map<String, Any>) {
        applyConversationMemory(gameId, npcId, result)
        applyCompanionMemory(gameId, result)
        applyWorldEvents(gameId, npcId, result)
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun applyConversationMemory(
        gameId: String, npcId: String, result: Map<String, Any>
    ) {
        val memories = result["conversation_memory"] as? List<Map<String, Any>> ?: return
        for (item in memories) {
            if (item["npc_id"] as? String != npcId) continue
            if (item["summary"] is String && (item["summary"] as String).isNotEmpty()) {
                mergeNpcListField(gameId, npcId, "conversation_memory", item)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun applyCompanionMemory(
        gameId: String, result: Map<String, Any>
    ) {
        val memories = result["companion_memory"] as? List<Map<String, Any>> ?: return
        if (memories.isEmpty()) return

        val worldState = gameRepository.getWorldState(gameId) ?: return
        val companionIds = try {
            json.decodeFromString<List<String>>(worldState.companions)
        } catch (e: Exception) {
            emptyList()
        }

        for (item in memories) {
            val itemNpcId = item["npc_id"] as? String ?: continue
            if (itemNpcId in companionIds) {
                if (item["summary"] is String && (item["summary"] as String).isNotEmpty()) {
                    mergeNpcListField(gameId, itemNpcId, "companion_memory", item)
                }
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun applyWorldEvents(
        gameId: String, npcId: String, result: Map<String, Any>
    ) {
        val events = result["world_events"] as? List<Map<String, Any>>
        val effectiveEvents = if (events.isNullOrEmpty()) {
            val worldState = gameRepository.getWorldState(gameId)
            val day = worldState?.timeDay ?: 1
            val hour = worldState?.timeHour ?: 12
            listOf(mapOf<String, Any>(
                "day" to day, "hour" to hour, "type" to "dialogue",
                "summary" to "Conversacion con $npcId",
                "significance" to "local", "affected_npcs" to listOf(npcId)
            ))
        } else {
            events
        }

        val entity = gameRepository.getWorldState(gameId) ?: return
        val existing = readRecentWorldEvents(entity.flags)
        val updated = (effectiveEvents + existing).take(MAX_MEMORY_ITEMS)
        val array = buildJsonArray {
            updated.forEach { add(JsonParser.toJsonElement(it)) }
        }
        gameRepository.setFlag(gameId, RECENT_WORLD_EVENTS_FLAG, array)
    }

    @Suppress("UNCHECKED_CAST")
    fun readRecentWorldEvents(flagsJson: String): List<Map<String, Any>> {
        return CronistaAgent.readRecentWorldEvents(flagsJson)
    }

    // ── Merge helper ────────────────────────────────────────────────────

    @Suppress("UNCHECKED_CAST")
    private suspend fun mergeNpcListField(
        gameId: String, npcId: String, fieldName: String, newItem: Map<String, Any>
    ) {
        val npcData = npcRepository.getNpcData(gameId, npcId) ?: return
        val rawList = npcData[fieldName] as? List<Map<String, Any>>
        val existing: MutableList<Map<String, Any>> = rawList?.toMutableList() ?: mutableListOf()

        if (isDuplicate(existing, newItem)) return

        existing.add(0, newItem)
        if (existing.size > MAX_MEMORY_ITEMS) {
            val tail = existing.subList(MAX_MEMORY_ITEMS, existing.size)
            tail.clear()
        }

        val merged = npcData.toMutableMap()
        merged[fieldName] = existing
        npcRepository.updateNpcData(gameId, npcId, merged)
    }

    private fun isDuplicate(existing: List<Map<String, Any>>, newItem: Map<String, Any>): Boolean {
        val newDay = (newItem["day"] as? Number)?.toInt()
        val newHour = (newItem["hour"] as? Number)?.toInt()
        val newSummary = newItem["summary"] as? String
        if (newSummary == null) return false

        return existing.any { item ->
            (item["day"] as? Number)?.toInt() == newDay &&
                (item["hour"] as? Number)?.toInt() == newHour &&
                item["summary"] == newSummary
        }
    }

    // ── Parsing ─────────────────────────────────────────────────────────

    private fun parseResponse(content: String): Map<String, Any> {
        val parsed = JsonParser.parseMapOrNull(content)
            ?: return mapOf(
                "conversation_memory" to emptyList<Map<String, Any>>(),
                "companion_memory" to emptyList<Map<String, Any>>(),
                "world_events" to emptyList<Map<String, Any>>()
            )

        val result = parsed.toMutableMap()
        if (!result.containsKey("conversation_memory")) {
            result["conversation_memory"] = emptyList<Map<String, Any>>()
        }
        if (!result.containsKey("companion_memory")) {
            result["companion_memory"] = emptyList<Map<String, Any>>()
        }
        if (!result.containsKey("world_events")) {
            result["world_events"] = emptyList<Map<String, Any>>()
        }
        return result
    }

    // ── World state changes ─────────────────────────────────────────────

    fun applyChanges(changes: Map<String, Any>, currentState: Map<String, Any>, turn: Int): Map<String, Any> {
        val delta = mutableMapOf<String, Any>(
            "turn" to turn,
            "changes" to mutableMapOf<String, Any>()
        )

        @Suppress("UNCHECKED_CAST")
        val deltaChanges = delta["changes"] as MutableMap<String, Any>

        if (changes.containsKey("location")) {
            val oldLoc = currentState["current_location"] ?: ""
            val locationChange = changes["location"]
            val newLoc = when (locationChange) {
                is Map<*, *> -> locationChange["to"] ?: locationChange
                else -> locationChange
            }
            deltaChanges["location"] = mapOf("from" to oldLoc, "to" to newLoc)
        }

        if (changes.containsKey("time")) {
            deltaChanges["time"] = changes["time"] as Any
        }

        if (changes.containsKey("weather")) {
            deltaChanges["weather"] = changes["weather"] as Any
        }

        if (changes.containsKey("flags")) {
            deltaChanges["flags"] = changes["flags"] as Any
        }

        if (changes.containsKey("npc_move")) {
            deltaChanges["npc_move"] = changes["npc_move"] as Any
        }

        return delta
    }

    @Suppress("UNCHECKED_CAST")
    fun applyDeltaToState(state: Map<String, Any>, delta: Map<String, Any>): Map<String, Any> {
        val newState = state.toMutableMap()
        @Suppress("UNCHECKED_CAST")
        val changes = delta["changes"] as? Map<String, Any> ?: return newState

        if (changes.containsKey("location")) {
            @Suppress("UNCHECKED_CAST")
            val locChange = changes["location"] as Map<String, Any>
            val newLoc = locChange["to"]
            if (newLoc != null) {
                newState["current_location"] = newLoc
            }
        }

        if (changes.containsKey("time")) {
            @Suppress("UNCHECKED_CAST")
            val timeChange = changes["time"] as Map<String, Any>
            val time = (newState["time"] as? Map<String, Any>)?.toMutableMap()
                ?: mutableMapOf<String, Any>("day" to 1, "hour" to 12, "period" to "day")

            if (timeChange.containsKey("advance")) {
                val advance = timeChange["advance"]
                val currentHour = (time["hour"] as? Number)?.toInt() ?: 12

                when (advance) {
                    is String -> {
                        when {
                            advance.contains("h") -> {
                                val hours = advance.replace("h", "").trim().toIntOrNull() ?: 0
                                time["hour"] = (currentHour + hours) % 24
                            }
                            advance.contains("min") -> {
                                val minutes = advance.replace("min", "").trim().toIntOrNull() ?: 0
                                time["hour"] = (currentHour + (minutes / 60)) % 24
                            }
                        }
                    }
                    is Number -> {
                        time["hour"] = (currentHour + advance.toInt()) % 24
                    }
                }
            }

            val hour = (time["hour"] as? Number)?.toInt() ?: 12
            time["period"] = when {
                hour in 6..11 -> "morning"
                hour in 12..17 -> "afternoon"
                hour in 18..20 -> "evening"
                else -> "night"
            }

            newState["time"] = time
        }

        if (changes.containsKey("weather")) {
            newState["weather"] = changes["weather"] as Any
        }

        if (changes.containsKey("flags")) {
            @Suppress("UNCHECKED_CAST")
            val currentFlags = (newState["flags"] as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf()
            @Suppress("UNCHECKED_CAST")
            val newFlags = changes["flags"] as Map<String, Any>
            currentFlags.putAll(newFlags)
            newState["flags"] = currentFlags
        }

        return newState
    }
}
