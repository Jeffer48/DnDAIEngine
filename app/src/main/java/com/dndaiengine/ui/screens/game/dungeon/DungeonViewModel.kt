package com.dndaiengine.ui.screens.game.dungeon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.domain.engine.GameEngine
import com.dndaiengine.domain.model.DungeonState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DungeonUiState(
    val dungeonState: DungeonState = DungeonState(),
    val currentRoomDescription: String = "",
    val currentRoomFeatures: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val narrativeText: String = ""
)

@HiltViewModel
class DungeonViewModel @Inject constructor(
    private val gameEngine: GameEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(DungeonUiState())
    val uiState: StateFlow<DungeonUiState> = _uiState.asStateFlow()

    fun loadDungeon() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val dungeonState = gameEngine.getDungeonState()
                val current = dungeonState.rooms[dungeonState.currentRoomId]
                _uiState.value = DungeonUiState(
                    dungeonState = dungeonState,
                    currentRoomDescription = current?.description.orEmpty(),
                    currentRoomFeatures = current?.features ?: emptyList(),
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun move(direction: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = gameEngine.processTurn("Me muevo al $direction")
                val dungeonState = gameEngine.getDungeonState()
                val current = dungeonState.rooms[dungeonState.currentRoomId]
                _uiState.value = _uiState.value.copy(
                    dungeonState = dungeonState,
                    currentRoomDescription = current?.description.orEmpty(),
                    currentRoomFeatures = current?.features ?: emptyList(),
                    isLoading = false,
                    narrativeText = response
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun leaveDungeon() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = gameEngine.processTurn("Salgo de la mazmorra")
                val dungeonState = gameEngine.getDungeonState()
                _uiState.value = _uiState.value.copy(
                    dungeonState = dungeonState,
                    isLoading = false,
                    narrativeText = response
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }
}
