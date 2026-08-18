package com.dndaiengine.ui.screens.game.combat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.Combatant
import com.dndaiengine.ui.components.HpBar
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun TargetSelector(
    targets: List<Combatant>,
    onTargetSelected: (Combatant) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "SELECCIONA UN OBJETIVO",
            style = DnDTypography.titleMedium,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (targets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay objetivos disponibles",
                    style = DnDTypography.bodyLarge,
                    color = DnDColors.TextSecondary
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(targets) { target ->
                    TargetCard(
                        combatant = target,
                        onClick = { onTargetSelected(target) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TargetCard(
    combatant: Combatant,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    .size(48.dp)
                    .background(DnDColors.BackgroundTertiary, CircleShape)
                    .border(2.dp, DnDColors.AccentBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = combatant.name.take(2).uppercase(),
                    style = DnDTypography.titleMedium,
                    color = DnDColors.AccentBlue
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
                        style = DnDTypography.titleSmall,
                        color = DnDColors.TextPrimary
                    )
                    Text(
                        text = "AC ${combatant.ac}",
                        style = DnDTypography.labelMedium,
                        color = DnDColors.AccentBlue
                    )
                }

                Spacer(modifier = Modifier.size(4.dp))

                HpBar(
                    currentHp = combatant.hpCurrent,
                    maxHp = combatant.hpMax,
                    showLabel = false
                )
            }
        }
    }
}
