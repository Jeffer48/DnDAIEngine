package com.dndaiengine.domain.util

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.float
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.longOrNull

/**
 * Helpers for extracting and parsing JSON embedded in free-form text returned
 * by LLM agents. The model often wraps JSON in markdown fences
 * (` ```json ... ``` `) or surrounds it with prose. We extract the first
 * top-level object or array and decode it.
 */
@OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
object JsonParser {

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        allowTrailingComma = true
    }

    /**
     * Extracts the first balanced top-level `{...}` from the text.
     * Returns null if no balanced object is found.
     */
    fun extractFirstObject(text: String): String? {
        val start = text.indexOf('{')
        if (start < 0) return null
        return extractBalanced(text, start, '{', '}')
    }

    /**
     * Extracts the first balanced top-level `[...]` from the text.
     */
    fun extractFirstArray(text: String): String? {
        val start = text.indexOf('[')
        if (start < 0) return null
        return extractBalanced(text, start, '[', ']')
    }

    private fun extractBalanced(text: String, start: Int, open: Char, close: Char): String? {
        var depth = 0
        var inString = false
        var escape = false
        for (i in start until text.length) {
            val c = text[i]
            if (escape) { escape = false; continue }
            if (c == '\\') { escape = true; continue }
            if (c == '"') { inString = !inString; continue }
            if (inString) continue
            if (c == open) depth++
            else if (c == close) {
                depth--
                if (depth == 0) return text.substring(start, i + 1)
            }
        }
        return null
    }

    /**
     * Strips surrounding markdown code fences if present.
     * Handles ```json, ```JSON, or plain ```.
     */
    fun stripCodeFences(text: String): String {
        val trimmed = text.trim()
        val fence = Regex("^```(?:json|JSON)?\\s*\\n?(.*?)\\n?```\\s*$", RegexOption.DOT_MATCHES_ALL)
        val match = fence.find(trimmed)
        return match?.groupValues?.get(1)?.trim() ?: trimmed
    }

    /**
     * Tries to parse `text` as a JSON object and returns it as a Map.
     * Strips code fences first, then extracts the first balanced object.
     * Returns null on failure.
     */
    fun parseMapOrNull(text: String): Map<String, Any>? {
        val stripped = stripCodeFences(text)
        val extracted = extractFirstObject(stripped) ?: return null
        return decodeDynamicMap(extracted)
    }

    /**
     * Decodes a raw JSON string into a Map<String, Any>. Unlike
     * `Json.decodeFromString<Map<String, Any>>`, this works reliably because
     * kotlinx.serialization has no serializer for `Any`; we parse to a
     * JsonElement and convert recursively. Returns null on failure.
     */
    fun decodeDynamicMap(raw: String): Map<String, Any>? {
        return try {
            val element = json.parseToJsonElement(raw)
            (element as? JsonObject)?.toAnyMap()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Tries to parse `text` as a JSON array of objects and returns it as a list of Maps.
     * Returns an empty list on failure.
     */
    fun parseListOfMapsOrEmpty(text: String): List<Map<String, Any>> {
        val stripped = stripCodeFences(text)
        val extracted = extractFirstArray(stripped) ?: return emptyList()
        return try {
            val element = json.parseToJsonElement(extracted)
            (element as? JsonArray)?.mapNotNull { it as? JsonObject }?.map { it.toAnyMap() }
                ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Converts a JsonObject to a Map<String, Any> where Any can be
     * String/Boolean/Int/Long/Float/Double/List/Map (recursively).
     */
    @Suppress("UNCHECKED_CAST")
    fun JsonObject.toAnyMap(): Map<String, Any> = this.entries.associate { (k, v) ->
        k to v.toAnyValue()
    }

    @Suppress("UNCHECKED_CAST")
    fun JsonElement.toAnyValue(): Any = when (this) {
        is JsonObject -> toAnyMap()
        is JsonArray -> map { it.toAnyValue() }
        is JsonPrimitive -> when {
            isString -> content
            booleanOrNull != null -> boolean
            intOrNull != null -> int
            longOrNull != null -> long
            floatOrNull != null -> float
            doubleOrNull != null -> doubleOrNull!!
            else -> content
        }
        else -> toString()
    }

    fun jsonObjectToMap(element: JsonElement): Map<String, Any>? = (element as? JsonObject)?.toAnyMap()

    @Suppress("UNCHECKED_CAST")
    fun jsonElementToAny(element: JsonElement): Any = element.toAnyValue()

    @Suppress("UNCHECKED_CAST")
    fun jsonObject(element: JsonElement): JsonObject = element as JsonObject

    @Suppress("UNCHECKED_CAST")
    fun jsonArray(element: JsonElement): JsonArray = element as JsonArray

    @Suppress("UNCHECKED_CAST")
    fun jsonPrimitive(element: JsonElement): JsonPrimitive = element as JsonPrimitive

    /**
     * Converts a Kotlin `Any` value (as produced by `toAnyValue()`) back to a
     * `JsonElement` so it can be written to a `JsonObject` with full fidelity
     * (no `toString()` flattening). Supports:
     *  - primitives (String, Boolean, Int, Long, Float, Double, Number)
     *  - Map<String, Any?>
     *  - Iterable<*>
     *  - Array<*>
     *  - JsonElement (returned as-is)
     *  - null (JsonNull)
     *  - any other type falls back to JsonPrimitive(toString())
     */
    fun toJsonElement(value: Any?): JsonElement {
        if (value == null) return kotlinx.serialization.json.JsonNull
        if (value is JsonElement) return value
        return when (value) {
            is String -> JsonPrimitive(value)
            is Boolean -> JsonPrimitive(value)
            is Int -> JsonPrimitive(value)
            is Long -> JsonPrimitive(value)
            is Float -> JsonPrimitive(value)
            is Double -> JsonPrimitive(value)
            is Number -> JsonPrimitive(value)
            is Map<*, *> -> {
                val obj = kotlinx.serialization.json.buildJsonObject {
                    value.forEach { (k, v) -> put(k.toString(), toJsonElement(v)) }
                }
                obj
            }
            is Iterable<*> -> kotlinx.serialization.json.buildJsonArray {
                value.forEach { add(toJsonElement(it)) }
            }
            is Array<*> -> kotlinx.serialization.json.buildJsonArray {
                value.forEach { add(toJsonElement(it)) }
            }
            else -> JsonPrimitive(value.toString())
        }
    }
}
