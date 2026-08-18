package com.dndaiengine.ui.screens.character_creation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun StepIndicator(currentStep: Int, totalSteps: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        repeat(totalSteps) { index ->
            val isActive = index <= currentStep; val isCurrent = index == currentStep
            Box(modifier = Modifier.size(if (isCurrent) 32.dp else 24.dp).background(if (isActive) DnDColors.AccentGold else DnDColors.BackgroundTertiary, CircleShape), contentAlignment = Alignment.Center) {
                Text("${index + 1}", style = if (isCurrent) DnDTypography.labelLarge else DnDTypography.labelSmall, color = if (isActive) DnDColors.TextOnGold else DnDColors.TextTertiary)
            }
            if (index < totalSteps - 1) Spacer(modifier = Modifier.width(16.dp).height(2.dp).background(if (index < currentStep) DnDColors.AccentGold else DnDColors.BorderSubtle))
        }
    }
}
