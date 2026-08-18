package com.dndaiengine.domain.util

import org.junit.Assert.assertEquals
import org.junit.Test

class NpcMergerTest {

    @Test
    fun `apply relationship diff updates disposition trust`() {
        val npcData: Map<String, Any> = mapOf(
            "disposition" to mapOf(
                "player" to mapOf("trust" to 50, "fear" to 0)
            )
        )

        val diff: Map<String, Any> = mapOf(
            "relationship" to mapOf(
                "player" to mapOf("trust" to 10, "reason" to "Ayudo en combate")
            )
        )

        val result = NpcMerger.applyNpcDiff(npcData, diff)
        @Suppress("UNCHECKED_CAST")
        val disposition = result["disposition"] as Map<String, Any>
        @Suppress("UNCHECKED_CAST")
        val playerDisposition = disposition["player"] as Map<String, Any>
        assertEquals(60, playerDisposition["trust"])
    }

    @Test
    fun `apply knowledge diff adds and removes entries`() {
        val npcData: Map<String, Any> = mapOf(
            "knowledge" to listOf("Secreto 1")
        )

        val diff: Map<String, Any> = mapOf(
            "knowledge" to mapOf(
                "added" to listOf("Secreto 2"),
                "removed" to listOf("Secreto 1")
            )
        )

        val result = NpcMerger.applyNpcDiff(npcData, diff)
        val knowledge = result["knowledge"] as List<*>
        assertEquals(listOf("Secreto 2"), knowledge)
    }

    @Test
    fun `apply relationship diff adds reason to history`() {
        val npcData: Map<String, Any> = mapOf(
            "disposition" to mapOf("player" to mapOf("trust" to 0, "fear" to 0))
        )

        val diff: Map<String, Any> = mapOf(
            "relationship" to mapOf(
                "player" to mapOf("reason" to "Salvo al aldeano")
            )
        )

        val result = NpcMerger.applyNpcDiff(npcData, diff)
        @Suppress("UNCHECKED_CAST")
        val disposition = result["disposition"] as Map<String, Any>
        @Suppress("UNCHECKED_CAST")
        val playerDisposition = disposition["player"] as Map<String, Any>
        @Suppress("UNCHECKED_CAST")
        val history = playerDisposition["history"] as List<String>
        assertEquals(listOf("Salvo al aldeano"), history)
    }
}
