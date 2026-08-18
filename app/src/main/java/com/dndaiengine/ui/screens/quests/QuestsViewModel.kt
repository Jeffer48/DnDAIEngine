package com.dndaiengine.ui.screens.quests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.model.Quest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestsUiState(
    val quests: List<Quest> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class QuestsViewModel @Inject constructor(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestsUiState())
    val uiState: StateFlow<QuestsUiState> = _uiState.asStateFlow()

    fun loadQuests(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val quests = gameRepository.getAllQuestsAsObjects(gameId)
                val sortedQuests = quests.sortedBy { quest ->
                    when (quest.status) {
                        "active" -> 0
                        "completed" -> 1
                        else -> 2
                    }
                }
                _uiState.value = QuestsUiState(
                    quests = sortedQuests,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = QuestsUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
