package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.*

@Dao
interface CampaignDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCampaign(campaign: CampaignEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStart(start: CampaignStartEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLocation(location: CampaignLocationEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNpc(npc: CampaignNpcEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuest(quest: CampaignQuestEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEvent(event: CampaignEventEntity)

    @Query("SELECT * FROM campaigns")
    suspend fun getCampaignList(): List<CampaignEntity>

    @Query("SELECT * FROM campaigns WHERE id = :campaignId")
    suspend fun getCampaign(campaignId: String): CampaignEntity?

    @Query("SELECT * FROM campaign_starts WHERE campaignId = :campaignId")
    suspend fun getCampaignStarts(campaignId: String): List<CampaignStartEntity>

    @Query("SELECT * FROM campaign_locations WHERE campaignId = :campaignId")
    suspend fun getCampaignLocations(campaignId: String): List<CampaignLocationEntity>

    @Query("SELECT * FROM campaign_npcs WHERE campaignId = :campaignId")
    suspend fun getCampaignNpcs(campaignId: String): List<CampaignNpcEntity>

    @Query("SELECT * FROM campaign_quests WHERE campaignId = :campaignId")
    suspend fun getCampaignQuests(campaignId: String): List<CampaignQuestEntity>

    @Query("SELECT * FROM campaign_events WHERE campaignId = :campaignId")
    suspend fun getCampaignEvents(campaignId: String): List<CampaignEventEntity>
}
