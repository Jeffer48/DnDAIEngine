package com.dndaiengine.ui.screens.game.combat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.Spell
import com.dndaiengine.domain.model.SpellSlot
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun SpellSelector(
    spells: List<Spell>,
    spellSlots: Map<String, SpellSlot>,
    onSpellSelected: (Spell) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "SELECCIONA UN HECHIZO",
            style = DnDTypography.titleMedium,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (spellSlots.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                spellSlots.forEach { (level, slot) ->
                    SpellSlotBadge(
                        level = level.toIntOrNull() ?: 0,
                        current = slot.current,
                        max = slot.max
                    )
                }
            }
        }

        if (spells.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No tienes hechizos",
                    style = DnDTypography.bodyLarge,
                    color = DnDColors.TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(spells) { spell ->
                    val canCast = spell.level == 0 ||
                        (spellSlots[spell.level.toString()]?.current ?: 0) > 0

                    SpellCard(
                        spell = spell,
                        canCast = canCast,
                        onClick = { if (canCast) onSpellSelected(spell) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SpellSlotBadge(
    level: Int,
    current: Int,
    max: Int
) {
    val color = if (current > 0) DnDColors.AccentBlue else DnDColors.TextTertiary

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .border(1.dp, color, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Nv $level", style = DnDTypography.labelSmall, color = color)
            Text(text = "$current/$max", style = DnDTypography.labelMedium, color = color)
        }
    }
}

@Composable
private fun SpellCard(
    spell: Spell,
    canCast: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = canCast, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (canCast) DnDColors.BackgroundSecondary else DnDColors.BackgroundTertiary
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spell.name,
                    style = DnDTypography.titleSmall,
                    color = if (canCast) DnDColors.TextPrimary else DnDColors.TextTertiary
                )
                Text(
                    text = "Nivel ${spell.level} • ${spell.type}",
                    style = DnDTypography.bodySmall,
                    color = if (canCast) DnDColors.TextSecondary else DnDColors.TextTertiary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = spell.damage,
                    style = DnDTypography.labelMedium,
                    color = if (canCast) DnDColors.AccentGold else DnDColors.TextTertiary
                )
                Text(
                    text = spell.range,
                    style = DnDTypography.labelSmall,
                    color = if (canCast) DnDColors.TextSecondary else DnDColors.TextTertiary
                )
            }
        }
    }
}
