package com.dndaiengine.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(onNewGame: () -> Unit, onLoadGame: (String) -> Unit, onSettings: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var gameToDelete by remember { mutableStateOf<SavedGame?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(DnDColors.BackgroundPrimary)) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "DnD AI Engine", icon = Icons.Default.Settings, onIconClick = onSettings)
            Spacer(modifier = Modifier.height(24.dp))
            Text("DnD AI Engine", style = DnDTypography.displayMedium, color = DnDColors.AccentGold, modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 16.dp))
            Text("Motor de Rol con IA", style = DnDTypography.bodyLarge, color = DnDColors.TextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp))
            Spacer(modifier = Modifier.height(32.dp))
            if (uiState.savedGames.isNotEmpty()) {
                Text("PARTIDAS GUARDADAS", style = DnDTypography.headlineSmall, color = DnDColors.TextPrimary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.savedGames) { game ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { onLoadGame(game.id) },
                                    onLongClick = { gameToDelete = game }
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary),
                            border = BorderStroke(1.dp, DnDColors.BorderSubtle)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(game.name, style = DnDTypography.titleMedium, color = DnDColors.TextPrimary)
                                Text("Turno ${game.turnCount}", style = DnDTypography.bodySmall, color = DnDColors.TextSecondary, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            } else { Spacer(modifier = Modifier.weight(1f)) }
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(text = "Nueva Partida", onClick = onNewGame)
                SecondaryButton(text = "Configuraci\u00F3n", onClick = onSettings)
            }
        }
        if (uiState.isLoading) Box(modifier = Modifier.fillMaxSize().background(DnDColors.BackgroundPrimary.copy(alpha = 0.8f)), contentAlignment = Alignment.Center) { LoadingIndicator(message = "Cargando partidas...") }
    }

    gameToDelete?.let { game ->
        AlertDialog(
            onDismissRequest = { gameToDelete = null },
            title = { Text("Borrar partida", color = DnDColors.TextPrimary) },
            text = { Text("\u00BFSeguro que quieres borrar la partida \"${game.name}\"? Esta acci\u00F3n no se puede deshacer.", color = DnDColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGame(game.id)
                    gameToDelete = null
                }) { Text("Borrar", color = DnDColors.Error) }
            },
            dismissButton = {
                TextButton(onClick = { gameToDelete = null }) { Text("Cancelar", color = DnDColors.AccentBlue) }
            },
            containerColor = DnDColors.BackgroundSecondary
        )
    }
}
