# Fase 7: Combat UI

## Objetivo

Implementar la interfaz visual completa para el sistema de combate: pantalla de combate con combatientes, HP bars, botones de acción, selector de hechizos, tracker de iniciativa, y animaciones de dados.

Al finalizar esta fase, la app debe poder:
- Mostrar la pantalla de combate con todos los combatientes
- Visualizar HP bars animadas para cada combatiente
- Mostrar el orden de iniciativa
- Proveer botones de acción (atacar, hechizo, item, huir)
- Permitir selección de objetivos y hechizos
- Integrar con CombatManager del GameEngine
- Mostrar resultados de tiradas de dados con animación

## Referencia Python

| Kotlin | Python | Descripción |
|--------|--------|-------------|
| `CombatScreen.kt` | `../remake/game_loop.py:_handle_initiate_combat()` | UI de combate |
| `CombatViewModel.kt` | `../remake/game_loop.py:_process_combat_turn()` | Estado de combate |
| `ActionButtons.kt` | N/A (nuevo) | Botones de acción |
| `InitiativeTracker.kt` | N/A (nuevo) | Orden de turnos |
| `SpellSelector.kt` | N/A (nuevo) | Selector de hechizos |
| `HpBar.kt` | N/A (nuevo) | Barra de HP |

## Archivos a Crear

---

## COMPONENTES

### 1. `HpBar.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/HpBar.kt`

```kotlin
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
import androidx.compose.foundation.layout.padding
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
fun HpBar(
    currentHp: Int,
    maxHp: Int,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    val hpPercentage = if (maxHp > 0) currentHp.toFloat() / maxHp.toFloat() else 0f
    val animatedPercentage by animateFloatAsState(
        targetValue = hpPercentage,
        animationSpec = tween(durationMillis = 500),
        label = "hp_animation"
    )

    val barColor = when {
        animatedPercentage > 0.5f -> DnDColors.Success
        animatedPercentage > 0.25f -> DnDColors.Warning
        else -> DnDColors.Error
    }

    Column(modifier = modifier) {
        if (showLabel) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HP",
                    style = DnDTypography.labelSmall,
                    color = DnDColors.TextSecondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$currentHp / $maxHp",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(DnDColors.BackgroundTertiary)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedPercentage)
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
    }
}
```

### 2. `ActionButtons.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/combat/components/ActionButtons.kt`

```kotlin
package com.dndaiengine.ui.screens.game.combat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Flee
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

enum class CombatAction {
    ATTACK, SPELL, ITEM, FLEE
}

@Composable
fun ActionButtons(
    onActionSelected: (CombatAction) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionButton(
                text = "Atacar",
                icon = Icons.Default.Shield,
                onClick = { onActionSelected(CombatAction.ATTACK) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            ActionButton(
                text = "Hechizo",
                icon = Icons.Default.Bolt,
                onClick = { onActionSelected(CombatAction.SPELL) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionButton(
                text = "Item",
                icon = Icons.Default.Inventory,
                onClick = { onActionSelected(CombatAction.ITEM) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            ActionButton(
                text = "Huir",
                icon = Icons.Default.Flee,
                onClick = { onActionSelected(CombatAction.FLEE) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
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
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = text,
            style = DnDTypography.labelLarge
        )
    }
}
```

### 3. `InitiativeTracker.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/combat/components/InitiativeTracker.kt`

```kotlin
package com.dndaiengine.ui.screens.game.combat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.Combatant
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun InitiativeTracker(
    combatants: List<Combatant>,
    currentTurnIndex: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "ORDEN DE INICIATIVA",
            style = DnDTypography.labelMedium,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
        ) {
            itemsIndexed(combatants) { index, combatant ->
                InitiativeChip(
                    combatant = combatant,
                    isCurrentTurn = index == currentTurnIndex,
                    position = index + 1
                )
            }
        }
    }
}

@Composable
private fun InitiativeChip(
    combatant: Combatant,
    isCurrentTurn: Boolean,
    position: Int
) {
    val borderColor = when {
        isCurrentTurn -> DnDColors.AccentGold
        combatant.team == "player" -> DnDColors.AccentBlue
        combatant.team == "companion" -> DnDColors.Success
        else -> DnDColors.BorderSubtle
    }

    val backgroundColor = when {
        isCurrentTurn -> DnDColors.AccentGold.copy(alpha = 0.2f)
        combatant.hpCurrent <= 0 -> DnDColors.BackgroundTertiary.copy(alpha = 0.5f)
        else -> DnDColors.BackgroundSecondary
    }

    Row(
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(2.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$position",
                style = DnDTypography.labelSmall,
                color = if (isCurrentTurn) DnDColors.TextOnGold else DnDColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = combatant.name,
                style = DnDTypography.labelMedium,
                color = if (combatant.hpCurrent <= 0) DnDColors.TextTertiary else DnDColors.TextPrimary
            )
            Text(
                text = "${combatant.hpCurrent}/${combatant.hpMax}",
                style = DnDTypography.labelSmall,
                color = when {
                    combatant.hpCurrent <= 0 -> DnDColors.Error
                    combatant.hpCurrent.toFloat() / combatant.hpMax > 0.5f -> DnDColors.Success
                    else -> DnDColors.Warning
                }
            )
        }
    }
}
```

### 4. `SpellSelector.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/combat/components/SpellSelector.kt`

```kotlin
package com.dndaiengine.ui.screens.game.combat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.Spell
import com.dndaiengine.domain.model.SpellSlot
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun SpellSelector(
    spells: List<Spell>,
    spellSlots: Map<String, SpellSlot>,
    onSpellSelected: (Spell) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "SELECCIONA UN HECHIZO",
            style = DnDTypography.titleMedium,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Spell slots
        if (spellSlots.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                spellSlots.forEach { (level, slot) ->
                    SpellSlotBadge(
                        level = level.toInt(),
                        current = slot.current,
                        max = slot.max
                    )
                }
            }
        }

        // Spells list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(spells) { spell ->
                val canCast = spell.level == 0 || (spellSlots[spell.level.toString()]?.current ?: 0) > 0

                SpellCard(
                    spell = spell,
                    canCast = canCast,
                    onClick = { if (canCast) onSpellSelected(spell) }
                )
            }
        }
    }
}

@Composable
private fun SpellSlotBadge(
    level: Int,
    current: Int,
    max: Int
) {
    val color = if (current > 0) DnDColors.AccentBlue else DnDColors.TextTertiary

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .border(1.dp, color, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Nv $level",
                style = DnDTypography.labelSmall,
                color = color
            )
            Text(
                text = "$current/$max",
                style = DnDTypography.labelMedium,
                color = color
            )
        }
    }
}

@Composable
private fun SpellCard(
    spell: Spell,
    canCast: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = canCast, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (canCast) DnDColors.BackgroundSecondary else DnDColors.BackgroundTertiary
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spell.name,
                    style = DnDTypography.titleSmall,
                    color = if (canCast) DnDColors.TextPrimary else DnDColors.TextTertiary
                )
                Text(
                    text = "Nivel ${spell.level} • ${spell.type}",
                    style = DnDTypography.bodySmall,
                    color = if (canCast) DnDColors.TextSecondary else DnDColors.TextTertiary
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = spell.damage,
                    style = DnDTypography.labelMedium,
                    color = if (canCast) DnDColors.AccentGold else DnDColors.TextTertiary
                )
                Text(
                    text = spell.range,
                    style = DnDTypography.labelSmall,
                    color = if (canCast) DnDColors.TextSecondary else DnDColors.TextTertiary
                )
            }
        }
    }
}
```

### 5. `TargetSelector.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/combat/components/TargetSelector.kt`

```kotlin
package com.dndaiengine.ui.screens.game.combat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.Combatant
import com.dndaiengine.ui.components.HpBar
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun TargetSelector(
    targets: List<Combatant>,
    onTargetSelected: (Combatant) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "SELECCIONA UN OBJETIVO",
            style = DnDTypography.titleMedium,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(targets) { target ->
                TargetCard(
                    combatant = target,
                    onClick = { onTargetSelected(target) }
                )
            }
        }
    }
}

@Composable
private fun TargetCard(
    combatant: Combatant,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar placeholder
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(DnDColors.BackgroundTertiary, CircleShape)
                    .border(2.dp, DnDColors.AccentBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = combatant.name.take(2).uppercase(),
                    style = DnDTypography.titleMedium,
                    color = DnDColors.AccentBlue
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = combatant.name,
                        style = DnDTypography.titleSmall,
                        color = DnDColors.TextPrimary
                    )
                    Text(
                        text = "AC ${combatant.ac}",
                        style = DnDTypography.labelMedium,
                        color = DnDColors.AccentBlue
                    )
                }

                Spacer(modifier = Modifier.size(4.dp))

                HpBar(
                    currentHp = combatant.hpCurrent,
                    maxHp = combatant.hpMax,
                    showLabel = false
                )
            }
        }
    }
}
```

---

## VIEWMODEL

### 6. `CombatViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/combat/CombatViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.game.combat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.domain.engine.GameEngine
import com.dndaiengine.domain.model.CombatState
import com.dndaiengine.domain.model.Combatant
import com.dndaiengine.domain.model.Spell
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CombatUiState(
    val combatState: CombatState = CombatState(),
    val currentTurnIndex: Int = 0,
    val playerCombatant: Combatant? = null,
    val enemies: List<Combatant> = emptyList(),
    val companions: List<Combatant> = emptyList(),
    val isLoading: Boolean = false,
    val narrativeText: String = "",
    val showTargetSelector: Boolean = false,
    val showSpellSelector: Boolean = false,
    val pendingAction: CombatActionType? = null,
    val error: String? = null
)

enum class CombatActionType {
    ATTACK, SPELL, ITEM, FLEE
}

@HiltViewModel
class CombatViewModel @Inject constructor(
    private val gameEngine: GameEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(CombatUiState())
    val uiState: StateFlow<CombatUiState> = _uiState.asStateFlow()

    fun initCombat(combatState: CombatState) {
        val player = combatState.combatants["player"]
        val enemies = combatState.combatants.values
            .filter { it.team == "enemy" && it.hpCurrent > 0 }
        val companions = combatState.combatants.values
            .filter { it.team == "companion" && it.hpCurrent > 0 }

        val currentTurnIndex = combatState.initiativeOrder.indexOf("player").coerceAtLeast(0)

        _uiState.value = CombatUiState(
            combatState = combatState,
            currentTurnIndex = currentTurnIndex,
            playerCombatant = player,
            enemies = enemies,
            companions = companions
        )
    }

    fun onAttackClicked() {
        _uiState.value = _uiState.value.copy(
            showTargetSelector = true,
            pendingAction = CombatActionType.ATTACK
        )
    }

    fun onSpellClicked() {
        _uiState.value = _uiState.value.copy(
            showSpellSelector = true,
            pendingAction = CombatActionType.SPELL
        )
    }

    fun onItemClicked() {
        // TODO: Implementar selector de items
        executeCombatAction("uso un item")
    }

    fun onFleeClicked() {
        executeCombatAction("huyo del combate")
    }

    fun onTargetSelected(target: Combatant) {
        val action = _uiState.value.pendingAction
        _uiState.value = _uiState.value.copy(showTargetSelector = false)

        when (action) {
            CombatActionType.ATTACK -> {
                executeCombatAction("ataco a ${target.name}")
            }
            else -> {}
        }
    }

    fun onSpellSelected(spell: Spell) {
        _uiState.value = _uiState.value.copy(
            showSpellSelector = false,
            showTargetSelector = true,
            pendingAction = CombatActionType.SPELL
        )
        // Guardar el hechizo seleccionado para usarlo después de seleccionar objetivo
    }

    fun dismissSelectors() {
        _uiState.value = _uiState.value.copy(
            showTargetSelector = false,
            showSpellSelector = false,
            pendingAction = null
        )
    }

    private fun executeCombatAction(playerInput: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = gameEngine.processCombatTurn(playerInput)

                // Actualizar estado de combate desde GameEngine
                val newCombatState = gameEngine.getCombatState()
                val player = newCombatState.combatants["player"]
                val enemies = newCombatState.combatants.values
                    .filter { it.team == "enemy" && it.hpCurrent > 0 }
                val companions = newCombatState.combatants.values
                    .filter { it.team == "companion" && it.hpCurrent > 0 }

                _uiState.value = CombatUiState(
                    combatState = newCombatState,
                    currentTurnIndex = newCombatState.initiativeOrder.indexOf("player").coerceAtLeast(0),
                    playerCombatant = player,
                    enemies = enemies,
                    companions = companions,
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

### 7. `CombatScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/combat/CombatScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.game.combat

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.dndaiengine.domain.model.CombatState
import com.dndaiengine.domain.model.Combatant
import com.dndaiengine.ui.components.HpBar
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.screens.game.combat.components.ActionButtons
import com.dndaiengine.ui.screens.game.combat.components.CombatAction
import com.dndaiengine.ui.screens.game.combat.components.InitiativeTracker
import com.dndaiengine.ui.screens.game.combat.components.SpellSelector
import com.dndaiengine.ui.screens.game.combat.components.TargetSelector
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun CombatScreen(
    combatState: CombatState,
    viewModel: CombatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(combatState) {
        viewModel.initCombat(combatState)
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
                // Header
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "COMBATE",
                            style = DnDTypography.headlineMedium,
                            color = DnDColors.Error
                        )
                        Text(
                            text = "Ronda ${uiState.combatState.round}",
                            style = DnDTypography.bodyMedium,
                            color = DnDColors.TextSecondary
                        )
                    }
                }

                // Initiative tracker
                InitiativeTracker(
                    combatants = uiState.combatState.initiativeOrder.mapNotNull { id ->
                        uiState.combatState.combatants[id]
                    },
                    currentTurnIndex = uiState.currentTurnIndex
                )

                // Combatants
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Player
                    uiState.playerCombatant?.let { player ->
                        CombatantCard(
                            combatant = player,
                            isPlayer = true
                        )
                    }

                    // Companions
                    if (uiState.companions.isNotEmpty()) {
                        Text(
                            text = "COMPAÑEROS",
                            style = DnDTypography.titleSmall,
                            color = DnDColors.Success,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        uiState.companions.forEach { companion ->
                            CombatantCard(combatant = companion)
                        }
                    }

                    // Enemies
                    if (uiState.enemies.isNotEmpty()) {
                        Text(
                            text = "ENEMIGOS",
                            style = DnDTypography.titleSmall,
                            color = DnDColors.Error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        uiState.enemies.forEach { enemy ->
                            CombatantCard(combatant = enemy)
                        }
                    }

                    // Narrative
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

                // Action buttons
                ActionButtons(
                    onActionSelected = { action ->
                        when (action) {
                            CombatAction.ATTACK -> viewModel.onAttackClicked()
                            CombatAction.SPELL -> viewModel.onSpellClicked()
                            CombatAction.ITEM -> viewModel.onItemClicked()
                            CombatAction.FLEE -> viewModel.onFleeClicked()
                        }
                    },
                    enabled = !uiState.isLoading
                )
            }
        }

        // Target selector overlay
        if (uiState.showTargetSelector) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DnDColors.BackgroundPrimary.copy(alpha = 0.9f))
                    .padding(16.dp)
            ) {
                TargetSelector(
                    targets = uiState.enemies,
                    onTargetSelected = viewModel::onTargetSelected
                )
            }
        }

        // Spell selector overlay
        if (uiState.showSpellSelector) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DnDColors.BackgroundPrimary.copy(alpha = 0.9f))
                    .padding(16.dp)
            ) {
                SpellSelector(
                    spells = uiState.playerCombatant?.spellsKnown ?: emptyList(),
                    spellSlots = uiState.playerCombatant?.spellSlots ?: emptyMap(),
                    onSpellSelected = viewModel::onSpellSelected
                )
            }
        }
    }
}

@Composable
private fun CombatantCard(
    combatant: Combatant,
    isPlayer: Boolean = false
) {
    val borderColor = when {
        isPlayer -> DnDColors.AccentGold
        combatant.team == "companion" -> DnDColors.Success
        else -> DnDColors.Error
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(DnDColors.BackgroundTertiary, CircleShape)
                    .padding(2.dp)
                    .background(borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = combatant.name.take(2).uppercase(),
                    style = DnDTypography.titleMedium,
                    color = DnDColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = combatant.name,
                        style = DnDTypography.titleMedium,
                        color = DnDColors.TextPrimary
                    )
                    Text(
                        text = "AC ${combatant.ac}",
                        style = DnDTypography.labelLarge,
                        color = DnDColors.AccentBlue
                    )
                }

                Spacer(modifier = Modifier.size(4.dp))

                HpBar(
                    currentHp = combatant.hpCurrent,
                    maxHp = combatant.hpMax
                )

                if (combatant.status.isNotEmpty()) {
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = combatant.status.joinToString(", "),
                        style = DnDTypography.labelSmall,
                        color = DnDColors.Warning
                    )
                }
            }
        }
    }
}
```

---

## INTEGRACIÓN CON GAME SCREEN

### 8. Actualizar `GameScreen.kt`

Cuando el GameEngine está en modo COMBAT, mostrar CombatScreen:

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
    val combatState by viewModel.combatState.collectAsState()

    when (gameMode) {
        GameModeUI.COMBAT -> {
            if (combatState != null) {
                CombatScreen(combatState = combatState!!)
            }
        }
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

### 9. Actualizar `GameViewModel.kt`

Agregar StateFlow para combatState:

```kotlin
// En GameViewModel.kt
private val _combatState = MutableStateFlow<CombatState?>(null)
val combatState: StateFlow<CombatState?> = _combatState.asStateFlow()

// En processTurn, actualizar combatState cuando cambia el modo
fun processTurn(input: String) {
    viewModelScope.launch {
        // ... código existente ...
        
        if (gameEngine.getGameMode() == GameMode.COMBAT) {
            _combatState.value = gameEngine.getCombatState()
        }
    }
}
```

---

## Criterios de Aceptación

- [ ] CombatScreen muestra todos los combatientes (player, companions, enemies)
- [ ] HP bars animadas con colores dinámicos (verde/amarillo/rojo)
- [ ] InitiativeTracker muestra el orden de turnos con indicador visual
- [ ] ActionButtons (Atacar, Hechizo, Item, Huir) funcionales
- [ ] TargetSelector overlay para seleccionar objetivo de ataque
- [ ] SpellSelector overlay con slots disponibles y lista de hechizos
- [ ] CombatantCard muestra nombre, AC, HP y estados
- [ ] Integración con CombatManager del GameEngine
- [ ] Narrativa se muestra después de cada acción
- [ ] Loading indicator mientras se procesan acciones
- [ ] La app compila sin errores (`./gradlew build`)

## Notas

1. **Modo COMBAT**: GameScreen detecta cuando el GameEngine está en modo COMBAT y muestra CombatScreen automáticamente.

2. **Overlays**: TargetSelector y SpellSelector se muestran como overlays sobre CombatScreen con fondo semi-transparente.

3. **HP Bars**: Usan AnimatedHpBar de la Fase 9 para animaciones suaves. Colores dinámicos según porcentaje de HP.

4. **Initiative**: El tracker muestra avatares con iniciales, nombre y HP. El turno actual se resalta en dorado.

5. **Acciones**: 
   - Atacar: abre TargetSelector para elegir enemigo
   - Hechizo: abre SpellSelector, luego TargetSelector si el hechizo lo requiere
   - Item: TODO (Fase 9)
   - Huir: ejecuta acción directamente

6. **Estados**: Los combatientes muestran estados activos (poisoned, stunned, etc.) en amarillo.

7. **Estilo**: Todos los componentes siguen el STYLE_GUIDE.md (colores, tipografía, espaciado).

8. **Persistencia**: El estado de combate se guarda en game_world_state.flags.combat y se restaura al reanudar.

9. **Fin de combate**: Cuando CombatManager detecta el fin del combate, GameEngine cambia a modo NORMAL y GameScreen vuelve al chat.

10. **Escalabilidad**: El sistema soporta múltiples companions y enemigos simultáneos.
