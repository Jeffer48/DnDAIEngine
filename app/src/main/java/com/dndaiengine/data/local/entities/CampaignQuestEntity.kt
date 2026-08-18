package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_quests",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignQuestEntity(
    val id: String,
    val campaignId: String,
    val data: String
)
