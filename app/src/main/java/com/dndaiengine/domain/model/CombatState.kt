package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CombatState(
    val active: Boolean = false,
    val round: Int = 0,
    val initiativeOrder: List<String> = emptyList(),
    val combatants: Map<String, Combatant> = emptyMap(),
    val playerFled: Boolean = false
)

@Serializable
data class Combatant(
    val id: String = "",
    val name: String = "",
    val team: String = "enemy",
    val ac: Int = 10,
    val hpCurrent: Int = 10,
    val hpMax: Int = 10,
    val strMod: Int = 0,
    val dexMod: Int = 0,
    val wisMod: Int = 0,
    val attackBonus: Int = 0,
    val weaponName: String = "weapon",
    val weaponDamage: String = "1d6",
    val spellAttackBonus: Int = 0,
    val spellSaveDc: Int = 10,
    val spellSlots: Map<String, SpellSlot> = emptyMap(),
    val spellsKnown: List<Spell> = emptyList(),
    val status: List<String> = emptyList(),
    val distanceToPlayer: String = "close",
    val isCompanion: Boolean = false,
    val fleeing: Boolean = false,
    val dodging: Boolean = false,
    val xp: Int = 0,
    val loot: LootTable? = null
)

@Serializable
data class LootTable(
    val coins: Map<String, String> = emptyMap(),
    val items: List<LootItem> = emptyList()
)

@Serializable
data class LootItem(
    val itemId: String = "",
    val chance: Int = 0
)
