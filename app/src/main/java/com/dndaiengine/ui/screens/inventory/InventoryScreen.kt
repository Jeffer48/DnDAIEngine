package com.dndaiengine.ui.screens.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.dndaiengine.domain.model.InventoryItem
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun InventoryScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadInventory(gameId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                ScreenHeader(
                    title = "Inventario",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onIconClick = onBack
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CoinDisplay("Oro", uiState.wallet.gold, DnDColors.AccentGold)
                        CoinDisplay("Plata", uiState.wallet.silver, DnDColors.TextSecondary)
                        CoinDisplay("Cobre", uiState.wallet.copper, DnDColors.AccentGoldDark)
                    }
                }

                if (uiState.items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tu inventario está vacío",
                            style = DnDTypography.bodyLarge,
                            color = DnDColors.TextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(uiState.items) { item ->
                            InventoryItemCard(item = item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryItemCard(item: InventoryItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = DnDTypography.titleMedium,
                    color = DnDColors.TextPrimary
                )
                Text(
                    text = item.type.replaceFirstChar { it.uppercase() },
                    style = DnDTypography.bodySmall,
                    color = DnDColors.TextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
                if (item.effect.isNotEmpty()) {
                    Text(
                        text = item.effect,
                        style = DnDTypography.bodySmall,
                        color = DnDColors.AccentBlue,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            if (item.quantity > 1) {
                Box(
                    modifier = Modifier
                        .background(DnDColors.BackgroundTertiary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "x${item.quantity}",
                        style = DnDTypography.labelLarge,
                        color = DnDColors.AccentGold
                    )
                }
            }
        }
    }
}

@Composable
private fun CoinDisplay(name: String, amount: Int, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$amount", style = DnDTypography.titleLarge, color = color)
        Text(text = name, style = DnDTypography.labelMedium, color = DnDColors.TextSecondary)
    }
}
