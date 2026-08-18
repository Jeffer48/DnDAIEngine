package com.dndaiengine.ui.screens.game.dungeon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.screens.game.dungeon.components.DirectionButtons
import com.dndaiengine.ui.screens.game.dungeon.components.DungeonMap
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun DungeonScreen(
    onBack: () -> Unit,
    viewModel: DungeonViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadDungeon()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        if (uiState.isLoading && uiState.dungeonState.rooms.isEmpty()) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                ScreenHeader(
                    title = uiState.dungeonState.dungeonName.ifEmpty { "Mazmorra" },
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onIconClick = onBack
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Sala ${uiState.dungeonState.currentRoomNumber} de ${uiState.dungeonState.maxRooms}",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.AccentGold
                            )
                            Text(
                                text = "Salas exploradas: ${uiState.dungeonState.exploredRooms.size}",
                                style = DnDTypography.bodySmall,
                                color = DnDColors.TextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "MAPA",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            DungeonMap(
                                dungeonState = uiState.dungeonState,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "SALA ACTUAL",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Text(
                                text = uiState.currentRoomDescription.ifEmpty { "Una sala oscura y húmeda..." },
                                style = DnDTypography.bodyMedium,
                                color = DnDColors.TextSecondary
                            )

                            if (uiState.currentRoomFeatures.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "CARACTER\u00CDSTICAS",
                                    style = DnDTypography.labelMedium,
                                    color = DnDColors.TextPrimary,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                uiState.currentRoomFeatures.forEach { feature ->
                                    Text(
                                        text = "\u2022 $feature",
                                        style = DnDTypography.bodySmall,
                                        color = DnDColors.AccentBlue,
                                        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.narrativeText.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundTertiary)
                        ) {
                            Text(
                                text = uiState.narrativeText,
                                style = DnDTypography.bodyMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "MOVIMIENTO",
                            style = DnDTypography.titleMedium,
                            color = DnDColors.TextPrimary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        DirectionButtons(
                            onMove = viewModel::move,
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SecondaryButton(
                            text = "Salir de la Mazmorra",
                            onClick = viewModel::leaveDungeon,
                            enabled = !uiState.isLoading
                        )
                    }
                }
            }
        }
    }
}
