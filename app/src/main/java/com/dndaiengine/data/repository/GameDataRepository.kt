package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.GameDataDao
import com.dndaiengine.data.local.entities.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameDataRepository @Inject constructor(
    private val gameDataDao: GameDataDao
) {
    suspend fun getClass(classId: String): String? = gameDataDao.getClass(classId)

    suspend fun getMonster(monsterId: String): String? = gameDataDao.getMonster(monsterId)

    suspend fun getAllMonsters(): List<GameMonsterEntity> = gameDataDao.getAllMonsters()

    suspend fun getWeapon(weaponId: String): String? = gameDataDao.getWeapon(weaponId)

    suspend fun getArmor(armorId: String): String? = gameDataDao.getArmor(armorId)

    suspend fun getSpell(spellId: String): String? = gameDataDao.getSpell(spellId)

    suspend fun getItem(itemId: String): String? = gameDataDao.getItem(itemId)
}
