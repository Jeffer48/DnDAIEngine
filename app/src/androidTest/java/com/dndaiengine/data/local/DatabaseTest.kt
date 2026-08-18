package com.dndaiengine.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dndaiengine.data.local.daos.GameDao
import com.dndaiengine.data.local.entities.GameEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var gameDao: GameDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        gameDao = db.gameDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndGetGame() = runBlocking {
        val game = GameEntity(
            id = "test_game",
            userId = "test_user",
            campaignId = "sunless_citadel",
            characterId = "char_001",
            name = "Test Game",
            turnCount = 0,
            gameDay = 1
        )

        gameDao.insert(game)
        val loaded = gameDao.getGame("test_game")

        assertEquals(game.id, loaded?.id)
        assertEquals(game.name, loaded?.name)
        assertEquals(game.campaignId, loaded?.campaignId)
    }
}
