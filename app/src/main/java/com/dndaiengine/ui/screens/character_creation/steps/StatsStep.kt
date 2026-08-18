package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.Attributes
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun StatsStep(
    attributes: Attributes,
    rolledStats: List<Int>,
    onRollStats: () -> Unit,
    onAssignAttribute: (String, Int) -> Unit,
    onClearAttribute: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    canProceed: Boolean
) {
    val hasAssigned = attributes.strength > 0 || attributes.dexterity > 0 ||
        attributes.constitution > 0 || attributes.intelligence > 0 ||
        attributes.wisdom > 0 || attributes.charisma > 0

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("ASIGNA TUS ATRIBUTOS", style = DnDTypography.headlineLarge, color = DnDColors.AccentGold, modifier = Modifier.padding(bottom = 8.dp))
        Text("Tira 4d6 y descarta el m\u00E1s bajo para cada atributo.", style = DnDTypography.bodyMedium, color = DnDColors.TextSecondary, modifier = Modifier.padding(bottom = 16.dp))
        if (rolledStats.isEmpty() && !hasAssigned) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { PrimaryButton(text = "Tirar Dados", onClick = onRollStats) }
        } else {
            if (rolledStats.isNotEmpty()) {
                Text("Valores disponibles: ${rolledStats.joinToString(", ")}", style = DnDTypography.bodyLarge, color = DnDColors.AccentBlue, modifier = Modifier.padding(bottom = 16.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AttributeRow("Fuerza", attributes.strength, rolledStats, onAssignAttribute, onClearAttribute)
                AttributeRow("Destreza", attributes.dexterity, rolledStats, onAssignAttribute, onClearAttribute)
                AttributeRow("Constituci\u00F3n", attributes.constitution, rolledStats, onAssignAttribute, onClearAttribute)
                AttributeRow("Inteligencia", attributes.intelligence, rolledStats, onAssignAttribute, onClearAttribute)
                AttributeRow("Sabidur\u00EDa", attributes.wisdom, rolledStats, onAssignAttribute, onClearAttribute)
                AttributeRow("Carisma", attributes.charisma, rolledStats, onAssignAttribute, onClearAttribute)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SecondaryButton(text = "Atr\u00E1s", onClick = onBack, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(16.dp))
            PrimaryButton(text = "Siguiente", onClick = onNext, enabled = canProceed, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AttributeRow(
    name: String,
    currentValue: Int,
    availableStats: List<Int>,
    onAssign: (String, Int) -> Unit,
    onClear: (String) -> Unit
) {
    val attributeName = when (name) {
        "Fuerza" -> "strength"
        "Destreza" -> "dexterity"
        "Constituci\u00F3n" -> "constitution"
        "Inteligencia" -> "intelligence"
        "Sabidur\u00EDa" -> "wisdom"
        "Carisma" -> "charisma"
        else -> return
    }
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(name, style = DnDTypography.titleMedium, color = DnDColors.TextPrimary, modifier = Modifier.weight(1f))
            if (currentValue > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .background(DnDColors.AccentGold, CircleShape)
                            .clickable { onClear(attributeName) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$currentValue", style = DnDTypography.titleMedium, color = DnDColors.TextOnGold)
                    }
                    Text("quitar", style = DnDTypography.labelSmall, color = DnDColors.TextTertiary, modifier = Modifier.padding(top = 2.dp))
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableStats.filter { it > 0 }.take(6).forEach { stat ->
                        Box(
                            Modifier
                                .size(36.dp)
                                .background(DnDColors.BackgroundTertiary, CircleShape)
                                .border(1.dp, DnDColors.BorderSubtle, CircleShape)
                                .clickable { onAssign(attributeName, stat) },
                            contentAlignment = Alignment.Center
                        ) { Text("$stat", style = DnDTypography.labelLarge, color = DnDColors.TextPrimary) }
                    }
                }
            }
        }
    }
}
