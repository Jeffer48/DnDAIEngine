package com.dndaiengine.ui.screens.game.dungeon.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.DungeonState
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun DungeonMap(
    dungeonState: DungeonState,
    modifier: Modifier = Modifier
) {
    val sorted = dungeonState.rooms.values.sortedBy { it.roomNumber }.take(8)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (sorted.isEmpty()) {
            Text(
                text = "Sin salas exploradas",
                style = DnDTypography.bodySmall,
                color = DnDColors.TextTertiary
            )
        } else {
            sorted.forEachIndexed { index, room ->
                val isCurrent = room.name.isNotEmpty() && dungeonState.currentRoomId.endsWith("_${room.roomNumber}")
                val isExplored = dungeonState.exploredRooms.any { it.endsWith("_${room.roomNumber}") }
                val isDefeated = dungeonState.defeatedRooms.any { it.endsWith("_${room.roomNumber}") }

                RoomNode(
                    roomNumber = room.roomNumber,
                    isCurrent = isCurrent,
                    isExplored = isExplored,
                    isDefeated = isDefeated
                )

                if (index < sorted.size - 1) {
                    Box(
                        modifier = Modifier
                            .size(width = 2.dp, height = 12.dp)
                            .background(DnDColors.BorderSubtle)
                    )
                }
            }

            if (dungeonState.rooms.size > 8) {
                Text(
                    text = "... y ${dungeonState.rooms.size - 8} salas más",
                    style = DnDTypography.bodySmall,
                    color = DnDColors.TextTertiary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun RoomNode(
    roomNumber: Int,
    isCurrent: Boolean,
    isExplored: Boolean,
    isDefeated: Boolean
) {
    val backgroundColor = when {
        isCurrent -> DnDColors.AccentGold
        isDefeated -> DnDColors.Success.copy(alpha = 0.3f)
        isExplored -> DnDColors.BackgroundTertiary
        else -> DnDColors.BackgroundSecondary
    }

    val borderColor = when {
        isCurrent -> DnDColors.AccentGold
        isExplored -> DnDColors.AccentBlue
        else -> DnDColors.BorderSubtle
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(2.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        if (isCurrent) DnDColors.TextOnGold else DnDColors.BackgroundPrimary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$roomNumber",
                    style = DnDTypography.labelLarge,
                    color = if (isCurrent) DnDColors.AccentGold else DnDColors.TextPrimary
                )
            }

            Text(
                text = "Sala $roomNumber",
                style = DnDTypography.bodyMedium,
                color = if (isCurrent) DnDColors.TextOnGold else DnDColors.TextPrimary
            )
        }

        if (isCurrent) {
            StatusBadge("•", DnDColors.TextOnGold)
        } else if (isDefeated) {
            StatusBadge("\u2713", DnDColors.Success)
        } else if (isExplored) {
            StatusBadge("\u2022", DnDColors.AccentBlue)
        }
    }
}

@Composable
private fun StatusBadge(symbol: String, color: Color) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(color.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = symbol, style = DnDTypography.labelSmall, color = color)
    }
}
