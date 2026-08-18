package com.dndaiengine.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Quest(
    val id: String = "",
    val title: String = "",
    val type: String = "side_quest",
    val description: String = "",
    val status: String = "inactive",
    val milestones: List<Milestone> = emptyList(),
    val discoveredMilestones: List<String> = emptyList(),
    val playerNotes: String = "",
    val rewards: QuestRewards = QuestRewards()
)

@Serializable
data class Milestone(
    val id: String = "",
    val description: String = "",
    val location: String = "",
    val completed: Boolean = false
)

@Serializable
data class QuestRewards(
    val xp: Int = 0,
    val gold: Int = 0,
    val items: List<String> = emptyList()
)
