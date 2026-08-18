package com.dndaiengine.ui.screens.game.dungeon.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowLeft
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun DirectionButtons(
    onMove: (String) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DirectionButton(
            text = "Norte",
            icon = Icons.Default.ArrowUpward,
            onClick = { onMove("norte") },
            enabled = enabled
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DirectionButton(
                text = "Oeste",
                icon = Icons.AutoMirrored.Filled.ArrowLeft,
                onClick = { onMove("oeste") },
                enabled = enabled
            )
            DirectionButton(
                text = "Este",
                icon = Icons.AutoMirrored.Filled.ArrowRight,
                onClick = { onMove("este") },
                enabled = enabled
            )
        }

        DirectionButton(
            text = "Sur",
            icon = Icons.Default.ArrowDownward,
            onClick = { onMove("sur") },
            enabled = enabled
        )
    }
}

@Composable
private fun DirectionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .width(110.dp)
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DnDColors.AccentBlue,
            contentColor = DnDColors.TextPrimary,
            disabledContainerColor = DnDColors.BackgroundTertiary,
            disabledContentColor = DnDColors.TextTertiary
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, style = DnDTypography.labelLarge)
    }
}
