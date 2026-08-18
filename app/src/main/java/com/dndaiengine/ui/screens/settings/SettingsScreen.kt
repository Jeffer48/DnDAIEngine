package com.dndaiengine.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.dndaiengine.data.remote.KeyStoreManager
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun SettingsScreen(onBack: () -> Unit, keyStore: KeyStoreManager) {
    var apiKey by remember { mutableStateOf(keyStore.getApiKey() ?: "") }
    var showApiKey by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(keyStore.hasApiKey()) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(DnDColors.BackgroundPrimary)) {
        ScreenHeader(title = "Configuraci\u00F3n", icon = Icons.AutoMirrored.Filled.ArrowBack, onIconClick = onBack)
        Column(modifier = Modifier.padding(24.dp)) {
            Text("API Key", style = DnDTypography.headlineSmall, color = DnDColors.TextPrimary)
            Text("DeepSeek API", style = DnDTypography.bodySmall, color = DnDColors.TextSecondary)

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = apiKey, onValueChange = { apiKey = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tu API Key") },
                singleLine = true,
                visualTransformation = if (!showApiKey) PasswordVisualTransformation() else VisualTransformation.None,
                trailingIcon = {
                    TextButton(onClick = { showApiKey = !showApiKey }) {
                        Text(if (showApiKey) "Ocultar" else "Ver", color = DnDColors.AccentBlue)
                    }
                },
                textStyle = DnDTypography.bodyMedium.copy(color = DnDColors.TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DnDColors.AccentBlue, unfocusedBorderColor = DnDColors.BorderSubtle,
                    cursorColor = DnDColors.AccentGold, focusedContainerColor = DnDColors.BackgroundTertiary,
                    unfocusedContainerColor = DnDColors.BackgroundTertiary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(
                text = "Guardar API Key",
                onClick = {
                    val normalized = apiKey.trim()
                    if (normalized.isEmpty()) {
                        saved = false
                        error = "Introduce una API Key."
                    } else if (keyStore.setApiKey(normalized) && keyStore.getApiKey() == normalized) {
                        apiKey = normalized
                        saved = true
                        error = null
                    } else {
                        saved = false
                        error = "No se pudo guardar la API Key en el almacenamiento seguro."
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            if (error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(error!!, style = DnDTypography.bodySmall, color = DnDColors.Error, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            if (saved) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("API Key configurada \u2713", style = DnDTypography.bodySmall, color = DnDColors.Success, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}
