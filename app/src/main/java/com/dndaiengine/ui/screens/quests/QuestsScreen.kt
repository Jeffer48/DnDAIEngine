package com.dndaiengine.ui.screens.quests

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.domain.model.Quest
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun QuestsScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: QuestsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadQuests(gameId)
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
                    title = "Misiones",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onIconClick = onBack
                )

                if (uiState.quests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tienes misiones activas",
                            style = DnDTypography.bodyLarge,
                            color = DnDColors.TextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(uiState.quests) { quest ->
                            QuestCard(quest = quest)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestCard(quest: Quest) {
    val isCompleted = quest.status == "completed"
    val isActive = quest.status == "active"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) DnDColors.BackgroundTertiary else DnDColors.BackgroundSecondary
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quest.title,
                        style = DnDTypography.titleLarge,
                        color = if (isCompleted) DnDColors.TextTertiary else DnDColors.AccentGold
                    )
                    Text(
                        text = quest.type.replace("_", " ").replaceFirstChar { it.uppercase() },
                        style = DnDTypography.bodySmall,
                        color = DnDColors.AccentBlue,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            when {
                                isCompleted -> DnDColors.Success.copy(alpha = 0.2f)
                                isActive -> DnDColors.AccentGold.copy(alpha = 0.2f)
                                else -> DnDColors.BackgroundTertiary
                            },
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = when {
                            isCompleted -> "Completada"
                            isActive -> "Activa"
                            else -> "Inactiva"
                        },
                        style = DnDTypography.labelMedium,
                        color = when {
                            isCompleted -> DnDColors.Success
                            isActive -> DnDColors.AccentGold
                            else -> DnDColors.TextTertiary
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = quest.description,
                style = DnDTypography.bodyMedium,
                color = if (isCompleted) DnDColors.TextTertiary else DnDColors.TextSecondary
            )

            if (quest.milestones.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "OBJETIVOS",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                quest.milestones.forEach { milestone ->
                    val isDiscovered = milestone.id in quest.discoveredMilestones
                    val isMilestoneCompleted = milestone.completed

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isMilestoneCompleted)
                                Icons.Default.CheckCircle
                            else
                                Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = when {
                                isMilestoneCompleted -> DnDColors.Success
                                isDiscovered -> DnDColors.AccentGold
                                else -> DnDColors.TextTertiary
                            },
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = milestone.description,
                            style = DnDTypography.bodySmall,
                            color = when {
                                isMilestoneCompleted -> DnDColors.TextTertiary
                                isDiscovered -> DnDColors.TextPrimary
                                else -> DnDColors.TextTertiary
                            }
                        )
                    }
                }
            }

            if (quest.rewards.xp > 0 || quest.rewards.gold > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RECOMPENSAS",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (quest.rewards.xp > 0) {
                        Text(
                            text = "${quest.rewards.xp} XP",
                            style = DnDTypography.bodySmall,
                            color = DnDColors.AccentGold
                        )
                    }
                    if (quest.rewards.gold > 0) {
                        Text(
                            text = "${quest.rewards.gold} oro",
                            style = DnDTypography.bodySmall,
                            color = DnDColors.AccentGold
                        )
                    }
                }
            }
        }
    }
}
