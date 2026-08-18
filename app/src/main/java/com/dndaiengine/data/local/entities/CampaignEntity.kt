package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val setting: String? = null,
    val description: String? = null,
    val maxLevel: Int = 5
)
