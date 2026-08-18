package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.CharacterEntity

@Dao
interface CharacterDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(character: CharacterEntity)

    @Query("SELECT * FROM characters WHERE id = :characterId")
    suspend fun getCharacter(characterId: String): CharacterEntity?

    @Query("SELECT * FROM characters WHERE userId = :userId")
    suspend fun getCharactersByUser(userId: String): List<CharacterEntity>

    @Query("DELETE FROM characters WHERE id = :characterId")
    suspend fun deleteCharacter(characterId: String)
}
