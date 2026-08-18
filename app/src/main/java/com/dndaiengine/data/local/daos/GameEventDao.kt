package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameEventEntity

@Dao
interface GameEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: GameEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<GameEventEntity>)

    @Query("SELECT * FROM game_events WHERE gameId = :gameId")
    suspend fun getAllEvents(gameId: String): List<GameEventEntity>

    @Query("SELECT * FROM game_events WHERE gameId = :gameId AND eventId = :eventId")
    suspend fun getEvent(gameId: String, eventId: String): GameEventEntity?

    @Query("DELETE FROM game_events WHERE gameId = :gameId")
    suspend fun deleteByGame(gameId: String)
}
