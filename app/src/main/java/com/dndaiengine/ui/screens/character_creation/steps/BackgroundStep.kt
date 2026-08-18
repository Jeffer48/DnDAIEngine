package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun BackgroundStep(backgrounds: List<String>, selectedBackground: String, characterName: String, onBackgroundSelected: (String) -> Unit, onNameChanged: (String) -> Unit, onNext: () -> Unit, onBack: () -> Unit, canProceed: Boolean) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("BACKGROUND Y NOMBRE", style = DnDTypography.headlineLarge, color = DnDColors.AccentGold, modifier = Modifier.padding(bottom = 8.dp))
        Text("Elige tu trasfondo y dale un nombre a tu personaje.", style = DnDTypography.bodyMedium, color = DnDColors.TextSecondary, modifier = Modifier.padding(bottom = 16.dp))
        OutlinedTextField(value = characterName, onValueChange = onNameChanged, label = { Text("Nombre del personaje") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DnDColors.AccentGold, unfocusedBorderColor = DnDColors.BorderSubtle, focusedLabelColor = DnDColors.AccentGold, unfocusedLabelColor = DnDColors.TextSecondary, cursorColor = DnDColors.AccentGold, focusedTextColor = DnDColors.TextPrimary, unfocusedTextColor = DnDColors.TextPrimary))
        Text("BACKGROUND", style = DnDTypography.titleMedium, color = DnDColors.TextPrimary, modifier = Modifier.padding(bottom = 8.dp))
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(backgrounds) { bg ->
                Card(onClick = { onBackgroundSelected(bg) },
                    modifier = Modifier.fillMaxWidth().border(if (bg == selectedBackground) 2.dp else 1.dp, if (bg == selectedBackground) DnDColors.AccentGold else DnDColors.BorderSubtle, RoundedCornerShape(8.dp)),
                    shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = if (bg == selectedBackground) DnDColors.BackgroundTertiary else DnDColors.BackgroundSecondary)) {
                    Text(bg, style = DnDTypography.bodyLarge, color = DnDColors.TextPrimary, modifier = Modifier.padding(12.dp))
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
