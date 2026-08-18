package com.dndaiengine.domain.model

object Config {
    const val MAX_COMPANIONS = 3
    const val MAX_HISTORY_CONTEXT = 10
    const val MAX_RECENT_DELTAS = 3
    const val ACTOR_TURN_DURATION = 10
    const val ACTOR_SCENE_EVENTS_INTERVAL = 3
    const val COMBAT_TURN_DURATION = 6
    const val COMBAT_FLEE_DC = 10
    const val COMBAT_FLEE_DC_CRITICAL = 15

    val TEMPERATURES = mapOf(
        "director" to 0.7,
        "bard" to 1.5,
        "actor_conductor" to 1.0,
        "actor_individual" to 1.0,
        "referee" to 0.3,
        "cronista" to 0.5,
        "sculptor" to 1.1,
        "dramaturgo" to 0.8
    )

    val XP_THRESHOLDS = mapOf(
        1 to 0,
        2 to 300,
        3 to 900,
        4 to 2700,
        5 to 6500
    )
}
