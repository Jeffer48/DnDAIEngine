package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameCharacterEntity

@Dao
interface GameCharacterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(character: GameCharacterEntity)

    @Query("SELECT data FROM game_character WHERE gameId = :gameId")
    suspend fun getGameCharacter(gameId: String): String?

    @Query("UPDATE game_character SET data = :data WHERE gameId = :gameId")
    suspend fun updateGameCharacter(gameId: String, data: String)

    @Query("DELETE FROM game_character WHERE gameId = :gameId")
    suspend fun deleteByGame(gameId: String)
}
