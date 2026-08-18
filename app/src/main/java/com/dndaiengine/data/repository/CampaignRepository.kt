package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.CampaignDao
import com.dndaiengine.data.local.entities.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CampaignRepository @Inject constructor(
    private val campaignDao: CampaignDao
) {
    suspend fun getCampaignList(): List<CampaignEntity> = campaignDao.getCampaignList()

    suspend fun getCampaign(campaignId: String): CampaignEntity? = campaignDao.getCampaign(campaignId)

    suspend fun getCampaignStarts(campaignId: String): List<CampaignStartEntity> =
        campaignDao.getCampaignStarts(campaignId)

    suspend fun getCampaignLocations(campaignId: String): List<CampaignLocationEntity> =
        campaignDao.getCampaignLocations(campaignId)

    suspend fun getCampaignNpcs(campaignId: String): List<CampaignNpcEntity> =
        campaignDao.getCampaignNpcs(campaignId)

    suspend fun getCampaignQuests(campaignId: String): List<CampaignQuestEntity> =
        campaignDao.getCampaignQuests(campaignId)

    suspend fun getCampaignEvents(campaignId: String): List<CampaignEventEntity> =
        campaignDao.getCampaignEvents(campaignId)
}
