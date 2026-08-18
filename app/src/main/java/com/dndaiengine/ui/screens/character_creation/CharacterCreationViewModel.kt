package com.dndaiengine.ui.screens.character_creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.local.SeedHelper
import com.dndaiengine.data.repository.CharacterRepository
import com.dndaiengine.data.repository.GameDataRepository
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.model.*
import com.dndaiengine.domain.util.DiceEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class CharacterCreationState(
    val currentStep: Int = 0, val selectedRace: String = "", val selectedClass: String = "",
    val selectedBackground: String = "", val characterName: String = "",
    val attributes: Attributes = Attributes(0, 0, 0, 0, 0, 0), val rolledStats: List<Int> = emptyList(),
    val availableRaces: List<RaceInfo> = emptyList(), val availableClasses: List<ClassInfo> = emptyList(),
    val availableBackgrounds: List<String> = listOf("Ac\u00F3lito", "Artesano", "Charlat\u00E1n", "Criminal", "Ermita\u00F1o", "H\u00E9roe del Pueblo", "Marinero", "Noble", "Sabio", "Soldado"),
    val isLoading: Boolean = false, val error: String? = null, val creationComplete: Boolean = false, val createdCharacterId: String? = null
)

data class RaceInfo(val id: String, val name: String, val description: String, val traits: List<String>, val abilityBonus: Map<String, Int>)
data class ClassInfo(val id: String, val name: String, val description: String, val hitDice: String, val primaryAbility: String, val savingThrows: List<String>, val proficiencies: Map<String, List<String>>)

@HiltViewModel
class CharacterCreationViewModel @Inject constructor(
    private val characterRepository: CharacterRepository,
    private val gameDataRepository: GameDataRepository,
    private val gameRepository: GameRepository,
    private val seedHelper: SeedHelper
) : ViewModel() {
    private val json = Json { ignoreUnknownKeys = true }
    private val _state = MutableStateFlow(CharacterCreationState())
    val state: StateFlow<CharacterCreationState> = _state.asStateFlow()
    init { loadRacesAndClasses() }

    private fun loadRacesAndClasses() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val races = listOf(
                RaceInfo("human", "Humano", "Vers\u00E1tiles y adaptables", listOf("Versatilidad"), mapOf("all" to 1)),
                RaceInfo("elf", "Elfo", "Gr\u00E1ciles y longevos", listOf("Visi\u00F3n en la oscuridad", "Trance"), mapOf("dexterity" to 2)),
                RaceInfo("dwarf", "Enano", "Resistentes y trabajadores", listOf("Visi\u00F3n en la oscuridad", "Resistencia al veneno"), mapOf("constitution" to 2)),
                RaceInfo("halfling", "Mediano", "Afortunados y \u00E1giles", listOf("Suerte", "Valent\u00EDa"), mapOf("dexterity" to 2)),
                RaceInfo("dragonborn", "Drac\u00F3nido", "Orgullosos y poderosos", listOf("Aliento drac\u00F3nico", "Resistencia al da\u00F1o"), mapOf("strength" to 2, "charisma" to 1)),
                RaceInfo("tiefling", "Tiefling", "Infernales y carism\u00E1ticos", listOf("Visi\u00F3n en la oscuridad", "Resistencia al fuego"), mapOf("charisma" to 2, "intelligence" to 1))
            )
            val classes = listOf(
                ClassInfo("fighter", "Guerrero", "Maestros del combate", "1d10", "strength", listOf("strength", "constitution"), mapOf("armor" to listOf("all"), "weapons" to listOf("all"))),
                ClassInfo("wizard", "Mago", "Estudiosos de la magia arcana", "1d6", "intelligence", listOf("intelligence", "wisdom"), mapOf("weapons" to listOf("dagger", "quarterstaff"))),
                ClassInfo("rogue", "P\u00EDcaro", "Sigilosos y letales", "1d8", "dexterity", listOf("dexterity", "intelligence"), mapOf("armor" to listOf("light"), "weapons" to listOf("simple", "hand_crossbow", "longsword", "rapier", "shortsword"))),
                ClassInfo("cleric", "Cl\u00E9rigo", "Servidores divinos", "1d8", "wisdom", listOf("wisdom", "charisma"), mapOf("armor" to listOf("light", "medium", "shield"), "weapons" to listOf("simple"))),
                ClassInfo("bard", "Bardo", "Artistas y diplom\u00E1ticos", "1d8", "charisma", listOf("dexterity", "charisma"), mapOf("armor" to listOf("light"), "weapons" to listOf("simple", "hand_crossbow", "longsword", "rapier", "shortsword"))),
                ClassInfo("ranger", "Explorador", "Cazadores y rastreadores", "1d10", "dexterity", listOf("strength", "dexterity"), mapOf("armor" to listOf("light", "medium", "shield"), "weapons" to listOf("simple", "martial")))
            )
            _state.value = _state.value.copy(availableRaces = races, availableClasses = classes, isLoading = false)
        }
    }

    fun selectRace(raceId: String) { _state.value = _state.value.copy(selectedRace = raceId) }
    fun selectClass(classId: String) { _state.value = _state.value.copy(selectedClass = classId) }
    fun selectBackground(background: String) { _state.value = _state.value.copy(selectedBackground = background) }
    fun setCharacterName(name: String) { _state.value = _state.value.copy(characterName = name) }

    fun rollStats() {
        val rolled = (1..6).map {
            val rolls = (1..4).map { DiceEngine.roll("1d6")["total"] as Int }
            rolls.sorted().drop(1).sum()
        }.sortedDescending()
        _state.value = _state.value.copy(rolledStats = rolled, attributes = Attributes(0, 0, 0, 0, 0, 0))
    }

    fun assignAttribute(attribute: String, value: Int) {
        val currentState = _state.value
        if (value !in currentState.rolledStats) return
        val current = currentState.attributes
        val previousValue = when (attribute) {
            "strength" -> current.strength
            "dexterity" -> current.dexterity
            "constitution" -> current.constitution
            "intelligence" -> current.intelligence
            "wisdom" -> current.wisdom
            "charisma" -> current.charisma
            else -> return
        }
        val available = currentState.rolledStats.toMutableList().apply {
            remove(value)
            if (previousValue > 0) add(previousValue)
        }
        val updated = when (attribute) {
            "strength" -> current.copy(strength = value); "dexterity" -> current.copy(dexterity = value)
            "constitution" -> current.copy(constitution = value); "intelligence" -> current.copy(intelligence = value)
            "wisdom" -> current.copy(wisdom = value); "charisma" -> current.copy(charisma = value)
            else -> current
        }
        _state.value = _state.value.copy(attributes = updated, rolledStats = available)
    }

    fun clearAttribute(attribute: String) {
        val currentState = _state.value
        val current = currentState.attributes
        val value = when (attribute) {
            "strength" -> current.strength
            "dexterity" -> current.dexterity
            "constitution" -> current.constitution
            "intelligence" -> current.intelligence
            "wisdom" -> current.wisdom
            "charisma" -> current.charisma
            else -> return
        }
        if (value <= 0) return
        val updated = when (attribute) {
            "strength" -> current.copy(strength = 0); "dexterity" -> current.copy(dexterity = 0)
            "constitution" -> current.copy(constitution = 0); "intelligence" -> current.copy(intelligence = 0)
            "wisdom" -> current.copy(wisdom = 0); "charisma" -> current.copy(charisma = 0)
            else -> current
        }
        val available = currentState.rolledStats.toMutableList().apply { add(value) }
        _state.value = _state.value.copy(attributes = updated, rolledStats = available)
    }

    fun nextStep() { if (_state.value.currentStep < 4) _state.value = _state.value.copy(currentStep = _state.value.currentStep + 1) }
    fun previousStep() { if (_state.value.currentStep > 0) _state.value = _state.value.copy(currentStep = _state.value.currentStep - 1) }

    fun canProceed(): Boolean = when (_state.value.currentStep) {
        0 -> _state.value.selectedRace.isNotEmpty(); 1 -> _state.value.selectedClass.isNotEmpty()
        2 -> areAllAttributesAssigned()
        3 -> _state.value.selectedBackground.isNotEmpty() && _state.value.characterName.isNotBlank(); else -> true
    }

    private fun areAllAttributesAssigned(): Boolean {
        val a = _state.value.attributes
        return a.strength > 0 && a.dexterity > 0 && a.constitution > 0 && a.intelligence > 0 && a.wisdom > 0 && a.charisma > 0
    }

    fun createCharacter() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                seedHelper.awaitSeeded()
                val s = _state.value
                val raceInfo = s.availableRaces.find { it.id == s.selectedRace }
                val classInfo = s.availableClasses.find { it.id == s.selectedClass }
                val attributes = applyRacialBonuses(s.attributes, raceInfo?.abilityBonus ?: emptyMap())
                val hpMax = calculateHp(classInfo?.hitDice ?: "1d8", attributes.constitution)
                val character = Character(
                    name = s.characterName, charClass = classInfo?.name ?: "", level = 1, experience = 0,
                    background = s.selectedBackground, race = raceInfo?.name ?: "",
                    stats = CharacterStats(hp = HpStats(max = hpMax, current = hpMax), ac = 10 + ((attributes.dexterity - 10) / 2),
                        proficiencyBonus = 2, attributes = attributes,
                        spellSlots = if (classInfo?.id in listOf("wizard", "cleric", "bard")) mapOf("1" to SpellSlot(max = 2, current = 2)) else emptyMap()),
                    skillsProficient = getDefaultSkills(classInfo?.id ?: ""), weapons = getDefaultWeapons(classInfo?.id ?: ""),
                    armor = getDefaultArmor(classInfo?.id ?: ""), inventory = getDefaultInventory(), spellsKnown = getDefaultSpells(classInfo?.id ?: ""),
                    wallet = Wallet(gold = 15)
                )
                val characterId = characterRepository.createCharacter("default_player", character.name, character)
                val gameId = gameRepository.createGameSession(
                    userId = "default_player",
                    campaignId = "sunless_citadel",
                    characterId = characterId,
                    characterData = json.encodeToString(character),
                    name = "${character.name} - Sunless Citadel"
                )
                _state.value = _state.value.copy(isLoading = false, creationComplete = true, createdCharacterId = gameId)
            } catch (e: Exception) { _state.value = _state.value.copy(isLoading = false, error = e.message) }
        }
    }

    private fun applyRacialBonuses(attrs: Attributes, bonuses: Map<String, Int>): Attributes {
        var result = attrs
        bonuses.forEach { (ability, bonus) ->
            result = when (ability) {
                "all" -> result.copy(strength = result.strength + bonus, dexterity = result.dexterity + bonus, constitution = result.constitution + bonus, intelligence = result.intelligence + bonus, wisdom = result.wisdom + bonus, charisma = result.charisma + bonus)
                "strength" -> result.copy(strength = result.strength + bonus); "dexterity" -> result.copy(dexterity = result.dexterity + bonus)
                "constitution" -> result.copy(constitution = result.constitution + bonus); "intelligence" -> result.copy(intelligence = result.intelligence + bonus)
                "wisdom" -> result.copy(wisdom = result.wisdom + bonus); "charisma" -> result.copy(charisma = result.charisma + bonus)
                else -> result
            }
        }
        return result
    }

    private fun calculateHp(hitDice: String, constitution: Int): Int {
        val conMod = (constitution - 10) / 2
        val maxRoll = Regex("(\\d+)d(\\d+)").find(hitDice)?.let { it.groupValues[2].toInt() } ?: 8
        return maxRoll + conMod
    }

    private fun getDefaultSkills(classId: String): List<String> = when (classId) {
        "fighter" -> listOf("athletics", "intimidation"); "wizard" -> listOf("arcana", "investigation")
        "rogue" -> listOf("stealth", "perception", "deception", "acrobatics"); "cleric" -> listOf("medicine", "religion")
        "bard" -> listOf("persuasion", "performance", "deception"); "ranger" -> listOf("survival", "nature", "perception"); else -> emptyList()
    }

    private fun getDefaultWeapons(classId: String): List<Weapon> = when (classId) {
        "fighter" -> listOf(Weapon("Espada Larga", "1d8", "melee", listOf("versatile")))
        "wizard" -> listOf(Weapon("Bast\u00F3n", "1d6", "melee", listOf("versatile")))
        "rogue" -> listOf(Weapon("Daga", "1d4", "melee", listOf("finesse", "light")))
        "cleric" -> listOf(Weapon("Maza", "1d6", "melee")); "bard" -> listOf(Weapon("Daga", "1d4", "melee", listOf("finesse", "light")))
        "ranger" -> listOf(Weapon("Arco Largo", "1d8", "ranged", listOf("ammunition", "two-handed")))
        else -> listOf(Weapon("Daga", "1d4", "melee", listOf("finesse", "light")))
    }

    private fun getDefaultArmor(classId: String): Armor? = when (classId) {
        "fighter" -> Armor("Cota de Malla", 16, "heavy"); "wizard" -> null; "rogue" -> Armor("Armadura de Cuero", 11, "light")
        "cleric" -> Armor("Cota de Escamas", 14, "medium"); "bard" -> Armor("Armadura de Cuero", 11, "light")
        "ranger" -> Armor("Armadura de Cuero Tachonado", 12, "light"); else -> null
    }

    private fun getDefaultInventory(): List<InventoryItem> = listOf(
        InventoryItem("Poci\u00F3n de Curaci\u00F3n", "potion", "heal_2d4+2", 2),
        InventoryItem("Antorcha", "light", "", 3), InventoryItem("Raciones (1 d\u00EDa)", "food", "", 5)
    )

    private fun getDefaultSpells(classId: String): List<Spell> = when (classId) {
        "wizard" -> listOf(Spell("Rayo de Fuego", 0, "1d10", "spell_attack", "120 feet"), Spell("Misil M\u00E1gico", 1, "1d4+1", "auto_hit", "120 feet"))
        "cleric" -> listOf(Spell("Llama Sagrada", 0, "1d8", "saving_throw", "60 feet", "DEX"), Spell("Curar Heridas", 1, "1d8+3", "heal", "touch"))
        "bard" -> listOf(Spell("Burla Da\u00F1ina", 0, "1d4", "spell_attack", "60 feet", "WIS"), Spell("Palabra Curativa", 1, "1d8+3", "heal", "60 feet"))
        else -> emptyList()
    }
}
