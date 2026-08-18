package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_npcs",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignNpcEntity(
    val id: String,
    val campaignId: String,
    val locationId: String? = null,
    val data: String
)
