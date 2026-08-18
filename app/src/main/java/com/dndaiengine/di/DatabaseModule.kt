package com.dndaiengine.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dndaiengine.data.local.AppDatabase
import com.dndaiengine.data.local.daos.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "dndaiengine.db"
        )
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .build()
    }

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideCampaignDao(db: AppDatabase): CampaignDao = db.campaignDao()

    @Provides
    fun provideCharacterDao(db: AppDatabase): CharacterDao = db.characterDao()

    @Provides
    fun provideGameDao(db: AppDatabase): GameDao = db.gameDao()

    @Provides
    fun provideGameWorldStateDao(db: AppDatabase): GameWorldStateDao = db.gameWorldStateDao()

    @Provides
    fun provideGameCharacterDao(db: AppDatabase): GameCharacterDao = db.gameCharacterDao()

    @Provides
    fun provideGameLocationDao(db: AppDatabase): GameLocationDao = db.gameLocationDao()

    @Provides
    fun provideGameNpcDao(db: AppDatabase): GameNpcDao = db.gameNpcDao()

    @Provides
    fun provideGameQuestDao(db: AppDatabase): GameQuestDao = db.gameQuestDao()

    @Provides
    fun provideGameEventDao(db: AppDatabase): GameEventDao = db.gameEventDao()

    @Provides
    fun provideGameDeltaDao(db: AppDatabase): GameDeltaDao = db.gameDeltaDao()

    @Provides
    fun provideGameHistoryDao(db: AppDatabase): GameHistoryDao = db.gameHistoryDao()

    @Provides
    fun provideGameDataDao(db: AppDatabase): GameDataDao = db.gameDataDao()
}
