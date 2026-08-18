package com.dndaiengine.domain.util

import org.junit.Assert.assertTrue
import org.junit.Test

class ToonTranslatorTest {

    @Test
    fun `translate simple map contains key value pairs`() {
        val data: Any = mapOf(
            "name" to "Goblin",
            "hp" to 7
        )

        val result = ToonTranslator.translateJson(data)
        assertTrue("result missing name: $result", result.contains("name: Goblin"))
        assertTrue("result missing hp: $result", result.contains("hp: 7"))
    }

    @Test
    fun `translate nested map includes parent key`() {
        val data: Any = mapOf(
            "character" to mapOf(
                "name" to "Hero",
                "level" to 1
            )
        )

        val result = ToonTranslator.translateJson(data)
        assertTrue("missing character key: $result", result.contains("character:"))
        assertTrue("missing name value: $result", result.contains("name: Hero"))
    }

    @Test
    fun `translate list preserves all entries`() {
        val data: Any = listOf("item1", "item2", "item3")

        val result = ToonTranslator.translateJson(data)
        assertTrue(result.contains("item1"))
        assertTrue(result.contains("item2"))
        assertTrue(result.contains("item3"))
    }
}
