package com.dndaiengine.domain.engine

import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.HistoryRepository
import com.dndaiengine.domain.agents.BardAgent
import com.dndaiengine.domain.agents.CronistaAgent
import com.dndaiengine.domain.util.ToonTranslator
import javax.inject.Inject

class QuestManager @Inject constructor(
    private val engine: GameEngine,
    private val bard: BardAgent,
    private val cronista: CronistaAgent,
    private val gameRepository: GameRepository,
    private val historyRepository: HistoryRepository
) {
    suspend fun manageQuest(args: Map<String, Any>): String {
        val questId = args["quest_id"] as? String ?: return ""
        val action = args["action"] as? String ?: ""
        return when (action) {
            "activate" -> activateQuest(questId)
            "complete_milestone" -> completeMilestone(questId, args["milestone_id"] as? String ?: "")
            "complete" -> completeQuest(questId)
            else -> ""
        }
    }

    private suspend fun activateQuest(questId: String): String {
        val gameId = engine.getGameId()
        val questData = gameRepository.getQuestData(gameId, questId) ?: return "Mision no encontrada."
        val mutable = questData.toMutableMap()
        mutable["status"] = "active"
        gameRepository.updateQuestData(gameId, questId, mutable)
        return "Mision activada: ${mutable["title"] ?: questId}"
    }

    private suspend fun completeMilestone(questId: String, milestoneId: String): String {
        val gameId = engine.getGameId()
        val questData = gameRepository.getQuestData(gameId, questId) ?: return ""
        val mutable = questData.toMutableMap()
        @Suppress("UNCHECKED_CAST")
        val milestones = (mutable["milestones"] as? List<Map<String, Any>>)?.map { it.toMutableMap() } ?: return ""
        milestones.find { it["id"] == milestoneId }?.set("completed", true)
        mutable["milestones"] = milestones
        gameRepository.updateQuestData(gameId, questId, mutable)
        return "Milestone completado: $milestoneId"
    }

    private suspend fun completeQuest(questId: String): String {
        val gameId = engine.getGameId()
        val questData = gameRepository.getQuestData(gameId, questId) ?: return ""
        val mutable = questData.toMutableMap()
        mutable["status"] = "completed"
        gameRepository.updateQuestData(gameId, questId, mutable)

        @Suppress("UNCHECKED_CAST")
        val rewards = mutable["rewards"] as? Map<String, Any>
        val xp = (rewards?.get("xp") as? Number)?.toInt() ?: 0
        val gold = (rewards?.get("gold") as? Number)?.toInt() ?: 0
        if (xp > 0) engine.levelUpManager.awardXp(xp)
        if (gold > 0) awardGold(gameId, gold)

        return "Mision completada: ${mutable["title"] ?: questId}"
    }

    private suspend fun awardGold(gameId: String, amount: Int) {
        val character = gameRepository.getGameCharacterData(gameId) ?: return
        val mutable = character.toMutableMap()
        @Suppress("UNCHECKED_CAST")
        val wallet = (mutable["wallet"] as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf<String, Any>()
        val currentGold = (wallet["gold"] as? Number)?.toInt() ?: 0
        wallet["gold"] = currentGold + amount
        mutable["wallet"] = wallet
        gameRepository.updateGameCharacterData(gameId, mutable)
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun handleUpdateWorld(args: Map<String, Any>): String {
        val gameId = engine.getGameId()
        val worldState = gameRepository.getWorldStateMap(gameId) ?: return ""
        val turn = gameRepository.getMaxTurn(gameId) ?: 0

        val changes = args["changes"] as? Map<String, Any> ?: emptyMap()
        val delta = cronista.applyChanges(changes, worldState, turn + 1)
        val newState = cronista.applyDeltaToState(worldState, delta)

        gameRepository.updateWorldStateFromMap(gameId, newState)
        return ""
    }
}
