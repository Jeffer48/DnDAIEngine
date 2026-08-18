package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.dto.FunctionDefinition
import com.dndaiengine.data.remote.dto.FunctionParameters
import com.dndaiengine.data.remote.dto.PropertyDefinition
import com.dndaiengine.data.remote.dto.ToolDefinition

object Tools {

    private fun tool(name: String, description: String, parameters: Map<String, PropertyDefinition>, required: List<String> = emptyList()): ToolDefinition {
        return ToolDefinition(
            type = "function",
            function = FunctionDefinition(
                name = name,
                description = description,
                parameters = FunctionParameters(
                    type = "object",
                    properties = parameters,
                    required = required.ifEmpty { parameters.keys.toList() }
                )
            )
        )
    }

    val DIRECTOR_TOOLS = listOf(
        tool("narrate", "Envia un snapshot al Bard para que genere narrativa para el jugador.",
            mapOf(
                "snapshot" to PropertyDefinition(type = "string", description = "Snapshot del estado actual en formato TOON"),
                "intent" to PropertyDefinition(type = "string", description = "Tipo de narracion solicitada", enum = listOf("scene_description", "action_result", "combat_result", "transition", "event")),
                "tone" to PropertyDefinition(type = "string", description = "Tono narrativo esperado", enum = listOf("neutral", "tense", "calm", "dramatic", "humorous"))
            )
        ),
        tool("start_dialogue", "Inicia dialogo 1-a-1 con un NPC especifico.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC"),
                "npc_profile" to PropertyDefinition(type = "string", description = "Perfil completo del NPC en formato TOON"),
                "conversation_context" to PropertyDefinition(type = "string", description = "Contexto de la conversacion en formato TOON")
            ),
            required = listOf("npc_id", "npc_profile")
        ),
        tool("start_group_dialogue", "Inicia una conversacion grupal con multiples NPCs.",
            mapOf(
                "scene_context" to PropertyDefinition(type = "string", description = "Contexto de la escena en formato TOON"),
                "npcs_present" to PropertyDefinition(type = "string", description = "Lista de NPCs presentes con perfiles resumidos en TOON"),
                "player_input" to PropertyDefinition(type = "string", description = "Lo que el jugador dijo o hizo"),
                "companions" to PropertyDefinition(type = "array", description = "IDs de NPCs que son companeros del jugador", items = PropertyDefinition(type = "string"))
            ),
            required = listOf("scene_context", "npcs_present", "player_input")
        ),
        tool("resolve_action", "Resuelve una accion mecanica (skill check, ataque, etc.).",
            mapOf(
                "action_type" to PropertyDefinition(type = "string", description = "Tipo de resolucion mecanica", enum = listOf("skill_check", "attack", "saving_throw", "damage_roll")),
                "ability" to PropertyDefinition(type = "string", description = "Habilidad o atributo usado", enum = listOf("strength", "dexterity", "constitution", "intelligence", "wisdom", "charisma", "athletics", "acrobatics", "stealth", "perception", "persuasion", "deception", "intimidation", "insight")),
                "dc" to PropertyDefinition(type = "integer", description = "Difficulty Class"),
                "advantage" to PropertyDefinition(type = "boolean", description = "Si tiene ventaja en la tirada"),
                "disadvantage" to PropertyDefinition(type = "boolean", description = "Si tiene desventaja en la tirada"),
                "attacker_bonus" to PropertyDefinition(type = "integer", description = "Bonus de ataque (solo ataques)"),
                "target_ac" to PropertyDefinition(type = "integer", description = "Armor Class del objetivo (solo ataques)"),
                "damage_dice" to PropertyDefinition(type = "string", description = "Dados de dano (ej: 1d8+3)"),
                "character_stats" to PropertyDefinition(type = "string", description = "Stats relevantes del personaje en formato TOON")
            ),
            required = listOf("action_type")
        ),
        tool("update_world", "Actualiza el estado del mundo (tiempo, ubicacion, flags, NPCs).",
            mapOf(
                "changes" to PropertyDefinition(type = "string", description = "Cambios a aplicar en formato TOON"),
                "reason" to PropertyDefinition(type = "string", description = "Razon del cambio para el log")
            ),
            required = listOf("changes")
        ),
        tool("create_npc", "Genera un nuevo NPC temporal para la sesion actual.",
            mapOf(
                "context" to PropertyDefinition(type = "string", description = "Contexto: ubicacion, situacion, tipo de NPC necesario"),
                "location_id" to PropertyDefinition(type = "string", description = "ID de la ubicacion donde aparece el NPC"),
                "role" to PropertyDefinition(type = "string", description = "Rol general del NPC", enum = listOf("merchant", "guard", "traveler", "questgiver", "informant", "hostile", "civilian")),
                "demographic_context" to PropertyDefinition(type = "string", description = "Contexto demografico en formato TOON")
            ),
            required = listOf("context", "location_id")
        ),
        tool("check_events", "Verifica si ocurren eventos durante una transicion (viaje, avance de tiempo, etc.).",
            mapOf(
                "trigger" to PropertyDefinition(type = "string", description = "Que provoco el chequeo de eventos", enum = listOf("travel", "time_advance", "location_enter", "rest")),
                "origin" to PropertyDefinition(type = "string", description = "Ubicacion de origen"),
                "destination" to PropertyDefinition(type = "string", description = "Ubicacion de destino (solo para travel)"),
                "distance" to PropertyDefinition(type = "integer", description = "Distancia del viaje"),
                "world_state" to PropertyDefinition(type = "string", description = "Estado actual del mundo en formato TOON"),
                "story_flags" to PropertyDefinition(type = "string", description = "Flags narrativos activos en formato TOON")
            ),
            required = listOf("trigger")
        ),
        tool("save_npc", "Promueve un NPC temporal a permanente en la base de datos.",
            mapOf("npc_id" to PropertyDefinition(type = "string", description = "ID del NPC temporal a permanentizar"))
        ),
        tool("initiate_combat", "Inicia un encuentro de combate con enemigos.",
            mapOf(
                "hostile_npcs" to PropertyDefinition(type = "string", description = "IDs de NPCs hostiles en formato JSON array"),
                "hostile_types" to PropertyDefinition(type = "string", description = "Tipos de monstruos del catalogo en formato JSON array"),
                "context" to PropertyDefinition(type = "string", description = "Contexto del inicio del combate")
            ),
            required = listOf("context")
        ),
        tool("manage_quest", "Activa, avanza o completa una mision.",
            mapOf(
                "quest_id" to PropertyDefinition(type = "string", description = "ID de la mision"),
                "action" to PropertyDefinition(type = "string", description = "Accion sobre la mision", enum = listOf("activate", "complete_milestone", "complete")),
                "milestone_id" to PropertyDefinition(type = "string", description = "ID del milestone completado"),
                "notes" to PropertyDefinition(type = "string", description = "Notas del jugador o contexto")
            ),
            required = listOf("quest_id", "action")
        ),
        tool("generate_dungeon", "Genera una mazmorra procedimental.",
            mapOf(
                "type" to PropertyDefinition(type = "string", description = "Tipo de mazmorra", enum = listOf("cave", "tomb", "castle", "ruins")),
                "theme" to PropertyDefinition(type = "string", description = "Tema de la mazmorra", enum = listOf("goblin", "undead", "bandit", "magical", "natural")),
                "name" to PropertyDefinition(type = "string", description = "Nombre de la mazmorra")
            ),
            required = listOf("type", "theme", "name")
        ),
        tool("move_dungeon", "Mueve al jugador en una direccion dentro de la mazmorra.",
            mapOf("direction" to PropertyDefinition(type = "string", description = "Direccion de movimiento", enum = listOf("north", "south", "east", "west"))),
            required = listOf("direction")
        ),
        tool("leave_dungeon", "Sale de la mazmorra actual y vuelve a la ubicacion de entrada.", emptyMap(), required = emptyList()),
        tool("end_turn", "Termina el turno actual y devuelve control al jugador.", emptyMap(), required = emptyList())
    )

    val BARD_TOOLS = listOf(
        tool("escalate_to_actor", "El Bard determina que la interaccion requiere un Actor para dialogo profundo.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC o 'new' si es temporal"),
                "context" to PropertyDefinition(type = "string", description = "Contexto de por que se escala al Actor"),
                "group" to PropertyDefinition(type = "boolean", description = "Si es conversacion grupal")
            ),
            required = listOf("npc_id", "context")
        ),
        tool("end_narration", "Termina la narracion actual.", emptyMap(), required = emptyList())
    )

    val ACTOR_CONDUCTOR_TOOLS = listOf(
        tool("delegate_to_actor", "Delega dialogo profundo a Actor Individual para un NPC importante.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC importante"),
                "context" to PropertyDefinition(type = "string", description = "Contexto de la conversacion")
            )
        ),
        tool("end_group_conversation", "Termina la conversacion grupal.",
            mapOf(
                "summary" to PropertyDefinition(type = "string", description = "Resumen de la discusion grupal"),
                "npc_changes" to PropertyDefinition(type = "string", description = "Cambios en multiples NPCs en formato TOON"),
                "tension" to PropertyDefinition(type = "string", description = "Nivel de tension en el grupo", enum = listOf("none", "low", "medium", "high"))
            ),
            required = listOf("summary")
        )
    )

    val ACTOR_INDIVIDUAL_TOOLS = listOf(
        tool("update_npc_diff", "Actualiza el NPC con cambios detectados durante la conversacion.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC"),
                "changes" to PropertyDefinition(type = "string", description = "Cambios en formato JSON")
            )
        ),
        tool("roll_dice", "Tira dados para interacciones sociales u otras acciones.",
            mapOf("expression" to PropertyDefinition(type = "string", description = "Expresion de dados (ej: 1d20+5)"))
        ),
        tool("end_conversation", "Termina la conversacion con el NPC.",
            mapOf(
                "summary" to PropertyDefinition(type = "string", description = "Resumen de lo que paso en la conversacion"),
                "npc_changes" to PropertyDefinition(type = "string", description = "Cambios en el NPC en formato TOON. Vacio si no hubo cambios."),
                "important" to PropertyDefinition(type = "boolean", description = "Si la conversacion fue importante")
            ),
            required = listOf("summary", "important")
        ),
        tool("propose_trade", "El NPC mercader propone cerrar un trato.",
            mapOf(
                "item_id" to PropertyDefinition(type = "string", description = "ID del item del catalogo"),
                "item_name" to PropertyDefinition(type = "string", description = "Nombre del item para mostrar"),
                "action" to PropertyDefinition(type = "string", description = "buy = jugador compra, sell = jugador vende", enum = listOf("buy", "sell")),
                "quantity" to PropertyDefinition(type = "integer", description = "Cantidad de unidades"),
                "price_gp" to PropertyDefinition(type = "integer", description = "Precio total acordado en piezas de oro")
            ),
            required = listOf("item_id", "item_name", "action", "quantity", "price_gp")
        )
    )

    val REFEREE_TOOLS = emptyList<ToolDefinition>()
    val CRONISTA_TOOLS = emptyList<ToolDefinition>()
    val SCULPTOR_TOOLS = emptyList<ToolDefinition>()
    val DRAMATURGO_TOOLS = emptyList<ToolDefinition>()

    fun getToolsForAgent(agentName: String): List<ToolDefinition> {
        return when (agentName) {
            "director" -> DIRECTOR_TOOLS
            "bard" -> BARD_TOOLS
            "actor_conductor" -> ACTOR_CONDUCTOR_TOOLS
            "actor_individual" -> ACTOR_INDIVIDUAL_TOOLS
            "referee" -> REFEREE_TOOLS
            "cronista" -> CRONISTA_TOOLS
            "sculptor" -> SCULPTOR_TOOLS
            "dramaturgo" -> DRAMATURGO_TOOLS
            else -> emptyList()
        }
    }
}
