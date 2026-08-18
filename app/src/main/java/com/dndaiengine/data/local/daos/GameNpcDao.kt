package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameNpcEntity
import com.dndaiengine.data.local.entities.GameTemporalNpcEntity

@Dao
interface GameNpcDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNpc(npc: GameNpcEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNpcs(npcs: List<GameNpcEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemporalNpc(npc: GameTemporalNpcEntity)

    @Query("SELECT data FROM game_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun getNpc(gameId: String, npcId: String): String?

    @Query("SELECT data FROM game_temporal_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun getTemporalNpc(gameId: String, npcId: String): String?

    @Query("SELECT * FROM game_npcs WHERE gameId = :gameId AND locationId = :locationId")
    suspend fun getNpcsByLocation(gameId: String, locationId: String): List<GameNpcEntity>

    @Query("SELECT * FROM game_temporal_npcs WHERE gameId = :gameId AND locationId = :locationId")
    suspend fun getTemporalNpcsByLocation(gameId: String, locationId: String): List<GameTemporalNpcEntity>

    @Query("UPDATE game_npcs SET data = :data WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun updateNpc(gameId: String, npcId: String, data: String)

    @Query("UPDATE game_temporal_npcs SET data = :data WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun updateTemporalNpc(gameId: String, npcId: String, data: String)

    @Query("SELECT 1 FROM game_temporal_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun isTemporalNpc(gameId: String, npcId: String): Int?

    @Query("SELECT COUNT(*) FROM game_temporal_npcs WHERE gameId = :gameId")
    suspend fun countTemporalNpcs(gameId: String): Int

    @Query("SELECT * FROM game_temporal_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun getTemporalNpcWithLocation(gameId: String, npcId: String): GameTemporalNpcEntity?

    @Query("DELETE FROM game_temporal_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun deleteTemporalNpc(gameId: String, npcId: String)

    @Query("UPDATE game_npcs SET locationId = :locationId WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun updateNpcLocation(gameId: String, npcId: String, locationId: String)

    @Query("DELETE FROM game_npcs WHERE gameId = :gameId")
    suspend fun deleteNpcsByGame(gameId: String)

    @Query("DELETE FROM game_temporal_npcs WHERE gameId = :gameId")
    suspend fun deleteTemporalNpcsByGame(gameId: String)
}
