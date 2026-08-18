package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameHistoryEntity

@Dao
interface GameHistoryDao {
    @Insert
    suspend fun insert(message: GameHistoryEntity)

    @Query("SELECT * FROM game_history WHERE gameId = :gameId AND agent = :agent ORDER BY id ASC")
    suspend fun getHistory(gameId: String, agent: String): List<GameHistoryEntity>

    @Query("SELECT * FROM game_history WHERE gameId = :gameId ORDER BY id ASC")
    suspend fun getAllHistory(gameId: String): List<GameHistoryEntity>

    @Query("SELECT * FROM game_history WHERE gameId = :gameId AND agent = :agent ORDER BY id DESC LIMIT :limit")
    suspend fun getHistoryWithLimit(gameId: String, agent: String, limit: Int): List<GameHistoryEntity>

    @Query("SELECT * FROM game_history WHERE gameId = :gameId ORDER BY id DESC LIMIT :limit")
    suspend fun getRecentHistoryAll(gameId: String, limit: Int = 10): List<GameHistoryEntity>

    @Query("DELETE FROM game_history WHERE gameId = :gameId AND agent = :agent")
    suspend fun clearHistory(gameId: String, agent: String)

    @Query("DELETE FROM game_history WHERE gameId = :gameId")
    suspend fun clearAllHistory(gameId: String)
}
