# Fase 3: Game Engine

## Objetivo

Descomponer `game_loop.py` (2344 líneas) en managers separados y crear el orquestador principal del juego. Al finalizar esta fase, la app debe poder procesar turnos completos, gestionar combate, diálogos, mazmorras, quests y eventos.

## Referencia Python

| Kotlin | Python | Descripción |
|--------|--------|-------------|
| `GameEngine.kt` | `../remake/game_loop.py` clase `GameLoop` | Orquestador principal |
| `TurnManager.kt` | `game_loop.py:_process_turn()` | Flujo de un turno normal |
| `CombatManager.kt` | `game_loop.py:_start_combat()`, `_process_combat_turn()`, `_end_combat()` | Combate D&D |
| `DialogueManager.kt` | `game_loop.py:_handle_start_dialogue()`, `_process_actor_turn()` | Diálogos con NPCs |
| `DungeonManager.kt` | `game_loop.py:_handle_generate_dungeon()`, `_handle_move_dungeon()` | Mazmorras |
| `QuestManager.kt` | `game_loop.py:_handle_manage_quest()`, `_complete_quest()` | Misiones |
| `TradeManager.kt` | `game_loop.py:_execute_trade()` | Comercio |
| `LevelUpManager.kt` | `game_loop.py:_award_xp()`, `_check_level_up()` | Subida de nivel |
| `CompanionManager.kt` | `game_loop.py` clase `CompanionManager` | Compañeros |
| `EventManager.kt` | `game_loop.py:_handle_check_events()` | Eventos contextuales |
| `DiceEngine.kt` | `../remake/utils/dice.py` | Motor de dados |
| `ToonTranslator.kt` | `../remake/utils/toon.py` | Compresión TOON |
| `NpcMerger.kt` | `../remake/utils/npc_merge.py` | Merge de diffs |
| `Config.kt` | `../remake/config.py` | Constantes |

## Archivos a Crear

---

## DOMAIN MODELS

### 1. `Config.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/Config.kt`
**Referencia Python**: `../remake/config.py`

```kotlin
package com.dndaiengine.domain.model

object Config {
    const val MAX_COMPANIONS = 3
    const val MAX_HISTORY_CONTEXT = 10
    const val MAX_RECENT_DELTAS = 3
    const val ACTOR_TURN_DURATION = 10
    const val ACTOR_SCENE_EVENTS_INTERVAL = 3
    const val COMBAT_TURN_DURATION = 6
    const val COMBAT_FLEE_DC = 10
    const val COMBAT_FLEE_DC_CRITICAL = 15

    val TEMPERATURES = mapOf(
        "director" to 0.7,
        "bard" to 1.5,
        "actor_conductor" to 1.0,
        "actor_individual" to 1.0,
        "referee" to 0.3,
        "cronista" to 0.5,
        "sculptor" to 1.1,
        "dramaturgo" to 0.8
    )

    val XP_THRESHOLDS = mapOf(
        1 to 0,
        2 to 300,
        3 to 900,
        4 to 2700,
        5 to 6500
    )
}
```

### 2. `Character.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/Character.kt`

```kotlin
package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Character(
    val name: String = "",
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
```

### 3. `Npc.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/Npc.kt`

```kotlin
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
```

### 4. `WorldState.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/WorldState.kt`

```kotlin
package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class WorldState(
    val currentLocation: String = "",
    val timeDay: Int = 1,
    val timeHour: Int = 12,
    val timePeriod: String = "morning",
    val weather: String = "clear",
    val companions: List<String> = emptyList(),
    val flags: Map<String, String> = emptyMap(),
    val economy: Map<String, String> = emptyMap()
)
```

### 5. `CombatState.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/CombatState.kt`

```kotlin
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
```

### 6. `Quest.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/Quest.kt`

```kotlin
package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Quest(
    val id: String = "",
    val title: String = "",
    val type: String = "side_quest",
    val description: String = "",
    val status: String = "inactive",
    val milestones: List<Milestone> = emptyList(),
    val discoveredMilestones: List<String> = emptyList(),
    val playerNotes: String = "",
    val rewards: QuestRewards = QuestRewards()
)

@Serializable
data class Milestone(
    val id: String = "",
    val description: String = "",
    val location: String = "",
    val completed: Boolean = false
)

@Serializable
data class QuestRewards(
    val xp: Int = 0,
    val gold: Int = 0,
    val items: List<String> = emptyList()
)
```

### 7. `Location.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/Location.kt`

```kotlin
package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Location(
    val id: String = "",
    val name: String = "",
    val type: String = "town",
    val description: String = "",
    val population: Int = 0,
    val notableFeatures: List<String> = emptyList(),
    val connections: Map<String, String> = emptyMap(),
    val npcsPresent: List<String> = emptyList(),
    val timeDependent: Map<String, TimeVariant> = emptyMap()
)

@Serializable
data class TimeVariant(
    val description: String = "",
    val npcsPresent: List<String> = emptyList()
)

@Serializable
data class DungeonRoom(
    val type: String = "dungeon_room",
    val dungeonId: String = "",
    val dungeonName: String = "",
    val roomNumber: Int = 1,
    val name: String = "",
    val description: String = "",
    val exits: Map<String, String?> = emptyMap(),
    val explored: Boolean = false,
    val features: List<String> = emptyList(),
    val encounter: DungeonEncounter? = null,
    val treasure: LootTable? = null,
    val defeated: Boolean = false,
    val looted: Boolean = false
)

@Serializable
data class DungeonEncounter(
    val type: String = "",
    val count: Int = 1,
    val description: String = ""
)
```

### 8. `Delta.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/Delta.kt`

```kotlin
package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Delta(
    val turn: Int = 0,
    val timestamp: String = "",
    val playerInput: String = "",
    val changes: Map<String, String> = emptyMap(),
    val agentsUsed: List<String> = emptyList()
)
```

### 9. `HistoryMessage.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/model/HistoryMessage.kt`

```kotlin
package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HistoryMessage(
    val agent: String = "",
    val role: String = "",
    val content: String = "",
    val toolCalls: List<ToolCallData>? = null
)

@Serializable
data class ToolCallData(
    val id: String = "",
    val type: String = "function",
    val function: FunctionCallData = FunctionCallData()
)

@Serializable
data class FunctionCallData(
    val name: String = "",
    val arguments: String = ""
)
```

---

## UTILIDADES

### 10. `DiceEngine.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/util/DiceEngine.kt`
**Referencia Python**: `../remake/utils/dice.py`

```kotlin
package com.dndaiengine.domain.util

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object DiceEngine {

    fun roll(expression: String): Map<String, Any> {
        val expr = expression.trim().lowercase()
        val hasAdvantage = expr.contains("advantage")
        val hasDisadvantage = expr.contains("disadvantage")
        val exprClean = expr
            .replace("(advantage)", "")
            .replace("(disadvantage)", "")
            .trim()

        val match = Regex("(\\d+)d(\\d+)(.*)").find(exprClean)
            ?: return mapOf("error" to "Invalid dice expression: $expression")

        val numDice = match.groupValues[1].toInt()
        val dieSize = match.groupValues[2].toInt()
        val modifierStr = match.groupValues[3].trim()

        var modifier = 0
        if (modifierStr.isNotEmpty()) {
            val modMatch = Regex("([+-]\\d+)").find(modifierStr)
            if (modMatch != null) {
                modifier = modMatch.groupValues[1].toInt()
            }
        }

        if (hasAdvantage || hasDisadvantage) {
            val rolls = listOf(
                Random.nextInt(1, dieSize + 1),
                Random.nextInt(1, dieSize + 1)
            )
            val selected = if (hasAdvantage) max(rolls[0], rolls[1]) else min(rolls[0], rolls[1])
            val total = selected + modifier
            return mapOf(
                "expression" to expression,
                "rolls" to rolls,
                "selected" to selected,
                "modifier" to modifier,
                "total" to total,
                "advantage" to hasAdvantage,
                "disadvantage" to hasDisadvantage
            )
        }

        val rolls = (1..numDice).map { Random.nextInt(1, dieSize + 1) }
        val total = rolls.sum() + modifier

        return mapOf(
            "expression" to expression,
            "rolls" to rolls,
            "modifier" to modifier,
            "total" to total,
            "advantage" to false,
            "disadvantage" to false
        )
    }

    fun skillCheck(
        modifier: Int = 0,
        dc: Int = 10,
        advantage: Boolean = false,
        disadvantage: Boolean = false
    ): Map<String, Any> {
        val expr = if (advantage) "1d20 (advantage)" else if (disadvantage) "1d20 (disadvantage)" else "1d20"
        val result = roll(expr)

        val rollValue = if (advantage || disadvantage) {
            result["selected"] as Int
        } else {
            (result["rolls"] as List<*>).first() as Int
        }

        val total = rollValue + modifier
        val success = total >= dc
        val critical = rollValue == 20
        val fumble = rollValue == 1

        val hint = when {
            critical -> "critical_success"
            fumble -> "critical_fail"
            success && total - dc <= 2 -> "narrow_success"
            !success && dc - total <= 2 -> "barely_failed"
            success -> "normal_success"
            else -> "normal_fail"
        }

        return mapOf(
            "roll" to rollValue,
            "modifier" to modifier,
            "total" to total,
            "dc" to dc,
            "success" to success,
            "critical" to critical,
            "fumble" to fumble,
            "narrative_hint" to hint
        )
    }

    fun attackRoll(
        attackerBonus: Int = 0,
        targetAc: Int = 10,
        damageDice: String = "1d6",
        advantage: Boolean = false,
        disadvantage: Boolean = false
    ): Map<String, Any> {
        val hitResult = skillCheck(attackerBonus, targetAc, advantage, disadvantage)

        if (!(hitResult["success"] as Boolean)) {
            return mapOf(
                "hit" to false,
                "attack_roll" to (hitResult["roll"] as Int),
                "attack_bonus" to attackerBonus,
                "attack_total" to (hitResult["total"] as Int),
                "target_ac" to targetAc,
                "damage" to 0,
                "narrative_hint" to (hitResult["narrative_hint"] as String)
            )
        }

        val damageResult = roll(damageDice)
        return mapOf(
            "hit" to true,
            "attack_roll" to (hitResult["roll"] as Int),
            "attack_bonus" to attackerBonus,
            "attack_total" to (hitResult["total"] as Int),
            "target_ac" to targetAc,
            "damage_rolls" to (damageResult["rolls"] as List<*>),
            "damage_modifier" to (damageResult["modifier"] as Int),
            "damage_total" to (damageResult["total"] as Int),
            "critical" to (hitResult["critical"] as Boolean),
            "narrative_hint" to (hitResult["narrative_hint"] as String)
        )
    }

    fun savingThrow(
        modifier: Int = 0,
        dc: Int = 10,
        advantage: Boolean = false,
        disadvantage: Boolean = false
    ): Map<String, Any> {
        return skillCheck(modifier, dc, advantage, disadvantage)
    }
}
```

### 11. `ToonTranslator.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/util/ToonTranslator.kt`
**Referencia Python**: `../remake/utils/toon.py`

```kotlin
package com.dndaiengine.domain.util

object ToonTranslator {

    fun translateJson(data: Any?): String {
        if (data == null) return ""
        return jsonToToon(data, 0)
    }

    private fun cleanValue(value: Any?): String {
        if (value == null) return ""
        return when (value) {
            is Map<*, *> -> value.entries.joinToString(" | ") { "${it.key}: ${cleanValue(it.value)}" }
            is List<*> -> value.joinToString("; ") { cleanValue(it) }
            else -> value.toString().replace("\n", " ").replace(",", ";").trim()
        }
    }

    private fun jsonToToon(data: Any?, indentLevel: Int): String {
        val lines = mutableListOf<String>()
        val indent = "  ".repeat(indentLevel)

        when (data) {
            is List<*> -> {
                if (data.isEmpty()) return ""
                val first = data.firstOrNull()
                if (first is Map<*, *> && isHomogeneous(data.filterIsInstance<Map<*, *>>())) {
                    val headers = data.filterIsInstance<Map<*, *>>()
                        .flatMap { it.keys }
                        .distinct()
                        .map { it.toString() }
                    lines.add("${indent}items#${headers.joinToString(",")}")
                    data.filterIsInstance<Map<*, *>>().forEach { item ->
                        val row = headers.map { cleanValue(item[it]) }
                        lines.add("$indent  ${row.joinToString(",")}")
                    }
                } else {
                    data.forEach { item ->
                        lines.add(jsonToToon(item, indentLevel))
                    }
                }
            }
            is Map<*, *> -> {
                data.forEach { (key, value) ->
                    val keyStr = key.toString()
                    if ((value is Map<*, *> || value is List<*>) && value != null &&
                        !((value is Map<*, *>) && value.isEmpty()) &&
                        !((value is List<*>) && value.isEmpty())) {
                        lines.add("$indent$keyStr:")
                        lines.add(jsonToToon(value, indentLevel + 1))
                    } else {
                        lines.add("$indent$keyStr: ${cleanValue(value)}")
                    }
                }
            }
            else -> lines.add("$indent${cleanValue(data)}")
        }

        return lines.joinToString("\n")
    }

    private fun isHomogeneous(data: List<Map<*, *>>): Boolean {
        if (data.size < 2) return false
        val keys1 = data[0].keys
        val keys2 = data[1].keys
        val intersection = keys1.intersect(keys2)
        return intersection.size.toDouble() / maxOf(keys1.size, keys2.size) > 0.5
    }
}
```

### 12. `NpcMerger.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/util/NpcMerger.kt`
**Referencia Python**: `../remake/utils/npc_merge.py`

```kotlin
package com.dndaiengine.domain.util

object NpcMerger {

    fun applyNpcDiff(npcData: Map<String, Any>, diff: Map<String, Any>): Map<String, Any> {
        val result = npcData.toMutableMap()

        if (diff.containsKey("relationship")) {
            val disposition = (result["disposition"] as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf()
            @Suppress("UNCHECKED_CAST")
            val relationship = diff["relationship"] as Map<String, Any>

            relationship.forEach { (target, changes) ->
                @Suppress("UNCHECKED_CAST")
                val targetDisposition = (disposition[target] as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf()
                @Suppress("UNCHECKED_CAST")
                val changesMap = changes as Map<String, Any>

                changesMap.forEach { (stat, value) ->
                    if (stat != "reason" && value is Number) {
                        val current = (targetDisposition[stat] as? Number)?.toInt() ?: 0
                        targetDisposition[stat] = maxOf(-100, minOf(100, current + value.toInt()))
                    }
                }

                if (changesMap.containsKey("reason")) {
                    val history = (targetDisposition["history"] as? List<String>)?.toMutableList() ?: mutableListOf()
                    history.add(changesMap["reason"].toString())
                    targetDisposition["history"] = history
                }

                disposition[target] = targetDisposition
            }
            result["disposition"] = disposition
        }

        if (diff.containsKey("knowledge")) {
            val knowledge = (result["knowledge"] as? List<String>)?.toMutableList() ?: mutableListOf()
            @Suppress("UNCHECKED_CAST")
            val knowledgeDiff = diff["knowledge"] as Map<String, Any>

            (knowledgeDiff["added"] as? List<String>)?.forEach { item ->
                if (item !in knowledge) knowledge.add(item)
            }
            (knowledgeDiff["removed"] as? List<String>)?.forEach { item ->
                knowledge.remove(item)
            }
            result["knowledge"] = knowledge
        }

        if (diff.containsKey("emotions")) {
            result["emotions"] = diff["emotions"] as Any
        }

        if (diff.containsKey("secrets")) {
            val revealedSecrets = (result["revealed_secrets"] as? List<String>)?.toMutableList() ?: mutableListOf()
            @Suppress("UNCHECKED_CAST")
            val secretsDiff = diff["secrets"] as Map<String, Any>

            (secretsDiff["revealed_to_player"] as? List<String>)?.forEach { secret ->
                if (secret !in revealedSecrets) revealedSecrets.add(secret)
            }

            if (secretsDiff.containsKey("new_secret")) {
                val secrets = (result["secrets"] as? List<String>)?.toMutableList() ?: mutableListOf()
                val newSecret = secretsDiff["new_secret"].toString()
                if (newSecret !in secrets) secrets.add(newSecret)
                result["secrets"] = secrets
            }

            result["revealed_secrets"] = revealedSecrets
        }

        if (diff.containsKey("motivations")) {
            result["motivation_override"] = diff["motivations"] as Any
        }

        if (diff.containsKey("is_alive")) {
            result["is_alive"] = diff["is_alive"] as Any
        }

        if (diff.containsKey("conversation_memory")) {
            val memory = (result["conversation_memory"] as? List<Any>)?.toMutableList() ?: mutableListOf()
            (diff["conversation_memory"] as? List<*>)?.forEach { entry ->
                if (entry != null) memory.add(entry)
            }
            result["conversation_memory"] = memory
        }

        if (diff.containsKey("companion_memory")) {
            val memory = (result["companion_memory"] as? List<Any>)?.toMutableList() ?: mutableListOf()
            (diff["companion_memory"] as? List<*>)?.forEach { entry ->
                if (entry != null) memory.add(entry)
            }
            result["companion_memory"] = memory
        }

        return result
    }
}
```

---

## GAME ENGINE

### 13. `GameEngine.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/GameEngine.kt`
**Referencia Python**: `../remake/game_loop.py` clase `GameLoop`

```kotlin
package com.dndaiengine.domain.engine

import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.NpcRepository
import com.dndaiengine.data.repository.HistoryRepository
import com.dndaiengine.data.repository.DeltaRepository
import com.dndaiengine.domain.agents.*
import com.dndaiengine.domain.model.*
import com.dndaiengine.domain.util.ToonTranslator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameEngine @Inject constructor(
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository,
    private val historyRepository: HistoryRepository,
    private val deltaRepository: DeltaRepository,
    private val director: DirectorAgent,
    private val bard: BardAgent,
    private val actorConductor: ActorConductorAgent,
    private val actorIndividual: ActorIndividualAgent,
    private val referee: RefereeAgent,
    private val cronista: CronistaAgent,
    private val sculptor: SculptorAgent,
    private val dramaturgo: DramaturgoAgent
) {
    private var gameId: String = ""

    private val turnManager by lazy {
        TurnManager(this, director, bard, actorConductor, actorIndividual,
            referee, cronista, sculptor, dramaturgo, gameRepository,
            npcRepository, historyRepository, deltaRepository)
    }
    val combatManager by lazy { CombatManager(this, bard, referee, cronista, gameRepository, npcRepository, historyRepository, deltaRepository) }
    val dialogueManager by lazy { DialogueManager(this, actorIndividual, actorConductor, bard, referee, sculptor, cronista, gameRepository, npcRepository, historyRepository) }
    val dungeonManager by lazy { DungeonManager(this, bard, sculptor, gameRepository, historyRepository) }
    val questManager by lazy { QuestManager(this, bard, cronista, gameRepository, historyRepository) }
    val tradeManager by lazy { TradeManager(gameRepository, npcRepository) }
    val levelUpManager by lazy { LevelUpManager(gameRepository, referee, cronista) }
    val companionManager by lazy { CompanionManager(gameRepository, npcRepository) }
    val eventManager by lazy { EventManager(this, dramaturgo, bard, gameRepository, historyRepository) }

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    private val _displayText = MutableStateFlow("")
    val displayText: StateFlow<String> = _displayText.asStateFlow()

    private val _gameMode = MutableStateFlow(GameMode.NORMAL)
    val gameMode: StateFlow<GameMode> = _gameMode.asStateFlow()

    var npcCounter: Int = 0
        private set

    fun init(gameId: String) {
        this.gameId = gameId
        npcCounter = npcRepository.countTempNpcs(gameId)
    }

    fun getGameId(): String = gameId

    suspend fun processTurn(playerInput: String): String {
        return turnManager.processTurn(playerInput)
    }

    suspend fun processCombatTurn(playerInput: String): String {
        return combatManager.processCombatTurn(playerInput)
    }

    suspend fun processActorTurn(playerInput: String): String {
        return dialogueManager.processActorTurn(playerInput)
    }

    fun setGameMode(mode: GameMode) {
        _gameMode.value = mode
    }

    fun updateDisplayText(text: String) {
        _displayText.value = text
    }

    fun incrementNpcCounter() {
        npcCounter++
    }

    suspend fun renderOpeningScene(): String {
        return turnManager.renderOpeningScene()
    }
}

enum class GameMode {
    NORMAL, ACTOR, COMBAT, DUNGEON
}

data class GameState(
    val worldState: WorldState = WorldState(),
    val character: Character = Character(),
    val combatState: CombatState = CombatState(),
    val turnCount: Int = 0
)
```

### 14. `TurnManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/TurnManager.kt`
**Referencia Python**: `../remake/game_loop.py:_process_turn()`, `_execute_tool_call()`

```kotlin
package com.dndaiengine.domain.engine

import com.dndaiengine.data.repository.*
import com.dndaiengine.domain.agents.*
import com.dndaiengine.domain.model.*
import com.dndaiengine.domain.util.ToonTranslator
import kotlinx.serialization.json.Json
import javax.inject.Inject

class TurnManager @Inject constructor(
    private val engine: GameEngine,
    private val director: DirectorAgent,
    private val bard: BardAgent,
    private val actorConductor: ActorConductorAgent,
    private val actorIndividual: ActorIndividualAgent,
    private val referee: RefereeAgent,
    private val cronista: CronistaAgent,
    private val sculptor: SculptorAgent,
    private val dramaturgo: DramaturgoAgent,
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository,
    private val historyRepository: HistoryRepository,
    private val deltaRepository: DeltaRepository
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun processTurn(playerInput: String, resuming: Boolean = false): String {
        val gameId = engine.getGameId()

        if (!resuming) {
            historyRepository.addUserMessage(gameId, playerInput)
        }

        val maxIterations = 5
        var displayText = ""

        repeat(maxIterations) {
            val worldState = gameRepository.getWorldState(gameId) ?: return ""
            val enrichedState = enrichWorldState(worldState, gameId)
            val character = gameRepository.getGameCharacter(gameId) ?: return ""
            val companions = engine.companionManager.getCompanionIds()
            val history = historyRepository.getContextHistory(gameId, "director")

            val directorResponse = director.processTurn(
                playerInput, enrichedState, history, character, companions
            )
            val parsed = director.parseResponse(directorResponse)
            historyRepository.addAgentResponse(gameId, "director", parsed.content, directorResponse.toolCalls)

            if (!parsed.hasToolCalls) {
                return parsed.content
            }

            for (tc in parsed.toolCalls) {
                val result = executeToolCall(tc, playerInput)
                if (tc["name"] == "end_turn") {
                    return displayText.ifEmpty { result }
                }
                if (result.isNotEmpty()) {
                    displayText = result
                }
            }

            if (displayText.isNotEmpty()) {
                return displayText
            }
        }

        return ""
    }

    private suspend fun enrichWorldState(
        worldState: Map<String, Any>,
        gameId: String
    ): Map<String, Any> {
        val enriched = worldState.toMutableMap()
        val locationId = worldState["current_location"] as? String ?: ""

        if (locationId.isNotEmpty()) {
            val location = gameRepository.getLocation(gameId, locationId)
            if (location != null) {
                enriched["location_name"] = location["name"] ?: locationId
                enriched["location_description"] = location["description"] ?: ""
            }
            enriched["npcs_present"] = buildNpcsPresentProfiles(gameId, locationId)
        }

        @Suppress("UNCHECKED_CAST")
        val flags = (worldState["flags"] as? Map<String, Any>) ?: emptyMap()
        @Suppress("UNCHECKED_CAST")
        val startCtx = flags["start_context"] as? Map<String, Any>
        if (startCtx != null) {
            enriched["scene_context"] = startCtx["initial_context"] ?: ""
            enriched["starting_npc"] = startCtx["starting_npc"] ?: ""
        }

        enriched["active_quests"] = gameRepository.getActiveQuests(gameId)

        return enriched
    }

    private suspend fun buildNpcsPresentProfiles(gameId: String, locationId: String): List<Map<String, Any>> {
        val npcs = npcRepository.getNpcsByLocation(gameId, locationId)
        val companionIds = engine.companionManager.getCompanionIds()
        val profiles = mutableListOf<Map<String, Any>>()
        val seen = mutableSetOf<String>()

        npcs.filter { it["is_alive"] as? Boolean ?: true }.forEach { npc ->
            val id = npc["id"] as? String ?: return@forEach
            if (id !in seen) {
                seen.add(id)
                profiles.add(mapOf(
                    "id" to id,
                    "name" to (npc["name"] ?: ""),
                    "race" to (npc["race"] ?: ""),
                    "age" to (npc["age"] ?: ""),
                    "gender" to (npc["gender"] ?: ""),
                    "job" to (npc["job"] ?: ""),
                    "appearance" to (npc["appearance"] ?: ""),
                    "is_alive" to true,
                    "is_merchant" to (npc["shop_inventory"] != null),
                    "importance" to if (npc["is_companion"] as? Boolean == true) "high" else "medium"
                ))
            }
        }

        companionIds.forEach { cid ->
            if (cid !in seen) {
                seen.add(cid)
                val comp = npcRepository.getNpc(gameId, cid)
                if (comp != null && (comp["is_alive"] as? Boolean ?: true)) {
                    profiles.add(mapOf(
                        "id" to cid,
                        "name" to (comp["name"] ?: ""),
                        "race" to (comp["race"] ?: ""),
                        "age" to (comp["age"] ?: ""),
                        "gender" to (comp["gender"] ?: ""),
                        "job" to (comp["job"] ?: ""),
                        "appearance" to (comp["appearance"] ?: ""),
                        "is_alive" to true,
                        "importance" to "high"
                    ))
                }
            }
        }

        return profiles
    }

    suspend fun executeToolCall(toolCall: Map<String, Any>, playerInput: String): String {
        val name = toolCall["name"] as? String ?: return ""
        @Suppress("UNCHECKED_CAST")
        val args = (toolCall["arguments"] as? Map<String, Any>) ?: emptyMap()

        return when (name) {
            "narrate" -> handleNarrate(args, playerInput)
            "start_dialogue" -> handleStartDialogue(args, playerInput)
            "start_group_dialogue" -> handleStartGroupDialogue(args, playerInput)
            "resolve_action" -> handleResolveAction(args)
            "update_world" -> handleUpdateWorld(args)
            "create_npc" -> handleCreateNpc(args)
            "check_events" -> handleCheckEvents(args)
            "save_npc" -> handleSaveNpc(args)
            "initiate_combat" -> handleInitiateCombat(args)
            "manage_quest" -> handleManageQuest(args)
            "generate_dungeon" -> handleGenerateDungeon(args)
            "move_dungeon" -> handleMoveDungeon(args)
            "leave_dungeon" -> handleLeaveDungeon()
            "end_turn" -> ""
            else -> ""
        }
    }

    private suspend fun handleNarrate(args: Map<String, Any>, playerInput: String): String {
        val snapshot = args["snapshot"] as? String ?: ""
        val intent = args["intent"] as? String ?: "scene_description"
        val tone = args["tone"] as? String ?: "neutral"

        val bardResponse = bard.narrate(snapshot, intent, tone)
        val parsed = bard.parseResponse(bardResponse)
        historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)

        if (parsed.action == "escalate") {
            val escalateData = parsed.escalateData ?: emptyMap()
            val npcId = escalateData["npc_id"] as? String ?: ""
            val context = escalateData["context"] as? String ?: ""
            val group = escalateData["group"] as? Boolean ?: false

            return if (group) {
                handleStartGroupDialogue(mapOf(
                    "scene_context" to snapshot,
                    "npcs_present" to "",
                    "player_input" to context,
                    "companions" to engine.companionManager.getCompanionIds()
                ), context)
            } else {
                handleStartDialogue(mapOf(
                    "npc_id" to npcId,
                    "npc_profile" to getNpcProfileToon(npcId),
                    "conversation_context" to context
                ), context)
            }
        }

        return parsed.content
    }

    private suspend fun handleStartDialogue(args: Map<String, Any>, playerInput: String): String {
        return engine.dialogueManager.startDialogue(args, playerInput)
    }

    private suspend fun handleStartGroupDialogue(args: Map<String, Any>, playerInput: String): String {
        return engine.dialogueManager.startGroupDialogue(args, playerInput)
    }

    private suspend fun handleResolveAction(args: Map<String, Any>): String {
        val actionType = args["action_type"] as? String ?: "skill_check"
        val kwargs = mutableMapOf<String, Any>()

        when (actionType) {
            "skill_check", "saving_throw" -> {
                val ability = args["ability"] as? String ?: "athletics"
                val modifier = getAbilityModifier(ability)
                kwargs["modifier"] = modifier
                kwargs["dc"] = (args["dc"] as? Number)?.toInt() ?: 10
                kwargs["advantage"] = args["advantage"] as? Boolean ?: false
                kwargs["disadvantage"] = args["disadvantage"] as? Boolean ?: false
            }
            "attack" -> {
                kwargs["attacker_bonus"] = (args["attacker_bonus"] as? Number)?.toInt() ?: 0
                kwargs["target_ac"] = (args["target_ac"] as? Number)?.toInt() ?: 10
                kwargs["damage_dice"] = args["damage_dice"] as? String ?: "1d6"
                kwargs["advantage"] = args["advantage"] as? Boolean ?: false
                kwargs["disadvantage"] = args["disadvantage"] as? Boolean ?: false
            }
            "damage_roll" -> {
                kwargs["damage_dice"] = args["damage_dice"] as? String ?: "1d6"
            }
        }

        val result = referee.resolve(actionType, kwargs)
        val resultStr = referee.formatResult(result)
        val narrativeHint = if (actionType == "damage_roll") {
            "damage_result"
        } else {
            result["narrative_hint"] as? String ?: "normal_success"
        }

        val bardResponse = bard.narrateMechanicalResult(resultStr, narrativeHint)
        val parsed = bard.parseResponse(bardResponse)
        historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)

        return parsed.content
    }

    private suspend fun handleUpdateWorld(args: Map<String, Any>): String {
        return engine.questManager.handleUpdateWorld(args)
    }

    private suspend fun handleCreateNpc(args: Map<String, Any>): String {
        val context = args["context"] as? String ?: ""
        val locationId = args["location_id"] as? String ?: ""
        val role = args["role"] as? String ?: "civilian"
        val demographicContext = args["demographic_context"] as? String ?: ""

        val npcData = sculptor.createNpc(
            context = context,
            locationId = locationId,
            role = role,
            demographicContext = demographicContext,
            npcCounter = engine.npcCounter
        )

        if (npcData != null) {
            engine.incrementNpcCounter()
            val npcId = npcData["id"] as? String ?: "TEMP_${engine.npcCounter.toString().padStart(3, '0')}"
            npcRepository.saveTempNpc(engine.getGameId(), npcId, npcData, locationId)
            return ToonTranslator.translateJson(npcData)
        }

        return ""
    }

    private suspend fun handleCheckEvents(args: Map<String, Any>): String {
        return engine.eventManager.checkEvents(args)
    }

    private suspend fun handleSaveNpc(args: Map<String, Any>): String {
        val npcId = args["npc_id"] as? String ?: return ""
        if (npcRepository.isTemporary(engine.getGameId(), npcId)) {
            val newId = npcRepository.promoteToPermanent(engine.getGameId(), npcId)
            if (newId != null) {
                return "NPC $npcId permanentizado como $newId"
            }
        }
        return ""
    }

    private suspend fun handleInitiateCombat(args: Map<String, Any>): String {
        return engine.combatManager.initiateCombat(args)
    }

    private suspend fun handleManageQuest(args: Map<String, Any>): String {
        return engine.questManager.manageQuest(args)
    }

    private suspend fun handleGenerateDungeon(args: Map<String, Any>): String {
        return engine.dungeonManager.generateDungeon(args)
    }

    private suspend fun handleMoveDungeon(args: Map<String, Any>): String {
        return engine.dungeonManager.moveDungeon(args)
    }

    private suspend fun handleLeaveDungeon(): String {
        return engine.dungeonManager.leaveDungeon()
    }

    private suspend fun getNpcProfileToon(npcId: String): String {
        val npcData = npcRepository.getNpc(engine.getGameId(), npcId)
        return if (npcData != null) ToonTranslator.translateJson(npcData) else ""
    }

    private suspend fun getAbilityModifier(ability: String): Int {
        val character = gameRepository.getGameCharacter(engine.getGameId()) ?: return 0
        @Suppress("UNCHECKED_CAST")
        val stats = character["stats"] as? Map<String, Any> ?: return 0
        @Suppress("UNCHECKED_CAST")
        val attributes = stats["attributes"] as? Map<String, Any> ?: return 0

        val abilityMap = mapOf(
            "strength" to "strength", "dexterity" to "dexterity",
            "constitution" to "constitution", "intelligence" to "intelligence",
            "wisdom" to "wisdom", "charisma" to "charisma",
            "athletics" to "strength", "acrobatics" to "dexterity",
            "stealth" to "dexterity", "perception" to "wisdom",
            "persuasion" to "charisma", "deception" to "charisma",
            "intimidation" to "charisma", "insight" to "wisdom"
        )

        val attrName = abilityMap[ability] ?: ability
        val score = (attributes[attrName] as? Number)?.toInt() ?: 10
        var modifier = (score - 10) / 2

        @Suppress("UNCHECKED_CAST")
        val skillsProficient = character["skills_proficient"] as? List<String> ?: emptyList()
        if (ability in skillsProficient) {
            val profBonus = (stats["proficiency_bonus"] as? Number)?.toInt() ?: 2
            modifier += profBonus
        }

        return modifier
    }

    suspend fun renderOpeningScene(): String {
        val gameId = engine.getGameId()
        val worldState = gameRepository.getWorldState(gameId) ?: return ""
        @Suppress("UNCHECKED_CAST")
        val flags = (worldState["flags"] as? Map<String, Any>) ?: emptyMap()

        if (flags["opening_done"] == true) return ""

        @Suppress("UNCHECKED_CAST")
        val startCtx = flags["start_context"] as? Map<String, Any> ?: return ""
        val character = gameRepository.getGameCharacter(gameId) ?: return ""
        val locationId = worldState["current_location"] as? String ?: ""
        val location = gameRepository.getLocation(gameId, locationId)
        val npcsProfiles = buildNpcsPresentProfiles(gameId, locationId)

        val sceneContext = mapOf(
            "player" to mapOf(
                "name" to (character["name"] ?: ""),
                "race" to (character["race"] ?: ""),
                "class" to (character["class"] ?: ""),
                "level" to (character["level"] ?: 1),
                "background" to (character["background"] ?: "")
            ),
            "location" to mapOf(
                "name" to (location?.get("name") ?: locationId),
                "description" to (location?.get("description") ?: "")
            ),
            "time_day" to (worldState["time_day"] ?: 1),
            "time_hour" to (worldState["time_hour"] ?: 12),
            "weather" to (worldState["weather"] ?: "clear"),
            "npcs_present" to npcsProfiles,
            "initial_context" to (startCtx["initial_context"] ?: ""),
            "inciting_incident" to (startCtx["inciting_incident"] ?: ""),
            "narrative_goal" to (startCtx["narrative_goal"] ?: ""),
            "starting_npc" to (startCtx["starting_npc"] ?: ""),
            "opening_line" to (startCtx["opening_line"] ?: "")
        )

        val snapshot = ToonTranslator.translateJson(sceneContext)
        val bardResponse = bard.narrate(snapshot, "opening_scene", "neutral")
        val parsed = bard.parseResponse(bardResponse)

        historyRepository.addAgentResponse(gameId, "bard", parsed.content, bardResponse.toolCalls)
        gameRepository.setFlag(gameId, "opening_done", true)

        return parsed.content
    }
}
```

### 15. `CombatManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/CombatManager.kt`
**Referencia Python**: `../remake/game_loop.py:_start_combat()`, `_process_combat_turn()`, `_end_combat()`

```kotlin
package com.dndaiengine.domain.engine

import com.dndaiengine.data.repository.*
import com.dndaiengine.domain.agents.*
import com.dndaiengine.domain.model.*
import com.dndaiengine.domain.util.DiceEngine
import com.dndaiengine.domain.util.ToonTranslator
import kotlinx.serialization.json.Json
import javax.inject.Inject
import kotlin.random.Random

class CombatManager @Inject constructor(
    private val engine: GameEngine,
    private val bard: BardAgent,
    private val referee: RefereeAgent,
    private val cronista: CronistaAgent,
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository,
    private val historyRepository: HistoryRepository,
    private val deltaRepository: DeltaRepository
) {
    private val json = Json { ignoreUnknownKeys = true }
    private var combatState = CombatState()

    suspend fun initiateCombat(args: Map<String, Any>): String {
        val hostileNpcsStr = args["hostile_npcs"] as? String ?: "[]"
        val hostileTypesStr = args["hostile_types"] as? String ?: "[]"
        val context = args["context"] as? String ?: ""

        val hostileIds = try { json.decodeFromString<List<String>>(hostileNpcsStr) } catch (e: Exception) { emptyList() }
        val hostileTypes = try { json.decodeFromString<List<String>>(hostileTypesStr) } catch (e: Exception) { emptyList() }

        return startCombat(hostileIds, hostileTypes, context)
    }

    private suspend fun startCombat(hostileIds: List<String>, hostileTypes: List<String>, context: String): String {
        val gameId = engine.getGameId()
        val character = gameRepository.getGameCharacter(gameId) ?: return ""

        val combatants = mutableMapOf<String, Combatant>()
        combatants["player"] = buildCombatantStats("player", character)

        hostileIds.forEach { npcId ->
            val npc = npcRepository.getNpc(gameId, npcId)
            if (npc != null) {
                combatants[npcId] = buildCombatantStats(npcId, npc)
            }
        }

        val catalog = loadMonsterCatalog()
        hostileTypes.forEachIndexed { i, monsterType ->
            val template = catalog[monsterType]
            if (template != null) {
                val mId = "mon_${monsterType}_${i + 1}"
                combatants[mId] = Combatant(
                    id = mId,
                    name = template["name"] as? String ?: monsterType,
                    team = "enemy",
                    ac = (template["ac"] as? Number)?.toInt() ?: 10,
                    hpCurrent = (template["hp_max"] as? Number)?.toInt() ?: 7,
                    hpMax = (template["hp_max"] as? Number)?.toInt() ?: 7,
                    strMod = (template["str_mod"] as? Number)?.toInt() ?: 0,
                    dexMod = (template["dex_mod"] as? Number)?.toInt() ?: 0,
                    attackBonus = (template["attack_bonus"] as? Number)?.toInt() ?: 2,
                    weaponName = template["weapon_name"] as? String ?: "weapon",
                    weaponDamage = template["weapon_damage"] as? String ?: "1d6",
                    xp = (template["xp"] as? Number)?.toInt() ?: 50,
                    distanceToPlayer = "close"
                )
            }
        }

        engine.companionManager.getCompanionIds().forEach { compId ->
            val comp = npcRepository.getNpc(gameId, compId)
            if (comp != null) {
                combatants[compId] = buildCombatantStats(compId, comp, isCompanion = true)
            }
        }

        val initiative = combatants.map { (cid, stats) ->
            val dexMod = stats.dexMod
            val roll = Random.nextInt(1, 21) + dexMod
            cid to roll
        }.sortedByDescending { it.second }

        combatState = CombatState(
            active = true,
            round = 0,
            initiativeOrder = initiative.map { it.first },
            combatants = combatants
        )

        engine.setGameMode(GameMode.COMBAT)
        gameRepository.setFlag(gameId, "combat", mapOf("active" to true, "state" to combatState))

        val snapshot = ToonTranslator.translateJson(mapOf(
            "event" to "combat_start",
            "combatants" to combatants,
            "context" to context,
            "initiative_order" to combatState.initiativeOrder
        ))

        val bardResponse = bard.narrate(snapshot, "combat_result", "tense")
        val parsed = bard.parseResponse(bardResponse)
        historyRepository.addAgentResponse(gameId, "bard", parsed.content, bardResponse.toolCalls)

        return parsed.content
    }

    suspend fun processCombatTurn(playerInput: String): String {
        val gameId = engine.getGameId()
        historyRepository.addUserMessage(gameId, playerInput)

        combatState = combatState.copy(round = combatState.round + 1)

        val combatContext = buildCombatContext()
        val decisions = referee.decideRound(combatContext)

        val allNarration = mutableListOf<String>()

        @Suppress("UNCHECKED_CAST")
        val roundDecisions = decisions["round_decisions"] as? List<Map<String, Any>> ?: emptyList()
        for (decision in roundDecisions) {
            val resultText = executeCombatDecision(decision)
            if (resultText.isNotEmpty()) allNarration.add(resultText)
        }

        if (checkCombatEnd()) return endCombat()

        val playerAction = parsePlayerCombatAction(playerInput)
        if (playerAction != null) {
            val playerResult = executePlayerCombatAction(playerAction)
            if (playerResult.isNotEmpty()) allNarration.add(playerResult)
            if (checkCombatEnd()) return endCombat()
        }

        val tacticalNote = decisions["tactical_note"] as? String ?: ""
        val prompt = buildString {
            if (allNarration.isNotEmpty()) append(allNarration.joinToString("\n"))
            if (tacticalNote.isNotEmpty()) append("\n\n$tacticalNote")
            append("\n\n--- Ronda ${combatState.round} ---\n¿Que haces? (atacar, lanzar hechizo, moverte, usar objeto, ayudar, esquivar, huir)")
        }

        return prompt
    }

    private suspend fun executeCombatDecision(decision: Map<String, Any>): String {
        val cid = decision["combatant_id"] as? String ?: return ""
        val action = decision["action"] as? String ?: return ""
        val targetId = decision["target"] as? String ?: ""
        val move = decision["move"] as? String ?: "none"
        val weapon = decision["weapon"] as? String ?: ""

        val combatant = combatState.combatants[cid]?.toMutableMap() ?: return ""
        val combatantName = combatant["name"] as? String ?: cid
        var resultText = ""

        if (move != "none") {
            combatant["distance_to_player"] = move
            resultText += "$combatantName se mueve a distancia $move. "
        }

        if (action == "attack" && targetId.isNotEmpty()) {
            val attackerBonus = (combatant["attack_bonus"] as? Number)?.toInt() ?: 0
            val target = combatState.combatants[targetId] ?: return resultText
            val targetAc = target.ac
            val targetName = target.name
            val damageDice = combatant["weapon_damage"] as? String ?: "1d6"

            val atkResult = referee.resolve("attack", mapOf(
                "attacker_bonus" to attackerBonus,
                "target_ac" to targetAc,
                "damage_dice" to damageDice,
                "advantage" to (decision["advantage"] as? Boolean ?: false),
                "disadvantage" to (decision["disadvantage"] as? Boolean ?: false)
            ))

            if (atkResult["hit"] as? Boolean == true) {
                val dmg = (atkResult["damage_total"] as? Number)?.toInt() ?: 0
                val crit = if (atkResult["critical"] as? Boolean == true) "CRITICO " else ""
                resultText += "$combatantName ataca a $targetName con $weapon: $crit$dmg de dano. "
            } else {
                resultText += "$combatantName ataca a $targetName con $weapon: falla. "
            }
        }

        if (resultText.isNotEmpty()) {
            val bardResponse = bard.narrate(
                ToonTranslator.translateJson(mapOf("combat_action" to resultText)),
                "combat_result", "tense"
            )
            val parsed = bard.parseResponse(bardResponse)
            historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)
            return parsed.content
        }

        return ""
    }

    private fun checkCombatEnd(): Boolean {
        if (combatState.playerFled) return true
        val playerHp = combatState.combatants["player"]?.hpCurrent ?: 0
        if (playerHp <= 0) return true

        val enemiesAlive = combatState.combatants.values.filter {
            it.team == "enemy" && it.hpCurrent > 0 && !it.fleeing
        }
        return enemiesAlive.isEmpty()
    }

    private suspend fun endCombat(): String {
        val gameId = engine.getGameId()
        val playerFled = combatState.playerFled
        val playerHp = combatState.combatants["player"]?.hpCurrent ?: 1

        combatState.combatants.forEach { (cid, c) ->
            if (c.team == "enemy" && c.hpCurrent <= 0 && !cid.startsWith("mon_")) {
                npcRepository.updateNpc(gameId, cid, mapOf("is_alive" to false), isTemporary = false)
            }
        }

        var xpTotal = 0
        if (!playerFled && playerHp > 0) {
            combatState.combatants.values.filter { it.team == "enemy" && it.hpCurrent <= 0 }.forEach {
                xpTotal += it.xp
            }
        }

        val levelUpMsg = if (xpTotal > 0) engine.levelUpManager.awardXp(xpTotal) else ""

        engine.setGameMode(GameMode.NORMAL)
        combatState = CombatState()
        gameRepository.setFlag(gameId, "combat", null)

        val event = when {
            playerFled -> "player_fled"
            playerHp <= 0 -> "player_defeated"
            else -> "enemies_defeated"
        }

        val bardResponse = bard.narrate(
            ToonTranslator.translateJson(mapOf(
                "event" to event,
                "rounds" to combatState.round,
                "xp_gained" to xpTotal,
                "level_up" to levelUpMsg
            )),
            "combat_result", "tense"
        )
        val parsed = bard.parseResponse(bardResponse)
        historyRepository.addAgentResponse(gameId, "bard", parsed.content, bardResponse.toolCalls)

        val directorInput = "[FIN_COMBATE] El combate ha terminado. El jugador ${if (playerHp <= 0) "ha sido derrotado" else "sale victorioso"}."
        return engine.processTurn(directorInput)
    }

    private fun parsePlayerCombatAction(input: String): Map<String, Any>? {
        val lower = input.lowercase()

        val atkMatch = Regex("(?:ataco|golpeo|disparo)(?:\\s+(?:a|al|con|con\\s+mi)\\s+)?(.+)").find(lower)
        if (atkMatch != null) return mapOf("action" to "attack", "target_hint" to atkMatch.groupValues[1].trim())

        val spellMatch = Regex("(?:lanzo|conjuro|uso)\\s+(?:hechizo\\s+)?(.+)").find(lower)
        if (spellMatch != null) return mapOf("action" to "cast_spell", "spell_hint" to spellMatch.groupValues[1].trim())

        if (listOf("me muevo", "avanzo", "retrocedo", "me acerco", "me alejo").any { it in lower }) {
            val direction = if (listOf("avanzo", "me acerco").any { it in lower }) "near" else "far"
            return mapOf("action" to "move", "direction" to direction)
        }

        if (listOf("uso pocion", "bebo pocion", "tomo pocion").any { it in lower }) {
            return mapOf("action" to "use_item", "item" to "potion")
        }
        if ("ayudo" in lower) return mapOf("action" to "help")
        if ("esquivo" in lower || "me cubro" in lower) return mapOf("action" to "dodge")
        if ("huyo" in lower || "escapo" in lower) return mapOf("action" to "flee")

        return null
    }

    private suspend fun executePlayerCombatAction(action: Map<String, Any>): String {
        val playerStats = combatState.combatants["player"] ?: return ""
        var resultText = ""

        when (action["action"]) {
            "attack" -> {
                val targetHint = action["target_hint"] as? String ?: ""
                val targetId = findCombatTarget(targetHint)
                if (targetId == null) {
                    resultText = "No ves a '$targetHint' para atacar."
                } else {
                    val target = combatState.combatants[targetId] ?: return ""
                    resultText = doAttack("player", targetId, playerStats, target)
                }
            }
            "flee" -> {
                resultText = "Intentas huir del combate."
                combatState = combatState.copy(playerFled = true)
            }
            "dodge" -> {
                resultText = "Te preparas para esquivar ataques."
            }
            "move" -> {
                val direction = action["direction"] as? String ?: "near"
                resultText = "Te mueves a distancia $direction."
            }
            else -> resultText = "Accion no reconocida."
        }

        if (resultText.isNotEmpty()) {
            val bardResponse = bard.narrate(
                ToonTranslator.translateJson(mapOf("player_action" to resultText)),
                "combat_result", "tense"
            )
            val parsed = bard.parseResponse(bardResponse)
            historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)
            return parsed.content
        }

        return ""
    }

    private fun doAttack(attackerId: String, targetId: String, attacker: Combatant, target: Combatant): String {
        val attackerName = attacker.name
        val targetName = target.name
        val atkResult = referee.resolve("attack", mapOf(
            "attacker_bonus" to attacker.attackBonus,
            "target_ac" to target.ac,
            "damage_dice" to attacker.weaponDamage
        ))

        if (atkResult["hit"] as? Boolean == true) {
            val dmg = (atkResult["damage_total"] as? Number)?.toInt() ?: 0
            val crit = if (atkResult["critical"] as? Boolean == true) "CRITICO " else ""
            return "$attackerName ataca a $targetName: $crit$dmg de dano."
        }
        return "$attackerName ataca a $targetName: falla."
    }

    private fun findCombatTarget(hint: String): String? {
        val hintLower = hint.lowercase()
        return combatState.combatants.entries
            .filter { it.value.team != "player" && it.value.hpCurrent > 0 }
            .firstOrNull { (_, c) ->
                val nameLower = c.name.lowercase()
                hintLower in nameLower || nameLower in hintLower
            }?.key
    }

    private fun buildCombatantStats(cid: String, data: Map<String, Any>, isCompanion: Boolean = false): Combatant {
        if (cid == "player") {
            @Suppress("UNCHECKED_CAST")
            val stats = (data["stats"] as? Map<String, Any>) ?: emptyMap()
            @Suppress("UNCHECKED_CAST")
            val attributes = (stats["attributes"] as? Map<String, Any>) ?: emptyMap()
            val prof = (stats["proficiency_bonus"] as? Number)?.toInt() ?: 2
            val strMod = ((attributes["strength"] as? Number)?.toInt() ?: 10) - 10 / 2
            val dexMod = ((attributes["dexterity"] as? Number)?.toInt() ?: 10) - 10 / 2
            val chaMod = ((attributes["charisma"] as? Number)?.toInt() ?: 10) - 10 / 2
            @Suppress("UNCHECKED_CAST")
            val weapons = (data["weapons"] as? List<Map<String, Any>>) ?: emptyList()
            val weapon = weapons.firstOrNull() ?: mapOf("name" to "puño", "damage" to "1d4")

            return Combatant(
                id = "player",
                name = data["name"] as? String ?: "Jugador",
                team = "player",
                ac = (stats["ac"] as? Number)?.toInt() ?: 10,
                hpCurrent = ((stats["hp"] as? Map<*, *>)?.get("current") as? Number)?.toInt() ?: 10,
                hpMax = ((stats["hp"] as? Map<*, *>)?.get("max") as? Number)?.toInt() ?: 10,
                strMod = strMod,
                dexMod = dexMod,
                attackBonus = prof + maxOf(strMod, dexMod),
                weaponName = weapon["name"] as? String ?: "arma",
                weaponDamage = weapon["damage"] as? String ?: "1d6",
                spellAttackBonus = prof + chaMod,
                spellSaveDc = 8 + prof + chaMod,
                distanceToPlayer = "close"
            )
        }

        return Combatant(
            id = cid,
            name = data["name"] as? String ?: cid,
            team = if (isCompanion) "companion" else "enemy",
            ac = (data["ac"] as? Number)?.toInt() ?: 10,
            hpCurrent = (data["hp_current"] as? Number)?.toInt() ?: ((data["hp"] as? Map<*, *>)?.get("current") as? Number)?.toInt() ?: 10,
            hpMax = (data["hp_max"] as? Number)?.toInt() ?: ((data["hp"] as? Map<*, *>)?.get("max") as? Number)?.toInt() ?: 10,
            attackBonus = (data["attack_bonus"] as? Number)?.toInt() ?: 2,
            weaponName = data["weapon_name"] as? String ?: "weapon",
            weaponDamage = data["weapon_damage"] as? String ?: "1d6",
            distanceToPlayer = data["distance_to_player"] as? String ?: "close",
            isCompanion = isCompanion
        )
    }

    private fun buildCombatContext(): String {
        val worldState = mapOf<String, Any>()
        val context = mapOf(
            "combatants" to combatState.combatants.values.toList(),
            "round" to combatState.round,
            "environment" to mapOf("location" to "", "cover_available" to "tables and chairs"),
            "initiative_order" to combatState.initiativeOrder
        )
        return ToonTranslator.translateJson(context)
    }

    private suspend fun loadMonsterCatalog(): Map<String, Map<String, Any>> {
        // TODO: Cargar desde GameDataRepository
        return emptyMap()
    }
}
```

---

## MANAGERS RESTANTES (resumidos por brevedad)

### 16. `DialogueManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/DialogueManager.kt`
**Referencia Python**: `game_loop.py:_handle_start_dialogue()`, `_process_actor_turn()`, `_finish_actor_mode()`

Gestiona el modo de diálogo con NPCs. Incluye:
- `startDialogue()` - Inicia diálogo 1-a-1 con un NPC
- `startGroupDialogue()` - Inicia escena grupal
- `processActorTurn()` - Procesa turno en modo actor
- `finishActorMode()` - Cierra diálogo y vuelve a modo normal
- Manejo de `update_npc_diff`, `roll_dice`, `end_conversation`, `propose_trade`

### 17. `DungeonManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/DungeonManager.kt`
**Referencia Python**: `game_loop.py:_handle_generate_dungeon()`, `_handle_move_dungeon()`, `_handle_leave_dungeon()`

Gestiona mazmorras procedurales. Incluye:
- `generateDungeon()` - Crea mazmorra con Sculptor
- `moveDungeon()` - Mueve jugador entre salas
- `leaveDungeon()` - Sale de la mazmorra
- `saveDungeonRoom()` - Guarda sala en BD
- `markRoomDefeated()` - Marca sala como limpiada

### 18. `QuestManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/QuestManager.kt`
**Referencia Python**: `game_loop.py:_handle_manage_quest()`, `_complete_quest()`

Gestiona misiones. Incluye:
- `manageQuest()` - Activar, avanzar o completar misiones
- `completeQuest()` - Completar misión con recompensas
- `handleUpdateWorld()` - Actualizar estado del mundo vía Cronista
- `checkQuestMilestones()` - Verificar milestones automáticos

### 19. `TradeManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/TradeManager.kt`
**Referencia Python**: `game_loop.py:_execute_trade()`

Gestiona comercio. Incluye:
- `executeTrade()` - Comprar/vender items
- Validación de wallet, inventario, shop_inventory
- Actualización de inventarios de jugador y NPC

### 20. `LevelUpManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/LevelUpManager.kt`
**Referencia Python**: `game_loop.py:_award_xp()`, `_check_level_up()`, `_apply_level_up()`

Gestiona progresión. Incluye:
- `awardXp()` - Otorgar experiencia
- `checkLevelUp()` - Verificar subida de nivel
- `applyLevelUp()` - Aplicar mejoras (HP, spells, atributos)

### 21. `CompanionManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/CompanionManager.kt`
**Referencia Python**: `game_loop.py` clase `CompanionManager`

Gestiona compañeros. Incluye:
- `canRecruit()` - Verificar si se puede reclutar
- `recruit()` - Reclutar NPC como compañero
- `dismiss()` - Despedir compañero
- `getCompanionIds()` - Obtener IDs de compañeros
- `getCompanionsData()` - Obtener datos de compañeros

### 22. `EventManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/engine/EventManager.kt`
**Referencia Python**: `game_loop.py:_handle_check_events()`

Gestiona eventos contextuales. Incluye:
- `checkEvents()` - Verificar eventos durante transiciones
- Integración con Dramaturgo y Bard
- Escalado a Actor si hay NPCs involucrados
- Inicio de combate si el evento es de tipo combat

---

## Criterios de Aceptación

- [ ] Todos los domain models implementados con kotlinx.serialization
- [ ] DiceEngine funciona correctamente (skill_check, attack_roll, saving_throw, damage_roll)
- [ ] ToonTranslator comprime JSON a formato TOON
- [ ] NpcMerger aplica diffs correctamente
- [ ] GameEngine orquesta turnos completos
- [ ] CombatManager gestiona inicio, rondas y fin de combate
- [ ] DialogueManager gestiona diálogos 1-a-1 y grupales
- [ ] DungeonManager genera y navega mazmorras
- [ ] QuestManager gestiona activación y completado de misiones
- [ ] Los managers se comunican correctamente entre sí
- [ ] Tests unitarios para DiceEngine y NpcMerger

## Notas

1. **game_loop.py descompuesto**: Las 2344 líneas se dividen en 10 managers de ~100-300 líneas cada uno.

2. **Estado reactivo**: GameEngine usa `StateFlow` para que la UI reaccione a cambios de estado.

3. **Coroutines**: Todos los métodos que llaman a la API son `suspend functions`.

4. **Inyección**: GameEngine y managers usan `@Inject` para dependencias.

5. **Managers resumidos**: Los managers 16-22 están resumidos. Cada uno debe implementarse siguiendo el patrón de CombatManager y TurnManager, consultando el equivalente Python en `game_loop.py`.

6. **Config**: Las constantes de `Config.kt` reemplazan las de `config.py` del prototipo.
