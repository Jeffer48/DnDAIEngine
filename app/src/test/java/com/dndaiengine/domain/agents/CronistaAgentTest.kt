package com.dndaiengine.domain.agents

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CronistaAgentTest {

    @Test
    fun `readRecentWorldEvents returns empty for empty flags`() {
        val events = CronistaAgent.readRecentWorldEvents("{}")
        assertTrue(events.isEmpty())
    }

    @Test
    fun `readRecentWorldEvents returns empty for missing key`() {
        val events = CronistaAgent.readRecentWorldEvents("""{"other_key": 42}""")
        assertTrue(events.isEmpty())
    }

    @Test
    fun `readRecentWorldEvents returns empty for malformed JSON`() {
        val events = CronistaAgent.readRecentWorldEvents("{broken")
        assertTrue(events.isEmpty())
    }

    @Test
    fun `readRecentWorldEvents parses valid event array`() {
        val flagsJson = """
            {
                "recent_world_events": [
                    {"day": 1, "hour": 14, "type": "dialogue", "summary": "conversa", "significance": "local", "affected_npcs": ["npc_a"]}
                ]
            }
        """.trimIndent()
        val events = CronistaAgent.readRecentWorldEvents(flagsJson)
        assertEquals(1, events.size)
        assertEquals("dialogue", events[0]["type"])
        assertEquals("conversa", events[0]["summary"])
    }

    @Test
    fun `readRecentWorldEvents parses multiple events in order`() {
        val flagsJson = """
            {
                "recent_world_events": [
                    {"day": 2, "hour": 10, "type": "combat", "summary": "Encuentro"},
                    {"day": 1, "hour": 8, "type": "travel", "summary": "Viaje"}
                ]
            }
        """.trimIndent()
        val events = CronistaAgent.readRecentWorldEvents(flagsJson)
        assertEquals(2, events.size)
        assertEquals("Encuentro", events[0]["summary"])
        assertEquals("Viaje", events[1]["summary"])
    }

    @Test
    fun `readRecentWorldEvents skips non-object items`() {
        val flagsJson = """
            {
                "recent_world_events": [
                    "string_item",
                    {"day": 1, "hour": 12, "type": "rest", "summary": "Descanso"}
                ]
            }
        """.trimIndent()
        val events = CronistaAgent.readRecentWorldEvents(flagsJson)
        assertEquals(1, events.size)
        assertEquals("Descanso", events[0]["summary"])
    }
}
