package com.dndaiengine.ui.screens.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.ui.components.*
import com.dndaiengine.ui.screens.game.combat.CombatScreen
import com.dndaiengine.ui.screens.game.dungeon.DungeonScreen
import com.dndaiengine.ui.theme.DnDColors

@Composable
fun GameScreen(
    gameId: String,
    onBack: () -> Unit,
    onOpenCharacterSheet: () -> Unit = {},
    onOpenInventory: () -> Unit = {},
    onOpenCompanions: () -> Unit = {},
    onOpenQuests: () -> Unit = {},
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val combatState by viewModel.combatState.collectAsState()
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportConversation(it) } }
    val date = java.time.LocalDate.now().toString()
    val safeName = uiState.gameName.replace(Regex("[^A-Za-z0-9_\\- ]"), "").trim().replace(Regex("\\s+"), "_").ifBlank { "partida" }
    val exportFilename = "${safeName}_$date.json"

    LaunchedEffect(uiState.exportStatus) {
        uiState.exportStatus?.let { status ->
            Toast.makeText(context, status, Toast.LENGTH_SHORT).show()
            viewModel.clearExportStatus()
        }
    }
    LaunchedEffect(gameId) { viewModel.initGame(gameId) }
    LaunchedEffect(uiState.messages.size) { if (uiState.messages.isNotEmpty() && uiState.gameMode == GameModeUI.NORMAL) listState.animateScrollToItem(uiState.messages.size - 1) }

    val activeCombat = combatState?.takeIf { it.active }
    if (uiState.gameMode == GameModeUI.COMBAT && activeCombat != null) {
        CombatScreen(combatState = activeCombat)
        return
    }

    if (uiState.gameMode == GameModeUI.DUNGEON) {
        DungeonScreen(onBack = onBack)
        return
    }

    if (uiState.messages.isEmpty() && uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize().background(DnDColors.BackgroundPrimary),
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator(
                message = "El bardo prepara la escena de apertura...",
                modifier = Modifier.fillMaxWidth()
            )
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(DnDColors.BackgroundPrimary)) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = uiState.locationName.ifEmpty { "Partida" },
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onIconClick = onBack,
                trailingIcon = Icons.Default.SaveAlt,
                onTrailingClick = { exportLauncher.launch(exportFilename) }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionButton(
                    text = "Personaje",
                    icon = Icons.Default.Person,
                    onClick = onOpenCharacterSheet,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    text = "Inventario",
                    icon = Icons.Default.Inventory,
                    onClick = onOpenInventory,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    text = "Compañeros",
                    icon = Icons.Default.People,
                    onClick = onOpenCompanions,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    text = "Misiones",
                    icon = Icons.Default.Map,
                    onClick = onOpenQuests,
                    modifier = Modifier.weight(1f)
                )
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(uiState.messages) { msg ->
                    ChatBubble(text = msg.content, role = msg.role, speakerName = msg.speakerName)
                }
                if (uiState.isLoading) item { LoadingIndicator() }
            }
            PlayerInput(
                onSend = { viewModel.sendPlayerInput(it) },
                enabled = !uiState.isLoading,
                placeholder = when (uiState.gameMode) {
                    GameModeUI.COMBAT -> "\u00BFQu\u00E9 haces en combate?"
                    GameModeUI.ACTOR -> "Habla con el NPC..."
                    GameModeUI.DUNGEON -> "\u00BFHacia d\u00F3nde vas?"
                    else -> "\u00BFQu\u00E9 haces?"
                }
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, DnDColors.BorderSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = DnDColors.TextSecondary
        ),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, style = com.dndaiengine.ui.theme.DnDTypography.labelSmall)
    }
}
