package com.dndaiengine.domain.engine

import com.dndaiengine.data.local.daos.GameDataDao
import com.dndaiengine.data.repository.*
import com.dndaiengine.domain.agents.*
import com.dndaiengine.domain.model.*
import com.dndaiengine.domain.util.JsonParser
import com.dndaiengine.domain.util.ToonTranslator
import kotlinx.serialization.json.Json
import javax.inject.Inject
import kotlin.math.max
import kotlin.random.Random

class CombatManager @Inject constructor(
    private val engine: GameEngine,
    private val bard: BardAgent,
    private val referee: RefereeAgent,
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository,
    private val historyRepository: HistoryRepository,
    private val deltaRepository: DeltaRepository,
    private val gameDataDao: GameDataDao
) {
    private val json = Json { ignoreUnknownKeys = true }
    private var combatState = CombatState()
    private var monsterCatalogCache: Map<String, Map<String, Any>>? = null

    fun getCombatState(): CombatState = combatState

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
        val character = gameRepository.getGameCharacterData(gameId) ?: return ""
        val combatants = mutableMapOf<String, Combatant>()
        combatants["player"] = buildPlayerCombatant(character)

        hostileIds.forEach { npcId ->
            val npc = npcRepository.getNpcData(gameId, npcId)
            if (npc != null) combatants[npcId] = buildNpcCombatant(npcId, npc)
        }

        val catalog = loadMonsterCatalog()
        hostileTypes.forEachIndexed { i, monsterType ->
            val template = catalog[monsterType]
            if (template != null) {
                val mId = "mon_${monsterType}_${i + 1}"
                combatants[mId] = Combatant(
                    id = mId, name = template["name"] as? String ?: monsterType,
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

        engine.companionManager.getCompanionIds(gameId).forEach { compId ->
            val comp = npcRepository.getNpcData(gameId, compId)
            if (comp != null) combatants[compId] = buildNpcCombatant(compId, comp, isCompanion = true)
        }

        val initiative = combatants.map { (cid, stats) ->
            cid to (Random.nextInt(1, 21) + stats.dexMod)
        }.sortedByDescending { it.second }

        combatState = CombatState(
            active = true, round = 0,
            initiativeOrder = initiative.map { it.first },
            combatants = combatants
        )

        engine.setGameMode(GameMode.COMBAT)
        gameRepository.setFlag(gameId, "combat", mapOf("active" to true))

        val snapshot = ToonTranslator.translateJson(mapOf(
            "event" to "combat_start", "combatants" to combatants,
            "context" to context, "initiative_order" to combatState.initiativeOrder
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
            append("\n\n--- Ronda ${combatState.round} ---\n\u00BFQue haces? (atacar, lanzar hechizo, moverte, usar objeto, ayudar, esquivar, huir)")
        }
        return prompt
    }

    // ── Executing NPC combat decisions ──────────────────────────────────

    private suspend fun executeCombatDecision(decision: Map<String, Any>): String {
        val cid = decision["combatant_id"] as? String ?: return ""
        val action = decision["action"] as? String ?: return ""
        val targetId = decision["target"] as? String ?: ""
        val weapon = decision["weapon"] as? String ?: ""
        val combatant = combatState.combatants[cid] ?: return ""
        val combatantName = combatant.name
        var resultText = ""

        if (action == "attack" && targetId.isNotEmpty()) {
            val target = combatState.combatants[targetId] ?: return ""
            val atkResult = referee.resolve("attack", mapOf(
                "attacker_bonus" to combatant.attackBonus, "target_ac" to target.ac,
                "damage_dice" to combatant.weaponDamage
            ))
            if (atkResult["hit"] as? Boolean == true) {
                val dmg = (atkResult["damage_total"] as? Number)?.toInt() ?: 0
                val crit = if (atkResult["critical"] as? Boolean == true) "CRITICO " else ""
                resultText = "$combatantName ataca a ${target.name} con $weapon: $crit$dmg de dano."
                inflictDamage(targetId, dmg)
            } else {
                resultText = "$combatantName ataca a ${target.name} con $weapon: falla."
            }
        }

        if (action == "flee") {
            resultText = "$combatantName intenta huir."
            updateCombatant(cid) { it.copy(fleeing = true) }
        }

        if (resultText.isNotEmpty()) {
            val bardResponse = bard.narrate(
                ToonTranslator.translateJson(mapOf("combat_action" to resultText)), "combat_result", "tense"
            )
            val parsed = bard.parseResponse(bardResponse)
            historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)
            return parsed.content
        }
        return ""
    }

    // ── Player action parsing ───────────────────────────────────────────

    private fun parsePlayerCombatAction(input: String): Map<String, Any>? {
        val lower = input.lowercase()

        val spellMatch = Regex("(?:lanzo|conjuro|invoco|uso\\s+(?:el|la|mi)\\s+hechizo|uso\\s+magia)\\s+(.+)").find(lower)
        if (spellMatch != null) return mapOf("action" to "spell", "spell_hint" to spellMatch.groupValues[1].trim())

        val atkMatch = Regex("(?:ataco|golpeo|disparo)(?:\\s+(?:a|al|con|con\\s+mi)\\s+)?(.+)").find(lower)
        if (atkMatch != null) return mapOf("action" to "attack", "target_hint" to atkMatch.groupValues[1].trim())

        if (listOf("me muevo", "avanzo", "retrocedo", "me acerco", "me alejo").any { it in lower })
            return mapOf("action" to "move", "direction" to if (listOf("avanzo", "me acerco").any { it in lower }) "near" else "far")

        if (listOf("uso pocion", "bebo pocion", "tomo pocion", "uso item", "uso objeto").any { it in lower })
            return mapOf("action" to "use_item", "item" to "potion")

        if ("ayudo" in lower || "aplico primeros auxilios" in lower) return mapOf("action" to "help")
        if ("esquivo" in lower || "me cubro" in lower) return mapOf("action" to "dodge")
        if ("huyo" in lower || "escapo" in lower) return mapOf("action" to "flee")
        if ("me rindo" in lower) return mapOf("action" to "flee")
        return null
    }

    private suspend fun executePlayerCombatAction(action: Map<String, Any>): String {
        val playerStats = combatState.combatants["player"] ?: return ""
        var resultText = ""
        when (action["action"]) {
            "attack" -> {
                val targetHint = action["target_hint"] as? String ?: ""
                val targetId = findCombatTarget(targetHint)
                if (targetId == null) resultText = "No ves a '$targetHint' para atacar."
                else resultText = doAttack("player", targetId, playerStats, combatState.combatants[targetId] ?: return "")
            }
            "spell" -> {
                val spellHint = action["spell_hint"] as? String ?: ""
                resultText = executePlayerSpell(spellHint, playerStats)
            }
            "use_item" -> {
                resultText = executePlayerItem(action["item"] as? String ?: "potion", playerStats)
            }
            "flee" -> { resultText = "Intentas huir del combate."; combatState = combatState.copy(playerFled = true) }
            "dodge" -> resultText = "Te preparas para esquivar ataques."
            "help" -> resultText = "Te preparas para ayudar a un aliado."
            "move" -> resultText = "Te mueves a distancia ${action["direction"] as? String ?: "near"}."
            else -> resultText = "Accion no reconocida."
        }
        if (resultText.isNotEmpty()) {
            val bardResponse = bard.narrate(
                ToonTranslator.translateJson(mapOf("player_action" to resultText)), "combat_result", "tense"
            )
            val parsed = bard.parseResponse(bardResponse)
            historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)
            return parsed.content
        }
        return ""
    }

    // ── Player spell ────────────────────────────────────────────────────

    private fun executePlayerSpell(spellHint: String, playerStats: Combatant): String {
        if (playerStats.spellsKnown.isEmpty()) return "No conoces ningun hechizo."

        val hint = spellHint.trim().lowercase()
        val spell = playerStats.spellsKnown.firstOrNull {
            it.name.lowercase().contains(hint) || hint.contains(it.name.lowercase())
        } ?: return "No encuentras un hechizo llamado '$spellHint' entre los que conoces."

        if (spell.level > 0) {
            val slotKey = spell.level.toString()
            val slot = playerStats.spellSlots[slotKey]
            if (slot == null || slot.current <= 0) return "No te quedan slots de hechizo de nivel ${spell.level}."
            consumePlayerSpellSlot(slotKey)
        }

        return when (spell.type) {
            "spell_attack" -> executeSpellAttack(spell, playerStats)
            "heal", "healing" -> executeSpellHeal(spell, playerStats)
            else -> "Lanzas ${spell.name}. El efecto se manifiesta, pero no en combate directo."
        }
    }

    private fun executeSpellAttack(spell: Spell, playerStats: Combatant): String {
        val enemies = combatState.combatants.values.filter { it.team == "enemy" && it.hpCurrent > 0 }
        if (enemies.isEmpty()) return "Lanzas ${spell.name} pero no hay enemigos vivos."

        val target = enemies.random()
        val spellDamage = spell.damage.ifEmpty { "1d4" }
        val atkResult = referee.resolve("attack", mapOf(
            "attacker_bonus" to playerStats.spellAttackBonus,
            "target_ac" to target.ac,
            "damage_dice" to spellDamage
        ))
        if (atkResult["hit"] as? Boolean == true) {
            val dmg = (atkResult["damage_total"] as? Number)?.toInt() ?: 0
            inflictDamage(target.id, dmg)
            return "Lanzas ${spell.name} a ${target.name}: $dmg de dano magico."
        }
        return "Lanzas ${spell.name} a ${target.name}: falla el ataque magico."
    }

    private fun executeSpellHeal(spell: Spell, playerStats: Combatant): String {
        val healMatch = Regex("(\\d+)d(\\d+)(?:([-+]\\d+))?").find(spell.damage)
        val healAmt = if (healMatch != null) {
            val result = referee.resolve("damage_roll", mapOf("damage_dice" to spell.damage))
            (result["total"] as? Number)?.toInt() ?: 4
        } else {
            (spell.damage.toIntOrNull() ?: 4)
        }
        val newHp = minOf(playerStats.hpMax, playerStats.hpCurrent + healAmt)
        updateCombatant("player") { it.copy(hpCurrent = newHp) }
        return "Lanzas ${spell.name}: recuperas $healAmt HP (${newHp}/${playerStats.hpMax})."
    }

    // ── Player item ─────────────────────────────────────────────────────

    private suspend fun executePlayerItem(itemHint: String, playerStats: Combatant): String {
        val gameId = engine.getGameId()
        val character = gameRepository.getGameCharacterData(gameId) ?: return "No se encontraron tus datos."

        @Suppress("UNCHECKED_CAST")
        val inventory = character["inventory"] as? List<Map<String, Any>> ?: return "Tu inventario esta vacio."

        val hint = itemHint.trim().lowercase()
        val item = inventory.firstOrNull {
            (it["name"] as? String)?.lowercase()?.contains(hint) == true || hint.contains((it["name"] as? String)?.lowercase() ?: "")
        } ?: return "No tienes '$itemHint' en tu inventario."

        val effect = item["effect"] as? String ?: ""
        val quantity = (item["quantity"] as? Number)?.toInt() ?: 1
        val itemName = item["name"] as? String ?: "item"

        if (effect.startsWith("heal_")) {
            val healMatch = Regex("heal_(.+)").find(effect)
            val healDice = healMatch?.groupValues?.get(1) ?: "2d4"
            val result = referee.resolve("damage_roll", mapOf("damage_dice" to healDice))
            val healAmt = (result["total"] as? Number)?.toInt() ?: 4
            val newHp = minOf(playerStats.hpMax, playerStats.hpCurrent + healAmt)
            updateCombatant("player") { it.copy(hpCurrent = newHp) }
            consumeInventoryItem(gameId, inventory, itemName, quantity)
            return "Usas $itemName: recuperas $healAmt HP (${newHp}/${playerStats.hpMax})."
        }

        return "Usas $itemName pero no tiene efecto en combate."
    }

    private suspend fun consumeInventoryItem(
        gameId: String, inventory: List<Map<String, Any>>, itemName: String, quantity: Int
    ) {
        val updated = inventory.mapNotNull { item ->
            val name = item["name"] as? String ?: return@mapNotNull item
            if (name == itemName) {
                val qty = (item["quantity"] as? Number)?.toInt() ?: 1
                if (qty <= 1) null  // remove consumed item
                else item.toMutableMap().apply { this["quantity"] = qty - 1 }
            } else item
        }
        val character = gameRepository.getGameCharacterData(gameId) ?: return
        val mutable = character.toMutableMap()
        mutable["inventory"] = updated
        gameRepository.updateGameCharacterData(gameId, mutable)
    }

    // ── Attack ──────────────────────────────────────────────────────────

    private fun doAttack(attackerId: String, targetId: String, attacker: Combatant, target: Combatant): String {
        val atkResult = referee.resolve("attack", mapOf(
            "attacker_bonus" to attacker.attackBonus,
            "target_ac" to target.ac,
            "damage_dice" to attacker.weaponDamage
        ))
        if (atkResult["hit"] as? Boolean == true) {
            val dmg = (atkResult["damage_total"] as? Number)?.toInt() ?: 0
            val crit = if (atkResult["critical"] as? Boolean == true) "CRITICO " else ""
            inflictDamage(targetId, dmg)
            return "${attacker.name} ataca a ${target.name}: $crit${dmg} de dano."
        }
        return "${attacker.name} ataca a ${target.name}: falla."
    }

    // ── HP manipulation ─────────────────────────────────────────────────

    private fun inflictDamage(targetId: String, dmg: Int) {
        updateCombatant(targetId) { it.copy(hpCurrent = max(0, it.hpCurrent - dmg)) }
    }

    private fun updateCombatant(cid: String, transform: (Combatant) -> Combatant) {
        val existing = combatState.combatants[cid] ?: return
        combatState = combatState.copy(
            combatants = combatState.combatants + (cid to transform(existing))
        )
    }

    private fun consumePlayerSpellSlot(slotKey: String) {
        val player = combatState.combatants["player"] ?: return
        val slots = player.spellSlots.toMutableMap()
        val current = slots[slotKey] ?: return
        slots[slotKey] = current.copy(current = (current.current - 1).coerceAtLeast(0))
        combatState = combatState.copy(
            combatants = combatState.combatants + ("player" to player.copy(spellSlots = slots))
        )
    }

    // ── Combat state helpers ────────────────────────────────────────────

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
        var xpTotal = 0
        if (!playerFled && playerHp > 0) {
            combatState.combatants.values.filter {
                it.team == "enemy" && it.hpCurrent <= 0
            }.forEach { xpTotal += it.xp }
        }
        val levelUpMsg = if (xpTotal > 0) engine.levelUpManager.awardXp(xpTotal) else ""

        engine.setGameMode(GameMode.NORMAL)
        combatState = CombatState()
        gameRepository.setFlag(gameId, "combat", null)

        val event = when { playerFled -> "player_fled"; playerHp <= 0 -> "player_defeated"; else -> "enemies_defeated" }
        val bardResponse = bard.narrate(
            ToonTranslator.translateJson(mapOf(
                "event" to event, "rounds" to combatState.round,
                "xp_gained" to xpTotal, "level_up" to levelUpMsg
            )),
            "combat_result", "tense"
        )
        val parsed = bard.parseResponse(bardResponse)
        historyRepository.addAgentResponse(gameId, "bard", parsed.content, bardResponse.toolCalls)

        val directorInput = "[FIN_COMBATE] El combate ha terminado. El jugador ${if (playerHp <= 0) "ha sido derrotado" else "sale victorioso"}."
        return engine.processTurn(directorInput)
    }

    // ── Target finding ──────────────────────────────────────────────────

    private fun findCombatTarget(hint: String): String? {
        val hintLower = hint.lowercase()
        return combatState.combatants.entries
            .filter { it.value.team != "player" && it.value.hpCurrent > 0 }
            .firstOrNull { (_, c) -> val n = c.name.lowercase(); hintLower in n || n in hintLower }?.key
    }

    // ── Combatant builders ──────────────────────────────────────────────

    private fun buildPlayerCombatant(data: Map<String, Any>): Combatant {
        @Suppress("UNCHECKED_CAST")
        val stats = (data["stats"] as? Map<String, Any>) ?: emptyMap()
        @Suppress("UNCHECKED_CAST")
        val attributes = (stats["attributes"] as? Map<String, Any>) ?: emptyMap()
        val prof = (stats["proficiency_bonus"] as? Number)?.toInt() ?: 2
        val strScore = (attributes["strength"] as? Number)?.toInt() ?: 10
        val dexScore = (attributes["dexterity"] as? Number)?.toInt() ?: 10
        val chaScore = (attributes["charisma"] as? Number)?.toInt() ?: 10
        val strMod = (strScore - 10) / 2
        val dexMod = (dexScore - 10) / 2
        val chaMod = (chaScore - 10) / 2
        @Suppress("UNCHECKED_CAST")
        val weapons = (data["weapons"] as? List<Map<String, Any>>) ?: emptyList()
        val weapon = weapons.firstOrNull() ?: mapOf("name" to "pu\u00F1o", "damage" to "1d4")
        @Suppress("UNCHECKED_CAST")
        val spellsRaw = data["spells_known"] as? List<Map<String, Any>> ?: emptyList()
        val spells = spellsRaw.mapNotNull { s ->
            Spell(
                name = s["name"] as? String ?: "",
                level = (s["level"] as? Number)?.toInt() ?: 0,
                damage = s["damage"] as? String ?: "0",
                type = s["type"] as? String ?: "utility",
                range = s["range"] as? String ?: "close",
                save = s["save"] as? String
            )
        }
        @Suppress("UNCHECKED_CAST")
        val rawSlots = (stats["spell_slots"] as? Map<String, Map<String, Any>>) ?: emptyMap()
        val slots = rawSlots.mapValues { (_, v) ->
            SpellSlot(
                max = (v["max"] as? Number)?.toInt() ?: 0,
                current = (v["current"] as? Number)?.toInt() ?: 0
            )
        }
        return Combatant(
            id = "player", name = data["name"] as? String ?: "Jugador", team = "player",
            ac = (stats["ac"] as? Number)?.toInt() ?: 10,
            hpCurrent = ((stats["hp"] as? Map<*, *>)?.get("current") as? Number)?.toInt() ?: 10,
            hpMax = ((stats["hp"] as? Map<*, *>)?.get("max") as? Number)?.toInt() ?: 10,
            strMod = strMod, dexMod = dexMod,
            attackBonus = prof + maxOf(strMod, dexMod),
            weaponName = weapon["name"] as? String ?: "arma",
            weaponDamage = weapon["damage"] as? String ?: "1d6",
            spellAttackBonus = prof + chaMod,
            spellSaveDc = 8 + prof + chaMod,
            spellsKnown = spells,
            spellSlots = slots,
            distanceToPlayer = "close"
        )
    }

    private fun buildNpcCombatant(cid: String, data: Map<String, Any>, isCompanion: Boolean = false): Combatant {
        return Combatant(
            id = cid, name = data["name"] as? String ?: cid,
            team = if (isCompanion) "companion" else "enemy",
            ac = (data["ac"] as? Number)?.toInt() ?: 10,
            hpCurrent = (data["hp_current"] as? Number)?.toInt()
                ?: ((data["hp"] as? Map<*, *>)?.get("current") as? Number)?.toInt() ?: 10,
            hpMax = (data["hp_max"] as? Number)?.toInt()
                ?: ((data["hp"] as? Map<*, *>)?.get("max") as? Number)?.toInt() ?: 10,
            attackBonus = (data["attack_bonus"] as? Number)?.toInt() ?: 2,
            weaponName = data["weapon_name"] as? String ?: "weapon",
            weaponDamage = data["weapon_damage"] as? String ?: "1d6",
            distanceToPlayer = data["distance_to_player"] as? String ?: "close",
            isCompanion = isCompanion
        )
    }

    private fun buildCombatContext(): String {
        return ToonTranslator.translateJson(mapOf(
            "combatants" to combatState.combatants.values.toList(),
            "round" to combatState.round,
            "initiative_order" to combatState.initiativeOrder
        ))
    }

    private suspend fun loadMonsterCatalog(): Map<String, Map<String, Any>> {
        monsterCatalogCache?.let { return it }
        val monsters = gameDataDao.getAllMonsters()
        val typed = monsters.mapNotNull { entity ->
            val id = entity.id
            val parsed = JsonParser.decodeDynamicMap(entity.data) ?: return@mapNotNull null
            id to parsed
        }.toMap()
        monsterCatalogCache = typed
        return typed
    }
}
