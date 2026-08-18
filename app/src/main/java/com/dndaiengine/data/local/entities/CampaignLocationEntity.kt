package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_locations",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignLocationEntity(
    val id: String,
    val campaignId: String,
    val name: String? = null,
    val data: String
)
