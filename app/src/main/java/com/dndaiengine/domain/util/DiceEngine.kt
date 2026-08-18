package com.dndaiengine.domain.util

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object DiceEngine {

    fun roll(expression: String): Map<String, Any> {
        val expr = expression.trim().lowercase()
        val hasAdvantage = expr.contains("advantage")
        val hasDisadvantage = expr.contains("disadvantage")
        val exprClean = expr
            .replace("(advantage)", "")
            .replace("(disadvantage)", "")
            .trim()

        val match = Regex("^(\\d+)d(\\d+)(?:([-+]\\d+))?\$").find(exprClean)
            ?: return mapOf("error" to "Invalid dice expression: $expression")

        val numDice = match.groupValues[1].toInt()
        val dieSize = match.groupValues[2].toInt()
        val modifier = match.groupValues[3].let { it.ifEmpty { "0" } }.toInt()

        if (hasAdvantage || hasDisadvantage) {
            val rolls = listOf(
                Random.nextInt(1, dieSize + 1),
                Random.nextInt(1, dieSize + 1)
            )
            val selected = if (hasAdvantage) max(rolls[0], rolls[1]) else min(rolls[0], rolls[1])
            val total = selected + modifier
            return mapOf(
                "expression" to expression,
                "rolls" to rolls,
                "selected" to selected,
                "modifier" to modifier,
                "total" to total,
                "advantage" to hasAdvantage,
                "disadvantage" to hasDisadvantage
            )
        }

        val rolls = (1..numDice).map { Random.nextInt(1, dieSize + 1) }
        val total = rolls.sum() + modifier

        return mapOf(
            "expression" to expression,
            "rolls" to rolls,
            "modifier" to modifier,
            "total" to total,
            "advantage" to false,
            "disadvantage" to false
        )
    }

    fun skillCheck(
        modifier: Int = 0,
        dc: Int = 10,
        advantage: Boolean = false,
        disadvantage: Boolean = false
    ): Map<String, Any> {
        val expr = if (advantage) "1d20 (advantage)" else if (disadvantage) "1d20 (disadvantage)" else "1d20"
        val result = roll(expr)

        val rollValue = if (advantage || disadvantage) {
            result["selected"] as Int
        } else {
            (result["rolls"] as List<*>).first() as Int
        }

        val total = rollValue + modifier
        val success = total >= dc
        val critical = rollValue == 20
        val fumble = rollValue == 1

        val hint = when {
            critical -> "critical_success"
            fumble -> "critical_fail"
            success && total - dc <= 2 -> "narrow_success"
            !success && dc - total <= 2 -> "barely_failed"
            success -> "normal_success"
            else -> "normal_fail"
        }

        return mapOf(
            "roll" to rollValue,
            "modifier" to modifier,
            "total" to total,
            "dc" to dc,
            "success" to success,
            "critical" to critical,
            "fumble" to fumble,
            "narrative_hint" to hint
        )
    }

    fun attackRoll(
        attackerBonus: Int = 0,
        targetAc: Int = 10,
        damageDice: String = "1d6",
        advantage: Boolean = false,
        disadvantage: Boolean = false
    ): Map<String, Any> {
        val hitResult = skillCheck(attackerBonus, targetAc, advantage, disadvantage)

        if (!(hitResult["success"] as Boolean)) {
            return mapOf(
                "hit" to false,
                "attack_roll" to (hitResult["roll"] as Int),
                "attack_bonus" to attackerBonus,
                "attack_total" to (hitResult["total"] as Int),
                "target_ac" to targetAc,
                "damage" to 0,
                "narrative_hint" to (hitResult["narrative_hint"] as String)
            )
        }

        val damageResult = roll(damageDice)
        return mapOf(
            "hit" to true,
            "attack_roll" to (hitResult["roll"] as Int),
            "attack_bonus" to attackerBonus,
            "attack_total" to (hitResult["total"] as Int),
            "target_ac" to targetAc,
            "damage_rolls" to (damageResult["rolls"] as List<*>),
            "damage_modifier" to (damageResult["modifier"] as Int),
            "damage_total" to (damageResult["total"] as Int),
            "critical" to (hitResult["critical"] as Boolean),
            "narrative_hint" to (hitResult["narrative_hint"] as String)
        )
    }

    fun savingThrow(
        modifier: Int = 0,
        dc: Int = 10,
        advantage: Boolean = false,
        disadvantage: Boolean = false
    ): Map<String, Any> {
        return skillCheck(modifier, dc, advantage, disadvantage)
    }
}
