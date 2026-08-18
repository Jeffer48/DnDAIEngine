package com.dndaiengine.domain.util

@Suppress("UNCHECKED_CAST")
object NpcMerger {

    fun applyNpcDiff(npcData: Map<String, Any>, diff: Map<String, Any>): Map<String, Any> {
        val result = npcData.toMutableMap()

        if (diff.containsKey("relationship")) {
            val disposition = (result["disposition"] as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf()
            val relationship = diff["relationship"] as Map<String, Any>

            relationship.forEach { (target, changes) ->
                val targetDisposition = (disposition[target] as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf()
                val changesMap = changes as Map<String, Any>

                changesMap.forEach { (stat, value) ->
                    if (stat != "reason" && value is Number) {
                        val current = (targetDisposition[stat] as? Number)?.toInt() ?: 0
                        targetDisposition[stat] = maxOf(-100, minOf(100, current + value.toInt()))
                    }
                }

                if (changesMap.containsKey("reason")) {
                    val history = (targetDisposition["history"] as? List<String>)?.toMutableList() ?: mutableListOf()
                    history.add(changesMap["reason"].toString())
                    targetDisposition["history"] = history
                }

                disposition[target] = targetDisposition
            }
            result["disposition"] = disposition
        }

        if (diff.containsKey("knowledge")) {
            val knowledge = (result["knowledge"] as? List<String>)?.toMutableList() ?: mutableListOf()
            val knowledgeDiff = diff["knowledge"] as Map<String, Any>

            (knowledgeDiff["added"] as? List<String>)?.forEach { item ->
                if (item !in knowledge) knowledge.add(item)
            }
            (knowledgeDiff["removed"] as? List<String>)?.forEach { item ->
                knowledge.remove(item)
            }
            result["knowledge"] = knowledge
        }

        if (diff.containsKey("emotions")) {
            result["emotions"] = diff["emotions"] as Any
        }

        if (diff.containsKey("secrets")) {
            val revealedSecrets = (result["revealed_secrets"] as? List<String>)?.toMutableList() ?: mutableListOf()
            val secretsDiff = diff["secrets"] as Map<String, Any>

            (secretsDiff["revealed_to_player"] as? List<String>)?.forEach { secret ->
                if (secret !in revealedSecrets) revealedSecrets.add(secret)
            }

            if (secretsDiff.containsKey("new_secret")) {
                val secrets = (result["secrets"] as? List<String>)?.toMutableList() ?: mutableListOf()
                val newSecret = secretsDiff["new_secret"].toString()
                if (newSecret !in secrets) secrets.add(newSecret)
                result["secrets"] = secrets
            }

            result["revealed_secrets"] = revealedSecrets
        }

        if (diff.containsKey("motivations")) {
            result["motivation_override"] = diff["motivations"] as Any
        }

        if (diff.containsKey("is_alive")) {
            result["is_alive"] = diff["is_alive"] as Any
        }

        if (diff.containsKey("conversation_memory")) {
            val memory = (result["conversation_memory"] as? List<Any>)?.toMutableList() ?: mutableListOf()
            (diff["conversation_memory"] as? List<*>)?.forEach { entry ->
                if (entry != null) memory.add(entry)
            }
            result["conversation_memory"] = memory
        }

        if (diff.containsKey("companion_memory")) {
            val memory = (result["companion_memory"] as? List<Any>)?.toMutableList() ?: mutableListOf()
            (diff["companion_memory"] as? List<*>)?.forEach { entry ->
                if (entry != null) memory.add(entry)
            }
            result["companion_memory"] = memory
        }

        return result
    }
}
