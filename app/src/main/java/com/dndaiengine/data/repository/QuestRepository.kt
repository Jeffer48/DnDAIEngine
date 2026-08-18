package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.GameQuestDao
import com.dndaiengine.data.local.entities.GameQuestEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestRepository @Inject constructor(
    private val questDao: GameQuestDao
) {
    suspend fun getQuest(gameId: String, questId: String): String? =
        questDao.getQuest(gameId, questId)

    suspend fun getAllQuests(gameId: String): List<GameQuestEntity> =
        questDao.getAllQuests(gameId)

    suspend fun getActiveQuests(gameId: String): List<GameQuestEntity> =
        questDao.getActiveQuests(gameId)

    suspend fun insertQuest(quest: GameQuestEntity) = questDao.insert(quest)

    suspend fun insertAllQuests(quests: List<GameQuestEntity>) = questDao.insertAll(quests)

    suspend fun updateQuest(gameId: String, questId: String, data: String) =
        questDao.updateQuest(gameId, questId, data)
}
