package com.dndaiengine.ui.screens.companions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.NpcRepository
import com.dndaiengine.domain.model.Npc
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompanionsUiState(
    val companions: List<Npc> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CompanionsViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanionsUiState())
    val uiState: StateFlow<CompanionsUiState> = _uiState.asStateFlow()

    fun loadCompanions(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val worldState = gameRepository.getWorldStateAsObject(gameId)
                val companionIds = worldState?.companions ?: emptyList()

                val companions = companionIds.mapNotNull { npcId ->
                    npcRepository.getNpcAsObject(gameId, npcId)
                }

                _uiState.value = CompanionsUiState(
                    companions = companions,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = CompanionsUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
