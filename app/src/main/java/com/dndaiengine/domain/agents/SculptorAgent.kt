package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.model.Config
import com.dndaiengine.domain.util.JsonParser
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SculptorAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "sculptor",
    systemPrompt = Prompts.SCULPTOR_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["sculptor"] ?: 1.1,
    tools = emptyList()
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun createNpc(
        context: String,
        locationId: String,
        role: String = "civilian",
        demographicContext: String = "",
        npcCounter: Int = 0
    ): Map<String, Any>? {
        resetConversation()

        val userInput = """
            Contexto: $context
            Ubicacion: $locationId
            Rol: $role
            Contexto demografico:
            $demographicContext

            Genera un NPC con ID TEMP_${npcCounter.toString().padStart(3, '0')}
        """.trimIndent()

        val response = getResponse(userInput)
        var npcData = parseJsonResponse(response.content)

        if (npcData == null) {
            val originalTemp = temperature
            temperature = 0.8
            val retryResponse = getResponse(userInput)
            npcData = parseJsonResponse(retryResponse.content)
            temperature = originalTemp
        }

        if (npcData != null && !npcData.containsKey("id")) {
            npcData = npcData + ("id" to "TEMP_${npcCounter.toString().padStart(3, '0')}")
        }

        return npcData
    }

    suspend fun generateRoom(
        dungeonType: String,
        theme: String,
        playerLevel: Int,
        roomNumber: Int,
        maxRooms: Int,
        exitsOccupied: Map<String, Any>,
        isFinal: Boolean = false
    ): Map<String, Any> {
        resetConversation()

        val userInput = """
            Genera una sala de mazmorra:
            Tipo: $dungeonType | Tema: $theme | Nivel jugador: $playerLevel
            Sala $roomNumber de $maxRooms | is_final: $isFinal
            Exits ocupados: $exitsOccupied
        """.trimIndent()

        val response = getResponse(userInput)
        var room = parseJsonResponse(response.content)

        if (room == null) {
            val originalTemp = temperature
            temperature = 0.8
            val retryResponse = getResponse(userInput)
            room = parseJsonResponse(retryResponse.content)
            temperature = originalTemp
        }

        if (room == null) {
            room = emptyMap()
        }

        val finalRoom = room.toMutableMap()
        if (!finalRoom.containsKey("name")) finalRoom["name"] = "Sala $roomNumber"
        if (!finalRoom.containsKey("description")) finalRoom["description"] = "Una sala de $dungeonType de aspecto $theme."
        if (!finalRoom.containsKey("exits")) finalRoom["exits"] = emptyMap<String, Any>()
        if (!finalRoom.containsKey("features")) finalRoom["features"] = emptyList<String>()
        finalRoom["defeated"] = false
        finalRoom["looted"] = false
        finalRoom["explored"] = false
        finalRoom["room_number"] = roomNumber

        return finalRoom
    }

    private fun parseJsonResponse(content: String): Map<String, Any>? {
        return JsonParser.parseMapOrNull(content)
    }
}
