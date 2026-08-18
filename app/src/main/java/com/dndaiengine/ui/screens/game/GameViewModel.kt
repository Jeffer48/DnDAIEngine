package com.dndaiengine.ui.screens.game

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.local.entities.GameHistoryEntity
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.HistoryRepository
import com.dndaiengine.domain.engine.GameEngine
import com.dndaiengine.domain.engine.GameMode
import com.dndaiengine.domain.model.CombatState
import com.dndaiengine.ui.components.ChatRole
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.io.IOException
import java.time.Instant
import javax.inject.Inject

data class GameUiState(
    val messages: List<ChatMessageUi> = emptyList(),
    val isLoading: Boolean = false,
    val locationName: String = "",
    val gameMode: GameModeUI = GameModeUI.NORMAL,
    val error: String? = null,
    val exportStatus: String? = null,
    val gameName: String = ""
)
data class ChatMessageUi(val content: String, val role: ChatRole, val speakerName: String? = null)
enum class GameModeUI { NORMAL, COMBAT, ACTOR, DUNGEON }

@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    private val historyRepository: HistoryRepository,
    private val gameRepository: GameRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _combatState = MutableStateFlow<CombatState?>(null)
    val combatState: StateFlow<CombatState?> = _combatState.asStateFlow()

    private var gameId: String = ""

    fun initGame(gameId: String) {
        this.gameId = gameId
        gameEngine.init(gameId)
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                gameEngine.initAsync()
                val gameName = gameRepository.getGame(gameId)?.name ?: gameId
                historyRepository.getDisplayableHistory(gameId).forEach { msg ->
                    addMessage(
                        content = msg.content,
                        role = when (msg.role) {
                            "user" -> ChatRole.PLAYER
                            "npc" -> ChatRole.NPC
                            else -> ChatRole.NARRATOR
                        },
                        speakerName = msg.speaker
                    )
                }
                val locationName = gameEngine.getCurrentLocationName()
                val openingText = gameEngine.renderOpeningScene()
                if (openingText.isNotEmpty()) addMessage(openingText, ChatRole.NARRATOR, "Narrador")
                val modeUi = when (gameEngine.gameMode.value) {
                    GameMode.COMBAT -> GameModeUI.COMBAT
                    GameMode.ACTOR -> GameModeUI.ACTOR
                    GameMode.DUNGEON -> GameModeUI.DUNGEON
                    else -> GameModeUI.NORMAL
                }
                _uiState.value = _uiState.value.copy(isLoading = false, locationName = locationName, gameMode = modeUi, gameName = gameName)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun sendPlayerInput(input: String) {
        addMessage(input, ChatRole.PLAYER, "T\u00FA")
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val response = when (gameEngine.gameMode.value) {
                    GameMode.COMBAT -> gameEngine.processCombatTurn(input)
                    GameMode.ACTOR -> gameEngine.processActorTurn(input)
                    else -> gameEngine.processTurn(input)
                }
                if (response.isNotEmpty()) {
                    val role = if (gameEngine.gameMode.value == GameMode.ACTOR) ChatRole.NPC else ChatRole.NARRATOR
                    addMessage(response, role, if (gameEngine.gameMode.value == GameMode.ACTOR) "NPC" else "Narrador")
                }
                val newMode = gameEngine.gameMode.value
                if (newMode == GameMode.COMBAT) {
                    _combatState.value = gameEngine.getCombatState()
                } else {
                    _combatState.value = null
                }
                _uiState.value = _uiState.value.copy(isLoading = false, gameMode = when (newMode) {
                    GameMode.COMBAT -> GameModeUI.COMBAT; GameMode.ACTOR -> GameModeUI.ACTOR; GameMode.DUNGEON -> GameModeUI.DUNGEON; else -> GameModeUI.NORMAL
                })
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun exportConversation(uri: Uri) {
        viewModelScope.launch {
            try {
                val messages = historyRepository.getAllHistory(gameId)
                val jsonStr = buildConversationJson(messages)
                withContext(Dispatchers.IO) {
                    val outputStream = appContext.contentResolver.openOutputStream(uri)
                        ?: throw IOException("No se pudo abrir el archivo de destino")
                    outputStream.use { it.write(jsonStr.toByteArray(Charsets.UTF_8)) }
                }
                _uiState.value = _uiState.value.copy(exportStatus = "Conversaci\u00F3n exportada correctamente")
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(exportStatus = "Error al exportar: ${e.message}")
            }
        }
    }

    fun clearExportStatus() {
        _uiState.value = _uiState.value.copy(exportStatus = null)
    }

    private fun buildConversationJson(messages: List<GameHistoryEntity>): String {
        val json = Json { prettyPrint = true }
        val obj = buildJsonObject {
            put("game_id", gameId)
            put("game_name", _uiState.value.gameName)
            put("exported_at", Instant.now().toString())
            putJsonArray("messages") {
                messages.forEach { msg ->
                    addJsonObject {
                        put("id", msg.id)
                        put("agent", msg.agent)
                        put("role", msg.role)
                        put("content", msg.content ?: "")
                        val tc = msg.toolCalls
                        if (tc != null) {
                            try {
                                put("tool_calls", json.parseToJsonElement(tc))
                            } catch (e: Exception) {
                                put("tool_calls", tc)
                            }
                        } else {
                            put("tool_calls", JsonNull)
                        }
                        put("created_at", msg.createdAt)
                    }
                }
            }
        }
        return json.encodeToString(JsonObject.serializer(), obj)
    }

    private fun addMessage(content: String, role: ChatRole, speakerName: String?) {
        _uiState.value = _uiState.value.copy(messages = _uiState.value.messages + ChatMessageUi(content = extractDisplayText(content), role = role, speakerName = speakerName))
    }

    private fun extractDisplayText(text: String): String {
        var result = text
        listOf("[LOC]:", "[TIME]:", "[ENV]:", "[ATM]:", "[NPC_ACT]:", "[NPCS]:", "[NPC_GEN]:", "[PLAYER]:", "[OBJ]:", "[QUEST]:", "[DUNGEON]:", "[EV]:", "[MOV]:", "[LOGIC]:", "[RELEVO]:").forEach { tag -> result = result.replace(Regex("${Regex.escape(tag)}.*?\\n"), "") }
        return result.trim()
    }
}
