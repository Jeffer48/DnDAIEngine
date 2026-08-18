package com.dndaiengine.di

import com.dndaiengine.data.local.SeedHelper
import com.dndaiengine.data.local.daos.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSeedHelper(
        userDao: UserDao,
        campaignDao: CampaignDao,
        characterDao: CharacterDao,
        gameDataDao: GameDataDao
    ): SeedHelper = SeedHelper(userDao, campaignDao, characterDao, gameDataDao)
}
