package com.dndaiengine.domain.util

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonParserTest {

    @Test
    fun `parseMapOrNull returns map for plain JSON`() {
        val text = """{"name": "Goblin", "hp": 7}"""
        val result = JsonParser.parseMapOrNull(text)
        assertNotNull(result)
        assertEquals("Goblin", result!!["name"])
        assertEquals(7, result["hp"])
    }

    @Test
    fun `parseMapOrNull strips markdown code fences`() {
        val text = """
            Aqui tienes el NPC:
            ```json
            {"name": "Aldeano", "age": 42}
            ```
            Espero que te sirva.
        """.trimIndent()
        val result = JsonParser.parseMapOrNull(text)
        assertNotNull(result)
        assertEquals("Aldeano", result!!["name"])
        assertEquals(42, result["age"])
    }

    @Test
    fun `parseMapOrNull extracts JSON from surrounding prose`() {
        val text = """El agente responde: {"id": "npc_1", "race": "human"} fin."""
        val result = JsonParser.parseMapOrNull(text)
        assertNotNull(result)
        assertEquals("npc_1", result!!["id"])
        assertEquals("human", result["race"])
    }

    @Test
    fun `parseMapOrNull handles nested objects`() {
        val text = """{"stats": {"hp": 10, "ac": 14}}"""
        val result = JsonParser.parseMapOrNull(text)
        assertNotNull(result)
        @Suppress("UNCHECKED_CAST")
        val stats = result!!["stats"] as Map<String, Any>
        assertEquals(10, stats["hp"])
    }

    @Test
    fun `parseMapOrNull handles arrays inside the object`() {
        val text = """{"name": "Hero", "weapons": ["sword", "bow"]}"""
        val result = JsonParser.parseMapOrNull(text)
        assertNotNull(result)
        @Suppress("UNCHECKED_CAST")
        val weapons = result!!["weapons"] as List<String>
        assertEquals(listOf("sword", "bow"), weapons)
    }

    @Test
    fun `parseMapOrNull handles balanced braces when text has extra braces later`() {
        val text = """{"first": 1} y luego otro {otro} que no es balanceado"""
        val result = JsonParser.parseMapOrNull(text)
        assertNotNull(result)
        assertEquals(1, result!!["first"])
    }

    @Test
    fun `parseMapOrNull returns null for non-JSON text`() {
        assertNull(JsonParser.parseMapOrNull("hola, no hay json aqui"))
    }

    @Test
    fun `parseMapOrNull returns null for malformed JSON`() {
        assertNull(JsonParser.parseMapOrNull("""{"name": "broken""""))
    }

    @Test
    fun `parseMapOrNull preserves boolean and numeric types`() {
        val text = """{"is_alive": true, "count": 42, "ratio": 1.5}"""
        val result = JsonParser.parseMapOrNull(text)!!
        assertEquals(true, result["is_alive"])
        assertEquals(42, result["count"])
        assertTrue(result["ratio"] is Number)
        assertEquals(1.5, (result["ratio"] as Number).toDouble(), 0.0001)
    }

    @Test
    fun `parseListOfMapsOrEmpty returns list for plain JSON array`() {
        val text = """[{"id": "a"}, {"id": "b"}]"""
        val result = JsonParser.parseListOfMapsOrEmpty(text)
        assertEquals(2, result.size)
        assertEquals("a", result[0]["id"])
        assertEquals("b", result[1]["id"])
    }

    @Test
    fun `parseListOfMapsOrEmpty strips markdown fences`() {
        val text = """
            ```json
            [{"event": "rain"}, {"event": "wolf"}]
            ```
        """.trimIndent()
        val result = JsonParser.parseListOfMapsOrEmpty(text)
        assertEquals(2, result.size)
        assertEquals("rain", result[0]["event"])
    }

    @Test
    fun `parseListOfMapsOrEmpty returns empty list for invalid input`() {
        assertTrue(JsonParser.parseListOfMapsOrEmpty("nada").isEmpty())
        assertTrue(JsonParser.parseListOfMapsOrEmpty("[broken").isEmpty())
    }

    @Test
    fun `toJsonElement preserves nested map structure`() {
        val nested = mapOf(
            "name" to "Goblin",
            "stats" to mapOf("hp" to 7, "ac" to 13),
            "weapons" to listOf("sword", "bow")
        )
        val element = JsonParser.toJsonElement(nested)
        assertTrue(element is JsonObject)
        val obj = element as JsonObject
        assertEquals(JsonPrimitive("Goblin"), obj["name"])
        val stats = obj["stats"] as JsonObject
        assertEquals(JsonPrimitive(7), stats["hp"])
        val weapons = obj["weapons"] as JsonArray
        assertEquals(JsonPrimitive("sword"), weapons[0])
    }

    @Test
    fun `toJsonElement handles null and primitives`() {
        val nullElement = JsonParser.toJsonElement(null)
        assertTrue(nullElement is kotlinx.serialization.json.JsonNull)
        assertEquals(JsonPrimitive("text"), JsonParser.toJsonElement("text"))
        assertEquals(JsonPrimitive(42), JsonParser.toJsonElement(42))
        assertEquals(JsonPrimitive(true), JsonParser.toJsonElement(true))
        assertEquals(JsonPrimitive(1.5), JsonParser.toJsonElement(1.5))
    }

    @Test
    fun `toJsonElement roundtrips through parseMapOrNull`() {
        val original = mapOf(
            "level" to 3,
            "alive" to true,
            "weapons" to listOf("sword", "bow"),
            "stats" to mapOf("hp" to 20, "ac" to 15)
        )
        val json = JsonParser.toJsonElement(original).toString()
        val parsed = JsonParser.parseMapOrNull(json)!!
        assertEquals(3, parsed["level"])
        assertEquals(true, parsed["alive"])
        @Suppress("UNCHECKED_CAST")
        val weapons = parsed["weapons"] as List<String>
        assertEquals(listOf("sword", "bow"), weapons)
        @Suppress("UNCHECKED_CAST")
        val stats = parsed["stats"] as Map<String, Any>
        assertEquals(20, stats["hp"])
    }

    @Test
    fun `decodeDynamicMap decodes nested objects`() {
        val raw = """{"start_context":{"initial_context":"a","opening_line":"b"},"opening_done":false}"""
        val result = JsonParser.decodeDynamicMap(raw)!!
        @Suppress("UNCHECKED_CAST")
        val startContext = result["start_context"] as Map<String, Any>
        assertEquals("a", startContext["initial_context"])
        assertEquals("b", startContext["opening_line"])
        assertEquals(false, result["opening_done"])
    }

    @Test
    fun `decodeDynamicMap decodes arrays and primitives`() {
        val raw = """{"weapons":["sword","bow"],"hp":10,"ratio":1.5}"""
        val result = JsonParser.decodeDynamicMap(raw)!!
        @Suppress("UNCHECKED_CAST")
        val weapons = result["weapons"] as List<String>
        assertEquals(listOf("sword", "bow"), weapons)
        assertEquals(10, result["hp"])
        assertTrue(result["ratio"] is Number)
    }

    @Test
    fun `decodeDynamicMap returns null for invalid or non-object json`() {
        assertNull(JsonParser.decodeDynamicMap("not json"))
        assertNull(JsonParser.decodeDynamicMap("[1,2,3]"))
        assertNull(JsonParser.decodeDynamicMap("""{"unclosed":"""))
    }
}
