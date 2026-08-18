package com.dndaiengine.ui.screens.game.combat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.domain.engine.GameEngine
import com.dndaiengine.domain.model.CombatState
import com.dndaiengine.domain.model.Combatant
import com.dndaiengine.domain.model.Spell
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CombatUiState(
    val combatState: CombatState = CombatState(),
    val currentTurnIndex: Int = 0,
    val playerCombatant: Combatant? = null,
    val enemies: List<Combatant> = emptyList(),
    val companions: List<Combatant> = emptyList(),
    val isLoading: Boolean = false,
    val narrativeText: String = "",
    val showTargetSelector: Boolean = false,
    val showSpellSelector: Boolean = false,
    val pendingAction: CombatActionType? = null,
    val error: String? = null
)

enum class CombatActionType {
    ATTACK, SPELL, ITEM, FLEE
}

@HiltViewModel
class CombatViewModel @Inject constructor(
    private val gameEngine: GameEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(CombatUiState())
    val uiState: StateFlow<CombatUiState> = _uiState.asStateFlow()

    fun initCombat(combatState: CombatState) {
        val player = combatState.combatants["player"]
        val enemies = combatState.combatants.values
            .filter { it.team == "enemy" && it.hpCurrent > 0 }
        val companions = combatState.combatants.values
            .filter { it.team == "companion" && it.hpCurrent > 0 }

        val currentTurnIndex = combatState.initiativeOrder.indexOf("player").coerceAtLeast(0)

        _uiState.value = CombatUiState(
            combatState = combatState,
            currentTurnIndex = currentTurnIndex,
            playerCombatant = player,
            enemies = enemies,
            companions = companions
        )
    }

    fun onAttackClicked() {
        _uiState.value = _uiState.value.copy(
            showTargetSelector = true,
            pendingAction = CombatActionType.ATTACK
        )
    }

    fun onSpellClicked() {
        _uiState.value = _uiState.value.copy(
            showSpellSelector = true,
            pendingAction = CombatActionType.SPELL
        )
    }

    fun onItemClicked() {
        executeCombatAction("uso un item")
    }

    fun onFleeClicked() {
        executeCombatAction("huyo del combate")
    }

    fun onTargetSelected(target: Combatant) {
        val action = _uiState.value.pendingAction
        _uiState.value = _uiState.value.copy(showTargetSelector = false)

        when (action) {
            CombatActionType.ATTACK -> executeCombatAction("ataco a ${target.name}")
            else -> {}
        }
    }

    fun onSpellSelected(spell: Spell) {
        _uiState.value = _uiState.value.copy(
            showSpellSelector = false,
            showTargetSelector = true,
            pendingAction = CombatActionType.SPELL
        )
    }

    fun dismissSelectors() {
        _uiState.value = _uiState.value.copy(
            showTargetSelector = false,
            showSpellSelector = false,
            pendingAction = null
        )
    }

    private fun executeCombatAction(playerInput: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = gameEngine.processCombatTurn(playerInput)
                val newCombatState = gameEngine.getCombatState()
                val player = newCombatState.combatants["player"]
                val enemies = newCombatState.combatants.values
                    .filter { it.team == "enemy" && it.hpCurrent > 0 }
                val companions = newCombatState.combatants.values
                    .filter { it.team == "companion" && it.hpCurrent > 0 }

                _uiState.value = _uiState.value.copy(
                    combatState = newCombatState,
                    currentTurnIndex = newCombatState.initiativeOrder.indexOf("player").coerceAtLeast(0),
                    playerCombatant = player,
                    enemies = enemies,
                    companions = companions,
                    isLoading = false,
                    narrativeText = response
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
