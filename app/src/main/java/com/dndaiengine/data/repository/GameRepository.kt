package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.*
import com.dndaiengine.data.local.entities.*
import com.dndaiengine.domain.model.Character
import com.dndaiengine.domain.model.Quest
import com.dndaiengine.domain.model.WorldState
import com.dndaiengine.domain.util.JsonParser
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepository @Inject constructor(
    private val gameDao: GameDao,
    private val gameWorldStateDao: GameWorldStateDao,
    private val gameCharacterDao: GameCharacterDao,
    private val gameLocationDao: GameLocationDao,
    private val gameNpcDao: GameNpcDao,
    private val gameQuestDao: GameQuestDao,
    private val gameEventDao: GameEventDao,
    private val gameDeltaDao: GameDeltaDao,
    private val gameHistoryDao: GameHistoryDao,
    private val campaignDao: CampaignDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    private fun generateId(): String = UUID.randomUUID().toString().take(12)

    suspend fun createGame(
        userId: String,
        campaignId: String,
        characterId: String,
        name: String
    ): String {
        val gameId = generateId()
        gameDao.insert(
            GameEntity(
                id = gameId,
                userId = userId,
                campaignId = campaignId,
                characterId = characterId,
                name = name
            )
        )
        return gameId
    }

    suspend fun createGameSession(
        userId: String,
        campaignId: String,
        characterId: String,
        characterData: String,
        name: String
    ): String {
        val gameId = createGame(userId, campaignId, characterId, name)
        try {
            createGameCharacter(gameId, characterData)
            val start = campaignDao.getCampaignStarts(campaignId).firstOrNull()
            val firstLocation = start?.locationId
                ?: campaignDao.getCampaignLocations(campaignId).firstOrNull()?.id
                ?: ""
            val startContext = start?.let { startData ->
                buildJsonObject {
                    put("initial_context", startData.initialContext ?: "")
                    put("inciting_incident", startData.incitingIncident ?: "")
                    put("narrative_goal", startData.narrativeGoal ?: "")
                    put("starting_npc", startData.startingNpc ?: "")
                    put("opening_line", startData.openingLine ?: "")
                }
            }
            val flags = if (startContext != null) {
                mapOf<String, JsonElement>("start_context" to startContext)
            } else {
                emptyMap()
            }
            createWorldState(
                gameId = gameId,
                currentLocation = firstLocation,
                timePeriod = start?.timeOfDay ?: "morning",
                weather = start?.weather ?: "clear",
                flags = flags
            )
            copyCampaignToGame(gameId, campaignId)
            return gameId
        } catch (error: Exception) {
            gameDao.deleteGame(gameId)
            throw error
        }
    }

    suspend fun getGame(gameId: String): GameEntity? = gameDao.getGame(gameId)

    suspend fun deleteGame(gameId: String) {
        gameWorldStateDao.deleteByGame(gameId)
        gameCharacterDao.deleteByGame(gameId)
        gameLocationDao.deleteByGame(gameId)
        gameNpcDao.deleteNpcsByGame(gameId)
        gameNpcDao.deleteTemporalNpcsByGame(gameId)
        gameQuestDao.deleteByGame(gameId)
        gameEventDao.deleteByGame(gameId)
        gameDeltaDao.deleteByGame(gameId)
        gameHistoryDao.clearAllHistory(gameId)
        gameDao.deleteGame(gameId)
    }

    fun getGamesByUserFlow(userId: String): Flow<List<GameEntity>> = gameDao.getGamesByUser(userId)

    suspend fun incrementTurn(gameId: String) = gameDao.incrementTurn(gameId)

    suspend fun createWorldState(
        gameId: String,
        currentLocation: String,
        timeDay: Int = 1,
        timeHour: Int = 12,
        timePeriod: String = "morning",
        weather: String = "clear",
        companions: List<String> = emptyList(),
        flags: Map<String, JsonElement> = emptyMap(),
        economy: Map<String, JsonElement> = emptyMap()
    ) {
        gameWorldStateDao.insert(
            GameWorldStateEntity(
                gameId = gameId,
                currentLocation = currentLocation,
                timeDay = timeDay,
                timeHour = timeHour,
                timePeriod = timePeriod,
                weather = weather,
                companions = buildJsonArray { companions.forEach { add(JsonPrimitive(it)) } }.toString(),
                flags = buildJsonObject { flags.forEach { (k, v) -> put(k, v) } }.toString(),
                economy = buildJsonObject { economy.forEach { (k, v) -> put(k, v) } }.toString()
            )
        )
    }

    suspend fun getWorldState(gameId: String): GameWorldStateEntity? =
        gameWorldStateDao.getWorldState(gameId)

    suspend fun updateWorldState(
        gameId: String,
        currentLocation: String? = null,
        timeDay: Int? = null,
        timeHour: Int? = null,
        timePeriod: String? = null,
        weather: String? = null,
        companions: String? = null,
        flags: String? = null,
        economy: String? = null
    ) {
        gameWorldStateDao.updateWorldState(
            gameId, currentLocation, timeDay, timeHour, timePeriod,
            weather, companions, flags, economy
        )
    }

    suspend fun createGameCharacter(gameId: String, data: String) {
        gameCharacterDao.insert(GameCharacterEntity(gameId, data))
    }

    suspend fun getGameCharacter(gameId: String): String? =
        gameCharacterDao.getGameCharacter(gameId)

    suspend fun updateGameCharacter(gameId: String, data: String) {
        gameCharacterDao.updateGameCharacter(gameId, data)
    }

    suspend fun copyCampaignToGame(gameId: String, campaignId: String) {
        val locations = campaignDao.getCampaignLocations(campaignId)
        val gameLocations = locations.map { loc ->
            GameLocationEntity(
                gameId = gameId,
                locationId = loc.id,
                name = loc.name,
                data = loc.data
            )
        }
        gameLocationDao.insertAll(gameLocations)

        val npcs = campaignDao.getCampaignNpcs(campaignId).map { npc ->
            GameNpcEntity(gameId, npc.id, npc.locationId, npc.data)
        }
        if (npcs.isNotEmpty()) gameNpcDao.insertAllNpcs(npcs)

        val quests = campaignDao.getCampaignQuests(campaignId).map { quest ->
            GameQuestEntity(gameId, quest.id, quest.data)
        }
        if (quests.isNotEmpty()) gameQuestDao.insertAll(quests)

        val events = campaignDao.getCampaignEvents(campaignId).map { event ->
            GameEventEntity(gameId, event.id, event.eventType, event.data)
        }
        if (events.isNotEmpty()) gameEventDao.insertAll(events)
    }

    suspend fun getWorldStateMap(gameId: String): Map<String, Any>? {
        val entity = gameWorldStateDao.getWorldState(gameId) ?: return null
        return mapOf(
            "current_location" to (entity.currentLocation ?: ""),
            "time_day" to entity.timeDay,
            "time_hour" to entity.timeHour,
            "time_period" to entity.timePeriod,
            "weather" to entity.weather,
            "companions" to try { json.decodeFromString<List<String>>(entity.companions) } catch (e: Exception) { emptyList<String>() },
            "flags" to (JsonParser.decodeDynamicMap(entity.flags) ?: emptyMap()),
            "economy" to (JsonParser.decodeDynamicMap(entity.economy) ?: emptyMap())
        )
    }

    suspend fun getGameCharacterData(gameId: String): Map<String, Any>? {
        val dataStr = gameCharacterDao.getGameCharacter(gameId) ?: return null
        return JsonParser.decodeDynamicMap(dataStr)
    }

    suspend fun updateGameCharacterData(gameId: String, data: Map<String, Any>) {
        val dataStr = buildJsonObject { data.forEach { (k, v) -> put(k, JsonParser.toJsonElement(v)) } }.toString()
        gameCharacterDao.updateGameCharacter(gameId, dataStr)
    }

    suspend fun getLocationData(gameId: String, locationId: String): Map<String, Any>? {
        val dataStr = gameLocationDao.getLocation(gameId, locationId) ?: return null
        return JsonParser.decodeDynamicMap(dataStr)
    }

    suspend fun getActiveQuestsData(gameId: String): List<Map<String, Any>> {
        return gameQuestDao.getActiveQuests(gameId).mapNotNull {
            JsonParser.decodeDynamicMap(it.data)
        }
    }

    suspend fun getQuestData(gameId: String, questId: String): Map<String, Any>? {
        val dataStr = gameQuestDao.getQuest(gameId, questId) ?: return null
        return JsonParser.decodeDynamicMap(dataStr)
    }

    suspend fun updateQuestData(gameId: String, questId: String, data: Map<String, Any>) {
        val dataStr = buildJsonObject { data.forEach { (k, v) -> put(k, JsonParser.toJsonElement(v)) } }.toString()
        gameQuestDao.updateQuest(gameId, questId, dataStr)
    }

    suspend fun setFlag(gameId: String, key: String, value: Any?) {
        val worldState = gameWorldStateDao.getWorldState(gameId) ?: return
        val flags = try { json.decodeFromString<MutableMap<String, JsonElement>>(worldState.flags) } catch (e: Exception) { mutableMapOf() }
        if (value == null) flags.remove(key) else flags[key] = JsonParser.toJsonElement(value)
        val flagsStr = buildJsonObject { flags.forEach { (k, v) -> put(k, v) } }.toString()
        gameWorldStateDao.updateWorldState(gameId, flags = flagsStr)
    }

    suspend fun getMaxTurn(gameId: String): Int? = gameDeltaDao.getMaxTurn(gameId)

    suspend fun getGameCharacterObject(gameId: String): Character? {
        val dataStr = gameCharacterDao.getGameCharacter(gameId) ?: return null
        return try { json.decodeFromString<Character>(dataStr) } catch (e: Exception) { null }
    }

    suspend fun updateGameCharacterObject(gameId: String, character: Character) {
        gameCharacterDao.updateGameCharacter(gameId, json.encodeToString(character))
    }

    suspend fun getWorldStateAsObject(gameId: String): WorldState? {
        val entity = gameWorldStateDao.getWorldState(gameId) ?: return null
        return WorldState(
            currentLocation = entity.currentLocation ?: "",
            timeDay = entity.timeDay,
            timeHour = entity.timeHour,
            timePeriod = entity.timePeriod,
            weather = entity.weather,
            companions = try { json.decodeFromString<List<String>>(entity.companions) } catch (e: Exception) { emptyList() },
            flags = try { json.decodeFromString<Map<String, JsonElement>>(entity.flags) } catch (e: Exception) { emptyMap() },
            economy = try { json.decodeFromString<Map<String, JsonElement>>(entity.economy) } catch (e: Exception) { emptyMap() }
        )
    }

    suspend fun getAllQuestsAsObjects(gameId: String): List<Quest> {
        return gameQuestDao.getAllQuests(gameId).mapNotNull { entity ->
            try { json.decodeFromString<Quest>(entity.data) } catch (e: Exception) { null }
        }
    }

    suspend fun getRecentWorldEvents(gameId: String, limit: Int = 3): List<Map<String, Any>> {
        val entity = gameWorldStateDao.getWorldState(gameId) ?: return emptyList()
        return com.dndaiengine.domain.agents.CronistaAgent.readRecentWorldEvents(entity.flags).take(limit)
    }

    suspend fun updateWorldStateFromMap(gameId: String, state: Map<String, Any>) {
        gameWorldStateDao.updateWorldState(
            gameId = gameId,
            currentLocation = state["current_location"] as? String,
            timeDay = (state["time_day"] as? Number)?.toInt(),
            timeHour = (state["time_hour"] as? Number)?.toInt(),
            timePeriod = state["time_period"] as? String,
            weather = state["weather"] as? String
        )
    }
}
