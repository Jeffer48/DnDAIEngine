package com.dndaiengine.domain.engine

import android.content.Context
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.HistoryRepository
import com.dndaiengine.domain.agents.BardAgent
import com.dndaiengine.domain.agents.DramaturgoAgent
import com.dndaiengine.domain.util.JsonParser
import com.dndaiengine.domain.util.ToonTranslator
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val engine: GameEngine,
    private val dramaturgo: DramaturgoAgent,
    private val bard: BardAgent,
    private val gameRepository: GameRepository,
    private val historyRepository: HistoryRepository
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val listStringSerializer = ListSerializer(String.serializer())
    private var catalog: Map<String, List<Map<String, Any>>> = emptyMap()

    init {
        loadCatalogFromAssets()
    }

    private fun loadCatalogFromAssets() {
        try {
            val text = context.assets.open("events_catalog.json").bufferedReader().use { it.readText() }
            val element = json.parseToJsonElement(text)
            val obj = element as? JsonObject
            if (obj == null) {
                catalog = emptyMap()
                return
            }
            catalog = obj.entries.associate { (type, value) ->
                val list = (value as? JsonArray)?.mapNotNull { item ->
                    JsonParser.jsonObjectToMap(item)
                } ?: emptyList()
                type to list
            }
        } catch (e: Exception) {
            catalog = emptyMap()
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun checkEvents(args: Map<String, Any>): String {
        val trigger = args["trigger"] as? String ?: "travel"
        val origin = args["origin"] as? String ?: ""
        val destination = args["destination"] as? String ?: ""
        val distance = (args["distance"] as? Number)?.toInt() ?: 1

        val events = dramaturgo.checkEvents(
            trigger = trigger, origin = origin, destination = destination,
            distance = distance, worldState = args["world_state"] as? Map<String, Any>
        )

        if (events.isEmpty()) return ""

        val firstEvent = events.first()
        val hostileTypes = (firstEvent["hostile_types"] as? List<String>) ?: emptyList()
        val hostileIds = (firstEvent["hostile_npcs"] as? List<String>) ?: emptyList()
        val eventType = firstEvent["type"] as? String ?: trigger
        val context = firstEvent["context"] as? String ?: ""

        if (eventType == "combat" || hostileTypes.isNotEmpty() || hostileIds.isNotEmpty()) {
            return engine.combatManager.initiateCombat(mapOf(
                "hostile_npcs" to json.encodeToString(listStringSerializer, hostileIds),
                "hostile_types" to json.encodeToString(listStringSerializer, hostileTypes),
                "context" to context
            ))
        }

        val snapshot = ToonTranslator.translateJson(mapOf("events" to events))
        val bardResponse = bard.narrate(snapshot, "event", "neutral")
        val parsed = bard.parseResponse(bardResponse)
        historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)
        return parsed.content
    }
}
