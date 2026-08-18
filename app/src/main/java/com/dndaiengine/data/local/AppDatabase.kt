package com.dndaiengine.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dndaiengine.data.local.converters.Converters
import com.dndaiengine.data.local.daos.*
import com.dndaiengine.data.local.entities.*

@Database(
    entities = [
        UserEntity::class,
        CampaignEntity::class,
        CampaignStartEntity::class,
        CampaignLocationEntity::class,
        CampaignNpcEntity::class,
        CampaignQuestEntity::class,
        CampaignEventEntity::class,
        CharacterEntity::class,
        GameEntity::class,
        GameWorldStateEntity::class,
        GameCharacterEntity::class,
        GameLocationEntity::class,
        GameNpcEntity::class,
        GameQuestEntity::class,
        GameEventEntity::class,
        GameTemporalNpcEntity::class,
        GameDeltaEntity::class,
        GameHistoryEntity::class,
        GameClassEntity::class,
        GameMonsterEntity::class,
        GameWeaponEntity::class,
        GameArmorEntity::class,
        GameSpellEntity::class,
        GameItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun campaignDao(): CampaignDao
    abstract fun characterDao(): CharacterDao
    abstract fun gameDao(): GameDao
    abstract fun gameWorldStateDao(): GameWorldStateDao
    abstract fun gameCharacterDao(): GameCharacterDao
    abstract fun gameLocationDao(): GameLocationDao
    abstract fun gameNpcDao(): GameNpcDao
    abstract fun gameQuestDao(): GameQuestDao
    abstract fun gameEventDao(): GameEventDao
    abstract fun gameDeltaDao(): GameDeltaDao
    abstract fun gameHistoryDao(): GameHistoryDao
    abstract fun gameDataDao(): GameDataDao
}
