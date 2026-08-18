package com.dndaiengine.ui.screens.game.combat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.domain.model.CombatState
import com.dndaiengine.domain.model.Combatant
import com.dndaiengine.ui.components.HpBar
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.screens.game.combat.components.ActionButtons
import com.dndaiengine.ui.screens.game.combat.components.CombatAction
import com.dndaiengine.ui.screens.game.combat.components.InitiativeTracker
import com.dndaiengine.ui.screens.game.combat.components.SpellSelector
import com.dndaiengine.ui.screens.game.combat.components.TargetSelector
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun CombatScreen(
    combatState: CombatState,
    onCombatEnded: () -> Unit = {},
    viewModel: CombatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(combatState) {
        viewModel.initCombat(combatState)
    }

    LaunchedEffect(uiState.combatState.active) {
        if (!uiState.combatState.active) onCombatEnded()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "COMBATE",
                            style = DnDTypography.headlineMedium,
                            color = DnDColors.Error
                        )
                        Text(
                            text = "Ronda ${uiState.combatState.round}",
                            style = DnDTypography.bodyMedium,
                            color = DnDColors.TextSecondary
                        )
                    }
                }

                InitiativeTracker(
                    combatants = uiState.combatState.initiativeOrder.mapNotNull { id ->
                        uiState.combatState.combatants[id]
                    },
                    currentTurnIndex = uiState.currentTurnIndex
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    uiState.playerCombatant?.let { player ->
                        CombatantCard(combatant = player, isPlayer = true)
                    }

                    if (uiState.companions.isNotEmpty()) {
                        Text(
                            text = "COMPA\u00D1EROS",
                            style = DnDTypography.titleSmall,
                            color = DnDColors.Success,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        uiState.companions.forEach { companion ->
                            CombatantCard(combatant = companion)
                        }
                    }

                    if (uiState.enemies.isNotEmpty()) {
                        Text(
                            text = "ENEMIGOS",
                            style = DnDTypography.titleSmall,
                            color = DnDColors.Error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        uiState.enemies.forEach { enemy ->
                            CombatantCard(combatant = enemy)
                        }
                    }

                    if (uiState.narrativeText.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundTertiary)
                        ) {
                            Text(
                                text = uiState.narrativeText,
                                style = DnDTypography.bodyMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                ActionButtons(
                    onActionSelected = { action ->
                        when (action) {
                            CombatAction.ATTACK -> viewModel.onAttackClicked()
                            CombatAction.SPELL -> viewModel.onSpellClicked()
                            CombatAction.ITEM -> viewModel.onItemClicked()
                            CombatAction.FLEE -> viewModel.onFleeClicked()
                        }
                    },
                    enabled = !uiState.isLoading
                )
            }
        }

        if (uiState.showTargetSelector) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DnDColors.BackgroundPrimary.copy(alpha = 0.95f))
                    .padding(16.dp)
            ) {
                TargetSelector(
                    targets = uiState.enemies,
                    onTargetSelected = viewModel::onTargetSelected
                )
            }
        }

        if (uiState.showSpellSelector) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DnDColors.BackgroundPrimary.copy(alpha = 0.95f))
                    .padding(16.dp)
            ) {
                SpellSelector(
                    spells = uiState.playerCombatant?.spellsKnown ?: emptyList(),
                    spellSlots = uiState.playerCombatant?.spellSlots ?: emptyMap(),
                    onSpellSelected = viewModel::onSpellSelected
                )
            }
        }
    }
}

@Composable
private fun CombatantCard(
    combatant: Combatant,
    isPlayer: Boolean = false
) {
    val borderColor = when {
        isPlayer -> DnDColors.AccentGold
        combatant.team == "companion" -> DnDColors.Success
        else -> DnDColors.Error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = combatant.name.take(2).uppercase(),
                    style = DnDTypography.titleMedium,
                    color = DnDColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = combatant.name,
                        style = DnDTypography.titleMedium,
                        color = DnDColors.TextPrimary
                    )
                    Text(
                        text = "AC ${combatant.ac}",
                        style = DnDTypography.labelLarge,
                        color = DnDColors.AccentBlue
                    )
                }

                Spacer(modifier = Modifier.size(4.dp))

                HpBar(
                    currentHp = combatant.hpCurrent,
                    maxHp = combatant.hpMax
                )

                if (combatant.status.isNotEmpty()) {
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = combatant.status.joinToString(", "),
                        style = DnDTypography.labelSmall,
                        color = DnDColors.Warning
                    )
                }
            }
        }
    }
}
