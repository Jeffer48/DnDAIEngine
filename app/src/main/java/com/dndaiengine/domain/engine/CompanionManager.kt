package com.dndaiengine.domain.engine

import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.NpcRepository
import com.dndaiengine.domain.model.Config
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import javax.inject.Inject

class CompanionManager @Inject constructor(
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val listSerializer = ListSerializer(String.serializer())

    suspend fun canRecruit(gameId: String): Boolean {
        return getCompanionIds(gameId).size < Config.MAX_COMPANIONS
    }

    suspend fun recruit(gameId: String, npcId: String): String {
        if (!canRecruit(gameId)) return "Ya tienes el maximo de ${Config.MAX_COMPANIONS} companeros."
        val npc = npcRepository.getNpcData(gameId, npcId) ?: return "NPC no encontrado."
        val mutable = npc.toMutableMap()
        mutable["is_companion"] = true
        npcRepository.updateNpcData(gameId, npcId, mutable)
        persistCompanionList(gameId, getCompanionIds(gameId).toMutableList().apply { if (npcId !in this) add(npcId) })
        return "Has reclutado a ${npc["name"] ?: npcId} como companero!"
    }

    suspend fun dismiss(gameId: String, npcId: String): String {
        val npc = npcRepository.getNpcData(gameId, npcId) ?: return "NPC no encontrado."
        val mutable = npc.toMutableMap()
        mutable["is_companion"] = false
        npcRepository.updateNpcData(gameId, npcId, mutable)
        persistCompanionList(gameId, getCompanionIds(gameId).toMutableList().apply { remove(npcId) })
        return "${npc["name"] ?: npcId} ya no es tu companero."
    }

    suspend fun getCompanionIds(gameId: String): List<String> {
        val worldState = gameRepository.getWorldState(gameId) ?: return emptyList()
        return try {
            json.decodeFromString(listSerializer, worldState.companions)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun persistCompanionList(gameId: String, ids: List<String>) {
        gameRepository.updateWorldState(
            gameId = gameId,
            companions = json.encodeToString(listSerializer, ids)
        )
    }
}
