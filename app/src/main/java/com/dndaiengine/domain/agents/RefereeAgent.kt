package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.model.Config
import com.dndaiengine.domain.util.DiceEngine
import com.dndaiengine.domain.util.JsonParser
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RefereeAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "referee",
    systemPrompt = Prompts.REFEREE_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["referee"] ?: 0.3,
    tools = emptyList()
) {
    init {
        this.apiClient = apiClient
    }

    fun resolve(actionType: String, kwargs: Map<String, Any> = emptyMap()): Map<String, Any> {
        return when (actionType) {
            "skill_check" -> DiceEngine.skillCheck(
                modifier = (kwargs["modifier"] as? Number)?.toInt() ?: 0,
                dc = (kwargs["dc"] as? Number)?.toInt() ?: 10,
                advantage = kwargs["advantage"] as? Boolean ?: false,
                disadvantage = kwargs["disadvantage"] as? Boolean ?: false
            )
            "attack" -> DiceEngine.attackRoll(
                attackerBonus = (kwargs["attacker_bonus"] as? Number)?.toInt() ?: 0,
                targetAc = (kwargs["target_ac"] as? Number)?.toInt() ?: 10,
                damageDice = kwargs["damage_dice"] as? String ?: "1d6",
                advantage = kwargs["advantage"] as? Boolean ?: false,
                disadvantage = kwargs["disadvantage"] as? Boolean ?: false
            )
            "saving_throw" -> DiceEngine.savingThrow(
                modifier = (kwargs["modifier"] as? Number)?.toInt() ?: 0,
                dc = (kwargs["dc"] as? Number)?.toInt() ?: 10,
                advantage = kwargs["advantage"] as? Boolean ?: false,
                disadvantage = kwargs["disadvantage"] as? Boolean ?: false
            )
            "damage_roll" -> DiceEngine.roll(kwargs["damage_dice"] as? String ?: "1d6")
            "dice_roll" -> DiceEngine.roll(kwargs["expression"] as? String ?: "1d20")
            else -> mapOf("error" to "Unknown action type: $actionType")
        }
    }

    fun formatResult(result: Map<String, Any>): String {
        return result.entries.joinToString("\n") { "${it.key}: ${it.value}" }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun decideRound(combatContext: String): Map<String, Any> {
        resetConversation()
        val response = getResponse(combatContext)
        val content = response.content

        val parsed = JsonParser.parseMapOrNull(content)
        if (parsed == null) {
            return mapOf("round_decisions" to emptyList<Map<String, Any>>(), "tactical_note" to "")
        }

        val result = parsed.toMutableMap()
        if (!result.containsKey("round_decisions")) {
            result["round_decisions"] = emptyList<Map<String, Any>>()
        }
        if (!result.containsKey("tactical_note")) {
            result["tactical_note"] = ""
        }
        return result
    }
}
