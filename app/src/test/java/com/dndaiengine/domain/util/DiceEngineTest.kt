package com.dndaiengine.domain.util

import org.junit.Assert.assertTrue
import org.junit.Test

class DiceEngineTest {

    @Test
    fun `roll simple dice expression returns value in range`() {
        val result = DiceEngine.roll("1d20")
        val total = result["total"] as Int
        assertTrue("total $total not in 1..20", total in 1..20)
    }

    @Test
    fun `roll with positive modifier returns expected range`() {
        val result = DiceEngine.roll("1d20+5")
        val total = result["total"] as Int
        assertTrue("total $total not in 6..25", total in 6..25)
    }

    @Test
    fun `skill check with high modifier and equal DC succeeds`() {
        val result = DiceEngine.skillCheck(
            modifier = 10,
            dc = 10,
            advantage = false,
            disadvantage = false
        )
        val total = result["total"] as Int
        assertTrue("total $total should be >= 11", total >= 11)
    }

    @Test
    fun `attack roll returns hit flag and damage in valid range when it hits`() {
        val result = DiceEngine.attackRoll(
            attackerBonus = 20,
            targetAc = 5,
            damageDice = "1d8",
            advantage = false,
            disadvantage = false
        )
        val hit = result["hit"] as Boolean
        if (hit) {
            val damage = result["damage_total"] as Int
            assertTrue("damage $damage not in 1..8", damage in 1..8)
        }
    }

    @Test
    fun `roll advantage uses higher of two d20 rolls`() {
        val result = DiceEngine.roll("1d20 (advantage)")
        val selected = result["selected"] as Int
        @Suppress("UNCHECKED_CAST")
        val rolls = result["rolls"] as List<Int>
        assertTrue("selected $selected should be max of $rolls",
            selected == rolls.max())
    }

    @Test
    fun `invalid trailing text is rejected`() {
        val result = DiceEngine.roll("2d6foobar")
        assertTrue(result["error"] is String)
    }
}
