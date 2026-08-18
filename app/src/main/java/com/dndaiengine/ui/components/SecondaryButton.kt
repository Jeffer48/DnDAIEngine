package com.dndaiengine.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(0.6f).height(48.dp),
        shape = RoundedCornerShape(8.dp),
        enabled = enabled,
        border = BorderStroke(1.dp, DnDColors.BorderSubtle),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            contentColor = DnDColors.TextPrimary,
            disabledContentColor = DnDColors.TextTertiary
        )
    ) {
        Text(text = text, style = DnDTypography.labelLarge)
    }
}
