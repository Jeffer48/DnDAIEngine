package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(game: GameEntity)

    @Query("SELECT * FROM games WHERE id = :gameId")
    suspend fun getGame(gameId: String): GameEntity?

    @Query("SELECT * FROM games WHERE userId = :userId")
    fun getGamesByUser(userId: String): Flow<List<GameEntity>>

    @Query("UPDATE games SET turnCount = turnCount + 1 WHERE id = :gameId")
    suspend fun incrementTurn(gameId: String)

    @Query("UPDATE games SET gameDay = :day WHERE id = :gameId")
    suspend fun updateGameDay(gameId: String, day: Int)

    @Query("DELETE FROM games WHERE id = :gameId")
    suspend fun deleteGame(gameId: String)
}
