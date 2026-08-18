package com.dndaiengine.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun ScreenHeader(
    title: String,
    icon: ImageVector? = null,
    onIconClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.CenterStart) {
            if (icon != null && onIconClick != null) {
                IconButton(onClick = onIconClick, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = icon, contentDescription = null, tint = DnDColors.TextPrimary, modifier = Modifier.size(24.dp))
                }
            } else if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = DnDColors.TextPrimary, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = DnDTypography.headlineLarge,
            color = DnDColors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.CenterEnd) {
            if (trailingIcon != null && onTrailingClick != null) {
                IconButton(onClick = onTrailingClick, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = trailingIcon, contentDescription = null, tint = DnDColors.TextPrimary, modifier = Modifier.size(24.dp))
                }
            } else if (trailingIcon != null) {
                Icon(imageVector = trailingIcon, contentDescription = null, tint = DnDColors.TextPrimary, modifier = Modifier.size(24.dp))
            }
        }
    }
}
