package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameDeltaEntity

@Dao
interface GameDeltaDao {
    @Insert
    suspend fun insert(delta: GameDeltaEntity)

    @Query("SELECT * FROM game_deltas WHERE gameId = :gameId ORDER BY turn DESC LIMIT :limit")
    suspend fun getRecentDeltas(gameId: String, limit: Int = 3): List<GameDeltaEntity>

    @Query("SELECT MAX(turn) FROM game_deltas WHERE gameId = :gameId")
    suspend fun getMaxTurn(gameId: String): Int?

    @Query("DELETE FROM game_deltas WHERE gameId = :gameId")
    suspend fun deleteByGame(gameId: String)
}
