package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_starts",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignStartEntity(
    val id: String,
    val campaignId: String,
    val title: String? = null,
    val locationId: String? = null,
    val timeOfDay: String? = null,
    val weather: String? = null,
    val initialContext: String? = null,
    val incitingIncident: String? = null,
    val narrativeGoal: String? = null,
    val startingNpc: String? = null,
    val openingLine: String? = null
)
