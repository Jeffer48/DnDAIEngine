package com.dndaiengine.domain.engine

import com.dndaiengine.data.remote.dto.ChatMessage
import com.dndaiengine.data.repository.*
import com.dndaiengine.domain.agents.*
import com.dndaiengine.domain.util.NpcMerger
import com.dndaiengine.domain.util.ToonTranslator
import javax.inject.Inject

class DialogueManager @Inject constructor(
    private val engine: GameEngine,
    private val actorIndividual: ActorIndividualAgent,
    private val actorConductor: ActorConductorAgent,
    private val bard: BardAgent,
    private val referee: RefereeAgent,
    private val sculptor: SculptorAgent,
    private val cronista: CronistaAgent,
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository,
    private val historyRepository: HistoryRepository
) {
    private var currentNpcId: String = ""
    private var turnCount: Int = 0

    suspend fun startDialogue(
        args: Map<String, Any>,
        playerInput: String,
        worldEvents: List<Map<String, Any>> = emptyList()
    ): String {
        var npcId = args["npc_id"] as? String ?: return ""
        val conversationContext = args["conversation_context"] as? String ?: ""
        val gameId = engine.getGameId()

        val (resolvedNpcId, npcProfile) = resolveNpcProfile(gameId, npcId, args["npc_profile"] as? String ?: "")
        npcId = resolvedNpcId

        currentNpcId = npcId
        turnCount = 1
        engine.setGameMode(GameMode.ACTOR)
        saveActorModeFlag()

        val enrichedContext = mapOf(
            "scene" to conversationContext,
            "player_profile" to buildPlayerVisibleProfile(gameId),
            "npc_profile" to npcProfile,
            "npcs_around" to buildNpcsPresentProfiles(gameId),
            "recent_player_messages" to getRecentPlayerMessages(gameId, 4),
            "world_events" to worldEvents
        )
        val contextToon = ToonTranslator.translateJson(enrichedContext)

        val response = actorIndividual.startDialogue(npcId, npcProfile, contextToon)
        historyRepository.addAgentResponse(gameId, "actor_individual", response.content, response.toolCalls)

        val parsed = actorIndividual.parseResponse(response)
        return when (parsed.action) {
            "end" -> finishActorMode(parsed)
            "roll_dice" -> handleDiceRoll(parsed)
            else -> {
                parsed.npcChanges?.let { applyNpcChanges(gameId, it) }
                parsed.content
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun startGroupDialogue(
        args: Map<String, Any>,
        playerInput: String,
        worldEvents: List<Map<String, Any>> = emptyList()
    ): String {
        val sceneContext = args["scene_context"] as? String ?: ""
        val npcsPresent = args["npcs_present"] as? String ?: ""
        val companions = (args["companions"] as? List<*>)?.map { it.toString() } ?: emptyList()
        val gameId = engine.getGameId()

        val playerProfile = ToonTranslator.translateJson(buildPlayerVisibleProfile(gameId))

        val response = actorConductor.manageScene(
            sceneContext = sceneContext,
            npcsPresent = npcsPresent,
            playerInput = playerInput,
            companions = companions,
            playerProfile = playerProfile,
            worldEvents = worldEvents
        )
        historyRepository.addAgentResponse(gameId, "actor_conductor", response.content, response.toolCalls)

        val parsed = actorConductor.parseResponse(response)
        var content = parsed.content

        for (delegation in parsed.delegations) {
            val npcId = delegation["npc_id"] as? String ?: continue
            val context = delegation["context"] as? String ?: ""

            val (resolvedId, resolvedProfile) = resolveNpcProfile(gameId, npcId, "")
            val enrichedContext = mapOf(
                "scene" to context,
                "player_profile" to buildPlayerVisibleProfile(gameId),
                "npc_profile" to resolvedProfile,
                "npcs_around" to buildNpcsPresentProfiles(gameId),
                "recent_player_messages" to getRecentPlayerMessages(gameId, 4),
                "world_events" to worldEvents
            )
            val contextToon = ToonTranslator.translateJson(enrichedContext)

            val actorResponse = actorIndividual.startDialogue(resolvedId, resolvedProfile, contextToon)
            historyRepository.addAgentResponse(gameId, "actor_individual", actorResponse.content, actorResponse.toolCalls)

            val actorParsed = actorIndividual.parseResponse(actorResponse)
            if (actorParsed.content.isNotEmpty()) {
                content = if (content.isEmpty()) actorParsed.content else "$content\n\n${actorParsed.content}"
            }
            actorParsed.npcChanges?.let { changes -> applyNpcChangesTo(gameId, resolvedId, changes) }
        }

        return content
    }

    suspend fun processActorTurn(playerInput: String): String {
        val gameId = engine.getGameId()
        historyRepository.addUserMessage(gameId, playerInput)

        if (playerWantsAction(playerInput)) {
            clearActorModeFlag()
            currentNpcId = ""
            turnCount = 0
            engine.setGameMode(GameMode.NORMAL)
            return engine.turnManager.processTurn(playerInput, resuming = true)
        }

        turnCount += 1
        saveActorModeFlag()

        val response = actorIndividual.continueDialogue(playerInput)
        historyRepository.addAgentResponse(gameId, "actor_individual", response.content, response.toolCalls)

        val parsed = actorIndividual.parseResponse(response)
        return when (parsed.action) {
            "end" -> finishActorMode(parsed)
            "roll_dice" -> handleDiceRoll(parsed)
            else -> {
                parsed.npcChanges?.let { applyNpcChanges(gameId, it) }
                parsed.content
            }
        }
    }

    private suspend fun handleDiceRoll(parsed: ActorIndividualParsedResponse): String {
        val expression = parsed.diceExpression ?: "1d20"
        val result = referee.resolve("dice_roll", mapOf("expression" to expression))
        val resultStr = referee.formatResult(result)

        val followUp = actorIndividual.continueDialogue("[RESULTADO DADOS: $resultStr]")
        historyRepository.addAgentResponse(engine.getGameId(), "actor_individual", followUp.content, followUp.toolCalls)

        val followParsed = actorIndividual.parseResponse(followUp)
        return when (followParsed.action) {
            "end" -> finishActorMode(followParsed)
            else -> {
                followParsed.npcChanges?.let { applyNpcChanges(engine.getGameId(), it) }
                followParsed.content
            }
        }
    }

    private suspend fun finishActorMode(parsed: ActorIndividualParsedResponse): String {
        engine.setGameMode(GameMode.NORMAL)

        val gameId = engine.getGameId()

        parsed.npcChanges?.let { applyNpcChanges(gameId, it) }

        if (parsed.important && currentNpcId.isNotEmpty() && npcRepository.isTemporary(gameId, currentNpcId)) {
            npcRepository.promoteToPermanent(gameId, currentNpcId)
        }

        val tradeResult = parsed.trade?.let { trade ->
            engine.tradeManager.executeTrade(trade + mapOf("game_id" to gameId))
        }

        val directorInput = buildString {
            append("[FIN_CONVERSACION] NPC: $currentNpcId. Resumen: ${parsed.summary}")
            if (parsed.npcChanges != null) append("\nCambios: ${parsed.npcChanges}")
            if (tradeResult != null) append("\n[TRADE]: $tradeResult")
            append("\nDuracion estimada: 10 min")
        }

        val worldState = gameRepository.getWorldStateMap(gameId)
        if (worldState != null) {
            val cronistaResult = cronista.processEvent(
                "dialogue_end",
                mapOf("npc_id" to currentNpcId, "summary" to parsed.summary, "important" to parsed.important),
                worldState = worldState
            )
            historyRepository.addAgentResponse(gameId, "cronista", cronistaResult.toString(), null)
            cronista.applyToWorld(gameId, currentNpcId, cronistaResult)
        }

        clearActorModeFlag()
        currentNpcId = ""
        turnCount = 0

        return engine.processTurn(directorInput)
    }

    private suspend fun applyNpcChanges(gameId: String, changes: Map<String, Any>) {
        applyNpcChangesTo(gameId, currentNpcId, changes)
    }

    private suspend fun applyNpcChangesTo(gameId: String, npcId: String, changes: Map<String, Any>) {
        if (npcId.isEmpty() || changes.isEmpty()) return
        val existing = npcRepository.getNpcData(gameId, npcId) ?: return
        val merged = try {
            NpcMerger.applyNpcDiff(existing, changes)
        } catch (e: Exception) {
            return
        }
        npcRepository.updateNpcData(gameId, npcId, merged)
    }

    private suspend fun resolveNpcProfile(
        gameId: String,
        npcId: String,
        fallbackProfile: String
    ): Pair<String, String> {
        val existing = npcRepository.getNpcData(gameId, npcId)
        if (existing != null) {
            return npcId to ToonTranslator.translateJson(existing)
        }

        val locationId = (gameRepository.getWorldStateMap(gameId)?.get("current_location") as? String) ?: ""
        val created = sculptor.createNpc(
            context = "NPC con ID $npcId no encontrado",
            locationId = locationId,
            npcCounter = engine.npcCounter
        )
        if (created != null) {
            engine.incrementNpcCounter()
            val newId = created["id"] as? String ?: npcId
            npcRepository.saveTempNpc(gameId, newId, created, locationId)
            return newId to ToonTranslator.translateJson(created)
        }
        return npcId to fallbackProfile
    }

    private suspend fun buildPlayerVisibleProfile(gameId: String): Map<String, Any> {
        val character = gameRepository.getGameCharacterData(gameId) ?: return emptyMap()
        val weapons = (character["weapons"] as? List<*>)
            ?.mapNotNull { (it as? Map<*, *>)?.get("name") as? String }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf("ninguna")
        val armor = (character["armor"] as? Map<*, *>)?.get("name") as? String ?: "sin armadura"
        return mapOf(
            "name" to (character["name"] ?: "Jugador"),
            "race" to (character["race"] ?: ""),
            "class" to (character["class"] ?: ""),
            "level" to (character["level"] ?: 1),
            "background" to (character["background"] ?: ""),
            "armor_visible" to armor,
            "weapons_visible" to weapons
        )
    }

    private suspend fun buildNpcsPresentProfiles(gameId: String): List<Map<String, Any>> {
        val locationId = (gameRepository.getWorldStateMap(gameId)?.get("current_location") as? String) ?: return emptyList()
        val npcs = npcRepository.getNpcsByLocationData(gameId, locationId)
        val companionIds = engine.companionManager.getCompanionIds(gameId)
        val profiles = mutableListOf<Map<String, Any>>()
        val seen = mutableSetOf<String>()

        npcs.filter { it["is_alive"] as? Boolean ?: true }.forEach { npc ->
            val id = npc["id"] as? String ?: return@forEach
            if (id !in seen) {
                seen.add(id)
                profiles.add(npcSummary(id, npc, npc["is_companion"] as? Boolean == true))
            }
        }
        companionIds.forEach { cid ->
            if (cid !in seen) {
                seen.add(cid)
                val comp = npcRepository.getNpcData(gameId, cid)
                if (comp != null && (comp["is_alive"] as? Boolean ?: true)) {
                    profiles.add(npcSummary(cid, comp, true))
                }
            }
        }
        return profiles
    }

    private fun npcSummary(id: String, npc: Map<String, Any>, isCompanion: Boolean): Map<String, Any> {
        return mapOf(
            "id" to id,
            "name" to (npc["name"] ?: ""),
            "race" to (npc["race"] ?: ""),
            "age" to (npc["age"] ?: ""),
            "gender" to (npc["gender"] ?: ""),
            "job" to (npc["job"] ?: ""),
            "appearance" to (npc["appearance"] ?: ""),
            "is_alive" to true,
            "is_merchant" to (npc["shop_inventory"] != null),
            "importance" to if (isCompanion) "high" else "medium"
        )
    }

    private suspend fun getRecentPlayerMessages(gameId: String, n: Int): List<String> {
        return historyRepository.getRecentHistoryAll(gameId, 30)
            .filter { it.role == "user" }
            .mapNotNull { it.content }
            .asReversed()
            .takeLast(n)
    }

    private suspend fun saveActorModeFlag() {
        gameRepository.setFlag(
            engine.getGameId(), "actor_mode", mapOf(
                "active" to true,
                "npc_id" to currentNpcId,
                "turn_count" to turnCount
            )
        )
    }

    private suspend fun clearActorModeFlag() {
        gameRepository.setFlag(engine.getGameId(), "actor_mode", null)
    }

    private fun playerWantsAction(playerInput: String): Boolean {
        val input = playerInput.lowercase()
        val keywords = listOf(
            "ataco", "peleo", "me defiendo", "saco mi", "desenvaino",
            "corro", "huyo", "escapo", "me voy", "salgo de",
            "busco", "registro", "abro la puerta", "entro a",
            "uso", "lanzo", "tomo la pocion", "bebo",
            "me escondo", "me agacho", "escalo", "salto",
            "empujo", "tiro de", "rompo",
            "lanzo hechizo", "conjuro", "me muevo", "avanzo", "retrocedo",
            "ayudo a", "esquivo", "me cubro"
        )
        return keywords.any { it in input }
    }

    suspend fun resumeActorMode() {
        val gameId = engine.getGameId()
        if (gameId.isEmpty()) return
        val worldState = gameRepository.getWorldStateMap(gameId) ?: return
        @Suppress("UNCHECKED_CAST")
        val flags = worldState["flags"] as? Map<String, Any> ?: return
        @Suppress("UNCHECKED_CAST")
        val actorMode = flags["actor_mode"] as? Map<String, Any> ?: return
        if (actorMode["active"] != true) return

        val npcId = actorMode["npc_id"] as? String ?: return
        currentNpcId = npcId
        turnCount = (actorMode["turn_count"] as? Number)?.toInt() ?: 0
        engine.setGameMode(GameMode.ACTOR)

        val history = historyRepository.getRecentHistoryAll(gameId, 30)
        val llmMessages = history
            .filter { it.role == "user" || it.agent == "actor_individual" }
            .asReversed()
            .takeLast(12)
            .mapNotNull { msg ->
                val content = msg.content ?: return@mapNotNull null
                ChatMessage(
                    role = if (msg.role == "assistant") "assistant" else "user",
                    content = content
                )
            }
        actorIndividual.setConversation(llmMessages)
    }
}
