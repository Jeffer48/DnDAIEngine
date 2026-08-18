package com.dndaiengine.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

enum class ChatRole { PLAYER, NARRATOR, NPC }

@Composable
fun ChatBubble(text: String, role: ChatRole, speakerName: String? = null, modifier: Modifier = Modifier) {
    val (backgroundColor, alignment, bubbleShape) = when (role) {
        ChatRole.PLAYER -> Triple(DnDColors.ChatBubblePlayer, Arrangement.End, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 4.dp))
        ChatRole.NARRATOR -> Triple(DnDColors.ChatBubbleNarrator, Arrangement.Start, RoundedCornerShape(12.dp))
        ChatRole.NPC -> Triple(DnDColors.ChatBubbleNpc, Arrangement.Start, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 12.dp))
    }
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = alignment) {
        Column(modifier = Modifier.fillMaxWidth(0.85f).background(backgroundColor, bubbleShape).padding(12.dp)) {
            if (speakerName != null) {
                Text(text = speakerName, style = DnDTypography.labelMedium,
                    color = when (role) { ChatRole.PLAYER -> DnDColors.AccentBlue; ChatRole.NARRATOR -> DnDColors.AccentGold; ChatRole.NPC -> DnDColors.AccentBlueLight },
                    modifier = Modifier.padding(bottom = 4.dp))
            }
            Text(text = text, style = DnDTypography.bodyMedium, color = DnDColors.TextPrimary, lineHeight = DnDTypography.bodyMedium.lineHeight)
        }
    }
}
