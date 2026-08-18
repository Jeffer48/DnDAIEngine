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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.screens.character_creation.ClassInfo
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun ClassStep(classes: List<ClassInfo>, selectedClass: String, onClassSelected: (String) -> Unit, onNext: () -> Unit, onBack: () -> Unit, canProceed: Boolean) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("ELIGE TU CLASE", style = DnDTypography.headlineLarge, color = DnDColors.AccentGold, modifier = Modifier.padding(bottom = 8.dp))
        Text("Tu clase define tu estilo de combate y habilidades especiales.", style = DnDTypography.bodyMedium, color = DnDColors.TextSecondary, modifier = Modifier.padding(bottom = 16.dp))
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(classes) { cls ->
                Card(onClick = { onClassSelected(cls.id) },
                    modifier = Modifier.fillMaxWidth().border(if (cls.id == selectedClass) 2.dp else 1.dp, if (cls.id == selectedClass) DnDColors.AccentGold else DnDColors.BorderSubtle, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = if (cls.id == selectedClass) DnDColors.BackgroundTertiary else DnDColors.BackgroundSecondary)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cls.name, style = DnDTypography.titleLarge, color = DnDColors.TextPrimary)
                            Text("Dado de golpe: ${cls.hitDice}", style = DnDTypography.labelMedium, color = DnDColors.AccentBlue)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(cls.description, style = DnDTypography.bodyMedium, color = DnDColors.TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Text("Atributo principal: ${cls.primaryAbility}", style = DnDTypography.bodySmall, color = DnDColors.TextTertiary)
                        Text("Tiradas de salvaci\u00F3n: ${cls.savingThrows.joinToString(", ")}", style = DnDTypography.bodySmall, color = DnDColors.TextTertiary)
                    }
                }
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
