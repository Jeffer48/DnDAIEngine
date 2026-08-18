package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.screens.character_creation.CharacterCreationState
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun ReviewStep(state: CharacterCreationState, onCreateCharacter: () -> Unit, onBack: () -> Unit, isLoading: Boolean) {
    val raceInfo = state.availableRaces.find { it.id == state.selectedRace }
    val classInfo = state.availableClasses.find { it.id == state.selectedClass }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("REVISI\u00D3N FINAL", style = DnDTypography.headlineLarge, color = DnDColors.AccentGold, modifier = Modifier.padding(bottom = 16.dp))
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)) {
                Column(Modifier.padding(16.dp)) {
                    Text(state.characterName, style = DnDTypography.displaySmall, color = DnDColors.AccentGold)
                    Text("${raceInfo?.name ?: ""} ${classInfo?.name ?: ""}", style = DnDTypography.titleMedium, color = DnDColors.AccentBlue)
                    Text("Background: ${state.selectedBackground}", style = DnDTypography.bodyMedium, color = DnDColors.TextSecondary)
                }
            }
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)) {
                Column(Modifier.padding(16.dp)) {
                    Text("ATRIBUTOS", style = DnDTypography.titleMedium, color = DnDColors.TextPrimary, modifier = Modifier.padding(bottom = 8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        AttrCol("FUE", state.attributes.strength); AttrCol("DES", state.attributes.dexterity); AttrCol("CON", state.attributes.constitution)
                        AttrCol("INT", state.attributes.intelligence); AttrCol("SAB", state.attributes.wisdom); AttrCol("CAR", state.attributes.charisma)
                    }
                }
            }
            if (raceInfo != null) {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("RASGOS RACIALES", style = DnDTypography.titleMedium, color = DnDColors.TextPrimary, modifier = Modifier.padding(bottom = 8.dp))
                        raceInfo.traits.forEach { Text("\u2022 $it", style = DnDTypography.bodyMedium, color = DnDColors.TextSecondary) }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SecondaryButton(text = "Atr\u00E1s", onClick = onBack, enabled = !isLoading, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(16.dp))
            PrimaryButton(text = "Crear Personaje", onClick = onCreateCharacter, enabled = !isLoading, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AttrCol(name: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, style = DnDTypography.labelSmall, color = DnDColors.TextSecondary)
        Text("$value", style = DnDTypography.titleLarge, color = DnDColors.AccentGold)
        Text("${(value - 10) / 2}", style = DnDTypography.labelSmall, color = DnDColors.TextTertiary)
    }
}
