# Fase 6: Screens Secundarias

## Objetivo

Implementar las pantallas secundarias del juego: Character Sheet (stats), Inventory (inventario), Companions (compañeros) y Quests (misiones). Estas pantallas permiten al jugador ver información detallada de su personaje y el estado del mundo.

Al finalizar esta fase, la app debe poder:
- Mostrar la ficha completa del personaje (stats, HP, AC, spells, etc.)
- Mostrar el inventario con items, armas, armaduras y consumibles
- Mostrar la lista de companions con sus stats y disposición
- Mostrar las misiones activas y completadas con milestones

## Referencia Python

Estas son **features nuevas** que no existen en el prototipo Python. El prototipo solo muestra información en texto plano en la terminal.

## Archivos a Crear

---

## NAVIGATION

### 1. Actualizar `AppNavigation.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/navigation/AppNavigation.kt`

Agregar rutas para las nuevas pantallas:

```kotlin
// Agregar al objeto Routes
const val CHARACTER_SHEET = "character_sheet/{gameId}"
const val INVENTORY = "inventory/{gameId}"
const val COMPANIONS = "companions/{gameId}"
const val QUESTS = "quests/{gameId}"

fun characterSheet(gameId: String) = "character_sheet/$gameId"
fun inventory(gameId: String) = "inventory/$gameId"
fun companions(gameId: String) = "companions/$gameId"
fun quests(gameId: String) = "quests/$gameId"

// Agregar composables en AppNavigation
composable(
    route = Routes.CHARACTER_SHEET,
    arguments = listOf(navArgument("gameId") { type = NavType.StringType })
) { backStackEntry ->
    val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
    CharacterSheetScreen(
        gameId = gameId,
        onBack = { navController.popBackStack() }
    )
}

composable(
    route = Routes.INVENTORY,
    arguments = listOf(navArgument("gameId") { type = NavType.StringType })
) { backStackEntry ->
    val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
    InventoryScreen(
        gameId = gameId,
        onBack = { navController.popBackStack() }
    )
}

composable(
    route = Routes.COMPANIONS,
    arguments = listOf(navArgument("gameId") { type = NavType.StringType })
) { backStackEntry ->
    val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
    CompanionsScreen(
        gameId = gameId,
        onBack = { navController.popBackStack() }
    )
}

composable(
    route = Routes.QUESTS,
    arguments = listOf(navArgument("gameId") { type = NavType.StringType })
) { backStackEntry ->
    val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
    QuestsScreen(
        gameId = gameId,
        onBack = { navController.popBackStack() }
    )
}
```

---

## CHARACTER SHEET

### 2. `CharacterSheetScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_sheet/CharacterSheetScreen.kt`

```kotlin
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
                    // Header del personaje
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

                    // HP y AC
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
                                Text(
                                    text = "HP",
                                    style = DnDTypography.labelLarge,
                                    color = DnDColors.TextSecondary
                                )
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
                                Text(
                                    text = "AC",
                                    style = DnDTypography.labelLarge,
                                    color = DnDColors.TextSecondary
                                )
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
                                Text(
                                    text = "PROF",
                                    style = DnDTypography.labelLarge,
                                    color = DnDColors.TextSecondary
                                )
                                Text(
                                    text = "+${character.stats.proficiencyBonus}",
                                    style = DnDTypography.displaySmall,
                                    color = DnDColors.TextPrimary
                                )
                            }
                        }
                    }

                    // Atributos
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

                    // Armas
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

                    // Armadura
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

                    // Hechizos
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

                                // Spell slots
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

                    // Experiencia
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

                    // Wallet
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

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$amount",
            style = DnDTypography.titleMedium,
            color = color
        )
        Text(
            text = name,
            style = DnDTypography.labelSmall,
            color = DnDColors.TextSecondary
        )
    }
}
```

### 3. `CharacterSheetViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_sheet/CharacterSheetViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.character_sheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.model.Character
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CharacterSheetUiState(
    val character: Character? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CharacterSheetViewModel @Inject constructor(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterSheetUiState())
    val uiState: StateFlow<CharacterSheetUiState> = _uiState.asStateFlow()

    fun loadCharacter(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val character = gameRepository.getGameCharacter(gameId)
                _uiState.value = CharacterSheetUiState(
                    character = character,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = CharacterSheetUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
```

---

## INVENTORY

### 4. `InventoryScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/inventory/InventoryScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.inventory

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

                // Wallet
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
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$amount",
            style = DnDTypography.titleLarge,
            color = color
        )
        Text(
            text = name,
            style = DnDTypography.labelMedium,
            color = DnDColors.TextSecondary
        )
    }
}
```

### 5. `InventoryViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/inventory/InventoryViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.model.InventoryItem
import com.dndaiengine.domain.model.Wallet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InventoryUiState(
    val items: List<InventoryItem> = emptyList(),
    val wallet: Wallet = Wallet(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    fun loadInventory(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val character = gameRepository.getGameCharacter(gameId)
                _uiState.value = InventoryUiState(
                    items = character?.inventory ?: emptyList(),
                    wallet = character?.wallet ?: Wallet(),
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = InventoryUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
```

---

## COMPANIONS

### 6. `CompanionsScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/companions/CompanionsScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.companions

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
import androidx.compose.foundation.layout.width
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
import com.dndaiengine.domain.model.Npc
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun CompanionsScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: CompanionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadCompanions(gameId)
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
                    title = "Compañeros",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onIconClick = onBack
                )

                Text(
                    text = "${uiState.companions.size}/3 compañeros",
                    style = DnDTypography.bodyLarge,
                    color = DnDColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (uiState.companions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No tienes compañeros",
                                style = DnDTypography.bodyLarge,
                                color = DnDColors.TextSecondary
                            )
                            Text(
                                text = "Recluta NPCs durante tus aventuras",
                                style = DnDTypography.bodySmall,
                                color = DnDColors.TextTertiary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
                    ) {
                        items(uiState.companions) { companion ->
                            CompanionCard(companion = companion)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompanionCard(companion: Npc) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = companion.name,
                        style = DnDTypography.titleLarge,
                        color = DnDColors.AccentGold
                    )
                    Text(
                        text = "${companion.race} - ${companion.job}",
                        style = DnDTypography.bodyMedium,
                        color = DnDColors.AccentBlue,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (companion.appearance.isNotEmpty()) {
                Text(
                    text = companion.appearance,
                    style = DnDTypography.bodySmall,
                    color = DnDColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Disposición
            val playerDisposition = companion.disposition["player"]
            if (playerDisposition != null) {
                Text(
                    text = "DISPOSICIÓN",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DispositionStat("Confianza", playerDisposition.trust)
                    DispositionStat("Miedo", playerDisposition.fear)
                    DispositionStat("Respeto", playerDisposition.respect)
                }
            }

            // Memoria reciente
            if (companion.conversationMemory.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ÚLTIMA INTERACCIÓN",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                val lastMemory = companion.conversationMemory.last()
                Text(
                    text = lastMemory.summary,
                    style = DnDTypography.bodySmall,
                    color = DnDColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun DispositionStat(name: String, value: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$value",
            style = DnDTypography.titleMedium,
            color = when {
                value > 20 -> DnDColors.Success
                value < -20 -> DnDColors.Error
                else -> DnDColors.TextPrimary
            }
        )
        Text(
            text = name,
            style = DnDTypography.labelSmall,
            color = DnDColors.TextSecondary
        )
    }
}
```

### 7. `CompanionsViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/companions/CompanionsViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.companions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.NpcRepository
import com.dndaiengine.domain.model.Npc
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompanionsUiState(
    val companions: List<Npc> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CompanionsViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanionsUiState())
    val uiState: StateFlow<CompanionsUiState> = _uiState.asStateFlow()

    fun loadCompanions(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val worldState = gameRepository.getWorldState(gameId)
                val companionIds = worldState?.companions ?: emptyList()

                val companions = companionIds.mapNotNull { npcId ->
                    npcRepository.getNpc(gameId, npcId)
                }

                _uiState.value = CompanionsUiState(
                    companions = companions,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = CompanionsUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
```

---

## QUESTS

### 8. `QuestsScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/quests/QuestsScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.quests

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.domain.model.Quest
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun QuestsScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: QuestsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadQuests(gameId)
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
                    title = "Misiones",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onIconClick = onBack
                )

                if (uiState.quests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tienes misiones activas",
                            style = DnDTypography.bodyLarge,
                            color = DnDColors.TextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
                    ) {
                        items(uiState.quests) { quest ->
                            QuestCard(quest = quest)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestCard(quest: Quest) {
    val isCompleted = quest.status == "completed"
    val isActive = quest.status == "active"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) DnDColors.BackgroundTertiary else DnDColors.BackgroundSecondary
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quest.title,
                        style = DnDTypography.titleLarge,
                        color = if (isCompleted) DnDColors.TextTertiary else DnDColors.AccentGold
                    )
                    Text(
                        text = quest.type.replace("_", " ").replaceFirstChar { it.uppercase() },
                        style = DnDTypography.bodySmall,
                        color = DnDColors.AccentBlue,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Status badge
                Box(
                    modifier = Modifier
                        .background(
                            when {
                                isCompleted -> DnDColors.Success.copy(alpha = 0.2f)
                                isActive -> DnDColors.AccentGold.copy(alpha = 0.2f)
                                else -> DnDColors.BackgroundTertiary
                            },
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = when {
                            isCompleted -> "Completada"
                            isActive -> "Activa"
                            else -> "Inactiva"
                        },
                        style = DnDTypography.labelMedium,
                        color = when {
                            isCompleted -> DnDColors.Success
                            isActive -> DnDColors.AccentGold
                            else -> DnDColors.TextTertiary
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = quest.description,
                style = DnDTypography.bodyMedium,
                color = if (isCompleted) DnDColors.TextTertiary else DnDColors.TextSecondary
            )

            // Milestones
            if (quest.milestones.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "OBJETIVOS",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                quest.milestones.forEach { milestone ->
                    val isDiscovered = milestone.id in quest.discoveredMilestones
                    val isMilestoneCompleted = milestone.completed

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isMilestoneCompleted)
                                Icons.Default.CheckCircle
                            else
                                Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = when {
                                isMilestoneCompleted -> DnDColors.Success
                                isDiscovered -> DnDColors.AccentGold
                                else -> DnDColors.TextTertiary
                            },
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = milestone.description,
                            style = DnDTypography.bodySmall,
                            color = when {
                                isMilestoneCompleted -> DnDColors.TextTertiary
                                isDiscovered -> DnDColors.TextPrimary
                                else -> DnDColors.TextTertiary
                            }
                        )
                    }
                }
            }

            // Recompensas
            if (quest.rewards.xp > 0 || quest.rewards.gold > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RECOMPENSAS",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (quest.rewards.xp > 0) {
                        Text(
                            text = "${quest.rewards.xp} XP",
                            style = DnDTypography.bodySmall,
                            color = DnDColors.AccentGold
                        )
                    }
                    if (quest.rewards.gold > 0) {
                        Text(
                            text = "${quest.rewards.gold} oro",
                            style = DnDTypography.bodySmall,
                            color = DnDColors.AccentGold
                        )
                    }
                }
            }
        }
    }
}
```

### 9. `QuestsViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/quests/QuestsViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.quests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.model.Quest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestsUiState(
    val quests: List<Quest> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class QuestsViewModel @Inject constructor(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestsUiState())
    val uiState: StateFlow<QuestsUiState> = _uiState.asStateFlow()

    fun loadQuests(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val quests = gameRepository.getAllQuests(gameId)
                // Ordenar: activas primero, luego completadas, luego inactivas
                val sortedQuests = quests.sortedBy { quest ->
                    when (quest.status) {
                        "active" -> 0
                        "completed" -> 1
                        else -> 2
                    }
                }
                _uiState.value = QuestsUiState(
                    quests = sortedQuests,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = QuestsUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
```

---

## INTEGRACIÓN CON GAME SCREEN

### 10. Actualizar `GameScreen.kt`

Agregar botones de acceso rápido a las pantallas secundarias:

```kotlin
// En GameScreen.kt, agregar un Row de botones debajo del ScreenHeader
Row(
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    QuickActionButton(
        text = "Personaje",
        icon = Icons.Default.Person,
        onClick = { /* Navegar a CharacterSheet */ },
        modifier = Modifier.weight(1f)
    )
    QuickActionButton(
        text = "Inventario",
        icon = Icons.Default.Inventory,
        onClick = { /* Navegar a Inventory */ },
        modifier = Modifier.weight(1f)
    )
    QuickActionButton(
        text = "Compañeros",
        icon = Icons.Default.People,
        onClick = { /* Navegar a Companions */ },
        modifier = Modifier.weight(1f)
    )
    QuickActionButton(
        text = "Misiones",
        icon = Icons.Default.Map,
        onClick = { /* Navegar a Quests */ },
        modifier = Modifier.weight(1f)
    )
}

// Componente QuickActionButton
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
        Text(
            text = text,
            style = DnDTypography.labelSmall
        )
    }
}
```

---

## Criterios de Aceptación

- [ ] CharacterSheetScreen muestra stats completos (HP, AC, atributos, armas, armadura, spells)
- [ ] InventoryScreen muestra items con cantidad y wallet
- [ ] CompanionsScreen muestra compañeros con disposición y memoria reciente
- [ ] QuestsScreen muestra misiones con milestones y estado
- [ ] Todas las pantallas tienen botón de atrás funcional
- [ ] Navegación desde GameScreen a las pantallas secundarias
- [ ] Loading indicators mientras se cargan datos
- [ ] Empty states cuando no hay datos
- [ ] La app compila sin errores (`./gradlew build`)

## Notas

1. **Datos en tiempo real**: Los ViewModels cargan datos desde la base de datos. En el futuro se pueden usar Flows para actualización en tiempo real.

2. **Character Sheet**: Muestra todos los stats del personaje de forma visual y organizada.

3. **Inventory**: Items agrupados por tipo (armas, armaduras, consumibles). En el futuro se pueden agregar filtros.

4. **Companions**: Muestra disposición (confianza, miedo, respeto) y última interacción. En el futuro se puede agregar opción de despedir.

5. **Quests**: Muestra misiones activas, completadas e inactivas. Milestones con checkboxes visuales.

6. **Estilo**: Todos los componentes siguen el STYLE_GUIDE.md (colores, tipografía, espaciado).

7. **Navegación**: Las pantallas reciben `gameId` como parámetro para cargar datos específicos de la partida.

8. **Quick Actions**: Botones de acceso rápido en GameScreen para navegar a las pantallas secundarias sin salir del juego.
