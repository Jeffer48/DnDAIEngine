package com.dndaiengine.ui.screens.game.combat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

enum class CombatAction {
    ATTACK, SPELL, ITEM, FLEE
}

@Composable
fun ActionButtons(
    onActionSelected: (CombatAction) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionButton(
                text = "Atacar",
                icon = Icons.Default.Shield,
                onClick = { onActionSelected(CombatAction.ATTACK) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            ActionButton(
                text = "Hechizo",
                icon = Icons.Default.Bolt,
                onClick = { onActionSelected(CombatAction.SPELL) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionButton(
                text = "Item",
                icon = Icons.Default.Inventory,
                onClick = { onActionSelected(CombatAction.ITEM) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            ActionButton(
                text = "Huir",
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onClick = { onActionSelected(CombatAction.FLEE) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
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
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(text = text, style = DnDTypography.labelLarge)
    }
}
