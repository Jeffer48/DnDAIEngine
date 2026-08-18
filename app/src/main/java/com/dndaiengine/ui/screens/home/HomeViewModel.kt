package com.dndaiengine.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(val savedGames: List<SavedGame> = emptyList(), val isLoading: Boolean = false, val error: String? = null)
data class SavedGame(val id: String, val name: String, val turnCount: Int)

@HiltViewModel
class HomeViewModel @Inject constructor(private val gameRepository: GameRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                gameRepository.getGamesByUserFlow("default_player").collect { games ->
                    _uiState.value = HomeUiState(
                        savedGames = games.map { SavedGame(it.id, it.name ?: "Sin nombre", it.turnCount) },
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState(isLoading = false, error = e.message)
            }
        }
    }

    fun deleteGame(gameId: String) {
        viewModelScope.launch {
            try {
                gameRepository.deleteGame(gameId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
