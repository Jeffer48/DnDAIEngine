package com.dndaiengine.domain.util

object ToonTranslator {

    fun translateJson(data: Any?): String {
        if (data == null) return ""
        return jsonToToon(data, 0)
    }

    private fun cleanValue(value: Any?): String {
        if (value == null) return ""
        return when (value) {
            is Map<*, *> -> value.entries.joinToString(" | ") { "${it.key}: ${cleanValue(it.value)}" }
            is List<*> -> value.joinToString("; ") { cleanValue(it) }
            else -> value.toString().replace("\n", " ").replace(",", ";").trim()
        }
    }

    private fun jsonToToon(data: Any?, indentLevel: Int): String {
        val lines = mutableListOf<String>()
        val indent = "  ".repeat(indentLevel)

        when (data) {
            is List<*> -> {
                if (data.isEmpty()) return ""
                val first = data.firstOrNull()
                if (first is Map<*, *> && isHomogeneous(data.filterIsInstance<Map<*, *>>())) {
                    val headers = data.filterIsInstance<Map<*, *>>()
                        .flatMap { it.keys }
                        .distinct()
                        .map { it.toString() }
                    lines.add("${indent}items#${headers.joinToString(",")}")
                    data.filterIsInstance<Map<*, *>>().forEach { item ->
                        val row = headers.map { cleanValue(item[it]) }
                        lines.add("$indent  ${row.joinToString(",")}")
                    }
                } else {
                    data.forEach { item ->
                        lines.add(jsonToToon(item, indentLevel))
                    }
                }
            }
            is Map<*, *> -> {
                data.forEach { (key, value) ->
                    val keyStr = key.toString()
                    val isNonEmptyContainer = value is Map<*, *> && value.isNotEmpty() ||
                        value is List<*> && value.isNotEmpty()
                    if (isNonEmptyContainer) {
                        lines.add("$indent$keyStr:")
                        lines.add(jsonToToon(value, indentLevel + 1))
                    } else {
                        lines.add("$indent$keyStr: ${cleanValue(value)}")
                    }
                }
            }
            else -> lines.add("$indent${cleanValue(data)}")
        }

        return lines.joinToString("\n")
    }

    private fun isHomogeneous(data: List<Map<*, *>>): Boolean {
        if (data.size < 2) return false
        val keys1 = data[0].keys
        val keys2 = data[1].keys
        val intersection = keys1.intersect(keys2)
        return intersection.size.toDouble() / maxOf(keys1.size, keys2.size) > 0.5
    }
}
