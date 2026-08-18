package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.GameHistoryDao
import com.dndaiengine.data.local.entities.GameHistoryEntity
import com.dndaiengine.data.remote.ParsedToolCall
import com.dndaiengine.domain.util.JsonParser
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepository @Inject constructor(
    private val historyDao: GameHistoryDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun addMessage(gameId: String, agent: String, role: String, content: String?, toolCalls: String? = null) {
        historyDao.insert(
            GameHistoryEntity(
                gameId = gameId,
                agent = agent,
                role = role,
                content = content,
                toolCalls = toolCalls
            )
        )
    }

    suspend fun addUserMessage(gameId: String, message: String) {
        addMessage(gameId, "director", "user", message)
    }

    suspend fun addAgentResponse(gameId: String, agent: String, content: String, toolCalls: List<ParsedToolCall>?) {
        val toolCallsStr = if (toolCalls != null) {
            buildJsonArray {
                toolCalls.forEach { tc ->
                    add(buildJsonObject {
                        put("id", JsonParser.toJsonElement(tc.id))
                        put("name", JsonParser.toJsonElement(tc.name))
                        put("arguments", buildJsonObject {
                            tc.arguments.forEach { (k, v) -> put(k, JsonParser.toJsonElement(v)) }
                        })
                    })
                }
            }.toString()
        } else null
        addMessage(gameId, agent, "assistant", content, toolCallsStr)
    }

    suspend fun getHistory(gameId: String, agent: String): List<GameHistoryEntity> =
        historyDao.getHistory(gameId, agent)

    suspend fun getAllHistory(gameId: String): List<GameHistoryEntity> =
        historyDao.getAllHistory(gameId)

    suspend fun getContextHistory(gameId: String, agent: String): List<Map<String, Any>> {
        return historyDao.getHistoryWithLimit(gameId, agent, 10).map { msg ->
            mapOf(
                "role" to (msg.role ?: ""),
                "content" to (msg.content ?: ""),
                "tool_calls" to (msg.toolCalls ?: "")
            )
        }
    }

    suspend fun getHistoryWithLimit(gameId: String, agent: String, limit: Int): List<GameHistoryEntity> =
        historyDao.getHistoryWithLimit(gameId, agent, limit)

    suspend fun getRecentHistoryAll(gameId: String, limit: Int = 10): List<GameHistoryEntity> =
        historyDao.getRecentHistoryAll(gameId, limit)

    suspend fun clearHistory(gameId: String, agent: String) = historyDao.clearHistory(gameId, agent)

    suspend fun clearAllHistory(gameId: String) = historyDao.clearAllHistory(gameId)

    /**
     * Devuelve los mensajes visibles de la conversación en orden cronológico:
     * los mensajes del jugador (role=user), las narraciones del Bard
     * (agent=bard) y los diálogos de los NPCs (agent=actor_*).
     * Los mensajes técnicos de otros agentes (Director, Referee, etc.) se
     * omiten porque no son para el jugador.
     */
    suspend fun getDisplayableHistory(gameId: String, limit: Int = 100): List<DisplayMessage> {
        return historyDao.getRecentHistoryAll(gameId, limit)
            .asReversed()
            .filter {
                it.role == "user" ||
                    it.agent == "bard" ||
                    it.agent == "actor_individual" ||
                    it.agent == "actor_conductor"
            }
            .map { msg ->
                when {
                    msg.role == "user" -> DisplayMessage("user", "T\u00FA", msg.content ?: "")
                    msg.agent == "bard" -> DisplayMessage("narrator", "Narrador", msg.content ?: "")
                    else -> DisplayMessage("npc", "NPC", msg.content ?: "")
                }
            }
    }
}

data class DisplayMessage(
    val role: String,
    val speaker: String,
    val content: String
)
