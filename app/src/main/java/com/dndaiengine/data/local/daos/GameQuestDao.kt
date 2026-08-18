package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameQuestEntity

@Dao
interface GameQuestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quest: GameQuestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quests: List<GameQuestEntity>)

    @Query("SELECT data FROM game_quests WHERE gameId = :gameId AND questId = :questId")
    suspend fun getQuest(gameId: String, questId: String): String?

    @Query("SELECT * FROM game_quests WHERE gameId = :gameId")
    suspend fun getAllQuests(gameId: String): List<GameQuestEntity>

    @Query("SELECT * FROM game_quests WHERE gameId = :gameId AND json_extract(data, '$.status') = 'active'")
    suspend fun getActiveQuests(gameId: String): List<GameQuestEntity>

    @Query("UPDATE game_quests SET data = :data WHERE gameId = :gameId AND questId = :questId")
    suspend fun updateQuest(gameId: String, questId: String, data: String)

    @Query("DELETE FROM game_quests WHERE gameId = :gameId")
    suspend fun deleteByGame(gameId: String)
}
