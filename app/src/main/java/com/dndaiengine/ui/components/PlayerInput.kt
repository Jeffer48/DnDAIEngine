package com.dndaiengine.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun PlayerInput(onSend: (String) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, placeholder: String = "\u00BFQu\u00E9 haces?") {
    var text by remember { mutableStateOf("") }
    Row(
        modifier = modifier.fillMaxWidth().background(DnDColors.BackgroundPrimary).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = text, onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text(text = placeholder, style = DnDTypography.bodyLarge, color = DnDColors.TextTertiary) },
            textStyle = DnDTypography.bodyLarge.copy(color = DnDColors.TextPrimary),
            shape = RoundedCornerShape(8.dp), enabled = enabled, singleLine = false, maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DnDColors.AccentBlue, unfocusedBorderColor = DnDColors.BorderSubtle,
                disabledBorderColor = DnDColors.BorderSubtle, cursorColor = DnDColors.AccentGold,
                focusedContainerColor = DnDColors.BackgroundTertiary, unfocusedContainerColor = DnDColors.BackgroundTertiary,
                disabledContainerColor = DnDColors.BackgroundTertiary
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = { if (text.isNotBlank()) { onSend(text.trim()); text = "" } },
            enabled = enabled && text.isNotBlank(), modifier = Modifier.size(48.dp)
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar",
                tint = if (enabled && text.isNotBlank()) DnDColors.AccentGold else DnDColors.TextTertiary)
        }
    }
}
