package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.model.Config
import com.dndaiengine.domain.util.JsonParser
import com.dndaiengine.domain.util.ToonTranslator
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.random.Random

@Singleton
class DramaturgoAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "dramaturgo",
    systemPrompt = Prompts.DRAMATURGO_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["dramaturgo"] ?: 0.8,
    tools = emptyList()
) {
    init {
        this.apiClient = apiClient
    }

    private var catalog: Map<String, Any> = emptyMap()

    fun loadCatalog(catalogData: Map<String, Any>) {
        catalog = catalogData
    }

    suspend fun checkEvents(
        trigger: String,
        origin: String = "",
        destination: String = "",
        distance: Int = 1,
        worldState: Map<String, Any>? = null,
        storyFlags: Map<String, Any>? = null,
        playerLevel: Int = 1
    ): List<Map<String, Any>> {
        resetConversation()

        val maxEvents = max(0, distance / 2 + 1)
        if (maxEvents == 0) return emptyList()

        val eligible = getEligibleEvents(trigger, origin, destination, distance)
        val selected = selectEvents(eligible, maxEvents)

        if (selected.isEmpty()) return emptyList()

        val contextStr = if (worldState?.isNotEmpty() == true) {
            ToonTranslator.translateJson(worldState)
        } else ""

        val flagsStr = storyFlags?.toString() ?: ""

        val userInput = """
            Trigger: $trigger
            Origen: $origin
            Destino: $destination
            Distancia: $distance
            Nivel del jugador: $playerLevel
            Maximo eventos: $maxEvents

            Eventos seleccionados del catalogo:
            $selected

            Estado del mundo:
            $contextStr

            Story flags:
            $flagsStr

            Genera los eventos con opciones para el jugador.
        """.trimIndent()

        val response = getResponse(userInput)
        return parseEventsResponse(response.content)
    }

    private fun getEligibleEvents(
        trigger: String,
        origin: String,
        destination: String,
        distance: Int
    ): List<Map<String, Any>> {
        val eligible = mutableListOf<Map<String, Any>>()

        catalog.forEach { (eventType, events) ->
            if (events is List<*>) {
                events.filterIsInstance<Map<*, *>>().forEach { event ->
                    @Suppress("UNCHECKED_CAST")
                    val eventMap = event as Map<String, Any>
                    val distanceMin = (eventMap["distance_min"] as? Number)?.toInt() ?: 0
                    if (distanceMin <= distance) {
                        eligible.add(eventMap + ("type" to eventType))
                    }
                }
            }
        }

        return eligible
    }

    private fun selectEvents(
        eligible: List<Map<String, Any>>,
        maxEvents: Int
    ): List<Map<String, Any>> {
        if (eligible.isEmpty()) return emptyList()

        val weighted = mutableListOf<Map<String, Any>>()
        eligible.forEach { event ->
            val weight = (event["weight"] as? Number)?.toInt() ?: 1
            repeat(weight) { weighted.add(event) }
        }

        val uniqueIds = eligible.mapNotNull { it["id"] as? String }.toSet()
        val count = minOf(Random.nextInt(1, maxEvents + 1), uniqueIds.size)

        val selected = mutableListOf<Map<String, Any>>()
        val seen = mutableSetOf<String>()

        repeat(count * 3) {
            if (selected.size >= count) return@repeat
            val choice = weighted.randomOrNull() ?: return@repeat
            val id = choice["id"] as? String ?: return@repeat
            if (id !in seen) {
                seen.add(id)
                selected.add(choice)
            }
        }

        return selected
    }

    private fun parseEventsResponse(content: String): List<Map<String, Any>> {
        return JsonParser.parseListOfMapsOrEmpty(content)
    }
}
