package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.GameDeltaDao
import com.dndaiengine.data.local.entities.GameDeltaEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeltaRepository @Inject constructor(
    private val deltaDao: GameDeltaDao
) {
    suspend fun saveDelta(delta: GameDeltaEntity) = deltaDao.insert(delta)

    suspend fun getRecentDeltas(gameId: String, limit: Int = 3): List<GameDeltaEntity> =
        deltaDao.getRecentDeltas(gameId, limit)

    suspend fun getMaxTurn(gameId: String): Int? = deltaDao.getMaxTurn(gameId)
}
