package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.CharacterDao
import com.dndaiengine.data.local.entities.CharacterEntity
import com.dndaiengine.domain.model.Character
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CharacterRepository @Inject constructor(
    private val characterDao: CharacterDao
) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private fun generateId(): String = UUID.randomUUID().toString().take(12)

    suspend fun getCharacter(characterId: String): CharacterEntity? =
        characterDao.getCharacter(characterId)

    suspend fun getCharactersByUser(userId: String): List<CharacterEntity> =
        characterDao.getCharactersByUser(userId)

    suspend fun createCharacter(userId: String, name: String, data: Character): String {
        val id = generateId()
        characterDao.insert(CharacterEntity(id = id, userId = userId, name = name, data = json.encodeToString(data)))
        return id
    }

    suspend fun deleteCharacter(characterId: String) =
        characterDao.deleteCharacter(characterId)
}
