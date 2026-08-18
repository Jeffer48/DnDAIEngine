package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.screens.character_creation.RaceInfo
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun RaceStep(races: List<RaceInfo>, selectedRace: String, onRaceSelected: (String) -> Unit, onNext: () -> Unit, canProceed: Boolean) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("ELIGE TU RAZA", style = DnDTypography.headlineLarge, color = DnDColors.AccentGold, modifier = Modifier.padding(bottom = 8.dp))
        Text("Tu raza determina tus rasgos innatos y bonificaciones de atributos.", style = DnDTypography.bodyMedium, color = DnDColors.TextSecondary, modifier = Modifier.padding(bottom = 16.dp))
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(races) { race ->
                Card(onClick = { onRaceSelected(race.id) },
                    modifier = Modifier.fillMaxWidth().border(if (race.id == selectedRace) 2.dp else 1.dp, if (race.id == selectedRace) DnDColors.AccentGold else DnDColors.BorderSubtle, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = if (race.id == selectedRace) DnDColors.BackgroundTertiary else DnDColors.BackgroundSecondary)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(race.name, style = DnDTypography.titleLarge, color = DnDColors.TextPrimary)
                            Text(race.abilityBonus.entries.joinToString(", ") { "${it.key} +${it.value}" }, style = DnDTypography.labelMedium, color = DnDColors.AccentBlue)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(race.description, style = DnDTypography.bodyMedium, color = DnDColors.TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Text("Rasgos: ${race.traits.joinToString(", ")}", style = DnDTypography.bodySmall, color = DnDColors.TextTertiary)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { PrimaryButton(text = "Siguiente", onClick = onNext, enabled = canProceed) }
    }
}
