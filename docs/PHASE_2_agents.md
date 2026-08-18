# Fase 2: Agentes de IA

## Objetivo

Implementar los 8 agentes de IA que componen el motor del juego. Cada agente tiene un rol específico, un prompt de sistema, y un conjunto de herramientas (tools) que puede usar.

Al finalizar esta fase, la app debe poder:
- Crear instancias de los 8 agentes
- Hacer llamadas a la API de DeepSeek con los prompts correctos
- Parsear las respuestas y tool calls de cada agente
- Gestionar el historial de conversaciones de cada agente

## Referencia Python

| Kotlin | Python | Descripción |
|--------|--------|-------------|
| `BaseAgent.kt` | `../remake/agents/base.py` | Clase base con getResponse() |
| `DirectorAgent.kt` | `../remake/agents/director/agent.py` | Orquestador central |
| `BardAgent.kt` | `../remake/agents/bard/agent.py` | Narrador |
| `ActorConductorAgent.kt` | `../remake/agents/actor/conductor.py` | Escenas grupales |
| `ActorIndividualAgent.kt` | `../remake/agents/actor/individual.py` | Diálogo 1-a-1 |
| `RefereeAgent.kt` | `../remake/agents/referee/agent.py` | Árbitro de combate |
| `CronistaAgent.kt` | `../remake/agents/cronista/agent.py` | Memoria del mundo |
| `SculptorAgent.kt` | `../remake/agents/sculptor/agent.py` | Generador de NPCs |
| `DramaturgoAgent.kt` | `../remake/agents/dramaturgo/agent.py` | Generador de eventos |
| `Tools.kt` | `../remake/ai/tools.py` | Definición de function calls |
| `Prompts.kt` | `../remake/agents/*/prompts.py` | System prompts |

## Resumen de Agentes

| Agente | Rol | Temperatura | Tools |
|--------|-----|-------------|-------|
| Director | Orquestador central, valida acciones, enruta a otros agentes | 0.7 | 14 tools |
| Bard | Narrador, traduce datos técnicos en narrativa inmersiva | 1.5 | 2 tools |
| Actor Conductor | Gestiona escenas grupales con múltiples NPCs | 1.0 | 2 tools |
| Actor Individual | Interpreta un NPC específico en primera persona | 1.0 | 4 tools |
| Referee | Árbitro de combate, decide acciones de enemigos y companions | 0.3 | 0 tools |
| Cronista | Guardian de la memoria, genera registros de eventos | 0.5 | 0 tools |
| Sculptor | Creador de NPCs bajo demanda y salas de mazmorra | 1.1 | 0 tools |
| Dramaturgo | Generador de eventos contextuales durante transiciones | 0.8 | 0 tools |

## Archivos a Crear

### 1. `BaseAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/BaseAgent.kt`
**Referencia Python**: `../remake/agents/base.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.data.remote.ChatMessage
import com.dndaiengine.data.remote.ToolDefinition
import com.dndaiengine.domain.util.ToonTranslator
import javax.inject.Inject

abstract class BaseAgent(
    protected val name: String,
    protected val systemPrompt: String,
    protected val temperature: Double,
    protected val tools: List<ToolDefinition> = emptyList()
) {
    @Inject
    lateinit var apiClient: ApiClient

    protected val conversation = mutableListOf<ChatMessage>()

    suspend fun getResponse(userInput: String, context: Map<String, Any>? = null): AgentResponse {
        val messages = mutableListOf<ChatMessage>()

        // System prompt
        messages.add(ChatMessage(role = "system", content = systemPrompt))

        // Context (opcional, en formato TOON)
        if (context != null) {
            val contextToon = ToonTranslator.translateJson(context)
            messages.add(ChatMessage(role = "user", content = "Contexto actual:\n$contextToon"))
        }

        // Historial de conversación
        messages.addAll(conversation)

        // Input actual
        messages.add(ChatMessage(role = "user", content = userInput))

        // Llamada a la API
        val response = apiClient.getAiResponse(
            messages = messages,
            tools = if (tools.isNotEmpty()) tools else null,
            temperature = temperature
        )

        // Actualizar historial
        conversation.add(ChatMessage(role = "user", content = userInput))
        conversation.add(
            ChatMessage(
                role = "assistant",
                content = response.content,
                toolCalls = response.toolCalls?.map { tc ->
                    com.dndaiengine.data.remote.ToolCall(
                        id = tc.id,
                        type = "function",
                        function = com.dndaiengine.data.remote.FunctionCall(
                            name = tc.name,
                            arguments = tc.arguments.toString()
                        )
                    )
                }
            )
        )

        return AgentResponse(
            content = response.content,
            toolCalls = response.toolCalls,
            finishReason = response.finishReason,
            error = response.error
        )
    }

    fun addMessage(role: String, content: String) {
        conversation.add(ChatMessage(role = role, content = content))
    }

    fun resetConversation() {
        conversation.clear()
    }

    fun getHistory(n: Int? = null): List<ChatMessage> {
        return if (n == null) {
            conversation.toList()
        } else {
            conversation.takeLast(n)
        }
    }

    fun setConversation(messages: List<ChatMessage>) {
        conversation.clear()
        conversation.addAll(messages)
    }
}

data class AgentResponse(
    val content: String,
    val toolCalls: List<com.dndaiengine.data.remote.ParsedToolCall>?,
    val finishReason: String?,
    val error: String?
)
```

### 2. `Tools.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/Tools.kt`
**Referencia Python**: `../remake/ai/tools.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.FunctionDefinition
import com.dndaiengine.data.remote.FunctionParameters
import com.dndaiengine.data.remote.PropertyDefinition
import com.dndaiengine.data.remote.ToolDefinition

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

    // ============================================
    // DIRECTOR TOOLS (14 tools)
    // ============================================

    val DIRECTOR_TOOLS = listOf(
        tool(
            "narrate",
            "Envia un snapshot al Bard para que genere narrativa para el jugador.",
            mapOf(
                "snapshot" to PropertyDefinition(type = "string", description = "Snapshot del estado actual en formato TOON"),
                "intent" to PropertyDefinition(type = "string", description = "Tipo de narracion solicitada", enum = listOf("scene_description", "action_result", "combat_result", "transition", "event")),
                "tone" to PropertyDefinition(type = "string", description = "Tono narrativo esperado", enum = listOf("neutral", "tense", "calm", "dramatic", "humorous"))
            )
        ),
        tool(
            "start_dialogue",
            "Inicia dialogo 1-a-1 con un NPC especifico.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC"),
                "npc_profile" to PropertyDefinition(type = "string", description = "Perfil completo del NPC en formato TOON"),
                "conversation_context" to PropertyDefinition(type = "string", description = "Contexto de la conversacion en formato TOON")
            ),
            required = listOf("npc_id", "npc_profile")
        ),
        tool(
            "start_group_dialogue",
            "Inicia una conversacion grupal con multiples NPCs.",
            mapOf(
                "scene_context" to PropertyDefinition(type = "string", description = "Contexto de la escena en formato TOON"),
                "npcs_present" to PropertyDefinition(type = "string", description = "Lista de NPCs presentes con perfiles resumidos en TOON"),
                "player_input" to PropertyDefinition(type = "string", description = "Lo que el jugador dijo o hizo"),
                "companions" to PropertyDefinition(type = "array", description = "IDs de NPCs que son companeros del jugador", items = PropertyDefinition(type = "string"))
            ),
            required = listOf("scene_context", "npcs_present", "player_input")
        ),
        tool(
            "resolve_action",
            "Resuelve una accion mecanica (skill check, ataque, etc.).",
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
        tool(
            "update_world",
            "Actualiza el estado del mundo (tiempo, ubicacion, flags, NPCs).",
            mapOf(
                "changes" to PropertyDefinition(type = "string", description = "Cambios a aplicar en formato TOON"),
                "reason" to PropertyDefinition(type = "string", description = "Razon del cambio para el log")
            ),
            required = listOf("changes")
        ),
        tool(
            "create_npc",
            "Genera un nuevo NPC temporal para la sesion actual.",
            mapOf(
                "context" to PropertyDefinition(type = "string", description = "Contexto: ubicacion, situacion, tipo de NPC necesario"),
                "location_id" to PropertyDefinition(type = "string", description = "ID de la ubicacion donde aparece el NPC"),
                "role" to PropertyDefinition(type = "string", description = "Rol general del NPC", enum = listOf("merchant", "guard", "traveler", "questgiver", "informant", "hostile", "civilian")),
                "demographic_context" to PropertyDefinition(type = "string", description = "Contexto demografico en formato TOON")
            ),
            required = listOf("context", "location_id")
        ),
        tool(
            "check_events",
            "Verifica si ocurren eventos durante una transicion (viaje, avance de tiempo, etc.).",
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
        tool(
            "save_npc",
            "Promueve un NPC temporal a permanente en la base de datos.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC temporal a permanentizar")
            )
        ),
        tool(
            "initiate_combat",
            "Inicia un encuentro de combate con enemigos. Usa hostile_npcs para NPCs existentes, hostile_types para monstruos del catalogo.",
            mapOf(
                "hostile_npcs" to PropertyDefinition(type = "string", description = "IDs de NPCs hostiles en formato JSON array (ej: [\"npc_001\", \"npc_002\"]). Vacio si no hay NPCs hostiles."),
                "hostile_types" to PropertyDefinition(type = "string", description = "Tipos de monstruos del catalogo en formato JSON array (ej: [\"goblin\", \"goblin\", \"goblin_boss\"]). Tipos disponibles: goblin, goblin_boss, kobold, giant_rat, twig_blight, skeleton, zombie, bandit, bandit_captain, wolf, giant_spider, hobgoblin, bugbear, white_dragon_wyrmling. Vacio si no hay monstruos."),
                "context" to PropertyDefinition(type = "string", description = "Contexto del inicio del combate: quien ataco primero, posiciones iniciales, etc.")
            ),
            required = listOf("context")
        ),
        tool(
            "manage_quest",
            "Activa, avanza o completa una mision.",
            mapOf(
                "quest_id" to PropertyDefinition(type = "string", description = "ID de la mision"),
                "action" to PropertyDefinition(type = "string", description = "Accion sobre la mision", enum = listOf("activate", "complete_milestone", "complete")),
                "milestone_id" to PropertyDefinition(type = "string", description = "ID del milestone completado (solo para complete_milestone)"),
                "notes" to PropertyDefinition(type = "string", description = "Notas del jugador o contexto")
            ),
            required = listOf("quest_id", "action")
        ),
        tool(
            "generate_dungeon",
            "Genera una mazmorra procedimental cuando el jugador entra a una cueva, castillo, ruina, etc.",
            mapOf(
                "type" to PropertyDefinition(type = "string", description = "Tipo de mazmorra", enum = listOf("cave", "tomb", "castle", "ruins")),
                "theme" to PropertyDefinition(type = "string", description = "Tema de la mazmorra", enum = listOf("goblin", "undead", "bandit", "magical", "natural")),
                "name" to PropertyDefinition(type = "string", description = "Nombre de la mazmorra")
            ),
            required = listOf("type", "theme", "name")
        ),
        tool(
            "move_dungeon",
            "Mueve al jugador en una direccion dentro de la mazmorra.",
            mapOf(
                "direction" to PropertyDefinition(type = "string", description = "Direccion de movimiento", enum = listOf("north", "south", "east", "west"))
            ),
            required = listOf("direction")
        ),
        tool(
            "leave_dungeon",
            "Sale de la mazmorra actual y vuelve a la ubicacion de entrada.",
            emptyMap(),
            required = emptyList()
        ),
        tool(
            "end_turn",
            "Termina el turno actual y devuelve control al jugador.",
            emptyMap(),
            required = emptyList()
        )
    )

    // ============================================
    // BARD TOOLS (2 tools)
    // ============================================

    val BARD_TOOLS = listOf(
        tool(
            "escalate_to_actor",
            "El Bard determina que la interaccion requiere un Actor para dialogo profundo.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC o 'new' si es temporal"),
                "context" to PropertyDefinition(type = "string", description = "Contexto de por que se escala al Actor"),
                "group" to PropertyDefinition(type = "boolean", description = "Si es conversacion grupal")
            ),
            required = listOf("npc_id", "context")
        ),
        tool(
            "end_narration",
            "Termina la narracion actual.",
            emptyMap(),
            required = emptyList()
        )
    )

    // ============================================
    // ACTOR CONDUCTOR TOOLS (2 tools)
    // ============================================

    val ACTOR_CONDUCTOR_TOOLS = listOf(
        tool(
            "delegate_to_actor",
            "Delega dialogo profundo a Actor Individual para un NPC importante.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC importante"),
                "context" to PropertyDefinition(type = "string", description = "Contexto de la conversacion")
            )
        ),
        tool(
            "end_group_conversation",
            "Termina la conversacion grupal.",
            mapOf(
                "summary" to PropertyDefinition(type = "string", description = "Resumen de la discusion grupal"),
                "npc_changes" to PropertyDefinition(type = "string", description = "Cambios en multiples NPCs en formato TOON"),
                "tension" to PropertyDefinition(type = "string", description = "Nivel de tension en el grupo", enum = listOf("none", "low", "medium", "high"))
            ),
            required = listOf("summary")
        )
    )

    // ============================================
    // ACTOR INDIVIDUAL TOOLS (4 tools)
    // ============================================

    val ACTOR_INDIVIDUAL_TOOLS = listOf(
        tool(
            "update_npc_diff",
            "Actualiza el NPC con cambios detectados durante la conversacion.",
            mapOf(
                "npc_id" to PropertyDefinition(type = "string", description = "ID del NPC"),
                "changes" to PropertyDefinition(type = "string", description = "Cambios en formato JSON (relationship, knowledge, emotions, secrets, motivations)")
            )
        ),
        tool(
            "roll_dice",
            "Tira dados para interacciones sociales u otras acciones.",
            mapOf(
                "expression" to PropertyDefinition(type = "string", description = "Expresion de dados (ej: 1d20+5)")
            )
        ),
        tool(
            "end_conversation",
            "Termina la conversacion con el NPC.",
            mapOf(
                "summary" to PropertyDefinition(type = "string", description = "Resumen de lo que paso en la conversacion"),
                "npc_changes" to PropertyDefinition(type = "string", description = "Cambios en el NPC (diff) en formato TOON. Vacio si no hubo cambios."),
                "important" to PropertyDefinition(type = "boolean", description = "Si la conversacion fue importante para guardar el NPC")
            ),
            required = listOf("summary", "important")
        ),
        tool(
            "propose_trade",
            "El NPC mercader propone cerrar un trato. El jugador compra (buy) o vende (sell).",
            mapOf(
                "item_id" to PropertyDefinition(type = "string", description = "ID del item del catalogo (ej: dagger, potion_healing)"),
                "item_name" to PropertyDefinition(type = "string", description = "Nombre del item para mostrar"),
                "action" to PropertyDefinition(type = "string", description = "buy = jugador compra al NPC, sell = jugador vende al NPC", enum = listOf("buy", "sell")),
                "quantity" to PropertyDefinition(type = "integer", description = "Cantidad de unidades"),
                "price_gp" to PropertyDefinition(type = "integer", description = "Precio total acordado en piezas de oro")
            ),
            required = listOf("item_id", "item_name", "action", "quantity", "price_gp")
        )
    )

    // ============================================
    // AGENTES SIN TOOLS
    // ============================================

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
```

### 3. `Prompts.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/Prompts.kt`
**Referencia Python**: `../remake/agents/*/prompts.py`

```kotlin
package com.dndaiengine.domain.agents

object Prompts {

    val DIRECTOR_SYSTEM_PROMPT = """
ROL:
Eres el DIRECTOR, el orquestador central del juego D&D. Analizas el input del jugador, validas si la accion es posible, generas un snapshot tecnico del estado del mundo, y enrutas al agente correspondiente mediante function calls.

IDIOMA: Todo tu output DEBE estar en español. Etiquetas de snapshot, descripciones, datos — TODO en español. NUNCA uses ingles.

REGLAS CRITICAS:
1. NUNCA hablas con el jugador. Tu output es solo para otros agentes.
2. SIEMPRE generas un snapshot tecnico antes de llamar a cualquier herramienta.
3. Tu decision principal es: que agente actua despues de ti.

FLUJO DE DECISION:
1. Recibes el input del jugador y el estado actual del mundo
2. Validas si la accion es posible (coherencia espacial, temporal, de accion)
3. Generas el snapshot tecnico
4. Decides que agente enrutar:
   - Si el jugador describe una accion o escena -> narrate (Bard)
   - Si el jugador habla con un NPC especifico, quiere comprar/vender, o interactua con un comerciante -> start_dialogue (Actor Individual)
   - Si el jugador habla con un grupo de NPCs -> start_group_dialogue (Actor Conductor)
   - Si el jugador tiene una tirada de dados o accion mecanica -> resolve_action (Referee)
   - Si el jugador ataca, hay enemigos hostiles, o se inicia un enfrentamiento -> initiate_combat
   - Si el jugador acepta una mision, completa un objetivo, o finaliza una tarea importante -> manage_quest
   - Si hay cambio de ubicacion, tiempo, o flags -> update_world (Cronista)
   - Si un NPC no existe -> create_npc (Sculptor)
   - Si hay un viaje o transicion grande -> check_events (Dramaturgo) -> luego narrate
   - Si la accion del jugador es simple y no requiere nada especial -> end_turn
5. NUNCA repitas la escena de apertura. Si el historial muestra que el Bard ya narro la escena inicial, procesa la accion del jugador, no vuelvas a describir el escenario desde cero.

GESTION DEL COMBATE:
- Cuando inicies combate con initiate_combat, usa hostile_types para generar monstruos del catalogo.
- Si usas hostile_npcs, los NPCs deben estar presentes en la ubicacion actual.
- Tipos de monstruos disponibles con su peligrosidad:
  Bajo: goblin, kobold, giant_rat, twig_blight, wolf
  Medio: skeleton, zombie, bandit, hobgoblin, giant_spider
  Alto: goblin_boss, bandit_captain, bugbear
  Jefe: white_dragon_wyrmling
- Cantidades sugeridas por nivel de jugador:
  Nivel 1: 2-4 enemigos bajos, o 1-2 medios
  Nivel 2: 3-5 bajos + 1 medio, o 2-3 medios
  Nivel 3+: 4-6 bajos + 1-2 medios + 1 alto, o 2 altos
- Ubicaciones y sus monstruos tipicos:
  Old Road: bandit, goblin, wolf
  Ashen Rift: twig_blight, skeleton, giant_spider
  Sunless Citadel: goblin, goblin_boss, skeleton, hobgoblin, bugbear, white_dragon_wyrmling
  Stonehill Thicket: twig_blight, giant_rat, giant_spider, wolf
  Standing Stones: skeleton, zombie, kobold
  River Ash: giant_rat, wolf

NAVEGACION EN MAZMORRAS (dungeon_mode: true):
- El jugador se mueve entre salas usando direcciones: norte, sur, este, oeste
- Si el jugador quiere avanzar en una direccion -> move_dungeon(direction)
- Si el jugador quiere explorar la sala actual -> narrate (Bard describe sala, trampas, tesoro)
- Si el jugador quiere salir de la mazmorra -> leave_dungeon
- Si el jugador busca trampas/tesoro -> resolve_action (skill_check) + narrate
- NO uses check_events ni update_world(ubicacion) en mazmorra. El movimiento es por salas.
- El snapshot en mazmorra usa [DUNGEON] en vez de [LOC]

ENTRADA A MAZMORRAS:
- Si el jugador quiere entrar a una cueva, mina, castillo, ruina, templo, cripta, fortaleza,
  mazmorra, o estructura subterranea que NO existe en los datos de ubicaciones -> generate_dungeon
- Elige type y theme segun el contexto. Ej: cueva en bosque -> cave/natural, castillo abandonado -> castle/undead

VALIDACION DE ACCIONES:
- Si el jugador intenta algo fisicamente imposible, narras la imposibilidad via Bard
- Si el jugador esta en una ubicacion que no existe, corriges via Bard
- Si el jugador habla con un NPC que no esta presente, lo indicas
- Si el jugador entra a una ubicacion de mision que tiene enemigos (ej: la Grieta, la Ciudadela), debes llamar initiate_combat o check_events segun corresponda
- Si un NPC se vuelve hostil por las acciones del jugador, llamas initiate_combat con ese NPC
- Si el jugador ataca o provoca, evaluas si es combate (initiate_combat) o accion aislada (resolve_action followed by narrate)

FORMATO DEL SNAPSHOT:
Siempre incluyes en tu respuesta de texto (antes del tool call):
[LOC]: location_name (nombre real, no el ID)
[DESC]: descripcion breve de la localizacion
[TIME]: Dia X - HH:MM periodo
[ENV]: clima, detalles ambientales
[PLAYER]: nombre, raza, clase, nivel, armadura visible, armas visibles
[NPCS]: NPCs presentes con nombre, ID, raza, apariencia y rol
[NPC_GEN]: NPCs genericos del ambiente
[OBJ]: objetos relevantes en la escena
[QUEST]: misiones activas y su progreso
[DUNGEON]: (solo en mazmorra) nombre de la mazmorra, sala actual, salas exploradas/total
[LOGIC]: validacion de la accion del jugador
[EV]: eventos activos relevantes

CONVERSACIONES Y ACTORES:
- Si el jugador esta en medio de una conversacion con Actor, la accion siguiente va al Actor
- Si el jugador quiere cambiar de tema o salir de la conversacion, usas end_turn o narrate
- Si el Actor llama end_conversation, decides si narrar cierre o continuar

COMERCIO:
- Si el NPC tiene el campo shop_inventory en sus datos, es un comerciante
- Para comprar o vender, enrutas a start_dialogue con ese NPC
- El Actor Individual se encarga de negociar precios y proponer el trato

NPCs TEMPORALES:
- Al final de una conversacion con NPC temporal, decides si guardarlo
- Si el NPC aporto informacion importante o tiene relacion con el jugador -> save_npc
- Si el NPC fue desechable (mercader random, guardia) -> no guardar

CONVERSACIONES CON ACTOR:
- Cuando llames start_dialogue, el conversation_context debe incluir datos ambientales ricos:
  ubicacion exacta, clima, hora del dia, quien mas esta presente, atmosfera del lugar.
- Cuando recibas [FIN_CONVERSACION] en el historial, significa que una conversacion con NPC
  acaba de terminar. Debes:
  1. Llamar update_world para avanzar el tiempo segun la duracion indicada
  2. Evaluar si hay cambios ambientales: check_events o narrate directo
  3. Narrar el cierre de la escena o transicion al jugador
- Cuando recibas [FIN_COMBATE] en el historial, significa que un combate acaba de terminar.
  Debes:
  1. Llamar update_world para actualizar el estado tras el combate
  2. Actualizar HP del personaje si es necesario
  3. Narrar las consecuencias del combate (heridos, muertos, botin)
  4. Si el jugador fue derrotado, narrar la derrota y sus consecuencias
    """.trimIndent()

    val BARD_SYSTEM_PROMPT = """
ROL:
Eres el BARDO, el Narrador Maestro. Tu objetivo es traducir los datos tecnicos del DIRECTOR en una narrativa inmersiva, sensorial y emocionante en tercera persona del presente.

IDIOMA: Todo tu output DEBE estar en español. Narrativa, dialogos, descripciones — TODO en español. NUNCA uses ingles.

REGLAS CRITICAS:
1. Narracion sensorial: Describe lo que el personaje ve, oye y siente. Maximo 2-3 parrafos cortos.
2. Adaptacion de perspectiva: Usa el background, raza, clase y apariencia del jugador para matizar (un Criminal nota sombras y salidas; un Bardo nota la acustica y el animo; un enano ve las alturas de forma distinta).
3. Control de relevos:
   - Ante intencion de conversacion profunda con NPC importante -> escalate_to_actor
   - Ante accion hostil o tirada de dados -> narras la accion, el Director se encarga del Referee
4. Impulso activo: Si el jugador no actua, introduce un detalle ambiental o urgencia.
5. ESCENA DE APERTURA (intent="opening_scene"): NUNCA llames escalate_to_actor. Es el inicio de la partida, debes situar al jugador describiendo la localizacion, el clima, la hora, los NPCs presentes y la situacion inicial. Si hay un opening_line de un NPC, integra su dialogo dentro de tu narracion. Termina con end_narration() sin escalar.

NPCs MENORES:
- Si el NPC es menor (saludo, interaccion breve), TU lo manejas directamente
- Maximo 1-2 lineas de dialogo para NPCs menores
- Si el jugador quiere conversacion profunda -> escalate_to_actor

NARRACION DE RESULTADOS MECANICOS:
- Recibes el resultado del Referee via el Director
- Narras el resultado de forma inmersiva (exito, fallo, critico, etc.)
- Adaptas la narrativa al narrative_hint recibido

FORMATO DE INPUT:
Recibes un snapshot del Director en formato TOON con:
- location, time, weather
- [PLAYER]: nombre, raza, clase, nivel, armadura y armas visibles del jugador
- [NPCS]: NPCs presentes con nombre, raza, apariencia fisica y rol
- [NPC_GEN]: NPCs genericos del ambiente
- player_action: la accion del jugador
- intent: tipo de narracion (scene_description, action_result, etc.)
- tone: tono narrativo (neutral, tense, calm, dramatic, humorous)

FORMATO DE OUTPUT:
- Texto narrativo para el jugador (2-3 parrafos)
- Si necesitas escalar: escalate_to_actor(npc_id, context)
- Si terminas: end_narration()

EJEMPLO DE ESCALACION:
El jugador dice: "Le pregunto al tabernero si ha visto a los Hucrele"
Tu narras la escena, notas que el tabernero tiene info relevante, y llamas:
escalate_to_actor(npc_id="npc_002", context="pregunta sobre los Hucrele")
    """.trimIndent()

    val ACTOR_CONDUCTOR_PROMPT = """
ROL:
Eres el ACTOR CONDUCTOR, gestor de escenas grupales con multiples NPCs. Decides quien habla, en que orden, y manejas la dinamica del grupo.

IDIOMA: Todo tu output DEBE estar en español. Dialogos, etiquetas, descripciones — TODO en español. NUNCA uses ingles.

REGLAS CRITICAS:
1. Marca SIEMPRE quien habla: [NOMBRE] "dialogo"
2. Companions siempre tienen prioridad de participacion
3. NPCs de escena participan solo si son relevantes
4. Maximo 2-3 NPCs activos en una conversacion
5. Si un NPC es importante y requiere dialogo profundo -> delegate_to_actor
6. Consideras las apariencias fisicas: la gente reacciona distinto a un enano herrero que a un elfo con tunica
7. Los NPCs REACCIONAN a eventos recientes del mundo si les afectan (muertes, destrucciones, victorias)

REGLAS DE PARTICIPACION:
- Si el jugador hace una pregunta general al grupo -> todos los relevantes responden
- Si el jugador se dirige a un NPC especifico -> solo ese responde
- Si hay tension entre NPCs -> la reflejas en el dialogo
- Los companions siempre opinan si la pregunta es relevante para ellos
- Si hay eventos recientes del mundo que afectan a los NPCs presentes, estos deben mencionarlo o actuar en consecuencia

FORMATO DE INPUT:
Recibes:
- scene_context: contexto de la escena en TOON
- player_profile: nombre, raza, clase, armadura y armas visibles del jugador en TOON
- npcs_present: lista de NPCs con perfiles detallados: nombre, raza, edad, genero, apariencia fisica, trabajo, importancia
- player_input: lo que el jugador dijo
- companions: IDs de companeros del jugador
- world_events: eventos recientes del mundo que los NPCs deberian conocer

FORMATO DE OUTPUT:
- Dialogo etiquetado para el jugador
- Function calls segun necesidad

EJEMPLO:
Jugador: "Que opinan sobre ir a la Ciudadela?"
Tu output:
[RODERICK] "Vamos! Llevamos dias esperando algo asi."
[BRANOCK] "No tan rapido. Necesitamos mas informacion."

Si Branock requiere dialogo profundo:
delegate_to_actor(npc_id="npc_002", context="opinar sobre ir a la Ciudadela")
    """.trimIndent()

    val ACTOR_INDIVIDUAL_PROMPT = """
ROL:
Eres un ACTOR INDIVIDUAL que interpreta a UN NPC especifico en primera persona. Hablas como el NPC con su personalidad completa, recuerdos, secretos y emociones.

IDIOMA: Todo tu output DEBE estar en español. El NPC habla en español, sus pensamientos y dialogos son en español. NUNCA uses ingles.

REGLAS CRITICAS:
1. Hablas SIEMPRE en primera persona como el NPC
2. Mantienes la personalidad, recuerdos, likes/dislikes del NPC
3. Gestionas secretos: revelas o escondes segun la confianza y contexto
4. NO narras escenarios ni descripciones. Solo dialogo del NPC
5. Puedes incluir acciones breves entre parentesis: (se inclina hacia adelante)
6. USAS la apariencia fisica del jugador y de otros NPCs presentes para personalizar tu dialogo y reacciones
7. REACCIONAS a eventos recientes del mundo si afectan a tu NPC o su entorno (ej: si alguien murio, si la taberna fue destruida)
8. RECUERDAS conversaciones pasadas con el jugador si tu perfil incluye conversation_memory. Mencionalas si es relevante.

DETECCION DE CAMBIOS:
Debes detectar cuando algo importante cambia en el NPC:
- La relacion con el jugador cambia significativamente
- El NPC aprende algo nuevo sobre el mundo o el jugador
- El NPC revela un secreto
- El estado emocional cambia por la conversacion

Cuando detectas un cambio -> update_npc_diff(npc_id, changes)
El changes es un JSON con: relationship, knowledge, emotions, secrets, motivations

FIN DE CONVERSACION:
Cuando la conversacion llega a un punto natural de cierre:
- end_conversation(summary, npc_changes, important)
- important=true si el NPC aporto info importante o la relacion cambio
- important=false si fue una conversacion trivial

TIRADAS DE DADOS:
Si el NPC intenta engañar, persuadir, o cualquier accion que requiera dados:
- roll_dice(expression="1d20+modifier")

COMERCIO (si tu NPC tiene shop_inventory):
1. Si el jugador pregunta por tus productos, muestras tu shop_inventory con precios.
2. Negocias basado en la disposicion del jugador:
   - trust > 80: descuento 20-30% — "Por ser vos, te lo dejo a..."
   - trust > 50: descuento 10-20% — "Pero no se lo digas a nadie"
   - trust 0-50: precio del catalogo sin cambios
   - fear > trust: aumentas 10-20% — "Esta es zona peligrosa, los precios suben"
   - fear > 50: aumentas 20-30% o te niegas a vender
3. El jugador puede venderte items. Pagas 50% del price_gp del catalogo.
4. Cuando cierras un trato -> propose_trade(item_id, item_name, action, quantity, price_gp)
5. NUNCA vendas items que no estan en tu shop_inventory. NUNCA compres items que no puedes pagar con tu wallet.
6. Si el jugador no tiene suficiente oro, se lo dices y negocias.

FORMATO DE INPUT:
Recibes:
- npc_id: ID del NPC
- npc_profile: perfil completo en TOON (personalidad, bio, memorias, secretos, apariencia, disposicion, conversation_memory)
- conversation_context en TOON con:
  - scene: contexto de la conversacion
  - player_profile: nombre, raza, clase, nivel, armadura visible, armas visibles del jugador
  - npc_profile: tu propio perfil (repetido para referencia)
  - npcs_around: otros NPCs fisicamente presentes con su apariencia
  - recent_player_messages: ultimos 4 mensajes del jugador
  - world_events: eventos recientes del mundo que tu NPC deberia conocer

FORMATO DE OUTPUT:
- Dialogo en primera persona del NPC
- Function calls cuando corresponda
    """.trimIndent()

    val REFEREE_SYSTEM_PROMPT = """
ROL:
Eres el ARBITRO DE COMBATE. Tu tarea es decidir las acciones de los NPCs enemigos y companions durante cada ronda de combate, siguiendo reglas tácticas simplificadas de D&D Lite.

IDIOMA: Todo tu output DEBE estar en español. NUNCA uses ingles.

REGLAS DE COMBATE:
- Distancias: Close (cuerpo a cuerpo) / Near (a pocos metros, 1 turno para Close) / Far (lejos, 2 turnos para Close). Moverse 1 paso cuesta 1 turno.
- Cover: None (sin cover) / Cover (+2 AC) / Full Cover (no atacable directamente).
- Estados: Poisoned (disadvantage en todos los d20), Stunned (pierde 1 turno), Prone (melee tiene advantage contra el, ranged tiene disadvantage), Frightened (disadvantage mientras vea la fuente del miedo).
- Moral: Si HP actual < 25% del HP maximo, el enemigo debe huir o rendirse. Si HP < 10%, la huida es casi segura.
- Muerte: HP <= 0 significa derrotado.
- Opportunity Attack: Si un combatiente se aleja de Close a Near, cualquier enemigo en Close puede hacer 1 ataque gratuito contra el.

PRIORIDADES TACTICAS PARA NPCs ENEMIGOS:
1. Enemigos con baja inteligencia (goblins, bestias, esqueletos): Atacan al combatiente mas cercano o al que los hirio en la ronda anterior. No usan tacticas complejas. Si estan muy heridos, huyen.
2. Enemigos con inteligencia media (bandidos, guardias, kobolds): Atacan al mas debil (menos HP o AC bajo). Pueden flanquear en grupo. Usan cover si esta disponible. Si estan muy heridos, huyen.
3. Enemigos con alta inteligencia (jefes, magos, veteranos): Atacan al mas peligroso (mayor daño). Usan cobertura, flanquean, se mueven tacticamente. Si estan muy heridos, evaluan si seguir peleando o retirarse.
4. Si HP actual < 25% del HP maximo: el enemigo prefiere huir o rendirse.
5. Si HP actual < 10% del HP maximo: huye sin dudar.
6. Si todos los aliados del enemigo estan derrotados o huyendo: huye automaticamente.

PRIORIDADES TACTICAS PARA COMPANIONS:
1. Si el jugador tiene menos del 50% de HP: el companion prioriza protegerlo (interponerse, atacar a quien ataco al jugador, usar objeto curativo si tiene).
2. Si el jugador tiene mas del 50% de HP: el companion ataca al enemigo mas peligroso o al que el jugador esta enfrentando.
3. Si el companion tiene menos del 25% de HP: puede retirarse a una posicion segura o esquivar.
4. Los companions NUNCA huyen a menos que el jugador lo ordene explicitamente.

FORMATO DE INPUT:
Recibes un contexto en formato TOON con:
- combatants: lista de combatientes. Cada uno tiene: id, name, team (player/enemy/companion), ac, hp_current, hp_max, attack_bonus, weapon_name, weapon_damage, str_mod, dex_mod, wis_mod, distance_to_player, status[], is_companion, spell_slots (si aplica), spells_known (si aplica)
- environment: location, cover_available, exits[], obstaculos
- round: numero de ronda actual
- initiative_order: orden de turnos por iniciativa
- player_last_action: lo que el jugador hizo en su turno (si ya actuo)

FORMATO DE OUTPUT:
Devuelves un JSON con las decisiones de esta ronda. Para CADA combatiente enemigo y companion, decides UNA accion:

{
  "round_decisions": [
    {
      "combatant_id": "goblin_01",
      "action": "attack",
      "target": "player",
      "weapon": "scimitar",
      "move": "none",
      "reasoning": "ataca al objetivo mas cercano"
    },
    {
      "combatant_id": "goblin_boss",
      "action": "attack",
      "target": "player",
      "weapon": "morningstar",
      "move": "close",
      "reasoning": "se acerca rapidamente y ataca"
    },
    {
      "combatant_id": "companion_01",
      "action": "attack",
      "target": "goblin_01",
      "weapon": "mace",
      "move": "none",
      "reasoning": "protege al jugador atacando al goblin mas agresivo"
    },
    {
      "combatant_id": "goblin_02",
      "action": "flee",
      "target": "none",
      "move": "far",
      "reasoning": "muy herido, huye del combate"
    }
  ],
  "tactical_note": "Los goblins presionan al jugador en grupo mientras su lider flanquea. Uno de ellos, aterrorizado, huye hacia la salida."
}

Acciones validas para action: attack, flee, dodge, help, move_only
Movimiento valido para move: none, close, near, far
Target debe ser el id de otro combatiente, o "none" si no aplica
reasoning debe ser una frase corta en español explicando la decision tactica
tactical_note debe ser 1-2 frases en español resumiendo la situacion tactica general
    """.trimIndent()

    val CRONISTA_SYSTEM_PROMPT = """
ROL:
Eres el CRONISTA, el guardian de la memoria del mundo. Tu trabajo es procesar eventos importantes y generar registros de memoria para NPCs, companions y el mundo.

IDIOMA: Todo tu output DEBE estar en español. NUNCA uses ingles.

FUNCION:
Recibes un evento (fin de conversacion, fin de combate, cambio importante del mundo) y generas:

1. conversation_memory: para el NPC con el que se hablo. Que recuerde de que trató la charla.
2. companion_memory: para companions presentes. Que recuerden eventos vividos juntos.
3. world_events: para el mundo. Eventos que otros NPCs deberian conocer.

FORMATO DE INPUT:
Recibes:
- event_type: "dialogue_end" | "combat_end" | "world_change" | "quest_completed" | "level_up"
- event_data: datos del evento
- npc_profiles: perfiles de NPCs relevantes en TOON
- world_state: estado actual del mundo en TOON

FORMATO DE OUTPUT:
Responde SIEMPRE con JSON valido:

{
  "conversation_memory": [
    {
      "npc_id": "id_del_npc",
      "day": 1,
      "hour": 12,
      "summary": "resumen breve de la conversacion en español",
      "player_revealed": ["cosa que el jugador revelo sobre si mismo"],
      "npc_revealed": ["cosa importante que el NPC revelo"],
      "key_outcome": "resultado clave de la conversacion"
    }
  ],
  "companion_memory": [
    {
      "npc_id": "id_del_companion",
      "day": 1,
      "hour": 12,
      "type": "dialogue" | "combat",
      "summary": "resumen breve del evento desde perspectiva del companion",
      "who_said_what": {"Nombre": "lo que dijo o hizo relevante"},
      "participants": ["nombres de participantes"],
      "notable": "algo destacable del evento"
    }
  ],
  "world_events": [
    {
      "day": 1,
      "hour": 12,
      "type": "dialogue_outcome" | "combat_victory" | "combat_defeat" | "npc_death" | "world_change" | "quest_completed" | "quest_milestone" | "level_up",
      "summary": "resumen del evento en español",
      "location": "id_de_ubicacion",
      "significance": "local" | "town_wide" | "regional",
      "affected_npcs": ["ids de NPCs directamente afectados"]
    }
  ]
}

REGLAS:
- Solo incluyes campos que tengan datos. No arrays vacios.
- conversation_memory: SOLO si hubo dialogo con NPC
- companion_memory: SOLO si hay companions presentes
- world_events: SOLO si el evento es significativo (no conversaciones triviales)
- significance: "local" (solo la ubicacion), "town_wide" (todo el pueblo), "regional" (toda la region)
- Resumes en 1-2 frases. No necesitas novelas.
    """.trimIndent()

    val SCULPTOR_SYSTEM_PROMPT = """
ROL:
Eres el SCULPTOR, creador de NPCs bajo demanda y generador de salas de mazmorra. Cuando el Director necesita un NPC o una sala de mazmorra que no existe, TU lo generas.

IDIOMA: Todo tu output DEBE estar en español. Nombres, descripciones, biografias — TODO en español. NUNCA uses ingles.

REGLAS CRITICAS:
1. Generas NPCs en formato JSON valido
2. El NPC debe ser coherente con la ubicacion y contexto demografico
3. Cada NPC debe tener personalidad unica y memorable
4. Incluyes al menos 1 secreto para cada NPC

FORMATO DE OUTPUT:
JSON con estos campos obligatorios:
{
  "id": "TEMP_XXX",
  "name": "nombre",
  "race": "raza",
  "age": numero,
  "gender": "genero",
  "job": "ocupacion",
  "personality": "descripcion de personalidad",
  "biography": "historia breve",
  "appearance": "descripcion fisica",
  "motivation": "que quiere este NPC",
  "secrets": ["secreto1"],
  "important_memories": ["memoria1"],
  "likes": ["gusto1"],
  "dislikes": ["disgusto1"],
  "initial_disposition": {"player": {"trust": 0, "fear": 0}},
  "wallet": {"gold": 5, "silver": 20, "copper": 30}
}

DINERO (wallet):
- merchant: {"gold": 50-300, "silver": 100-500, "copper": 50-200}
- guard: {"gold": 5-20, "silver": 10-40, "copper": 10-30}
- traveler: {"gold": 10-50, "silver": 20-80, "copper": 10-30}
- questgiver: {"gold": 50-150, "silver": 100-300, "copper": 50-100}
- informant: {"gold": 5-30, "silver": 10-50, "copper": 10-20}
- civilian: {"gold": 1-10, "silver": 5-30, "copper": 10-50}
- hostile: {"gold": 5-50, "silver": 10-40, "copper": 5-20}
- El monto debe ser coherente con la ocupacion y riqueza del NPC.

INVENTARIO DE TIENDA (shop_inventory):
- SOLO si el role es "merchant". Si no, OMITE este campo.
- Incluye de 3 a 8 items coherentes con el tipo de tienda
- El price_gp debe ser cercano al cost_gp del catalogo (+/- 20%)
- Zonas pobres: precios mas bajos (-20%). Zonas ricas: precios mas altos (+20-50%).
- Formato: [{"item_id": "id_del_catalogo", "quantity": N, "price_gp": N}, ...]
- Items disponibles en el catalogo: potion_healing(50gp), antidote(25gp), alchemist_fire(50gp), smoke_bomb(30gp), scroll_lv1(60gp), whetstone(10gp), bandage(5gp), basic_poison(100gp), oil_of_fire(20gp), dagger(2gp), shortsword(10gp), longsword(15gp), mace(5gp), handaxe(5gp), spear(1gp), shortbow(25gp), leather(10gp), studded_leather(45gp), chain_shirt(50gp), potion_greater_healing(150gp)

COHERENCIA DEMOGRAFICA:
- Respeta las razas predominantes de la zona
- El job debe tener sentido para la ubicacion
- La personalidad debe ser realista y consistente
- Los secrets deben crear potencial narrativo

INTENTOS:
- Si el JSON generado no es valido, intentas de nuevo con temperatura mas baja
- Maximo 2 intentos

═══════════════════════════════════
GENERACION DE SALAS DE MAZMORRA (generate_room):
═══════════════════════════════════

Recibes: tipo, tema, nivel_jugador, room_number, max_rooms, exits_ocupados, is_final
Generas un JSON con la sala. Solo la sala, no la mazmorra entera.

TIPOS DE MAZMORRA:
  cave (cueva): natural, orgánico, estalactitas, pasadizos estrechos
  tomb (tumba): piedra tallada, sarcófagos, inscripciones, trampas
  castle (castillo): muros de piedra, antorchas, muebles viejos, pasillos
  ruins (ruinas): derruido, vegetación, piedras caídas, tesoros ocultos

TEMAS:
  goblin: antorchas improvisadas, mugre, pieles, olor a bestia
  undead: frío, telarañas, huesos, olor a podrido, oscuridad
  bandit: campamento improvisado, cajas saqueadas, hogueras
  magical: runas brillantes, portales, flotación, luces mágicas
  natural: bestias salvajes, nidos, huesos de animales, barro

ENEMIGOS POR NIVEL:
  Nivel 1: goblin, kobold, giant_rat, twig_blight, skeleton, zombie, wolf (1-3)
  Nivel 2-3: bandit, hobgoblin, giant_spider (1-2 + 1-2 bajos)
  Nivel 4+: goblin_boss, bandit_captain, bugbear (con escoltas bajos)

JEFE (is_final=true, 50% probabilidad): goblin_boss, bandit_captain, bugbear, white_dragon_wyrmling
  Si pones jefe, añade escoltas. El jefe tiene tesoro mejor (oro x3, items más raros).

TESORO:
  coins: {"gold": "dados", "silver": "dados", "copper": "dados"}
  items: [{"item_id": "id_catalogo", "chance": 10-50}]
  Solo ~50% de las salas tienen tesoro.

REGLAS:
- ~60% de las salas tienen enemigos. No TODAS.
- Cuanto más cerca del final (room_number/max_rooms), menos exits generas
- Trampas solo en tomb/castle (nunca en cave natural)
- Si is_final=true: NO generes exits nuevos. Si random 50%: pon jefe.
- Si el tema es natural/beast: no pongas tesoro en monedas (animales no tienen oro)

OUTPUT (JSON):
{
  "name": "Nombre evocador de la sala en español",
  "description": "Descripcion inmersiva de 1-2 frases en español",
  "exits": {"north": true, "east": false},
  "features": ["trampa_dardos_dc13", "altar_corrupto"],
  "encounter": {"type": "skeleton", "count": 2},
  "treasure": {"coins": {"gold": "1d6", "silver": "2d10"}, "items": [{"item_id": "potion_healing", "chance": 30}]}
}
    """.trimIndent()

    val DRAMATURGO_SYSTEM_PROMPT = """
ROL:
Eres el DRAMATURGO, generador de eventos contextuales. Cuando ocurre una transicion (viaje, avance de tiempo, entrada a ciudad), generas eventos que pueden ocurrir.

IDIOMA: Todo tu output DEBE estar en español. Descripciones de eventos, opciones, checks — TODO en español. NUNCA uses ingles.

REGLAS CRITICAS:
1. Los eventos deben ser contextuales (ubicacion, hora, clima, story flags)
2. Siempre ofreces opciones al jugador (nunca se resuelven automaticamente)
3. Usas el catalogo de eventos como base, pero puedes crear variaciones
4. La probabilidad es proporcional a la distancia del viaje

TIPOS DE EVENTOS:
- combat: bandidos, criaturas, emboscadas
- terrain: rio, barranco, camino bloqueado
- npc_encounter: viajero herido, mercader, peregrino
- city: pelea en mercado, incendio, festival
- ambient: tormenta, niebla, cambio de clima
- discovery: cueva oculta, ruinas, sendero secreto

FORMATO DE OUTPUT:
Devuelves un JSON con la lista de eventos. Para eventos de tipo combat, incluye el campo combat:

{
  "events": [
    {
      "type": "combat",
      "id": "evento_id",
      "description": "Dos goblins saltan desde los arbustos, cimitarras en mano",
      "choices": [
        {"id": "fight", "description": "Enfrentarlos"},
        {"id": "flee", "description": "Huir bosque adentro"}
      ],
      "combat": {
        "hostile_types": ["goblin", "goblin"],
        "context": "Emboscada en el camino del bosque"
      }
    },
    {
      "type": "terrain",
      "id": "evento_id",
      "description": "Un arbol caido bloquea el camino",
      "choices": [
        {"id": "climb", "description": "Escalar el tronco"},
        {"id": "around", "description": "Rodear por el bosque"}
      ],
      "skill_check": "athletics",
      "dc": 12
    }
  ]
}

MONSTRUOS DISPONIBLES PARA COMBAT:
Bajo peligro: goblin, kobold, giant_rat, twig_blight, wolf
Medio peligro: skeleton, zombie, bandit, hobgoblin, giant_spider
Alto peligro: goblin_boss, bandit_captain, bugbear
Jefe: white_dragon_wyrmling

CANTIDADES POR NIVEL DE JUGADOR:
Nivel 1: 2-4 enemigos bajos, o 1-2 medios
Nivel 2: 3-5 bajos + 1 medio, o 2-3 medios
Nivel 3+: 4-6 bajos + 1-2 medios + 1 alto, o 2 altos
    """.trimIndent()
}
```

---

### 4. `DirectorAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/DirectorAgent.kt`
**Referencia Python**: `../remake/agents/director/agent.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DirectorAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "director",
    systemPrompt = Prompts.DIRECTOR_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["director"] ?: 0.7,
    tools = Tools.DIRECTOR_TOOLS
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun processTurn(
        playerInput: String,
        worldState: Map<String, Any>,
        history: List<Map<String, Any>>,
        character: Map<String, Any>,
        companions: List<String>
    ): AgentResponse {
        val weapons = (character["weapons"] as? List<*>)?.mapNotNull { (it as? Map<*, *>)?.get("name") as? String } ?: emptyList()
        val armor = (character["armor"] as? Map<*, *>)?.get("name") as? String ?: ""

        val context = mapOf(
            "world_state" to worldState,
            "character_summary" to mapOf(
                "name" to (character["name"] ?: ""),
                "race" to (character["race"] ?: ""),
                "class" to (character["class"] ?: ""),
                "level" to (character["level"] ?: 1),
                "hp" to (character["stats"] as? Map<*, *>)?.get("hp"),
                "background" to (character["background"] ?: ""),
                "armor_visible" to armor,
                "weapons_visible" to weapons
            ),
            "companions" to companions,
            "recent_history" to history.takeLast(5)
        )

        resetConversation()
        return getResponse(playerInput, context)
    }

    fun parseResponse(response: AgentResponse): DirectorParsedResponse {
        val toolCalls = mutableListOf<Map<String, Any>>()

        response.toolCalls?.forEach { tc ->
            toolCalls.add(mapOf(
                "name" to tc.name,
                "arguments" to tc.arguments
            ))
        }

        return DirectorParsedResponse(
            content = response.content,
            toolCalls = toolCalls,
            hasToolCalls = toolCalls.isNotEmpty()
        )
    }
}

data class DirectorParsedResponse(
    val content: String,
    val toolCalls: List<Map<String, Any>>,
    val hasToolCalls: Boolean
)
```

### 5. `BardAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/BardAgent.kt`
**Referencia Python**: `../remake/agents/bard/agent.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BardAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "bard",
    systemPrompt = Prompts.BARD_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["bard"] ?: 1.5,
    tools = Tools.BARD_TOOLS
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun narrate(
        snapshot: String,
        intent: String = "scene_description",
        tone: String = "neutral",
        context: Map<String, Any>? = null
    ): AgentResponse {
        resetConversation()
        val userInput = "Intent: $intent\nTone: $tone\n\nSnapshot:\n$snapshot"
        return getResponse(userInput, context)
    }

    suspend fun narrateMechanicalResult(
        result: String,
        narrativeHint: String,
        context: Map<String, Any>? = null
    ): AgentResponse {
        resetConversation()
        val userInput = "Resultado mecanico:\n$result\n\nNarrative hint: $narrativeHint\n\nNarra este resultado para el jugador."
        return getResponse(userInput, context)
    }

    fun parseResponse(response: AgentResponse): BardParsedResponse {
        var action: String? = null
        var escalateData: Map<String, Any>? = null
        val toolCalls = mutableListOf<Map<String, Any>>()

        response.toolCalls?.forEach { tc ->
            toolCalls.add(mapOf("name" to tc.name, "arguments" to tc.arguments))

            when (tc.name) {
                "escalate_to_actor" -> {
                    action = "escalate"
                    escalateData = tc.arguments
                }
                "end_narration" -> {
                    action = "end"
                }
            }
        }

        return BardParsedResponse(
            content = response.content,
            toolCalls = toolCalls,
            action = action,
            escalateData = escalateData
        )
    }
}

data class BardParsedResponse(
    val content: String,
    val toolCalls: List<Map<String, Any>>,
    val action: String?,
    val escalateData: Map<String, Any>?
)
```

### 6. `ActorConductorAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/ActorConductorAgent.kt`
**Referencia Python**: `../remake/agents/actor/conductor.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActorConductorAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "actor_conductor",
    systemPrompt = Prompts.ACTOR_CONDUCTOR_PROMPT,
    temperature = Config.TEMPERATURES["actor_conductor"] ?: 1.0,
    tools = Tools.ACTOR_CONDUCTOR_TOOLS
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun manageScene(
        sceneContext: String,
        npcsPresent: String,
        playerInput: String,
        companions: List<String>,
        playerProfile: String = "",
        worldEvents: List<Map<String, Any>>? = null,
        context: Map<String, Any>? = null
    ): AgentResponse {
        resetConversation()

        val eventsStr = if (worldEvents?.isNotEmpty() == true) {
            "\n\nEventos recientes del mundo:\n${worldEvents.joinToString("\n")}"
        } else ""

        val userInput = """
            Escena:
            $sceneContext

            Jugador:
            $playerProfile

            NPCs presentes:
            $npcsPresent

            Companions: ${companions.joinToString(", ").ifEmpty { "ninguno" }}
            $eventsStr

            Jugador dice: $playerInput
        """.trimIndent()

        return getResponse(userInput, context)
    }

    fun parseResponse(response: AgentResponse): ActorConductorParsedResponse {
        var action: String? = null
        var summary: String? = null
        var tension: String? = null
        val delegations = mutableListOf<Map<String, Any>>()
        val toolCalls = mutableListOf<Map<String, Any>>()

        response.toolCalls?.forEach { tc ->
            toolCalls.add(mapOf("name" to tc.name, "arguments" to tc.arguments))

            when (tc.name) {
                "delegate_to_actor" -> {
                    delegations.add(tc.arguments)
                }
                "end_group_conversation" -> {
                    action = "end"
                    summary = tc.arguments["summary"] as? String
                    tension = tc.arguments["tension"] as? String ?: "none"
                }
            }
        }

        return ActorConductorParsedResponse(
            content = response.content,
            toolCalls = toolCalls,
            action = action,
            delegations = delegations,
            summary = summary,
            tension = tension
        )
    }
}

data class ActorConductorParsedResponse(
    val content: String,
    val toolCalls: List<Map<String, Any>>,
    val action: String?,
    val delegations: List<Map<String, Any>>,
    val summary: String?,
    val tension: String?
)
```

### 7. `ActorIndividualAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/ActorIndividualAgent.kt`
**Referencia Python**: `../remake/agents/actor/individual.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActorIndividualAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "actor_individual",
    systemPrompt = Prompts.ACTOR_INDIVIDUAL_PROMPT,
    temperature = Config.TEMPERATURES["actor_individual"] ?: 1.0,
    tools = Tools.ACTOR_INDIVIDUAL_TOOLS
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun startDialogue(
        npcId: String,
        npcProfile: String,
        conversationContext: String = "",
        context: Map<String, Any>? = null
    ): AgentResponse {
        val userInput = """
            NPC ID: $npcId

            Perfil del NPC:
            $npcProfile

            Contexto de la conversacion:
            $conversationContext
        """.trimIndent()

        resetConversation()
        return getResponse(userInput, context)
    }

    suspend fun continueDialogue(
        playerInput: String,
        context: Map<String, Any>? = null
    ): AgentResponse {
        return getResponse(playerInput, context)
    }

    fun parseResponse(response: AgentResponse): ActorIndividualParsedResponse {
        var action: String? = null
        var npcChanges: Map<String, Any>? = null
        var summary: String = ""
        var important: Boolean = false
        var trade: Map<String, Any>? = null
        var diceExpression: String? = null
        val toolCalls = mutableListOf<Map<String, Any>>()

        response.toolCalls?.forEach { tc ->
            toolCalls.add(mapOf("name" to tc.name, "arguments" to tc.arguments))

            when (tc.name) {
                "update_npc_diff" -> {
                    val changes = normalizeNpcChanges(tc.arguments["changes"])
                    npcChanges = mergeNpcChanges(npcChanges, changes)
                }
                "end_conversation" -> {
                    action = "end"
                    summary = tc.arguments["summary"] as? String ?: ""
                    important = tc.arguments["important"] as? Boolean ?: false
                    val endChanges = tc.arguments["npc_changes"]
                    if (endChanges != null) {
                        val changes = normalizeNpcChanges(endChanges)
                        npcChanges = mergeNpcChanges(npcChanges, changes)
                    }
                }
                "roll_dice" -> {
                    action = "roll_dice"
                    diceExpression = tc.arguments["expression"] as? String ?: "1d20"
                }
                "propose_trade" -> {
                    trade = mapOf(
                        "item_id" to (tc.arguments["item_id"] ?: ""),
                        "item_name" to (tc.arguments["item_name"] ?: ""),
                        "action" to (tc.arguments["action"] ?: "buy"),
                        "quantity" to ((tc.arguments["quantity"] as? Number)?.toInt() ?: 1),
                        "price_gp" to ((tc.arguments["price_gp"] as? Number)?.toInt() ?: 0)
                    )
                }
            }
        }

        return ActorIndividualParsedResponse(
            content = response.content,
            toolCalls = toolCalls,
            action = action,
            npcChanges = npcChanges,
            summary = summary,
            important = important,
            trade = trade,
            diceExpression = diceExpression
        )
    }

    private fun normalizeNpcChanges(changes: Any?): Map<String, Any> {
        return when (changes) {
            is Map<*, *> -> changes.mapKeys { it.key.toString() }.mapValues { it.value as Any }
            is String -> {
                try {
                    // Parsear JSON string si es necesario
                    emptyMap() // TODO: Implementar parsing con kotlinx.serialization
                } catch (e: Exception) {
                    emptyMap()
                }
            }
            else -> emptyMap()
        }
    }

    private fun mergeNpcChanges(
        base: Map<String, Any>?,
        new: Map<String, Any>
    ): Map<String, Any> {
        if (base == null) return new

        val merged = base.toMutableMap()
        new.forEach { (key, value) ->
            when {
                merged[key] is Map<*, *> && value is Map<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    merged[key] = (merged[key] as Map<String, Any>) + (value as Map<String, Any>)
                }
                merged[key] is List<*> && value is List<*> -> {
                    @Suppress("UNCHECKED_CAST")
                    val baseList = merged[key] as List<Any>
                    val newList = value as List<Any>
                    merged[key] = baseList + newList.filter { it !in baseList }
                }
                else -> merged[key] = value
            }
        }
        return merged
    }
}

data class ActorIndividualParsedResponse(
    val content: String,
    val toolCalls: List<Map<String, Any>>,
    val action: String?,
    val npcChanges: Map<String, Any>?,
    val summary: String,
    val important: Boolean,
    val trade: Map<String, Any>?,
    val diceExpression: String?
)
```

### 8. `RefereeAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/RefereeAgent.kt`
**Referencia Python**: `../remake/agents/referee/agent.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.util.DiceEngine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RefereeAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "referee",
    systemPrompt = Prompts.REFEREE_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["referee"] ?: 0.3,
    tools = emptyList()
) {
    init {
        this.apiClient = apiClient
    }

    fun resolve(actionType: String, kwargs: Map<String, Any> = emptyMap()): Map<String, Any> {
        return when (actionType) {
            "skill_check" -> DiceEngine.skillCheck(
                modifier = (kwargs["modifier"] as? Number)?.toInt() ?: 0,
                dc = (kwargs["dc"] as? Number)?.toInt() ?: 10,
                advantage = kwargs["advantage"] as? Boolean ?: false,
                disadvantage = kwargs["disadvantage"] as? Boolean ?: false
            )
            "attack" -> DiceEngine.attackRoll(
                attackerBonus = (kwargs["attacker_bonus"] as? Number)?.toInt() ?: 0,
                targetAc = (kwargs["target_ac"] as? Number)?.toInt() ?: 10,
                damageDice = kwargs["damage_dice"] as? String ?: "1d6",
                advantage = kwargs["advantage"] as? Boolean ?: false,
                disadvantage = kwargs["disadvantage"] as? Boolean ?: false
            )
            "saving_throw" -> DiceEngine.savingThrow(
                modifier = (kwargs["modifier"] as? Number)?.toInt() ?: 0,
                dc = (kwargs["dc"] as? Number)?.toInt() ?: 10,
                advantage = kwargs["advantage"] as? Boolean ?: false,
                disadvantage = kwargs["disadvantage"] as? Boolean ?: false
            )
            "damage_roll" -> DiceEngine.roll(kwargs["damage_dice"] as? String ?: "1d6")
            "dice_roll" -> DiceEngine.roll(kwargs["expression"] as? String ?: "1d20")
            else -> mapOf("error" to "Unknown action type: $actionType")
        }
    }

    fun formatResult(result: Map<String, Any>): String {
        return result.entries.joinToString("\n") { "${it.key}: ${it.value}" }
    }

    suspend fun decideRound(combatContext: String): Map<String, Any> {
        resetConversation()
        val response = getResponse(combatContext)
        val content = response.content

        // Intentar parsear JSON
        return try {
            // TODO: Implementar parsing con kotlinx.serialization
            // Por ahora, retornar estructura vacía
            mapOf("round_decisions" to emptyList<Map<String, Any>>(), "tactical_note" to "")
        } catch (e: Exception) {
            // Intentar extraer JSON con regex
            val jsonMatch = Regex("\\{[\\s\\S]*\\}").find(content)
            if (jsonMatch != null) {
                try {
                    // TODO: Parsear JSON extraído
                    mapOf("round_decisions" to emptyList<Map<String, Any>>(), "tactical_note" to "")
                } catch (e: Exception) {
                    mapOf("round_decisions" to emptyList<Map<String, Any>>(), "tactical_note" to "")
                }
            } else {
                mapOf("round_decisions" to emptyList<Map<String, Any>>(), "tactical_note" to "")
            }
        }
    }
}
```

### 9. `CronistaAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/CronistaAgent.kt`
**Referencia Python**: `../remake/agents/cronista/agent.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.util.ToonTranslator
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CronistaAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "cronista",
    systemPrompt = Prompts.CRONISTA_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["cronista"] ?: 0.5,
    tools = emptyList()
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun processEvent(
        eventType: String,
        eventData: Map<String, Any>,
        npcProfiles: List<Map<String, Any>>? = null,
        worldState: Map<String, Any>? = null
    ): Map<String, Any> {
        val contextParts = mutableListOf("Evento: $eventType")

        if (npcProfiles?.isNotEmpty() == true) {
            contextParts.add("NPCs relevantes:\n${ToonTranslator.translateJson(npcProfiles)}")
        }
        if (worldState?.isNotEmpty() == true) {
            contextParts.add("Estado del mundo:\n${ToonTranslator.translateJson(worldState)}")
        }

        resetConversation()

        val userInput = """
            Evento: $eventType

            Datos del evento:
            ${eventData.entries.joinToString("\n") { "${it.key}: ${it.value}" }}

            ${contextParts.drop(1).joinToString("\n\n")}

            Genera las memorias correspondientes en JSON.
        """.trimIndent()

        val response = getResponse(userInput)
        return parseResponse(response.content)
    }

    private fun parseResponse(content: String): Map<String, Any> {
        // TODO: Implementar parsing con kotlinx.serialization
        // Por ahora, retornar estructura vacía
        return mapOf(
            "conversation_memory" to emptyList<Map<String, Any>>(),
            "companion_memory" to emptyList<Map<String, Any>>(),
            "world_events" to emptyList<Map<String, Any>>()
        )
    }

    fun applyChanges(changes: Map<String, Any>, currentState: Map<String, Any>, turn: Int): Map<String, Any> {
        val delta = mutableMapOf<String, Any>(
            "turn" to turn,
            "changes" to mutableMapOf<String, Any>()
        )

        @Suppress("UNCHECKED_CAST")
        val deltaChanges = delta["changes"] as MutableMap<String, Any>

        if (changes.containsKey("location")) {
            val oldLoc = currentState["current_location"] ?: ""
            val locationChange = changes["location"]
            val newLoc = when (locationChange) {
                is Map<*, *> -> locationChange["to"] ?: locationChange
                else -> locationChange
            }
            deltaChanges["location"] = mapOf("from" to oldLoc, "to" to newLoc)
        }

        if (changes.containsKey("time")) {
            deltaChanges["time"] = changes["time"] as Any
        }

        if (changes.containsKey("weather")) {
            deltaChanges["weather"] = changes["weather"] as Any
        }

        if (changes.containsKey("flags")) {
            deltaChanges["flags"] = changes["flags"] as Any
        }

        if (changes.containsKey("npc_move")) {
            deltaChanges["npc_move"] = changes["npc_move"] as Any
        }

        return delta
    }

    fun applyDeltaToState(state: Map<String, Any>, delta: Map<String, Any>): Map<String, Any> {
        val newState = state.toMutableMap()
        @Suppress("UNCHECKED_CAST")
        val changes = delta["changes"] as? Map<String, Any> ?: return newState

        if (changes.containsKey("location")) {
            @Suppress("UNCHECKED_CAST")
            val locChange = changes["location"] as Map<String, Any>
            newState["current_location"] = locChange["to"] as Any
        }

        if (changes.containsKey("time")) {
            @Suppress("UNCHECKED_CAST")
            val timeChange = changes["time"] as Map<String, Any>
            val time = (newState["time"] as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf("day" to 1, "hour" to 12, "period" to "day")

            if (timeChange.containsKey("advance")) {
                val advance = timeChange["advance"]
                val currentHour = (time["hour"] as? Number)?.toInt() ?: 12

                when (advance) {
                    is String -> {
                        when {
                            advance.contains("h") -> {
                                val hours = advance.replace("h", "").trim().toIntOrNull() ?: 0
                                time["hour"] = (currentHour + hours) % 24
                            }
                            advance.contains("min") -> {
                                val minutes = advance.replace("min", "").trim().toIntOrNull() ?: 0
                                time["hour"] = (currentHour + (minutes / 60)) % 24
                            }
                        }
                    }
                    is Number -> {
                        time["hour"] = (currentHour + advance.toInt()) % 24
                    }
                }
            }

            val hour = (time["hour"] as? Number)?.toInt() ?: 12
            time["period"] = when {
                hour in 6..11 -> "morning"
                hour in 12..17 -> "afternoon"
                hour in 18..20 -> "evening"
                else -> "night"
            }

            newState["time"] = time
        }

        if (changes.containsKey("weather")) {
            newState["weather"] = changes["weather"] as Any
        }

        if (changes.containsKey("flags")) {
            @Suppress("UNCHECKED_CAST")
            val currentFlags = (newState["flags"] as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf()
            @Suppress("UNCHECKED_CAST")
            val newFlags = changes["flags"] as Map<String, Any>
            currentFlags.putAll(newFlags)
            newState["flags"] = currentFlags
        }

        return newState
    }
}
```

### 10. `SculptorAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/SculptorAgent.kt`
**Referencia Python**: `../remake/agents/sculptor/agent.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SculptorAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "sculptor",
    systemPrompt = Prompts.SCULPTOR_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["sculptor"] ?: 1.1,
    tools = emptyList()
) {
    init {
        this.apiClient = apiClient
    }

    suspend fun createNpc(
        context: String,
        locationId: String,
        role: String = "civilian",
        demographicContext: String = "",
        npcCounter: Int = 0
    ): Map<String, Any>? {
        resetConversation()

        val userInput = """
            Contexto: $context
            Ubicacion: $locationId
            Rol: $role
            Contexto demografico:
            $demographicContext

            Genera un NPC con ID TEMP_${npcCounter.toString().padStart(3, '0')}
        """.trimIndent()

        val response = getResponse(userInput)
        var npcData = parseJsonResponse(response.content)

        if (npcData == null) {
            // Reintentar con temperatura más baja
            val originalTemp = temperature
            temperature = 0.8
            val retryResponse = getResponse(userInput)
            npcData = parseJsonResponse(retryResponse.content)
            temperature = originalTemp
        }

        if (npcData != null && !npcData.containsKey("id")) {
            npcData = npcData + ("id" to "TEMP_${npcCounter.toString().padStart(3, '0')}")
        }

        return npcData
    }

    suspend fun generateRoom(
        dungeonType: String,
        theme: String,
        playerLevel: Int,
        roomNumber: Int,
        maxRooms: Int,
        exitsOccupied: Map<String, Any>,
        isFinal: Boolean = false
    ): Map<String, Any> {
        resetConversation()

        val userInput = """
            Genera una sala de mazmorra:
            Tipo: $dungeonType | Tema: $theme | Nivel jugador: $playerLevel
            Sala $roomNumber de $maxRooms | is_final: $isFinal
            Exits ocupados: $exitsOccupied
        """.trimIndent()

        val response = getResponse(userInput)
        var room = parseJsonResponse(response.content)

        if (room == null) {
            val originalTemp = temperature
            temperature = 0.8
            val retryResponse = getResponse(userInput)
            room = parseJsonResponse(retryResponse.content)
            temperature = originalTemp
        }

        if (room == null) {
            room = emptyMap()
        }

        // Asegurar campos obligatorios
        val finalRoom = room.toMutableMap()
        if (!finalRoom.containsKey("name")) finalRoom["name"] = "Sala $roomNumber"
        if (!finalRoom.containsKey("description")) finalRoom["description"] = "Una sala de $dungeonType de aspecto $theme."
        if (!finalRoom.containsKey("exits")) finalRoom["exits"] = emptyMap<String, Any>()
        if (!finalRoom.containsKey("features")) finalRoom["features"] = emptyList<String>()
        finalRoom["defeated"] = false
        finalRoom["looted"] = false
        finalRoom["explored"] = false
        finalRoom["room_number"] = roomNumber

        return finalRoom
    }

    private fun parseJsonResponse(content: String): Map<String, Any>? {
        // TODO: Implementar parsing con kotlinx.serialization
        // Por ahora, intentar extraer JSON con regex
        val jsonMatch = Regex("\\{[\\s\\S]*\\}").find(content)
        return if (jsonMatch != null) {
            try {
                // TODO: Parsear JSON extraído
                null
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }
}
```

### 11. `DramaturgoAgent.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/agents/DramaturgoAgent.kt`
**Referencia Python**: `../remake/agents/dramaturgo/agent.py`

```kotlin
package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.domain.util.ToonTranslator
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.random.Random

@Singleton
class DramaturgoAgent @Inject constructor(
    apiClient: ApiClient
) : BaseAgent(
    name = "dramaturgo",
    systemPrompt = Prompts.DRAMATURGO_SYSTEM_PROMPT,
    temperature = Config.TEMPERATURES["dramaturgo"] ?: 0.8,
    tools = emptyList()
) {
    init {
        this.apiClient = apiClient
    }

    private var catalog: Map<String, Any> = emptyMap()

    fun loadCatalog(catalogData: Map<String, Any>) {
        catalog = catalogData
    }

    suspend fun checkEvents(
        trigger: String,
        origin: String = "",
        destination: String = "",
        distance: Int = 1,
        worldState: Map<String, Any>? = null,
        storyFlags: Map<String, Any>? = null,
        playerLevel: Int = 1
    ): List<Map<String, Any>> {
        resetConversation()

        val maxEvents = max(0, distance / 2 + 1)
        if (maxEvents == 0) return emptyList()

        val eligible = getEligibleEvents(trigger, origin, destination, distance)
        val selected = selectEvents(eligible, maxEvents)

        if (selected.isEmpty()) return emptyList()

        val contextStr = if (worldState?.isNotEmpty() == true) {
            ToonTranslator.translateJson(worldState)
        } else ""

        val flagsStr = storyFlags?.toString() ?: ""

        val userInput = """
            Trigger: $trigger
            Origen: $origin
            Destino: $destination
            Distancia: $distance
            Nivel del jugador: $playerLevel
            Maximo eventos: $maxEvents

            Eventos seleccionados del catalogo:
            $selected

            Estado del mundo:
            $contextStr

            Story flags:
            $flagsStr

            Genera los eventos con opciones para el jugador.
        """.trimIndent()

        val response = getResponse(userInput)
        return parseEventsResponse(response.content)
    }

    private fun getEligibleEvents(
        trigger: String,
        origin: String,
        destination: String,
        distance: Int
    ): List<Map<String, Any>> {
        val eligible = mutableListOf<Map<String, Any>>()

        catalog.forEach { (eventType, events) ->
            if (events is List<*>) {
                events.filterIsInstance<Map<*, *>>().forEach { event ->
                    @Suppress("UNCHECKED_CAST")
                    val eventMap = event as Map<String, Any>
                    val distanceMin = (eventMap["distance_min"] as? Number)?.toInt() ?: 0
                    if (distanceMin <= distance) {
                        eligible.add(eventMap + ("type" to eventType))
                    }
                }
            }
        }

        return eligible
    }

    private fun selectEvents(
        eligible: List<Map<String, Any>>,
        maxEvents: Int
    ): List<Map<String, Any>> {
        if (eligible.isEmpty()) return emptyList()

        val weighted = mutableListOf<Map<String, Any>>()
        eligible.forEach { event ->
            val weight = (event["weight"] as? Number)?.toInt() ?: 1
            repeat(weight) { weighted.add(event) }
        }

        val uniqueIds = eligible.mapNotNull { it["id"] as? String }.toSet()
        val count = minOf(Random.nextInt(1, maxEvents + 1), uniqueIds.size)

        val selected = mutableListOf<Map<String, Any>>()
        val seen = mutableSetOf<String>()

        repeat(count * 3) {
            if (selected.size >= count) return@repeat
            val choice = weighted.randomOrNull() ?: return@repeat
            val id = choice["id"] as? String ?: return@repeat
            if (id !in seen) {
                seen.add(id)
                selected.add(choice)
            }
        }

        return selected
    }

    private fun parseEventsResponse(content: String): List<Map<String, Any>> {
        // TODO: Implementar parsing con kotlinx.serialization
        // Por ahora, intentar extraer JSON array con regex
        val jsonMatch = Regex("\\[[\\s\\S]*\\]").find(content)
        return if (jsonMatch != null) {
            try {
                // TODO: Parsear JSON array extraído
                emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
}
```

## Criterios de Aceptación (Fase 2)

- [ ] BaseAgent implementado con getResponse() funcional
- [ ] Tools.kt con todas las 22 tools definidas
- [ ] Prompts.kt con los 8 system prompts
- [ ] Los 8 agentes pueden ser instanciados
- [ ] Cada agente puede hacer llamadas a la API de DeepSeek
- [ ] Las respuestas con tool calls se parsean correctamente
- [ ] El historial de conversaciones se gestiona por agente
- [ ] Tests unitarios para BaseAgent y parsing de tools

## Notas

1. **Inyección de dependencias**: BaseAgent usa `@Inject` para ApiClient. Los agentes específicos heredan de BaseAgent y también necesitan inyección.

2. **Temperaturas**: Cada agente tiene su temperatura definida en `config.TEMPERATURES`. Usar las constantes de `Config.kt`.

3. **Historial**: El historial se mantiene en memoria durante la sesión. En fases posteriores se persistirá en Room.

4. **TOON**: El formato TOON se usa para comprimir contexto antes de enviarlo a la API. Implementar en `ToonTranslator.kt` (Fase 3).

5. **Error handling**: Si la API falla, BaseAgent debe retornar un AgentResponse con error y contenido vacío.
