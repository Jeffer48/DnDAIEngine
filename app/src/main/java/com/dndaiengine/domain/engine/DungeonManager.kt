package com.dndaiengine.domain.engine

import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.HistoryRepository
import com.dndaiengine.domain.agents.BardAgent
import com.dndaiengine.domain.agents.SculptorAgent
import com.dndaiengine.domain.model.DungeonRoom
import com.dndaiengine.domain.model.DungeonState
import com.dndaiengine.domain.util.JsonParser
import com.dndaiengine.domain.util.ToonTranslator
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import javax.inject.Inject

class DungeonManager @Inject constructor(
    private val engine: GameEngine,
    private val bard: BardAgent,
    private val sculptor: SculptorAgent,
    private val gameRepository: GameRepository,
    private val historyRepository: HistoryRepository
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val dungeonRooms = mutableMapOf<String, Map<String, Any>>()
    private val roomNumberById = mutableMapOf<String, Int>()
    private val defeatedRooms = mutableSetOf<String>()
    private val lootedRooms = mutableSetOf<String>()
    private val exploredRooms = mutableSetOf<String>()
    private var currentRoomId: String = ""
    private var dungeonId: String = ""
    private var dungeonName: String = ""
    private var dungeonType: String = ""
    private var dungeonTheme: String = ""
    private var maxRooms: Int = 8
    private var loaded: Boolean = false

    suspend fun generateDungeon(args: Map<String, Any>): String {
        val type = args["type"] as? String ?: "cave"
        val theme = args["theme"] as? String ?: "natural"
        dungeonName = args["name"] as? String ?: "Mazmorra Desconocida"
        dungeonId = "dungeon_${System.currentTimeMillis()}"
        dungeonType = type
        dungeonTheme = theme
        maxRooms = (args["max_rooms"] as? Number)?.toInt() ?: 8
        dungeonRooms.clear()
        roomNumberById.clear()
        defeatedRooms.clear()
        lootedRooms.clear()
        exploredRooms.clear()
        loaded = true

        val playerLevel = currentPlayerLevel()

        val room = sculptor.generateRoom(
            dungeonType = type, theme = theme,
            playerLevel = playerLevel, roomNumber = 1, maxRooms = maxRooms,
            exitsOccupied = emptyMap(), isFinal = false
        )
        currentRoomId = "room_1"
        dungeonRooms[currentRoomId] = room
        roomNumberById[currentRoomId] = 1
        exploredRooms.add(currentRoomId)
        persistDungeon()

        engine.setGameMode(GameMode.DUNGEON)

        val snapshot = ToonTranslator.translateJson(mapOf(
            "dungeon_name" to dungeonName, "type" to type, "theme" to theme,
            "current_room" to room, "room_number" to 1
        ))
        val bardResponse = bard.narrate(snapshot, "scene_description", "tense")
        val parsed = bard.parseResponse(bardResponse)
        historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)
        return parsed.content
    }

    suspend fun moveDungeon(args: Map<String, Any>): String {
        ensureLoaded()
        val direction = args["direction"] as? String ?: return ""
        val currentRoom = dungeonRooms[currentRoomId] ?: return "No hay sala actual."

        @Suppress("UNCHECKED_CAST")
        val exits = currentRoom["exits"] as? Map<String, Boolean> ?: emptyMap()
        if (exits[direction] != true) return "No hay salida en direccion $direction."

        val roomCount = dungeonRooms.size + 1
        val playerLevel = currentPlayerLevel()
        val room = sculptor.generateRoom(
            dungeonType = dungeonType, theme = dungeonTheme,
            playerLevel = playerLevel, roomNumber = roomCount, maxRooms = maxRooms,
            exitsOccupied = mapOf(direction to true), isFinal = roomCount >= maxRooms
        )
        val newRoomId = "room_$roomCount"
        currentRoomId = newRoomId
        dungeonRooms[newRoomId] = room
        roomNumberById[newRoomId] = roomCount
        exploredRooms.add(newRoomId)
        persistDungeon()

        val snapshot = ToonTranslator.translateJson(room)
        val bardResponse = bard.narrate(snapshot, "transition", "tense")
        val parsed = bard.parseResponse(bardResponse)
        historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)
        return parsed.content
    }

    suspend fun leaveDungeon(): String {
        engine.setGameMode(GameMode.NORMAL)
        dungeonRooms.clear()
        roomNumberById.clear()
        defeatedRooms.clear()
        lootedRooms.clear()
        exploredRooms.clear()
        currentRoomId = ""
        dungeonId = ""
        dungeonName = ""
        loaded = false
        gameRepository.setFlag(engine.getGameId(), CURRENT_DUNGEON_FLAG, null)
        return engine.processTurn("[DEJAR_MAZMORRA] El jugador sale de la mazmorra.")
    }

    suspend fun getDungeonState(): DungeonState {
        ensureLoaded()
        val typedRooms = dungeonRooms.mapValues { (_, data) -> mapToDungeonRoom(data) }
        return DungeonState(
            dungeonId = dungeonId,
            dungeonName = dungeonName,
            currentRoomId = currentRoomId,
            currentRoomNumber = roomNumberById[currentRoomId] ?: 1,
            maxRooms = maxRooms,
            rooms = typedRooms,
            exploredRooms = exploredRooms.toSet(),
            defeatedRooms = defeatedRooms.toSet(),
            lootedRooms = lootedRooms.toSet(),
            isActive = currentRoomId.isNotEmpty() && engine.gameMode.value == GameMode.DUNGEON
        )
    }

    private suspend fun ensureLoaded() {
        if (loaded) return
        val gameId = engine.getGameId()
        if (gameId.isEmpty()) return
        val worldState = gameRepository.getWorldState(gameId) ?: return
        val rawFlag = try { json.decodeFromString<Map<String, JsonElement>>(worldState.flags) } catch (e: Exception) { null }
            ?: return
        val saved = rawFlag[CURRENT_DUNGEON_FLAG] ?: return
        try {
            val snapshot = json.decodeFromJsonElement(PersistedDungeon.serializer(), saved)
            dungeonId = snapshot.dungeonId
            dungeonName = snapshot.dungeonName
            dungeonType = snapshot.dungeonType
            dungeonTheme = snapshot.dungeonTheme
            maxRooms = snapshot.maxRooms
            currentRoomId = snapshot.currentRoomId
            dungeonRooms.clear()
            snapshot.rooms.forEach { (id, element) ->
                val map = JsonParser.jsonObjectToMap(element) ?: emptyMap()
                dungeonRooms[id] = map
            }
            roomNumberById.clear()
            roomNumberById.putAll(snapshot.roomNumbers)
            exploredRooms.clear()
            exploredRooms.addAll(snapshot.exploredRooms)
            defeatedRooms.clear()
            defeatedRooms.addAll(snapshot.defeatedRooms)
            lootedRooms.clear()
            lootedRooms.addAll(snapshot.lootedRooms)
            loaded = true
        } catch (e: Exception) {
            // Corrupt snapshot: leave manager empty
        }
    }

    private suspend fun persistDungeon() {
        val gameId = engine.getGameId()
        if (gameId.isEmpty()) return
        val roomsAsJson: Map<String, JsonElement> = dungeonRooms.mapValues { (_, data) ->
            JsonParser.toJsonElement(data)
        }
        val snapshot = PersistedDungeon(
            dungeonId = dungeonId,
            dungeonName = dungeonName,
            dungeonType = dungeonType,
            dungeonTheme = dungeonTheme,
            maxRooms = maxRooms,
            currentRoomId = currentRoomId,
            rooms = roomsAsJson,
            roomNumbers = roomNumberById.toMap(),
            exploredRooms = exploredRooms.toSet(),
            defeatedRooms = defeatedRooms.toSet(),
            lootedRooms = lootedRooms.toSet()
        )
        val element = json.encodeToJsonElement(PersistedDungeon.serializer(), snapshot)
        gameRepository.setFlag(gameId, CURRENT_DUNGEON_FLAG, element)
    }

    private suspend fun currentPlayerLevel(): Int {
        val gameId = engine.getGameId()
        if (gameId.isEmpty()) return 1
        val character = gameRepository.getGameCharacterData(gameId) ?: return 1
        return (character["level"] as? Number)?.toInt() ?: 1
    }

    private fun mapToDungeonRoom(data: Map<String, Any>): DungeonRoom {
        @Suppress("UNCHECKED_CAST")
        val exits = (data["exits"] as? Map<String, Boolean>) ?: emptyMap()
        @Suppress("UNCHECKED_CAST")
        val features = (data["features"] as? List<String>) ?: emptyList()
        val description = data["description"] as? String ?: ""
        val roomNum = (data["room_number"] as? Number)?.toInt()
            ?: roomNumberById.entries.firstOrNull { it.value == dungeonRooms.size }?.value
            ?: 1
        return DungeonRoom(
            dungeonId = dungeonId,
            dungeonName = dungeonName,
            roomNumber = roomNum,
            name = (data["name"] as? String) ?: "Sala $roomNum",
            description = description,
            exits = exits.mapValues { (_, v) -> if (v) "open" else "closed" },
            features = features
        )
    }

    @Serializable
    private data class PersistedDungeon(
        val dungeonId: String = "",
        val dungeonName: String = "",
        val dungeonType: String = "",
        val dungeonTheme: String = "",
        val maxRooms: Int = 8,
        val currentRoomId: String = "",
        val rooms: Map<String, JsonElement> = emptyMap(),
        val roomNumbers: Map<String, Int> = emptyMap(),
        val exploredRooms: Set<String> = emptySet(),
        val defeatedRooms: Set<String> = emptySet(),
        val lootedRooms: Set<String> = emptySet()
    )

    companion object {
        private const val CURRENT_DUNGEON_FLAG = "current_dungeon"
    }
}
