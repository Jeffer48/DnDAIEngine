package com.dndaiengine.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Character(
    val name: String = "",
    @SerialName("class")
    val charClass: String = "",
    val level: Int = 1,
    val experience: Int = 0,
    val background: String = "",
    val race: String = "",
    val stats: CharacterStats = CharacterStats(),
    val skillsProficient: List<String> = emptyList(),
    val weapons: List<Weapon> = emptyList(),
    val armor: Armor? = null,
    val inventory: List<InventoryItem> = emptyList(),
    val spellsKnown: List<Spell> = emptyList(),
    val wallet: Wallet = Wallet()
)

@Serializable
data class CharacterStats(
    val hp: HpStats = HpStats(),
    val ac: Int = 10,
    val proficiencyBonus: Int = 2,
    val attributes: Attributes = Attributes(),
    val spellSlots: Map<String, SpellSlot> = emptyMap()
)

@Serializable
data class HpStats(
    val max: Int = 10,
    val current: Int = 10,
    val temp: Int = 0
)

@Serializable
data class Attributes(
    val strength: Int = 10,
    val dexterity: Int = 10,
    val constitution: Int = 10,
    val intelligence: Int = 10,
    val wisdom: Int = 10,
    val charisma: Int = 10
)

@Serializable
data class SpellSlot(
    val max: Int = 0,
    val current: Int = 0
)

@Serializable
data class Weapon(
    val name: String = "",
    val damage: String = "1d4",
    val type: String = "melee",
    val properties: List<String> = emptyList()
)

@Serializable
data class Armor(
    val name: String = "",
    val ac: Int = 10,
    val type: String = "light"
)

@Serializable
data class InventoryItem(
    val name: String = "",
    val type: String = "item",
    val effect: String = "",
    val quantity: Int = 1
)

@Serializable
data class Spell(
    val name: String = "",
    val level: Int = 0,
    val damage: String = "0",
    val type: String = "utility",
    val range: String = "close",
    val save: String? = null
)

@Serializable
data class Wallet(
    val gold: Int = 0,
    val silver: Int = 0,
    val copper: Int = 0
)
