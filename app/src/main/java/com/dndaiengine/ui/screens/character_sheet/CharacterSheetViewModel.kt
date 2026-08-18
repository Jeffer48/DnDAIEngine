package com.dndaiengine.ui.screens.character_sheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.model.Character
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CharacterSheetUiState(
    val character: Character? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CharacterSheetViewModel @Inject constructor(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterSheetUiState())
    val uiState: StateFlow<CharacterSheetUiState> = _uiState.asStateFlow()

    fun loadCharacter(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val character = gameRepository.getGameCharacterObject(gameId)
                _uiState.value = CharacterSheetUiState(
                    character = character,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = CharacterSheetUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
