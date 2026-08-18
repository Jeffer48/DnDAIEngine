package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Npc(
    val id: String = "",
    val name: String = "",
    val race: String = "",
    val age: Int? = null,
    val gender: String = "",
    val job: String = "",
    val personality: String = "",
    val biography: String = "",
    val appearance: String = "",
    val motivation: String = "",
    val secrets: List<String> = emptyList(),
    val importantMemories: List<String> = emptyList(),
    val likes: List<String> = emptyList(),
    val dislikes: List<String> = emptyList(),
    val disposition: Map<String, DispositionEntry> = emptyMap(),
    val knowledge: List<String> = emptyList(),
    val emotions: Map<String, String> = emptyMap(),
    val revealedSecrets: List<String> = emptyList(),
    val motivationOverride: Map<String, String>? = null,
    val isAlive: Boolean = true,
    val isCompanion: Boolean = false,
    val conversationMemory: List<ConversationMemory> = emptyList(),
    val companionMemory: List<CompanionMemory> = emptyList(),
    val shopInventory: List<ShopItem>? = null,
    val wallet: Wallet? = null,
    val locationId: String = "",
    val isTemporary: Boolean = false
)

@Serializable
data class DispositionEntry(
    val trust: Int = 0,
    val fear: Int = 0,
    val respect: Int = 0,
    val history: List<String> = emptyList()
)

@Serializable
data class ShopItem(
    val itemId: String = "",
    val quantity: Int = 0,
    val priceGp: Int = 0
)

@Serializable
data class ConversationMemory(
    val npcId: String = "",
    val day: Int = 1,
    val hour: Int = 12,
    val summary: String = "",
    val playerRevealed: List<String> = emptyList(),
    val npcRevealed: List<String> = emptyList(),
    val keyOutcome: String = ""
)

@Serializable
data class CompanionMemory(
    val npcId: String = "",
    val day: Int = 1,
    val hour: Int = 12,
    val type: String = "dialogue",
    val summary: String = "",
    val whoSaidWhat: Map<String, String> = emptyMap(),
    val participants: List<String> = emptyList(),
    val notable: String = ""
)
