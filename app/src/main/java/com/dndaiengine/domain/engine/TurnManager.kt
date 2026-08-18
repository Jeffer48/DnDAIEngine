package com.dndaiengine.domain.engine

import com.dndaiengine.data.repository.*
import com.dndaiengine.domain.agents.*
import com.dndaiengine.domain.util.ToonTranslator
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
    suspend fun processTurn(playerInput: String, resuming: Boolean = false): String {
        val gameId = engine.getGameId()

        if (!resuming) {
            historyRepository.addUserMessage(gameId, playerInput)
        }

        val maxIterations = 5
        var displayText = ""

        repeat(maxIterations) {
            val worldState = gameRepository.getWorldStateMap(gameId)
                ?: return narrateFallback(playerInput)
            val enrichedState = enrichWorldState(worldState, gameId)
            val character = gameRepository.getGameCharacterData(gameId)
                ?: return narrateFallback(playerInput)
            val companions = engine.companionManager.getCompanionIds(gameId)
            val history = historyRepository.getContextHistory(gameId, "director")

            val directorResponse = try {
                director.processTurn(
                    playerInput, enrichedState, history, character, companions
                )
            } catch (e: Exception) {
                return narrateFallback(playerInput, enrichedState)
            }
            val parsed = director.parseResponse(directorResponse)
            historyRepository.addAgentResponse(gameId, "director", parsed.content, directorResponse.toolCalls)

            if (!parsed.hasToolCalls) {
                return narrateFallback(playerInput, enrichedState)
            }

            for (tc in parsed.toolCalls) {
                val result = executeToolCall(tc, playerInput)
                if (tc["name"] == "end_turn") {
                    return if (displayText.isNotEmpty()) displayText
                    else narrateFallback(playerInput, enrichedState)
                }
                if (result.isNotEmpty()) {
                    displayText = result
                }
            }

            if (displayText.isNotEmpty()) {
                return displayText
            }
        }

        return narrateFallback(playerInput)
    }

    /**
     * Último recurso: si el turno no produjo ninguna narración (el Director no
     * devolvió tool calls útiles, devolvió vacío o falló), el Bard narra el
     * input del jugador para que siempre haya una respuesta.
     */
    private suspend fun narrateFallback(
        playerInput: String,
        worldState: Map<String, Any>? = null
    ): String {
        val snapshot = ToonTranslator.translateJson(
            if (worldState != null) {
                mapOf("player_input" to playerInput, "world_state" to worldState)
            } else {
                mapOf("player_input" to playerInput)
            }
        )
        return try {
            val bardResponse = bard.narrate(snapshot, "action_result", "neutral")
            val parsed = bard.parseResponse(bardResponse)
            historyRepository.addAgentResponse(engine.getGameId(), "bard", parsed.content, bardResponse.toolCalls)
            parsed.content.ifBlank { playerInput }
        } catch (e: Exception) {
            playerInput
        }
    }

    private suspend fun enrichWorldState(
        worldState: Map<String, Any>,
        gameId: String
    ): Map<String, Any> {
        val enriched = worldState.toMutableMap()
        val locationId = worldState["current_location"] as? String ?: ""

        if (locationId.isNotEmpty()) {
            val location = gameRepository.getLocationData(gameId, locationId)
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

        enriched["active_quests"] = gameRepository.getActiveQuestsData(gameId)

        return enriched
    }

    private suspend fun buildNpcsPresentProfiles(gameId: String, locationId: String): List<Map<String, Any>> {
        val npcs = npcRepository.getNpcsByLocationData(gameId, locationId)
        val companionIds = engine.companionManager.getCompanionIds(gameId)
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
                val comp = npcRepository.getNpcData(gameId, cid)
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
                    "companions" to engine.companionManager.getCompanionIds(engine.getGameId())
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
        val worldEvents = gameRepository.getRecentWorldEvents(engine.getGameId(), 3)
        return engine.dialogueManager.startDialogue(args, playerInput, worldEvents)
    }

    private suspend fun handleStartGroupDialogue(args: Map<String, Any>, playerInput: String): String {
        val worldEvents = gameRepository.getRecentWorldEvents(engine.getGameId(), 3)
        return engine.dialogueManager.startGroupDialogue(args, playerInput, worldEvents)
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
        val npcData = npcRepository.getNpcData(engine.getGameId(), npcId)
        return if (npcData != null) ToonTranslator.translateJson(npcData) else ""
    }

    private suspend fun getAbilityModifier(ability: String): Int {
        val character = gameRepository.getGameCharacterData(engine.getGameId()) ?: return 0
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
        val worldState = gameRepository.getWorldStateMap(gameId) ?: return ""
        @Suppress("UNCHECKED_CAST")
        val flags = (worldState["flags"] as? Map<String, Any>) ?: emptyMap()

        if (flags["opening_done"] == true) return ""

        @Suppress("UNCHECKED_CAST")
        val startCtx = flags["start_context"] as? Map<String, Any> ?: return ""
        val character = gameRepository.getGameCharacterData(gameId) ?: return ""
        val locationId = worldState["current_location"] as? String ?: ""
        val location = gameRepository.getLocationData(gameId, locationId)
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
