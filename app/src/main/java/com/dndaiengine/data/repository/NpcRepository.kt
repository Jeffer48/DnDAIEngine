package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.GameNpcDao
import com.dndaiengine.data.local.entities.GameNpcEntity
import com.dndaiengine.data.local.entities.GameTemporalNpcEntity
import com.dndaiengine.domain.model.Npc
import com.dndaiengine.domain.util.JsonParser
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NpcRepository @Inject constructor(
    private val npcDao: GameNpcDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getNpcData(gameId: String, npcId: String): Map<String, Any>? {
        val dataStr = npcDao.getNpc(gameId, npcId)
            ?: npcDao.getTemporalNpc(gameId, npcId)
            ?: return null
        return JsonParser.decodeDynamicMap(dataStr)
    }

    suspend fun getNpcsByLocationData(gameId: String, locationId: String): List<Map<String, Any>> {
        val permanent = npcDao.getNpcsByLocation(gameId, locationId).mapNotNull {
            JsonParser.decodeDynamicMap(it.data)
        }
        val temporal = npcDao.getTemporalNpcsByLocation(gameId, locationId).mapNotNull {
            JsonParser.decodeDynamicMap(it.data)
        }
        return permanent + temporal
    }

    suspend fun saveTempNpc(gameId: String, npcId: String, data: Map<String, Any>, locationId: String) {
        val dataStr = buildJsonObject { data.forEach { (k, v) -> put(k, JsonParser.toJsonElement(v)) } }.toString()
        npcDao.insertTemporalNpc(
            GameTemporalNpcEntity(
                gameId = gameId,
                npcId = npcId,
                locationId = locationId,
                data = dataStr
            )
        )
    }

    suspend fun isTemporary(gameId: String, npcId: String): Boolean = npcDao.isTemporalNpc(gameId, npcId) != null

    suspend fun promoteToPermanent(gameId: String, npcId: String): String? {
        val temporal = npcDao.getTemporalNpcWithLocation(gameId, npcId) ?: return null
        npcDao.insertNpc(
            GameNpcEntity(
                gameId = gameId,
                npcId = npcId,
                locationId = temporal.locationId,
                data = temporal.data
            )
        )
        npcDao.deleteTemporalNpc(gameId, npcId)
        return npcId
    }

    suspend fun updateNpcData(gameId: String, npcId: String, data: Map<String, Any>) {
        val dataStr = buildJsonObject { data.forEach { (k, v) -> put(k, JsonParser.toJsonElement(v)) } }.toString()
        if (isTemporary(gameId, npcId)) {
            npcDao.updateTemporalNpc(gameId, npcId, dataStr)
        } else {
            npcDao.updateNpc(gameId, npcId, dataStr)
        }
    }

    suspend fun countTemporalNpcs(gameId: String): Int = npcDao.countTemporalNpcs(gameId)

    suspend fun getNpc(gameId: String, npcId: String): String? = npcDao.getNpc(gameId, npcId)
    suspend fun getTemporalNpc(gameId: String, npcId: String): String? = npcDao.getTemporalNpc(gameId, npcId)
    suspend fun getNpcsByLocation(gameId: String, locationId: String): List<GameNpcEntity> = npcDao.getNpcsByLocation(gameId, locationId)
    suspend fun getTemporalNpcsByLocation(gameId: String, locationId: String): List<GameTemporalNpcEntity> = npcDao.getTemporalNpcsByLocation(gameId, locationId)
    suspend fun insertNpc(npc: GameNpcEntity) = npcDao.insertNpc(npc)
    suspend fun insertAllNpcs(npcs: List<GameNpcEntity>) = npcDao.insertAllNpcs(npcs)
    suspend fun insertTemporalNpc(npc: GameTemporalNpcEntity) = npcDao.insertTemporalNpc(npc)
    suspend fun updateNpc(gameId: String, npcId: String, data: String) = npcDao.updateNpc(gameId, npcId, data)
    suspend fun updateTemporalNpc(gameId: String, npcId: String, data: String) = npcDao.updateTemporalNpc(gameId, npcId, data)
    suspend fun deleteTemporalNpc(gameId: String, npcId: String) = npcDao.deleteTemporalNpc(gameId, npcId)
    suspend fun updateNpcLocation(gameId: String, npcId: String, locationId: String) = npcDao.updateNpcLocation(gameId, npcId, locationId)

    suspend fun getNpcAsObject(gameId: String, npcId: String): Npc? {
        val dataStr = npcDao.getNpc(gameId, npcId)
            ?: npcDao.getTemporalNpc(gameId, npcId)
            ?: return null
        return try { json.decodeFromString<Npc>(dataStr) } catch (e: Exception) { null }
    }
}
