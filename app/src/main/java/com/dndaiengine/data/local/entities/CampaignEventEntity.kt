package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_events",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignEventEntity(
    val id: String,
    val campaignId: String,
    val eventType: String? = null,
    val data: String
)
