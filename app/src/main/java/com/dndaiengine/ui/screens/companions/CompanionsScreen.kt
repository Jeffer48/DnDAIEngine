package com.dndaiengine.ui.screens.companions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.dndaiengine.domain.model.Npc
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun CompanionsScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: CompanionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadCompanions(gameId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                ScreenHeader(
                    title = "Compañeros",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onIconClick = onBack
                )

                Text(
                    text = "${uiState.companions.size}/3 compañeros",
                    style = DnDTypography.bodyLarge,
                    color = DnDColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (uiState.companions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No tienes compañeros",
                                style = DnDTypography.bodyLarge,
                                color = DnDColors.TextSecondary
                            )
                            Text(
                                text = "Recluta NPCs durante tus aventuras",
                                style = DnDTypography.bodySmall,
                                color = DnDColors.TextTertiary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(uiState.companions) { companion ->
                            CompanionCard(companion = companion)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompanionCard(companion: Npc) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = companion.name,
                        style = DnDTypography.titleLarge,
                        color = DnDColors.AccentGold
                    )
                    Text(
                        text = "${companion.race} - ${companion.job}",
                        style = DnDTypography.bodyMedium,
                        color = DnDColors.AccentBlue,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (companion.appearance.isNotEmpty()) {
                Text(
                    text = companion.appearance,
                    style = DnDTypography.bodySmall,
                    color = DnDColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            val playerDisposition = companion.disposition["player"]
            if (playerDisposition != null) {
                Text(
                    text = "DISPOSICIÓN",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DispositionStat("Confianza", playerDisposition.trust)
                    DispositionStat("Miedo", playerDisposition.fear)
                    DispositionStat("Respeto", playerDisposition.respect)
                }
            }

            if (companion.conversationMemory.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ÚLTIMA INTERACCIÓN",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                val lastMemory = companion.conversationMemory.last()
                Text(
                    text = lastMemory.summary,
                    style = DnDTypography.bodySmall,
                    color = DnDColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun DispositionStat(name: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$value",
            style = DnDTypography.titleMedium,
            color = when {
                value > 20 -> DnDColors.Success
                value < -20 -> DnDColors.Error
                else -> DnDColors.TextPrimary
            }
        )
        Text(text = name, style = DnDTypography.labelSmall, color = DnDColors.TextSecondary)
    }
}
