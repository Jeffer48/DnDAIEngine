package com.dndaiengine.ui.screens.game.combat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.Combatant
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun InitiativeTracker(
    combatants: List<Combatant>,
    currentTurnIndex: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "ORDEN DE INICIATIVA",
            style = DnDTypography.labelMedium,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            itemsIndexed(combatants) { index, combatant ->
                InitiativeChip(
                    combatant = combatant,
                    isCurrentTurn = index == currentTurnIndex,
                    position = index + 1
                )
            }
        }
    }
}

@Composable
private fun InitiativeChip(
    combatant: Combatant,
    isCurrentTurn: Boolean,
    position: Int
) {
    val borderColor = when {
        isCurrentTurn -> DnDColors.AccentGold
        combatant.team == "player" -> DnDColors.AccentBlue
        combatant.team == "companion" -> DnDColors.Success
        else -> DnDColors.BorderSubtle
    }

    val backgroundColor = when {
        isCurrentTurn -> DnDColors.AccentGold.copy(alpha = 0.2f)
        combatant.hpCurrent <= 0 -> DnDColors.BackgroundTertiary.copy(alpha = 0.5f)
        else -> DnDColors.BackgroundSecondary
    }

    Row(
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(2.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$position",
                style = DnDTypography.labelSmall,
                color = if (isCurrentTurn) DnDColors.TextOnGold else DnDColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = combatant.name,
                style = DnDTypography.labelMedium,
                color = if (combatant.hpCurrent <= 0) DnDColors.TextTertiary else DnDColors.TextPrimary
            )
            Text(
                text = "${combatant.hpCurrent}/${combatant.hpMax}",
                style = DnDTypography.labelSmall,
                color = when {
                    combatant.hpCurrent <= 0 -> DnDColors.Error
                    combatant.hpMax > 0 && combatant.hpCurrent.toFloat() / combatant.hpMax > 0.5f -> DnDColors.Success
                    else -> DnDColors.Warning
                }
            )
        }
    }
}
