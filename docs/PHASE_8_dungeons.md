# Fase 8: Mazmorras

## Objetivo

Implementar la interfaz visual para mazmorras procedurales: mini-mapa con salas exploradas, botones de dirección para navegar, y visualización del estado de la mazmorra (salas descubiertas, enemigos derrotados, tesoros saqueados).

Al finalizar esta fase, la app debe poder:
- Mostrar un mini-mapa de la mazmorra con salas exploradas
- Navegar entre salas usando botones de dirección (N/S/E/O)
- Mostrar información de la sala actual (enemigos, tesoros, features)
- Integrar con DungeonManager del GameEngine
- Actualizar el mapa en tiempo real al explorar nuevas salas

## Referencia Python

| Kotlin | Python | Descripción |
|--------|--------|-------------|
| `DungeonScreen.kt` | `../remake/game_loop.py:_handle_generate_dungeon()` | UI de mazmorra |
| `DungeonViewModel.kt` | `../remake/game_loop.py` clase `GameLoop` | Estado de mazmorra |
| `DungeonMap.kt` | N/A (nuevo) | Componente de mapa |

## Archivos a Crear

---

## MODELS

### 1. `DungeonState.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/DungeonState.kt`

```kotlin
package com.dndaiengine.domain.model

data class DungeonState(
    val dungeonId: String = "",
    val dungeonName: String = "",
    val currentRoomId: String = "",
    val currentRoomNumber: Int = 1,
    val maxRooms: Int = 15,
    val rooms: Map<String, DungeonRoom> = emptyMap(),
    val exploredRooms: Set<String> = emptySet(),
    val defeatedRooms: Set<String> = emptySet(),
    val lootedRooms: Set<String> = emptySet()
)

data class DungeonRoomInfo(
    val id: String,
    val name: String,
    val description: String,
    val roomNumber: Int,
    val exits: Map<String, String?>,
    val hasEncounter: Boolean,
    val hasTreasure: Boolean,
    val isDefeated: Boolean,
    val isLooted: Boolean,
    val position: RoomPosition
)

data class RoomPosition(
    val x: Int,
    val y: Int
)
```

---

## VIEWMODEL

### 2. `DungeonViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/dungeon/DungeonViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.game.dungeon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.engine.GameEngine
import com.dndaiengine.domain.model.DungeonRoom
import com.dndaiengine.domain.model.DungeonState
import com.dndaiengine.domain.model.RoomPosition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DungeonUiState(
    val dungeonState: DungeonState = DungeonState(),
    val currentRoomDescription: String = "",
    val currentRoomFeatures: List<String> = emptyList(),
    val currentRoomEncounter: String? = null,
    val currentRoomTreasure: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val narrativeText: String = ""
)

@HiltViewModel
class DungeonViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DungeonUiState())
    val uiState: StateFlow<DungeonUiState> = _uiState.asStateFlow()

    fun loadDungeon(gameId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val worldState = gameRepository.getWorldState(gameId)
                val currentLocationId = worldState?.currentLocation ?: ""

                val location = gameRepository.getLocation(gameId, currentLocationId)
                val room = location as? DungeonRoom

                if (room != null) {
                    val dungeonState = DungeonState(
                        dungeonId = room.dungeonId,
                        dungeonName = room.dungeonName,
                        currentRoomId = currentLocationId,
                        currentRoomNumber = room.roomNumber,
                        maxRooms = 15,
                        rooms = mapOf(currentLocationId to room),
                        exploredRooms = setOf(currentLocationId),
                        defeatedRooms = if (room.defeated) setOf(currentLocationId) else emptySet(),
                        lootedRooms = if (room.looted) setOf(currentLocationId) else emptySet()
                    )

                    _uiState.value = DungeonUiState(
                        dungeonState = dungeonState,
                        currentRoomDescription = room.description,
                        currentRoomFeatures = room.features,
                        currentRoomEncounter = room.encounter?.let { "${it.type} x${it.count}" },
                        currentRoomTreasure = room.treasure?.let { "Tesoro disponible" },
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun move(direction: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = gameEngine.processTurn("Me muevo al $direction")

                val worldState = gameRepository.getWorldState(gameEngine.getGameId())
                val currentLocationId = worldState?.currentLocation ?: ""
                val location = gameRepository.getLocation(gameEngine.getGameId(), currentLocationId)
                val room = location as? DungeonRoom

                if (room != null) {
                    val currentState = _uiState.value.dungeonState
                    val newRooms = currentState.rooms + (currentLocationId to room)
                    val newExplored = currentState.exploredRooms + currentLocationId
                    val newDefeated = if (room.defeated) currentState.defeatedRooms + currentLocationId else currentState.defeatedRooms
                    val newLooted = if (room.looted) currentState.lootedRooms + currentLocationId else currentState.lootedRooms

                    val updatedState = currentState.copy(
                        currentRoomId = currentLocationId,
                        currentRoomNumber = room.roomNumber,
                        rooms = newRooms,
                        exploredRooms = newExplored,
                        defeatedRooms = newDefeated,
                        lootedRooms = newLooted
                    )

                    _uiState.value = DungeonUiState(
                        dungeonState = updatedState,
                        currentRoomDescription = room.description,
                        currentRoomFeatures = room.features,
                        currentRoomEncounter = room.encounter?.let { "${it.type} x${it.count}" },
                        currentRoomTreasure = room.treasure?.let { "Tesoro disponible" },
                        isLoading = false,
                        narrativeText = response
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        narrativeText = response
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun leaveDungeon() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = gameEngine.processTurn("Salgo de la mazmorra")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    narrativeText = response
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
```

---

## SCREEN

### 3. `DungeonScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/dungeon/DungeonScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.game.dungeon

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun DungeonScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: DungeonViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadDungeon(gameId)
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
                    title = uiState.dungeonState.dungeonName.ifEmpty { "Mazmorra" },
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
                    // Info de la mazmorra
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Sala ${uiState.dungeonState.currentRoomNumber} de ${uiState.dungeonState.maxRooms}",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.AccentGold
                            )
                            Text(
                                text = "Salas exploradas: ${uiState.dungeonState.exploredRooms.size}",
                                style = DnDTypography.bodySmall,
                                color = DnDColors.TextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    // Mini-mapa
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "MAPA",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            DungeonMap(
                                dungeonState = uiState.dungeonState,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Descripción de la sala actual
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "SALA ACTUAL",
                                style = DnDTypography.titleMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Text(
                                text = uiState.currentRoomDescription,
                                style = DnDTypography.bodyMedium,
                                color = DnDColors.TextSecondary
                            )

                            if (uiState.currentRoomFeatures.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "CARACTERÍSTICAS",
                                    style = DnDTypography.labelMedium,
                                    color = DnDColors.TextPrimary,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                uiState.currentRoomFeatures.forEach { feature ->
                                    Text(
                                        text = "• $feature",
                                        style = DnDTypography.bodySmall,
                                        color = DnDColors.AccentBlue,
                                        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                                    )
                                }
                            }

                            if (uiState.currentRoomEncounter != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "ENEMIGOS",
                                    style = DnDTypography.labelMedium,
                                    color = DnDColors.Error,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Text(
                                    text = uiState.currentRoomEncounter,
                                    style = DnDTypography.bodySmall,
                                    color = DnDColors.TextSecondary
                                )
                            }

                            if (uiState.currentRoomTreasure != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "TESORO",
                                    style = DnDTypography.labelMedium,
                                    color = DnDColors.AccentGold,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Text(
                                    text = uiState.currentRoomTreasure,
                                    style = DnDTypography.bodySmall,
                                    color = DnDColors.TextSecondary
                                )
                            }
                        }
                    }

                    // Narrativa
                    if (uiState.narrativeText.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundTertiary)
                        ) {
                            Text(
                                text = uiState.narrativeText,
                                style = DnDTypography.bodyMedium,
                                color = DnDColors.TextPrimary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                // Controles de dirección
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "MOVIMIENTO",
                            style = DnDTypography.titleMedium,
                            color = DnDColors.TextPrimary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        DirectionButtons(
                            onMove = viewModel::move,
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SecondaryButton(
                            text = "Salir de la Mazmorra",
                            onClick = viewModel::leaveDungeon,
                            enabled = !uiState.isLoading,
                            modifier = Modifier.fillMaxWidth(0.6f)
                        )
                    }
                }
            }
        }
    }
}
```

---

## COMPONENTS

### 4. `DungeonMap.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/dungeon/components/DungeonMap.kt`

```kotlin
package com.dndaiengine.ui.screens.game.dungeon.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.DungeonState
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun DungeonMap(
    dungeonState: DungeonState,
    modifier: Modifier = Modifier
) {
    val rooms = dungeonState.rooms.values.toList()
    val currentRoomId = dungeonState.currentRoomId

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rooms.take(5).forEachIndexed { index, room ->
            val isCurrent = room.let { "${dungeonState.dungeonId}_room_${it.roomNumber.toString().padStart(2, '0')}" } == currentRoomId
            val isExplored = dungeonState.exploredRooms.contains("${dungeonState.dungeonId}_room_${room.roomNumber.toString().padStart(2, '0')}")
            val isDefeated = dungeonState.defeatedRooms.contains("${dungeonState.dungeonId}_room_${room.roomNumber.toString().padStart(2, '0')}")

            RoomNode(
                roomNumber = room.roomNumber,
                isCurrent = isCurrent,
                isExplored = isExplored,
                isDefeated = isDefeated,
                hasEncounter = room.encounter != null,
                hasTreasure = room.treasure != null
            )

            if (index < rooms.size - 1 && index < 4) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(DnDColors.BorderSubtle)
                )
            }
        }

        if (rooms.size > 5) {
            Text(
                text = "... y ${rooms.size - 5} salas más",
                style = DnDTypography.bodySmall,
                color = DnDColors.TextTertiary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun RoomNode(
    roomNumber: Int,
    isCurrent: Boolean,
    isExplored: Boolean,
    isDefeated: Boolean,
    hasEncounter: Boolean,
    hasTreasure: Boolean
) {
    val backgroundColor = when {
        isCurrent -> DnDColors.AccentGold
        isDefeated -> DnDColors.Success.copy(alpha = 0.3f)
        isExplored -> DnDColors.BackgroundTertiary
        else -> DnDColors.BackgroundSecondary
    }

    val borderColor = when {
        isCurrent -> DnDColors.AccentGold
        isExplored -> DnDColors.AccentBlue
        else -> DnDColors.BorderSubtle
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(2.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        if (isCurrent) DnDColors.TextOnGold else DnDColors.BackgroundPrimary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$roomNumber",
                    style = DnDTypography.labelLarge,
                    color = if (isCurrent) DnDColors.AccentGold else DnDColors.TextPrimary
                )
            }

            Text(
                text = "Sala $roomNumber",
                style = DnDTypography.bodyMedium,
                color = if (isCurrent) DnDColors.TextOnGold else DnDColors.TextPrimary
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isDefeated) {
                StatusBadge("✓", DnDColors.Success)
            }
            if (hasEncounter && !isDefeated) {
                StatusBadge("⚔", DnDColors.Error)
            }
            if (hasTreasure) {
                StatusBadge("$", DnDColors.AccentGold)
            }
        }
    }
}

@Composable
private fun StatusBadge(symbol: String, color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(color.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            style = DnDTypography.labelSmall,
            color = color
        )
    }
}
```

### 5. `DirectionButtons.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/dungeon/components/DirectionButtons.kt`

```kotlin
package com.dndaiengine.ui.screens.game.dungeon.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowLeft
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun DirectionButtons(
    onMove: (String) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Norte
        DirectionButton(
            text = "Norte",
            icon = Icons.Default.ArrowUpward,
            onClick = { onMove("norte") },
            enabled = enabled
        )

        // Este y Oeste
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DirectionButton(
                text = "Oeste",
                icon = Icons.Default.ArrowLeft,
                onClick = { onMove("oeste") },
                enabled = enabled
            )

            DirectionButton(
                text = "Este",
                icon = Icons.Default.ArrowRight,
                onClick = { onMove("este") },
                enabled = enabled
            )
        }

        // Sur
        DirectionButton(
            text = "Sur",
            icon = Icons.Default.ArrowDownward,
            onClick = { onMove("sur") },
            enabled = enabled
        )
    }
}

@Composable
private fun DirectionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    enabled: Boolean
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .width(100.dp)
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DnDColors.AccentBlue,
            contentColor = DnDColors.TextPrimary,
            disabledContainerColor = DnDColors.BackgroundTertiary,
            disabledContentColor = DnDColors.TextTertiary
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = DnDTypography.labelLarge
        )
    }
}
```

---

## INTEGRACIÓN CON GAME SCREEN

### 6. Actualizar `GameScreen.kt`

Cuando el GameEngine está en modo DUNGEON, mostrar DungeonScreen en lugar del chat normal:

```kotlin
// En GameScreen.kt, agregar lógica condicional
@Composable
fun GameScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val gameMode by viewModel.gameMode.collectAsState()

    when (gameMode) {
        GameModeUI.DUNGEON -> {
            DungeonScreen(
                gameId = gameId,
                onBack = onBack
            )
        }
        else -> {
            // Chat normal (código existente)
            NormalGameScreen(uiState, viewModel, onBack)
        }
    }
}
```

---

## Criterios de Aceptación

- [ ] DungeonScreen muestra el nombre de la mazmorra y progreso
- [ ] Mini-mapa muestra salas exploradas con indicadores visuales
- [ ] Sala actual se resalta en dorado
- [ ] Salas derrotadas se marcan en verde
- [ ] Indicadores de enemigos (⚔) y tesoros ($) en cada sala
- [ ] Botones de dirección (N/S/E/O) permiten navegar
- [ ] Descripción de la sala actual con features, enemigos y tesoros
- [ ] Botón "Salir de la Mazmorra" funcional
- [ ] Integración con GameEngine para procesar movimientos
- [ ] Narrativa se muestra después de cada movimiento
- [ ] La app compila sin errores (`./gradlew build`)

## Notas

1. **Mini-mapa simplificado**: El mapa muestra las últimas 5 salas exploradas en una lista vertical. En el futuro se puede implementar un grid 2D con posiciones (x, y).

2. **Estado de salas**: Cada sala tiene indicadores visuales:
   - Dorado: sala actual
   - Verde: sala derrotada (enemigos eliminados)
   - Azul: sala explorada
   - Gris: sala no explorada
   - ⚔: enemigos presentes
   - $: tesoro disponible
   - ✓: sala completada

3. **Movimiento**: Los botones de dirección envían comandos al GameEngine: "Me muevo al norte", "Me muevo al sur", etc.

4. **Integración**: DungeonScreen usa DungeonViewModel que se comunica con GameEngine.dungeonManager.

5. **Salida**: El botón "Salir de la Mazmorra" envía el comando "Salgo de la mazmorra" al GameEngine.

6. **Narrativa**: Después de cada movimiento, se muestra la narrativa del Bard describiendo la nueva sala.

7. **Estilo**: Todos los componentes siguen el STYLE_GUIDE.md (colores, tipografía, espaciado).

8. **Modo DUNGEON**: GameScreen detecta cuando el GameEngine está en modo DUNGEON y muestra DungeonScreen automáticamente.

9. **Persistencia**: El estado de la mazmorra se guarda en la base de datos (game_locations) y se carga al reanudar la partida.

10. **Escalabilidad**: El sistema soporta mazmorras de hasta 15 salas (configurable en Config.MAX_DUNGEON_ROOMS).
