package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameLocationEntity

@Dao
interface GameLocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(location: GameLocationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(locations: List<GameLocationEntity>)

    @Query("SELECT data FROM game_locations WHERE gameId = :gameId AND locationId = :locationId")
    suspend fun getLocation(gameId: String, locationId: String): String?

    @Query("SELECT * FROM game_locations WHERE gameId = :gameId")
    suspend fun getAllLocations(gameId: String): List<GameLocationEntity>

    @Query("UPDATE game_locations SET data = :data WHERE gameId = :gameId AND locationId = :locationId")
    suspend fun updateLocation(gameId: String, locationId: String, data: String)

    @Query("DELETE FROM game_locations WHERE gameId = :gameId")
    suspend fun deleteByGame(gameId: String)
}
