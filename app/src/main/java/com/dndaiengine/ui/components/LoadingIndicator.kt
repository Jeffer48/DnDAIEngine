package com.dndaiengine.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun LoadingIndicator(message: String = "El destino se revela...", modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        CircularProgressIndicator(color = DnDColors.AccentGold, strokeWidth = 3.dp)
        Text(text = message, style = DnDTypography.bodySmall, color = DnDColors.TextSecondary, modifier = Modifier.padding(top = 8.dp))
    }
}
