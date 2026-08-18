package com.dndaiengine.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun AnimatedHpBar(
    currentHp: Int,
    maxHp: Int,
    modifier: Modifier = Modifier
) {
    val hpPercentage = if (maxHp > 0) currentHp.toFloat() / maxHp.toFloat() else 0f
    val animatedPercentage by animateFloatAsState(
        targetValue = hpPercentage,
        animationSpec = tween(durationMillis = 500),
        label = "animated_hp"
    )

    val barColor = when {
        animatedPercentage > 0.5f -> DnDColors.Success
        animatedPercentage > 0.25f -> DnDColors.Warning
        else -> DnDColors.Error
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HP",
                style = DnDTypography.labelMedium,
                color = DnDColors.TextSecondary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$currentHp / $maxHp",
                style = DnDTypography.labelLarge,
                color = DnDColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(DnDColors.BackgroundTertiary)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedPercentage)
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor)
            )
        }
    }
}
