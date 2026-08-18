package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.*

@Dao
interface GameDataDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClass(gameClass: GameClassEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMonster(monster: GameMonsterEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWeapon(weapon: GameWeaponEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArmor(armor: GameArmorEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSpell(spell: GameSpellEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: GameItemEntity)

    @Query("SELECT data FROM game_classes WHERE id = :classId OR name = :classId")
    suspend fun getClass(classId: String): String?

    @Query("SELECT data FROM game_monsters WHERE id = :monsterId")
    suspend fun getMonster(monsterId: String): String?

    @Query("SELECT * FROM game_monsters")
    suspend fun getAllMonsters(): List<GameMonsterEntity>

    @Query("SELECT data FROM game_weapons WHERE id = :weaponId")
    suspend fun getWeapon(weaponId: String): String?

    @Query("SELECT data FROM game_armor WHERE id = :armorId")
    suspend fun getArmor(armorId: String): String?

    @Query("SELECT data FROM game_spells WHERE id = :spellId")
    suspend fun getSpell(spellId: String): String?

    @Query("SELECT data FROM game_items WHERE id = :itemId")
    suspend fun getItem(itemId: String): String?
}
