# DnD AI Engine - Android

## Visión General

Motor de rol tipo Dungeons & Dragons para Android donde múltiples agentes de IA simulan una experiencia de mesa. Un jugador interactúa mediante una interfaz gráfica y 8 agentes especializados manejan narrativa, NPCs, mecánicas y persistencia del mundo.

## Prototipo de Referencia

La lógica original está en `../remake/` (proyecto hermano Python).
Cada módulo Kotlin tiene un equivalente Python documentado en los documentos `docs/PHASE_X.md`.

**Regla**: Cuando tengas dudas sobre cómo implementar algo en Kotlin, consulta primero el equivalente Python en `../remake/`.

## Stack Técnico

| Componente | Tecnología | Versión |
|------------|------------|---------|
| Lenguaje | Kotlin | 1.9+ |
| UI Framework | Jetpack Compose | BOM 2024.02 |
| Material Design | Material 3 | Latest |
| Arquitectura | MVVM + Clean Architecture | - |
| BD Local | Room | 2.6.1 |
| API HTTP | Retrofit + OkHttp | 2.9.0 / 4.12.0 |
| DI | Hilt | 2.50 |
| Async | Kotlin Coroutines + Flow | 1.7.3 |
| Navegación | Navigation Compose | 2.7.7 |
| Serialización | kotlinx.serialization | 1.6.2 |
| Fuentes | Cinzel (títulos) + Roboto (cuerpo) | - |

## Arquitectura de Carpetas

```
app/src/main/java/com/dndaiengine/
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt          # Room database con 20 tablas
│   │   ├── daos/                   # 20 DAO interfaces
│   │   ├── entities/               # 20 Entity classes
│   │   └── converters/             # TypeConverters para JSON
│   ├── remote/
│   │   ├── DeepSeekApi.kt          # Retrofit interface
│   │   ├── ApiClient.kt            # Singleton OkHttp + Retrofit
│   │   └── dto/                    # Request/Response DTOs
│   └── repository/
│       ├── GameRepository.kt       # Acceso unificado a datos de juego
│       ├── CharacterRepository.kt  # Personajes
│       ├── NpcRepository.kt        # NPCs permanentes y temporales
│       ├── CampaignRepository.kt   # Campañas (read-only)
│       ├── QuestRepository.kt      # Misiones
│       ├── HistoryRepository.kt    # Historial de conversaciones
│       ├── DeltaRepository.kt      # Deltas de estado
│       └── GameDataRepository.kt   # Catálogos (items, spells, etc.)
│
├── domain/
│   ├── engine/
│   │   ├── GameEngine.kt           # Orquestador principal
│   │   ├── TurnManager.kt          # Flujo de un turno normal
│   │   ├── CombatManager.kt        # Estado y lógica de combate
│   │   ├── DialogueManager.kt      # Modo diálogo con NPCs
│   │   ├── DungeonManager.kt       # Generación y navegación de mazmorras
│   │   ├── QuestManager.kt         # Activación, milestones, completado
│   │   ├── TradeManager.kt         # Compra/venta con mercaderes
│   │   ├── LevelUpManager.kt       # XP, subida de nivel, spells
│   │   ├── CompanionManager.kt     # Reclutamiento y gestión
│   │   └── EventManager.kt         # Chequeo de eventos (viaje, tiempo)
│   ├── agents/
│   │   ├── BaseAgent.kt            # Clase base con getResponse()
│   │   ├── DirectorAgent.kt        # Orquestador + 14 tools
│   │   ├── BardAgent.kt            # Narrativa + 2 tools
│   │   ├── ActorConductorAgent.kt  # Escenas grupales + 2 tools
│   │   ├── ActorIndividualAgent.kt # Diálogo 1-a-1 + 4 tools
│   │   ├── RefereeAgent.kt         # Mecánica D&D (sin tools)
│   │   ├── CronistaAgent.kt        # Estado del mundo (sin tools)
│   │   ├── SculptorAgent.kt        # Generación NPCs (sin tools)
│   │   ├── DramaturgoAgent.kt      # Eventos (sin tools)
│   │   ├── Tools.kt                # Definición de function calls
│   │   └── Prompts.kt              # System prompts de todos los agentes
│   ├── model/
│   │   ├── Character.kt            # Ficha de personaje
│   │   ├── Npc.kt                  # NPC con campos dinámicos
│   │   ├── CombatState.kt          # Estado de combate
│   │   ├── WorldState.kt           # Estado del mundo
│   │   ├── Quest.kt                # Misión con milestones
│   │   ├── Location.kt             # Ubicación
│   │   ├── Delta.kt                # Cambio incremental
│   │   └── HistoryMessage.kt       # Mensaje de historial
│   └── util/
│       ├── DiceEngine.kt           # Motor de dados D&D 5e
│       ├── ToonTranslator.kt       # Compresión TOON para prompts
│       └── NpcMerger.kt            # Merge de diffs de NPCs
│
├── ui/
│   ├── navigation/
│   │   └── AppNavigation.kt        # Navigation graph con Compose
│   ├── screens/
│   │   ├── home/                   # Menú principal
│   │   ├── character_creation/     # Wizard de creación
│   │   ├── game/                   # Pantalla principal del juego
│   │   │   ├── chat/               # Narrativa + input
│   │   │   ├── combat/             # UI de combate
│   │   │   └── dungeon/            # Mapa + narrativa
│   │   ├── character_sheet/        # Stats del personaje
│   │   ├── inventory/              # Inventario
│   │   ├── companions/             # Compañeros
│   │   ├── quests/                 # Misiones
│   │   └── settings/               # Configuración
│   ├── components/
│   │   ├── DiceRoller.kt           # Animación de dados
│   │   ├── HpBar.kt                # Barra de HP
│   │   ├── NpcCard.kt              # Card de NPC
│   │   ├── ChatBubble.kt           # Burbuja de mensaje
│   │   └── ...                     # Otros componentes reusables
│   └── theme/
│       ├── Color.kt                # Paleta de colores D&D
│       ├── Typography.kt           # Tipografía
│       └── Theme.kt                # Tema Material 3
│
└── di/
    ├── AppModule.kt                # Hilt module general
    ├── DatabaseModule.kt           # Hilt module para Room
    └── NetworkModule.kt            # Hilt module para Retrofit
```

## Convenciones de Código

### Nombres

| Tipo | Patrón | Ejemplo |
|------|--------|---------|
| Entity | `XxxEntity` | `UserEntity`, `GameEntity` |
| DAO | `XxxDao` | `UserDao`, `GameDao` |
| Repository | `XxxRepository` | `GameRepository` |
| ViewModel | `XxxViewModel` | `GameViewModel` |
| Screen | `XxxScreen` | `HomeScreen`, `GameScreen` |
| Component | `XxxComponent` | `HpBar`, `DiceRoller` |
| Domain Model | Nombre simple | `Character`, `Npc`, `CombatState` |
| Sealed Class | PascalCase | `DirectorAction`, `UiState` |

### Patrones

```kotlin
// Singleton para utilidades sin estado
object DiceEngine {
    fun roll(expression: String): DiceResult { ... }
}

// Sealed classes para acciones del Director
sealed class DirectorAction {
    data class Narrate(val snapshot: String, val intent: String, val tone: String) : DirectorAction()
    data class StartDialogue(val npcId: String, val npcProfile: String) : DirectorAction()
    // ...
}

// Flow para estado reactivo
class GameViewModel : ViewModel() {
    private val _worldState = MutableStateFlow<WorldState?>(null)
    val worldState: StateFlow<WorldState?> = _worldState.asStateFlow()
}

// suspend functions para operaciones asíncronas
suspend fun createGame(userId: String, campaignId: String): String {
    return withContext(Dispatchers.IO) {
        gameDao.insert(...)
    }
}
```

### Mapeo Python → Kotlin

| Python | Kotlin |
|--------|--------|
| `dict` | `Map<String, Any>` o data class |
| `list` | `List<T>` |
| `json.loads()` | `Json.decodeFromString<T>()` |
| `json.dumps()` | `Json.encodeToString(value)` |
| `db.execute()` | `@Query` en DAO |
| `try/except` | `try/catch` |
| `print()` | `Log.d(TAG, ...)` |
| `None` | `null` |
| `True/False` | `true/false` |
| `def function()` | `fun function()` |
| `class Foo:` | `class Foo` o `data class Foo` |
| `@staticmethod` | `object` o `companion object` |

### Campos JSON en Room

Los campos JSON flexibles (como `data` en NPCs) se almacenan como `String` y se convierten con TypeConverters:

```kotlin
@Entity(tableName = "game_npcs")
data class GameNpcEntity(
    @PrimaryKey val compositeKey: String, // "${gameId}_${npcId}"
    val gameId: String,
    val npcId: String,
    val locationId: String?,
    val data: String // JSON string
)

// En el DAO:
@Query("SELECT * FROM game_npcs WHERE gameId = :gameId AND npcId = :npcId")
suspend fun getNpc(gameId: String, npcId: String): GameNpcEntity?

// En el Repository:
suspend fun getNpc(gameId: String, npcId: String): Npc? {
    val entity = npcDao.getNpc(gameId, npcId) ?: return null
    val dataMap = Json.decodeFromString<Map<String, Any>>(entity.data)
    return Npc.fromMap(entity.npcId, dataMap)
}
```

## Agentes (8 en total)

| Agente | Rol | Temperatura | Tools | Equivalente Python |
|--------|-----|-------------|-------|-------------------|
| Director | Orquestador + validador | 0.7 | 14 function calls | `../remake/agents/director/` |
| Bard | Narrativa + NPCs menores | 1.5 | 2 function calls | `../remake/agents/bard/` |
| Actor Conductor | Escenas grupales | 1.0 | 2 function calls | `../remake/agents/actor/conductor.py` |
| Actor Individual | Diálogo 1-a-1 profundo | 1.0 | 4 function calls | `../remake/agents/actor/individual.py` |
| Referee | Mecánica D&D pura | 0.3 | No (terminal) | `../remake/agents/referee/` |
| Cronista | Actualización de estado | 0.5 | No (terminal) | `../remake/agents/cronista/` |
| Sculptor | Generación de NPCs | 1.1 | No (terminal) | `../remake/agents/sculptor/` |
| Dramaturgo | Generación de eventos | 0.8 | No (terminal) | `../remake/agents/dramaturgo/` |

### Comunicación entre Agentes

**Regla fundamental**: Todo pasa por el Director. Los agentes nunca se comunican directamente (excepto Actor → Referee para dados).

```
Director ──narrate()──→ Bard ──end_narration()──→ Director
Director ──start_dialogue()──→ Actor I ──end_conversation()──→ Director
Director ──start_group_dialogue()──→ Actor C ──end_group_conversation()──→ Director
Director ──resolve_action()──→ Referee ──end_resolution()──→ Director
Director ──update_world()──→ Cronista ──end_update()──→ Director
Director ──create_npc()──→ Sculptor ──npc_profile()──→ Director
Director ──check_events()──→ Dramaturgo ──end_event_check()──→ Director
Bard ──escalate_to_actor()──→ Director
Actor I ──roll_dice()──→ Referee
Actor I ──update_npc_diff()──→ Director → DB
```

## Formato TOON

TOON comprime JSON para reducir tokens cuando el LLM lee contexto (~50% ahorro).

**Regla**: TOON es SOLO para contexto que los LLMs leen. Nunca para datos a guardar, nunca para schemas de API.

```kotlin
// Correcto: contexto para el Bard
val snapshotToon = ToonTranslator.translateJson(worldState)

// Incorrecto: datos a guardar
npcDao.insert(npc) // Siempre JSON
```

## Persistencia

### Base de datos: Room (SQLite)

La DB es local en el dispositivo. Todas las tablas usan JSON interno para datos flexibles.

### Tablas principales

```
campaigns/           → Plantillas (READ-ONLY)
  campaign_starts, campaign_locations, campaign_npcs, campaign_quests, campaign_events

users/               → Un documento por usuario
characters/          → Fichas de jugador (reutilizables, con userId)

games/               → Partidas activas
  game_world_state   → Estado actual del mundo (1:1 con game)
  game_character     → COPIA del personaje (independiente del original)
  game_locations     → COPIA de las locations de la campaña
  game_npcs          → COPIA de los NPCs + campos dinámicos
  game_quests        → COPIA de las quests + progreso
  game_events        → COPIA de los eventos
  game_temporal_npcs → NPCs creados por Sculptor
  game_deltas        → Historial de cambios por turno
  game_history       → Conversaciones por agente

game_data/           → Catálogo de items/stats
  game_classes, game_monsters, game_weapons, game_armor, game_spells, game_items
```

### Deltas

El estado del mundo se guarda como cambios incrementales:

```kotlin
data class Delta(
    val turn: Int,
    val timestamp: String,
    val playerInput: String,
    val changes: Map<String, Any>,
    val agentsUsed: List<String>
)
```

### NPCs

- **Permanentes**: `game_npcs` — copiados de la campaña + campos dinámicos
- **Temporales**: `game_temporal_npcs` — creados por Sculptor
- **Promoción**: El Director decide si un temporal pasa a permanente al fin de conversación

## Flujo de un Turno

```
1. Player input → GameViewModel
2. GameViewModel → GameEngine.processTurn()
3. GameEngine prepara contexto (TOON) → Director
4. Director valida acción, genera snapshot
5. Director enruta a agente vía function call
6. Agente ejecuta, devuelve resultado al Director
7. Director decide si hay más pasos o fin de turno
8. GameEngine actualiza estado → Flow → UI
9. GameEngine guarda delta
```

## Comandos Útiles

```bash
# Compilar
./gradlew build

# Tests unitarios
./gradlew test

# Tests instrumentados
./gradlew connectedAndroidTest

# Instalar en dispositivo
./gradlew installDebug

# Ver logs
adb logcat | grep "dndaiengine"

# Limpiar build
./gradlew clean
```

## Estado del Proyecto

- [x] Fase 1: Fundamentos (Room, entities, DAOs, seed, API client)
- [x] Fase 2: Agentes (8 agentes, prompts, tools)
- [x] Fase 3: Game Engine (TurnManager, CombatManager, etc.)
- [x] Fase 4: UI Core (Chat screen, input, navegación)
- [x] Fase 5: Character Creator (Wizard de creación)
- [x] Fase 6: Screens (Inventory, character sheet, companions, quests)
- [x] Fase 7: Combat UI (HP bars, action buttons, dice roller)
- [x] Fase 8: Mazmorras (Mini-mapa, generación procedural)
- [x] Fase 9: Polish (Tema visual, animaciones, sonidos, testing)

## Estilo Visual

La app sigue un diseño oscuro medieval/fantasía inspirado en D&D clásico. **Todos los componentes UI deben seguir la guía de estilo** documentada en:

📄 **[`docs/STYLE_GUIDE.md`](docs/STYLE_GUIDE.md)**

### Resumen del Estilo

- **Tema**: Solo modo oscuro, fondo negro/gris oscuro
- **Paleta**: Acentos dorados (#E0A341) para acciones principales, azul claro (#6BA8D9) para bordes de cards
- **Tipografía**:
  - **Decorativa**: Cinzel (títulos, nombres de personajes, secciones)
  - **Cuerpo**: Roboto (texto narrativo, descripciones, UI general)
- **Componentes clave**:
  - `PrimaryButton` - Botón dorado con texto oscuro
  - `CharacterCard` - Card con borde azul claro sobre fondo oscuro
  - `ScreenHeader` - Header con icono y título centrado
  - `SectionTitle` - Título de sección con dropdown opcional
  - `Subtitle` - Texto descriptivo secundario
- **Espaciado**: Sistema basado en múltiplos de 4.dp (xs=4, sm=8, md=16, lg=24, xl=32)
- **Bordes redondeados**: 12.dp para cards, 8.dp para inputs, 16.dp para modales

### Recursos Necesarios

- Fuentes Cinzel en `res/font/` (descargar de Google Fonts)
- Material Icons Extended (incluido en dependencies)

**Importante**: Antes de implementar cualquier UI, consulta `docs/STYLE_GUIDE.md` para conocer colores, tipografías, espaciados y componentes disponibles.

## Documentos de Fase

Cada fase tiene su documento detallado en `docs/`:

- `docs/PHASE_1_fundamentals.md` — Room DB, entities, DAOs, seed, API client
- `docs/PHASE_2_agents.md` — 8 agentes de IA
- `docs/PHASE_3_engine.md` — Game Engine y managers
- `docs/PHASE_4_ui_core.md` — UI principal del juego
- `docs/PHASE_5_character_creator.md` — Wizard de creación
- `docs/PHASE_6_screens.md` — Pantallas secundarias
- `docs/PHASE_7_combat_ui.md` — UI de combate
- `docs/PHASE_8_dungeons.md` — Mazmorras procedurales
- `docs/PHASE_9_polish.md` — Polish final

## Referencias Adicionales

- `docs/STYLE_GUIDE.md` — **Guía de estilo visual completa** (colores, tipografía, componentes)
- `docs/reference/data_schemas.md` — Esquemas de datos JSON documentados
- `docs/reference/agent_prompts.md` — Prompts de los 8 agentes
- `../remake/AGENTS.md` — Documentación del prototipo Python
