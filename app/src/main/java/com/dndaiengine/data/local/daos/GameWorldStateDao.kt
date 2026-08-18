package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameWorldStateEntity

@Dao
interface GameWorldStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(state: GameWorldStateEntity)

    @Query("SELECT * FROM game_world_state WHERE gameId = :gameId")
    suspend fun getWorldState(gameId: String): GameWorldStateEntity?

    @Query("DELETE FROM game_world_state WHERE gameId = :gameId")
    suspend fun deleteByGame(gameId: String)

    @Query("""
        UPDATE game_world_state SET 
            currentLocation = COALESCE(:currentLocation, currentLocation),
            timeDay = COALESCE(:timeDay, timeDay),
            timeHour = COALESCE(:timeHour, timeHour),
            timePeriod = COALESCE(:timePeriod, timePeriod),
            weather = COALESCE(:weather, weather),
            companions = COALESCE(:companions, companions),
            flags = COALESCE(:flags, flags),
            economy = COALESCE(:economy, economy)
        WHERE gameId = :gameId
    """)
    suspend fun updateWorldState(
        gameId: String,
        currentLocation: String? = null,
        timeDay: Int? = null,
        timeHour: Int? = null,
        timePeriod: String? = null,
        weather: String? = null,
        companions: String? = null,
        flags: String? = null,
        economy: String? = null
    )
}
