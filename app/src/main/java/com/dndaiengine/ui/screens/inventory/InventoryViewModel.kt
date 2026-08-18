package com.dndaiengine.ui.screens.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.model.InventoryItem
import com.dndaiengine.domain.model.Wallet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InventoryUiState(
    val items: List<InventoryItem> = emptyList(),
    val wallet: Wallet = Wallet(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    fun loadInventory(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val character = gameRepository.getGameCharacterObject(gameId)
                _uiState.value = InventoryUiState(
                    items = character?.inventory ?: emptyList(),
                    wallet = character?.wallet ?: Wallet(),
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = InventoryUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
