# Fase 5: Character Creator

## Objetivo

Implementar un wizard interactivo para crear personajes paso a paso. El jugador podrá seleccionar raza, clase, asignar stats, elegir background y nombre, y revisar su personaje antes de comenzar.

Al finalizar esta fase, la app debe poder:
- Mostrar un wizard de 5 pasos con navegación adelante/atrás
- Cargar datos de razas y clases desde la base de datos
- Permitir asignación de stats (point buy o roll)
- Crear un nuevo personaje en la base de datos
- Navegar de vuelta al HomeScreen o iniciar una nueva partida

## Referencia Python

Esta es una **feature nueva** que no existe en el prototipo Python. El prototipo usa un personaje hardcodeado en `seed.py`.

## Archivos a Crear

---

## NAVIGATION

### 1. Actualizar `AppNavigation.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/navigation/AppNavigation.kt`

Agregar ruta para Character Creator:

```kotlin
// Agregar al objeto Routes
const val CHARACTER_CREATOR = "character_creator"

// Agregar composable en AppNavigation
composable(Routes.CHARACTER_CREATOR) {
    CharacterCreationScreen(
        onComplete = { characterId ->
            // TODO: Navegar a selección de campaña y crear partida
            navController.popBackStack()
        },
        onCancel = {
            navController.popBackStack()
        }
    )
}

// Actualizar HomeScreen para navegar al creator
HomeScreen(
    onNewGame = {
        navController.navigate(Routes.CHARACTER_CREATOR)
    },
    // ... resto igual
)
```

---

## VIEWMODEL

### 2. `CharacterCreationViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_creation/CharacterCreationViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.character_creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.CharacterRepository
import com.dndaiengine.data.repository.GameDataRepository
import com.dndaiengine.domain.model.Character
import com.dndaiengine.domain.model.CharacterStats
import com.dndaiengine.domain.model.Attributes
import com.dndaiengine.domain.model.HpStats
import com.dndaiengine.domain.model.Weapon
import com.dndaiengine.domain.model.Armor
import com.dndaiengine.domain.model.Spell
import com.dndaiengine.domain.model.Wallet
import com.dndaiengine.domain.util.DiceEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CharacterCreationState(
    val currentStep: Int = 0,
    val selectedRace: String = "",
    val selectedClass: String = "",
    val selectedBackground: String = "",
    val characterName: String = "",
    val attributes: Attributes = Attributes(),
    val rolledStats: List<Int> = emptyList(),
    val availableRaces: List<RaceInfo> = emptyList(),
    val availableClasses: List<ClassInfo> = emptyList(),
    val availableBackgrounds: List<String> = listOf(
        "Acólito", "Artesano", "Charlatán", "Criminal", "Ermitaño",
        "Héroe del Pueblo", "Marinero", "Noble", "Sabio", "Soldado"
    ),
    val isLoading: Boolean = false,
    val error: String? = null,
    val creationComplete: Boolean = false,
    val createdCharacterId: String? = null
)

data class RaceInfo(
    val id: String,
    val name: String,
    val description: String,
    val traits: List<String>,
    val abilityBonus: Map<String, Int>
)

data class ClassInfo(
    val id: String,
    val name: String,
    val description: String,
    val hitDice: String,
    val primaryAbility: String,
    val savingThrows: List<String>,
    val proficiencies: Map<String, List<String>>
)

@HiltViewModel
class CharacterCreationViewModel @Inject constructor(
    private val characterRepository: CharacterRepository,
    private val gameDataRepository: GameDataRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterCreationState())
    val state: StateFlow<CharacterCreationState> = _state.asStateFlow()

    init {
        loadRacesAndClasses()
    }

    private fun loadRacesAndClasses() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val races = listOf(
                    RaceInfo("human", "Humano", "Versátiles y adaptables", listOf("Versatilidad"), mapOf("all" to 1)),
                    RaceInfo("elf", "Elfo", "Gráciles y longevos", listOf("Visión en la oscuridad", "Trance"), mapOf("dexterity" to 2)),
                    RaceInfo("dwarf", "Enano", "Resistentes y trabajadores", listOf("Visión en la oscuridad", "Resistencia al veneno"), mapOf("constitution" to 2)),
                    RaceInfo("halfling", "Mediano", "Afortunados y ágiles", listOf("Suerte", "Valentía"), mapOf("dexterity" to 2)),
                    RaceInfo("dragonborn", "Dracónido", "Orgullosos y poderosos", listOf("Aliento dracónico", "Resistencia al daño"), mapOf("strength" to 2, "charisma" to 1)),
                    RaceInfo("tiefling", "Tiefling", "Infernales y carismáticos", listOf("Visión en la oscuridad", "Resistencia al fuego"), mapOf("charisma" to 2, "intelligence" to 1))
                )

                val classes = listOf(
                    ClassInfo("fighter", "Guerrero", "Maestros del combate", "1d10", "strength", listOf("strength", "constitution"), mapOf("armor" to listOf("all"), "weapons" to listOf("all"))),
                    ClassInfo("wizard", "Mago", "Estudiosos de la magia arcana", "1d6", "intelligence", listOf("intelligence", "wisdom"), mapOf("weapons" to listOf("dagger", "quarterstaff"))),
                    ClassInfo("rogue", "Pícaro", "Sigilosos y letales", "1d8", "dexterity", listOf("dexterity", "intelligence"), mapOf("armor" to listOf("light"), "weapons" to listOf("simple", "hand_crossbow", "longsword", "rapier", "shortsword"))),
                    ClassInfo("cleric", "Clérigo", "Servidores divinos", "1d8", "wisdom", listOf("wisdom", "charisma"), mapOf("armor" to listOf("light", "medium", "shield"), "weapons" to listOf("simple"))),
                    ClassInfo("bard", "Bardo", "Artistas y diplomáticos", "1d8", "charisma", listOf("dexterity", "charisma"), mapOf("armor" to listOf("light"), "weapons" to listOf("simple", "hand_crossbow", "longsword", "rapier", "shortsword"))),
                    ClassInfo("ranger", "Explorador", "Cazadores y rastreadores", "1d10", "dexterity", listOf("strength", "dexterity"), mapOf("armor" to listOf("light", "medium", "shield"), "weapons" to listOf("simple", "martial")))
                )

                _state.value = _state.value.copy(
                    availableRaces = races,
                    availableClasses = classes,
                    isLoading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun selectRace(raceId: String) {
        _state.value = _state.value.copy(selectedRace = raceId)
    }

    fun selectClass(classId: String) {
        _state.value = _state.value.copy(selectedClass = classId)
    }

    fun selectBackground(background: String) {
        _state.value = _state.value.copy(selectedBackground = background)
    }

    fun setCharacterName(name: String) {
        _state.value = _state.value.copy(characterName = name)
    }

    fun rollStats() {
        val rolled = (1..6).map {
            val rolls = (1..4).map { DiceEngine.roll("1d6")["total"] as Int }
            rolls.sorted().drop(1).sum()
        }.sortedDescending()
        _state.value = _state.value.copy(rolledStats = rolled)
    }

    fun assignAttribute(attribute: String, value: Int) {
        val current = _state.value.attributes
        val updated = when (attribute) {
            "strength" -> current.copy(strength = value)
            "dexterity" -> current.copy(dexterity = value)
            "constitution" -> current.copy(constitution = value)
            "intelligence" -> current.copy(intelligence = value)
            "wisdom" -> current.copy(wisdom = value)
            "charisma" -> current.copy(charisma = value)
            else -> current
        }
        _state.value = _state.value.copy(attributes = updated)
    }

    fun nextStep() {
        val current = _state.value.currentStep
        if (current < 4) {
            _state.value = _state.value.copy(currentStep = current + 1)
        }
    }

    fun previousStep() {
        val current = _state.value.currentStep
        if (current > 0) {
            _state.value = _state.value.copy(currentStep = current - 1)
        }
    }

    fun canProceed(): Boolean {
        return when (_state.value.currentStep) {
            0 -> _state.value.selectedRace.isNotEmpty()
            1 -> _state.value.selectedClass.isNotEmpty()
            2 -> _state.value.rolledStats.isNotEmpty() && areAllAttributesAssigned()
            3 -> _state.value.selectedBackground.isNotEmpty() && _state.value.characterName.isNotBlank()
            4 -> true
            else -> false
        }
    }

    private fun areAllAttributesAssigned(): Boolean {
        val attrs = _state.value.attributes
        return attrs.strength > 0 && attrs.dexterity > 0 && attrs.constitution > 0 &&
               attrs.intelligence > 0 && attrs.wisdom > 0 && attrs.charisma > 0
    }

    fun createCharacter() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val state = _state.value
                val raceInfo = state.availableRaces.find { it.id == state.selectedRace }
                val classInfo = state.availableClasses.find { it.id == state.selectedClass }

                val attributes = applyRacialBonuses(state.attributes, raceInfo?.abilityBonus ?: emptyMap())

                val hpMax = calculateHp(classInfo?.hitDice ?: "1d8", attributes.constitution)

                val character = Character(
                    name = state.characterName,
                    charClass = classInfo?.name ?: "",
                    level = 1,
                    experience = 0,
                    background = state.selectedBackground,
                    race = raceInfo?.name ?: "",
                    stats = CharacterStats(
                        hp = HpStats(max = hpMax, current = hpMax, temp = 0),
                        ac = 10 + ((attributes.dexterity - 10) / 2),
                        proficiencyBonus = 2,
                        attributes = attributes,
                        spellSlots = if (classInfo?.id in listOf("wizard", "cleric", "bard")) {
                            mapOf("1" to com.dndaiengine.domain.model.SpellSlot(max = 2, current = 2))
                        } else emptyMap()
                    ),
                    skillsProficient = getDefaultSkills(classInfo?.id ?: ""),
                    weapons = getDefaultWeapons(classInfo?.id ?: ""),
                    armor = getDefaultArmor(classInfo?.id ?: ""),
                    inventory = getDefaultInventory(),
                    spellsKnown = getDefaultSpells(classInfo?.id ?: ""),
                    wallet = Wallet(gold = 15, silver = 0, copper = 0)
                )

                val characterId = characterRepository.createCharacter(
                    userId = "default_player",
                    name = character.name,
                    data = character
                )

                _state.value = _state.value.copy(
                    isLoading = false,
                    creationComplete = true,
                    createdCharacterId = characterId
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    private fun applyRacialBonuses(attributes: Attributes, bonuses: Map<String, Int>): Attributes {
        var result = attributes
        bonuses.forEach { (ability, bonus) ->
            if (ability == "all") {
                result = result.copy(
                    strength = result.strength + bonus,
                    dexterity = result.dexterity + bonus,
                    constitution = result.constitution + bonus,
                    intelligence = result.intelligence + bonus,
                    wisdom = result.wisdom + bonus,
                    charisma = result.charisma + bonus
                )
            } else {
                result = when (ability) {
                    "strength" -> result.copy(strength = result.strength + bonus)
                    "dexterity" -> result.copy(dexterity = result.dexterity + bonus)
                    "constitution" -> result.copy(constitution = result.constitution + bonus)
                    "intelligence" -> result.copy(intelligence = result.intelligence + bonus)
                    "wisdom" -> result.copy(wisdom = result.wisdom + bonus)
                    "charisma" -> result.copy(charisma = result.charisma + bonus)
                    else -> result
                }
            }
        }
        return result
    }

    private fun calculateHp(hitDice: String, constitution: Int): Int {
        val conMod = (constitution - 10) / 2
        val maxRoll = Regex("(\\d+)d(\\d+)").find(hitDice)?.let {
            it.groupValues[2].toInt()
        } ?: 8
        return maxRoll + conMod
    }

    private fun getDefaultSkills(classId: String): List<String> {
        return when (classId) {
            "fighter" -> listOf("athletics", "intimidation")
            "wizard" -> listOf("arcana", "investigation")
            "rogue" -> listOf("stealth", "perception", "deception", "acrobatics")
            "cleric" -> listOf("medicine", "religion")
            "bard" -> listOf("persuasion", "performance", "deception")
            "ranger" -> listOf("survival", "nature", "perception")
            else -> emptyList()
        }
    }

    private fun getDefaultWeapons(classId: String): List<Weapon> {
        return when (classId) {
            "fighter" -> listOf(Weapon("Espada Larga", "1d8", "melee", listOf("versatile")))
            "wizard" -> listOf(Weapon("Bastón", "1d6", "melee", listOf("versatile")))
            "rogue" -> listOf(Weapon("Daga", "1d4", "melee", listOf("finesse", "light")))
            "cleric" -> listOf(Weapon("Maza", "1d6", "melee", emptyList()))
            "bard" -> listOf(Weapon("Daga", "1d4", "melee", listOf("finesse", "light")))
            "ranger" -> listOf(Weapon("Arco Largo", "1d8", "ranged", listOf("ammunition", "two-handed")))
            else -> listOf(Weapon("Daga", "1d4", "melee", listOf("finesse", "light")))
        }
    }

    private fun getDefaultArmor(classId: String): Armor? {
        return when (classId) {
            "fighter" -> Armor("Cota de Malla", 16, "heavy")
            "wizard" -> null
            "rogue" -> Armor("Armadura de Cuero", 11, "light")
            "cleric" -> Armor("Cota de Escamas", 14, "medium")
            "bard" -> Armor("Armadura de Cuero", 11, "light")
            "ranger" -> Armor("Armadura de Cuero Tachonado", 12, "light")
            else -> null
        }
    }

    private fun getDefaultInventory(): List<com.dndaiengine.domain.model.InventoryItem> {
        return listOf(
            com.dndaiengine.domain.model.InventoryItem("Poción de Curación", "potion", "heal_2d4+2", 2),
            com.dndaiengine.domain.model.InventoryItem("Antorcha", "light", "", 3),
            com.dndaiengine.domain.model.InventoryItem("Raciones (1 día)", "food", "", 5)
        )
    }

    private fun getDefaultSpells(classId: String): List<Spell> {
        return when (classId) {
            "wizard" -> listOf(
                Spell("Rayo de Fuego", 0, "1d10", "spell_attack", "120 feet"),
                Spell("Misil Mágico", 1, "1d4+1", "auto_hit", "120 feet")
            )
            "cleric" -> listOf(
                Spell("Llama Sagrada", 0, "1d8", "saving_throw", "60 feet", "DEX"),
                Spell("Curar Heridas", 1, "1d8+3", "heal", "touch")
            )
            "bard" -> listOf(
                Spell("Burla Dañina", 0, "1d4", "spell_attack", "60 feet", "WIS"),
                Spell("Palabra Curativa", 1, "1d8+3", "heal", "60 feet")
            )
            else -> emptyList()
        }
    }
}
```

---

## SCREENS

### 3. `CharacterCreationScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_creation/CharacterCreationScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.character_creation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.screens.character_creation.steps.BackgroundStep
import com.dndaiengine.ui.screens.character_creation.steps.ClassStep
import com.dndaiengine.ui.screens.character_creation.steps.RaceStep
import com.dndaiengine.ui.screens.character_creation.steps.ReviewStep
import com.dndaiengine.ui.screens.character_creation.steps.StatsStep
import com.dndaiengine.ui.theme.DnDColors

@Composable
fun CharacterCreationScreen(
    onComplete: (String) -> Unit,
    onCancel: () -> Unit,
    viewModel: CharacterCreationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.creationComplete) {
        if (state.creationComplete && state.createdCharacterId != null) {
            onComplete(state.createdCharacterId)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "Crear Personaje",
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onIconClick = onCancel
            )

            StepIndicator(
                currentStep = state.currentStep,
                totalSteps = 5
            )

            when (state.currentStep) {
                0 -> RaceStep(
                    races = state.availableRaces,
                    selectedRace = state.selectedRace,
                    onRaceSelected = viewModel::selectRace,
                    onNext = viewModel::nextStep,
                    canProceed = viewModel.canProceed()
                )
                1 -> ClassStep(
                    classes = state.availableClasses,
                    selectedClass = state.selectedClass,
                    onClassSelected = viewModel::selectClass,
                    onNext = viewModel::nextStep,
                    onBack = viewModel::previousStep,
                    canProceed = viewModel.canProceed()
                )
                2 -> StatsStep(
                    attributes = state.attributes,
                    rolledStats = state.rolledStats,
                    onRollStats = viewModel::rollStats,
                    onAssignAttribute = viewModel::assignAttribute,
                    onNext = viewModel::nextStep,
                    onBack = viewModel::previousStep,
                    canProceed = viewModel.canProceed()
                )
                3 -> BackgroundStep(
                    backgrounds = state.availableBackgrounds,
                    selectedBackground = state.selectedBackground,
                    characterName = state.characterName,
                    onBackgroundSelected = viewModel::selectBackground,
                    onNameChanged = viewModel::setCharacterName,
                    onNext = viewModel::nextStep,
                    onBack = viewModel::previousStep,
                    canProceed = viewModel.canProceed()
                )
                4 -> ReviewStep(
                    state = state,
                    onCreateCharacter = viewModel::createCharacter,
                    onBack = viewModel::previousStep,
                    isLoading = state.isLoading
                )
            }
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DnDColors.BackgroundPrimary.copy(alpha = 0.8f)),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                LoadingIndicator(message = "Creando personaje...")
            }
        }
    }
}
```

### 4. `StepIndicator.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_creation/StepIndicator.kt`

```kotlin
package com.dndaiengine.ui.screens.character_creation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun StepIndicator(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val isActive = index <= currentStep
            val isCurrent = index == currentStep

            Box(
                modifier = Modifier
                    .size(if (isCurrent) 32.dp else 24.dp)
                    .background(
                        color = if (isActive) DnDColors.AccentGold else DnDColors.BackgroundTertiary,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    style = if (isCurrent) DnDTypography.labelLarge else DnDTypography.labelSmall,
                    color = if (isActive) DnDColors.TextOnGold else DnDColors.TextTertiary
                )
            }

            if (index < totalSteps - 1) {
                Spacer(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .background(
                            if (index < currentStep) DnDColors.AccentGold else DnDColors.BorderSubtle
                        )
                )
            }
        }
    }
}
```

---

## STEPS

### 5. `RaceStep.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_creation/steps/RaceStep.kt`

```kotlin
package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.screens.character_creation.RaceInfo
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun RaceStep(
    races: List<RaceInfo>,
    selectedRace: String,
    onRaceSelected: (String) -> Unit,
    onNext: () -> Unit,
    canProceed: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "ELIGE TU RAZA",
            style = DnDTypography.headlineLarge,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Tu raza determina tus rasgos innatos y bonificaciones de atributos.",
            style = DnDTypography.bodyMedium,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(races) { race ->
                RaceCard(
                    race = race,
                    isSelected = race.id == selectedRace,
                    onClick = { onRaceSelected(race.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            PrimaryButton(
                text = "Siguiente",
                onClick = onNext,
                enabled = canProceed
            )
        }
    }
}

@Composable
private fun RaceCard(
    race: RaceInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) DnDColors.AccentGold else DnDColors.BorderSubtle,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DnDColors.BackgroundTertiary else DnDColors.BackgroundSecondary
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = race.name,
                    style = DnDTypography.titleLarge,
                    color = DnDColors.TextPrimary
                )

                Text(
                    text = race.abilityBonus.entries.joinToString(", ") { "${it.key} +${it.value}" },
                    style = DnDTypography.labelMedium,
                    color = DnDColors.AccentBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = race.description,
                style = DnDTypography.bodyMedium,
                color = DnDColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Rasgos: ${race.traits.joinToString(", ")}",
                style = DnDTypography.bodySmall,
                color = DnDColors.TextTertiary
            )
        }
    }
}
```

### 6. `ClassStep.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_creation/steps/ClassStep.kt`

```kotlin
package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.border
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.screens.character_creation.ClassInfo
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun ClassStep(
    classes: List<ClassInfo>,
    selectedClass: String,
    onClassSelected: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    canProceed: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "ELIGE TU CLASE",
            style = DnDTypography.headlineLarge,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Tu clase define tu estilo de combate y habilidades especiales.",
            style = DnDTypography.bodyMedium,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(classes) { classInfo ->
                ClassCard(
                    classInfo = classInfo,
                    isSelected = classInfo.id == selectedClass,
                    onClick = { onClassSelected(classInfo.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SecondaryButton(
                text = "Atrás",
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(16.dp))

            PrimaryButton(
                text = "Siguiente",
                onClick = onNext,
                enabled = canProceed,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ClassCard(
    classInfo: ClassInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) DnDColors.AccentGold else DnDColors.BorderSubtle,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DnDColors.BackgroundTertiary else DnDColors.BackgroundSecondary
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = classInfo.name,
                    style = DnDTypography.titleLarge,
                    color = DnDColors.TextPrimary
                )

                Text(
                    text = "Dado de golpe: ${classInfo.hitDice}",
                    style = DnDTypography.labelMedium,
                    color = DnDColors.AccentBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = classInfo.description,
                style = DnDTypography.bodyMedium,
                color = DnDColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Atributo principal: ${classInfo.primaryAbility}",
                style = DnDTypography.bodySmall,
                color = DnDColors.TextTertiary
            )

            Text(
                text = "Tiradas de salvación: ${classInfo.savingThrows.joinToString(", ")}",
                style = DnDTypography.bodySmall,
                color = DnDColors.TextTertiary
            )
        }
    }
}
```

### 7. `StatsStep.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_creation/steps/StatsStep.kt`

```kotlin
package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.domain.model.Attributes
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun StatsStep(
    attributes: Attributes,
    rolledStats: List<Int>,
    onRollStats: () -> Unit,
    onAssignAttribute: (String, Int) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    canProceed: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "ASIGNA TUS ATRIBUTOS",
            style = DnDTypography.headlineLarge,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Tira 4d6 y descarta el más bajo para cada atributo.",
            style = DnDTypography.bodyMedium,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (rolledStats.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                PrimaryButton(
                    text = "Tirar Dados",
                    onClick = onRollStats
                )
            }
        } else {
            Text(
                text = "Valores disponibles: ${rolledStats.joinToString(", ")}",
                style = DnDTypography.bodyLarge,
                color = DnDColors.AccentBlue,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AttributeRow("Fuerza", attributes.strength, rolledStats, onAssignAttribute)
                AttributeRow("Destreza", attributes.dexterity, rolledStats, onAssignAttribute)
                AttributeRow("Constitución", attributes.constitution, rolledStats, onAssignAttribute)
                AttributeRow("Inteligencia", attributes.intelligence, rolledStats, onAssignAttribute)
                AttributeRow("Sabiduría", attributes.wisdom, rolledStats, onAssignAttribute)
                AttributeRow("Carisma", attributes.charisma, rolledStats, onAssignAttribute)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SecondaryButton(
                text = "Atrás",
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(16.dp))

            PrimaryButton(
                text = "Siguiente",
                onClick = onNext,
                enabled = canProceed,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AttributeRow(
    name: String,
    currentValue: Int,
    availableStats: List<Int>,
    onAssign: (String, Int) -> Unit
) {
    val attributeName = name.lowercase().replace("ó", "o").replace("í", "i")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = DnDTypography.titleMedium,
                color = DnDColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )

            if (currentValue > 0) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(DnDColors.AccentGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$currentValue",
                        style = DnDTypography.titleMedium,
                        color = DnDColors.TextOnGold
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableStats.filter { it > 0 }.take(6).forEach { stat ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(DnDColors.BackgroundTertiary, CircleShape)
                                .border(1.dp, DnDColors.BorderSubtle, CircleShape)
                                .clickable { onAssign(attributeName, stat) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$stat",
                                style = DnDTypography.labelLarge,
                                color = DnDColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
```

### 8. `BackgroundStep.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_creation/steps/BackgroundStep.kt`

```kotlin
package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun BackgroundStep(
    backgrounds: List<String>,
    selectedBackground: String,
    characterName: String,
    onBackgroundSelected: (String) -> Unit,
    onNameChanged: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    canProceed: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "BACKGROUND Y NOMBRE",
            style = DnDTypography.headlineLarge,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Elige tu trasfondo y dale un nombre a tu personaje.",
            style = DnDTypography.bodyMedium,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = characterName,
            onValueChange = onNameChanged,
            label = { Text("Nombre del personaje") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DnDColors.AccentGold,
                unfocusedBorderColor = DnDColors.BorderSubtle,
                focusedLabelColor = DnDColors.AccentGold,
                unfocusedLabelColor = DnDColors.TextSecondary,
                cursorColor = DnDColors.AccentGold,
                focusedTextColor = DnDColors.TextPrimary,
                unfocusedTextColor = DnDColors.TextPrimary
            )
        )

        Text(
            text = "BACKGROUND",
            style = DnDTypography.titleMedium,
            color = DnDColors.TextPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(backgrounds) { background ->
                Card(
                    onClick = { onBackgroundSelected(background) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (background == selectedBackground) 2.dp else 1.dp,
                            color = if (background == selectedBackground) DnDColors.AccentGold else DnDColors.BorderSubtle,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (background == selectedBackground) DnDColors.BackgroundTertiary else DnDColors.BackgroundSecondary
                    )
                ) {
                    Text(
                        text = background,
                        style = DnDTypography.bodyLarge,
                        color = DnDColors.TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SecondaryButton(
                text = "Atrás",
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(16.dp))

            PrimaryButton(
                text = "Siguiente",
                onClick = onNext,
                enabled = canProceed,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
```

### 9. `ReviewStep.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/character_creation/steps/ReviewStep.kt`

```kotlin
package com.dndaiengine.ui.screens.character_creation.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.screens.character_creation.CharacterCreationState
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun ReviewStep(
    state: CharacterCreationState,
    onCreateCharacter: () -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean
) {
    val raceInfo = state.availableRaces.find { it.id == state.selectedRace }
    val classInfo = state.availableClasses.find { it.id == state.selectedClass }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "REVISIÓN FINAL",
            style = DnDTypography.headlineLarge,
            color = DnDColors.AccentGold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = state.characterName,
                        style = DnDTypography.displaySmall,
                        color = DnDColors.AccentGold
                    )
                    Text(
                        text = "${raceInfo?.name ?: ""} ${classInfo?.name ?: ""}",
                        style = DnDTypography.titleMedium,
                        color = DnDColors.AccentBlue
                    )
                    Text(
                        text = "Background: ${state.selectedBackground}",
                        style = DnDTypography.bodyMedium,
                        color = DnDColors.TextSecondary
                    )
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
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AttributeDisplay("FUE", state.attributes.strength)
                        AttributeDisplay("DES", state.attributes.dexterity)
                        AttributeDisplay("CON", state.attributes.constitution)
                        AttributeDisplay("INT", state.attributes.intelligence)
                        AttributeDisplay("SAB", state.attributes.wisdom)
                        AttributeDisplay("CAR", state.attributes.charisma)
                    }
                }
            }

            if (raceInfo != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DnDColors.BackgroundSecondary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "RASGOS RACIALES",
                            style = DnDTypography.titleMedium,
                            color = DnDColors.TextPrimary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        raceInfo.traits.forEach { trait ->
                            Text(
                                text = "• $trait",
                                style = DnDTypography.bodyMedium,
                                color = DnDColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SecondaryButton(
                text = "Atrás",
                onClick = onBack,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(16.dp))

            PrimaryButton(
                text = "Crear Personaje",
                onClick = onCreateCharacter,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AttributeDisplay(name: String, value: Int) {
    Column(
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        Text(
            text = name,
            style = DnDTypography.labelSmall,
            color = DnDColors.TextSecondary
        )
        Text(
            text = "$value",
            style = DnDTypography.titleLarge,
            color = DnDColors.AccentGold
        )
        Text(
            text = "${(value - 10) / 2}",
            style = DnDTypography.labelSmall,
            color = DnDColors.TextTertiary
        )
    }
}
```

---

## Criterios de Aceptación

- [ ] El wizard muestra 5 pasos con indicador visual
- [ ] Paso 1: Selección de raza con cards interactivas
- [ ] Paso 2: Selección de clase con información detallada
- [ ] Paso 3: Tirada de stats (4d6 drop lowest) y asignación a atributos
- [ ] Paso 4: Selección de background e input de nombre
- [ ] Paso 5: Revisión final con resumen del personaje
- [ ] Navegación adelante/atrás funciona correctamente
- [ ] Botón "Siguiente" se deshabilita si no se cumple el requisito del paso
- [ ] Al crear el personaje, se guarda en la base de datos
- [ ] Al completar, navega de vuelta al HomeScreen
- [ ] La app compila sin errores (`./gradlew build`)

## Notas

1. **Razas y Clases**: Por ahora están hardcodeadas en el ViewModel. En el futuro se pueden cargar desde `game_data` en la base de datos.

2. **Stats**: Se usa el método clásico de D&D: tira 4d6, descarta el más bajo, suma los 3 restantes. Se hacen 6 tiradas para los 6 atributos.

3. **Bonificaciones raciales**: Se aplican automáticamente al crear el personaje (ej: Elfo +2 DES, Enano +2 CON).

4. **HP inicial**: Se calcula como el máximo del dado de golpe + modificador de CON.

5. **Skills y equipo**: Se asignan automáticamente según la clase elegida.

6. **Spells**: Solo para clases lanzadoras (Mago, Clérigo, Bardo).

7. **Validación**: Cada paso valida que se haya completado antes de permitir avanzar.

8. **Estilo**: Todos los componentes siguen el STYLE_GUIDE.md (colores, tipografía, espaciado).
