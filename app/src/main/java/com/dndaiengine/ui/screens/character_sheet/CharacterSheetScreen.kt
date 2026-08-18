package com.dndaiengine.ui.screens.character_sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun CharacterSheetScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: CharacterSheetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadCharacter(gameId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (uiState.character != null) {
            val character = uiState.character!!

            Column(modifier = Modifier.fillMaxSize()) {
                ScreenHeader(
                    title = "Ficha de Personaje",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onIconClick = onBack
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = character.name,
                                style = DnDTypography.displaySmall,
                                color = DnDColors.AccentGold
                            )
                            Text(
                                text = "${character.race} ${character.charClass} - Nivel ${character.level}",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.AccentBlue
                            )
                            Text(
                                text = "Background: ${character.background}",
                                style = DnDTypography.bodyMedium,
                                color = DnDColors.TextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("HP", style = DnDTypography.labelLarge, color = DnDColors.TextSecondary)
                                Text(
                                    text = "${character.stats.hp.current}/${character.stats.hp.max}",
                                    style = DnDTypography.displaySmall,
                                    color = if (character.stats.hp.current > character.stats.hp.max / 2)
                                        DnDColors.Success else DnDColors.Error
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("AC", style = DnDTypography.labelLarge, color = DnDColors.TextSecondary)
                                Text(
                                    text = "${character.stats.ac}",
                                    style = DnDTypography.displaySmall,
                                    color = DnDColors.AccentBlue
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("PROF", style = DnDTypography.labelLarge, color = DnDColors.TextSecondary)
                                Text(
                                    text = "+${character.stats.proficiencyBonus}",
                                    style = DnDTypography.displaySmall,
                                    color = DnDColors.TextPrimary
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "ATRIBUTOS",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AttributeBox("FUE", character.stats.attributes.strength)
                                AttributeBox("DES", character.stats.attributes.dexterity)
                                AttributeBox("CON", character.stats.attributes.constitution)
                                AttributeBox("INT", character.stats.attributes.intelligence)
                                AttributeBox("SAB", character.stats.attributes.wisdom)
                                AttributeBox("CAR", character.stats.attributes.charisma)
                            }
                        }
                    }

                    if (character.weapons.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "ARMAS",
                                    style = DnDTypography.titleMedium,
                                    color = DnDColors.TextPrimary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                character.weapons.forEach { weapon ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = weapon.name,
                                            style = DnDTypography.bodyMedium,
                                            color = DnDColors.TextPrimary
                                        )
                                        Text(
                                            text = "${weapon.damage} (${weapon.type})",
                                            style = DnDTypography.bodySmall,
                                            color = DnDColors.AccentBlue
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (character.armor != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "ARMADURA",
                                    style = DnDTypography.titleMedium,
                                    color = DnDColors.TextPrimary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = character.armor.name,
                                        style = DnDTypography.bodyMedium,
                                        color = DnDColors.TextPrimary
                                    )
                                    Text(
                                        text = "AC ${character.armor.ac} (${character.armor.type})",
                                        style = DnDTypography.bodySmall,
                                        color = DnDColors.AccentBlue
                                    )
                                }
                            }
                        }
                    }

                    if (character.spellsKnown.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "HECHIZOS",
                                    style = DnDTypography.titleMedium,
                                    color = DnDColors.TextPrimary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                if (character.stats.spellSlots.isNotEmpty()) {
                                    Text(
                                        text = "Slots:",
                                        style = DnDTypography.labelMedium,
                                        color = DnDColors.TextSecondary,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                    character.stats.spellSlots.forEach { (level, slot) ->
                                        Text(
                                            text = "Nivel $level: ${slot.current}/${slot.max}",
                                            style = DnDTypography.bodySmall,
                                            color = DnDColors.AccentBlue,
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                character.spellsKnown.forEach { spell ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = spell.name,
                                                style = DnDTypography.bodyMedium,
                                                color = DnDColors.TextPrimary
                                            )
                                            Text(
                                                text = "Nivel ${spell.level} - ${spell.type}",
                                                style = DnDTypography.bodySmall,
                                                color = DnDColors.TextTertiary
                                            )
                                        }
                                        Text(
                                            text = spell.damage,
                                            style = DnDTypography.bodySmall,
                                            color = DnDColors.AccentGold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "EXPERIENCIA",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "${character.experience} XP",
                                style = DnDTypography.bodyLarge,
                                color = DnDColors.AccentGold
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "DINERO",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                CoinDisplay("Oro", character.wallet.gold, DnDColors.AccentGold)
                                CoinDisplay("Plata", character.wallet.silver, DnDColors.TextSecondary)
                                CoinDisplay("Cobre", character.wallet.copper, DnDColors.AccentGoldDark)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttributeBox(name: String, value: Int) {
    val modifier = (value - 10) / 2
    val modifierText = if (modifier >= 0) "+$modifier" else "$modifier"

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(DnDColors.BackgroundTertiary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$value",
                style = DnDTypography.titleLarge,
                color = DnDColors.AccentGold
            )
        }
        Text(
            text = name,
            style = DnDTypography.labelSmall,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = modifierText,
            style = DnDTypography.labelSmall,
            color = DnDColors.TextTertiary
        )
    }
}

@Composable
private fun CoinDisplay(name: String, amount: Int, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$amount", style = DnDTypography.titleMedium, color = color)
        Text(text = name, style = DnDTypography.labelSmall, color = DnDColors.TextSecondary)
    }
}
