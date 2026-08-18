package com.dndaiengine.domain.engine

import com.dndaiengine.data.local.daos.GameDataDao
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.domain.agents.CronistaAgent
import com.dndaiengine.domain.agents.RefereeAgent
import com.dndaiengine.domain.model.Config
import com.dndaiengine.domain.util.JsonParser
import kotlinx.serialization.json.Json
import javax.inject.Inject
import kotlin.math.max

class LevelUpManager @Inject constructor(
    private val gameRepository: GameRepository,
    private val referee: RefereeAgent,
    private val cronista: CronistaAgent,
    private val gameDataDao: GameDataDao,
    private val engine: GameEngine
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun awardXp(amount: Int): String {
        val gameId = engine.getGameId()
        if (gameId.isEmpty()) return ""
        val character = gameRepository.getGameCharacterData(gameId) ?: return ""
        val mutable = character.toMutableMap()
        val currentXp = (mutable["experience"] as? Number)?.toInt() ?: 0
        val newXp = currentXp + amount
        mutable["experience"] = newXp
        gameRepository.updateGameCharacterData(gameId, mutable)

        val msg = "Ganaste $amount XP (total: $newXp)."
        val levelUpMsg = checkLevelUp(gameId)
        return if (levelUpMsg.isNotEmpty()) "$msg\n$levelUpMsg" else msg
    }

    suspend fun checkLevelUp(gameId: String): String {
        val character = gameRepository.getGameCharacterData(gameId) ?: return ""
        val currentLevel = (character["level"] as? Number)?.toInt() ?: 1
        val currentXp = (character["experience"] as? Number)?.toInt() ?: 0
        val messages = mutableListOf<String>()

        var level = currentLevel
        while (true) {
            val threshold = Config.XP_THRESHOLDS[level + 1] ?: break
            if (currentXp < threshold) break
            val msg = applyLevelUp(gameId, character, level + 1)
            if (msg.isNotEmpty()) messages.add(msg)
            level++
        }
        return messages.joinToString("\n")
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun applyLevelUp(
        gameId: String, character: Map<String, Any>, newLevel: Int
    ): String {
        val mutable = character.toMutableMap()
        val className = (mutable["class"] as? String) ?: (mutable["charClass"] as? String) ?: ""
        val classData = loadClassData(className)
        val currentLevel = (mutable["level"] as? Number)?.toInt() ?: 1
        mutable["level"] = newLevel

        val parts = mutableListOf("[NIVEL $newLevel]")

        if (classData != null) {
            applyProgression(mutable, classData, newLevel, parts)
        } else {
            parts.add("Subes a nivel $newLevel!")
        }

        gameRepository.updateGameCharacterData(gameId, mutable)
        return parts.joinToString(" ")
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun applyProgression(
        character: MutableMap<String, Any>,
        classData: Map<String, Any>,
        newLevel: Int,
        parts: MutableList<String>
    ) {
        val progression = classData["progression"] as? Map<String, Any> ?: return
        val levelData = progression[newLevel.toString()] as? Map<String, Any> ?: return

        val stats = (character["stats"] as? Map<String, Any>)?.toMutableMap()
            ?: mutableMapOf<String, Any>()

        // Proficiency bonus
        val newProf = (levelData["proficiency_bonus"] as? Number)?.toInt()
        if (newProf != null) {
            stats["proficiency_bonus"] = newProf
            parts.add("+${newProf} proficiency.")
        }

        // HP increase: roll hit dice + CON modifier
        val hitDice = classData["hit_dice"] as? String ?: "1d8"
        val attributes = (stats["attributes"] as? Map<String, Any>) ?: emptyMap()
        val conScore = (attributes["constitution"] as? Number)?.toInt() ?: 10
        val conMod = (conScore - 10) / 2
        val hpResult = referee.resolve("damage_roll", mapOf("damage_dice" to hitDice))
        val hpRoll = (hpResult["total"] as? Number)?.toInt() ?: 4
        val hpGain = max(1, hpRoll + conMod)

        val hpRaw = stats["hp"] as? Map<String, Any>
        val hp: MutableMap<String, Any> = mutableMapOf()
        hpRaw?.forEach { (k, v) -> hp[k] = v }
        if (hp.isEmpty()) {
            hp["max"] = 10
            hp["current"] = 10
        }
        val oldMax = (hp["max"] as? Number)?.toInt() ?: 10
        hp["max"] = oldMax + hpGain
        hp["current"] = oldMax + hpGain
        stats["hp"] = hp
        parts.add("+$hpGain HP (max ${hp["max"]}).")

        // Spell slots
        val newSlots = levelData["spell_slots"] as? Map<String, Any>
        if (newSlots != null) {
            val slots = mutableMapOf<String, Map<String, Any>>()
            newSlots.forEach { (level, count) ->
                val cnt = (count as? Number)?.toInt() ?: 0
                slots[level] = mapOf("max" to cnt, "current" to cnt)
            }
            stats["spell_slots"] = slots
            parts.add("Slots: $newSlots.")
        }

        // New spells
        val spellsLearned = levelData["spells_learned"] as? List<String>
        if (spellsLearned != null && spellsLearned.isNotEmpty()) {
            val spellsKnown = (character["spells_known"] as? List<Map<String, Any>>)?.toMutableList()
                ?: mutableListOf()
            spellsLearned.forEach { spellId ->
                val spellData = loadSpellData(spellId)
                if (spellData != null && spellsKnown.none {
                        (it["name"] as? String) == (spellData["name"] as? String)
                    }) {
                    spellsKnown.add(spellData)
                }
            }
            character["spells_known"] = spellsKnown
            parts.add("Aprendes: ${spellsLearned.joinToString(", ")}.")
        }

        // Ability score increase
        val abilityInc = levelData["ability_increase"] as? String
        if (abilityInc != null) {
            val primaryAbility = classData["primary_ability"] as? String
            if (primaryAbility != null && attributes[primaryAbility] != null) {
                val current = (attributes[primaryAbility] as? Number)?.toInt() ?: 10
                val attrs = attributes.toMutableMap()
                attrs[primaryAbility] = current + 2
                stats["attributes"] = attrs
                parts.add("+2 ${primaryAbility.replaceFirstChar { it.uppercase() }}.")
            }
        }

        character["stats"] = stats
    }

    private suspend fun loadClassData(className: String): Map<String, Any>? {
        val classId = className.lowercase().replace(" ", "_")
        val dataStr = gameDataDao.getClass(classId) ?: return null
        return JsonParser.decodeDynamicMap(dataStr)
    }

    private suspend fun loadSpellData(spellId: String): Map<String, Any>? {
        val dataStr = gameDataDao.getSpell(spellId) ?: return null
        return JsonParser.decodeDynamicMap(dataStr)
    }
}
