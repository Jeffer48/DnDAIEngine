# DnD AI Engine - Android

Motor de rol tipo Dungeons & Dragons para Android con 8 agentes de IA que simulan una experiencia de mesa completa.

> **Estado: WIP (en desarrollo activo)** — El proyecto está preparado para funcionar con cualquier proveedor de LLM (la API key se configura en la app; la abstracción multi-proveedor está en desarrollo). Las características están implementadas en código pero la app está en fase de pruebas y no existe aún una versión estable. Algunas funcionalidades requieren completarse o validarse en dispositivo real.

## Características

> **Leyenda**: ✅ implementado · ⚠️ implementado pero requiere completar o probar

- ✅ **8 Agentes de IA**: Director, Bard, Actor Conductor, Actor Individual, Referee, Cronista, Sculptor, Dramaturgo
- ⚠️ **Sistema de combate D&D 5e**: Tiradas de dados, iniciativa, HP, AC; el lanzamiento de hechizos por UI está incompleto
- ⚠️ **Mazmorras procedurales**: Generación de salas y movimiento listos; sin retorno a salas previas ni conexión con el combate
- ✅ **NPCs con memoria**: Los NPCs recuerdan conversaciones y eventos
- ✅ **Sistema de misiones**: Quests con milestones y recompensas
- ✅ **Compañeros**: Recluta NPCs para que te acompañen
- ⚠️ **Comercio**: Compra/venta ajusta el oro pero no agrega ni elimina ítems del inventario
- ⚠️ **Subida de nivel**: XP y progresión implementados; tope en nivel 5

## Stack Técnico

| Componente | Tecnología | Versión |
|------------|------------|---------|
| Lenguaje | Kotlin | 2.0.21 |
| UI | Jetpack Compose + Material 3 | BOM 2024.12.01 |
| Compilador Compose | Compose Compiler (plugin Kotlin 2.0) | - |
| Arquitectura | MVVM + Clean Architecture | - |
| BD Local | Room | 2.6.1 |
| API HTTP | Retrofit + OkHttp | 2.11.0 / 4.12.0 |
| DI | Hilt | 2.51.1 |
| Async | Kotlin Coroutines + Flow | 1.9.0 |
| Navegación | Navigation Compose | 2.8.5 |
| Serialización | kotlinx.serialization | 1.7.3 |
| Seguridad | EncryptedSharedPreferences | 1.1.0-alpha06 |

## Requisitos

- Android Studio Ladybug o superior
- Android SDK 36 (compilación), minSdk 27 (Android 8.1+)
- JDK 17
- API key de un proveedor de LLM (compatible con la API de chat completions)

## Instalación

1. Clonar el repositorio
2. Abrir `android-app/` en Android Studio
3. Sincronizar Gradle
4. Compilar: `./gradlew assembleDebug`
5. Instalar en emulador o dispositivo: `./gradlew installDebug`
6. Abrir la app y, en **Ajustes**, pegar tu API key

## Configuración

La API key se guarda cifrada en el dispositivo usando EncryptedSharedPreferences.
El endpoint y el modelo del proveedor de LLM se definen como `buildConfigField`
en `app/build.gradle.kts` (endpoint de chat completions + nombre del modelo).

La app está diseñada para ser **agnóstica del proveedor**: puedes apuntar a
cualquier API compatible con el formato de chat completions cambiando solo la
configuración de build. No se necesita `local.properties` ni variables de entorno.

## Estructura del Proyecto

```
app/src/main/java/com/dndaiengine/
├── data/
│   ├── local/         # Room (AppDatabase, 25 entities, DAOs, converters, SeedHelper)
│   ├── remote/        # Retrofit (ApiClient, ChatApi, KeyStoreManager, DTOs)
│   └── repository/    # 8 repositorios por dominio
├── domain/
│   ├── agents/        # 8 agentes IA + Tools + Prompts
│   ├── engine/        # GameEngine + 9 managers
│   ├── model/         # Modelos de dominio (@Serializable)
│   └── util/          # DiceEngine, ToonTranslator, NpcMerger, JsonParser, SoundManager
├── ui/
│   ├── components/    # Botones, HpBar, ChatBubble, animaciones
│   ├── navigation/    # AppNavigation (Navigation Compose)
│   ├── screens/       # Home, CharacterCreation, Game, Combat, Dungeon, etc.
│   └── theme/         # Color, Typography, Theme
└── di/                # AppModule, DatabaseModule, NetworkModule
```

> Nota: la pantalla principal de juego (chat, input, acciones) vive en
> `ui/screens/game/GameScreen.kt`, que alterna entre los modos Normal,
> Actor, Combate y Mazmorra según el estado del motor.

## Cómo funciona

Cada turno lo orquesta el **DirectorAgent**, que decide qué agente debe actuar
y lo expresa mediante *function calls* enrutadas por `TurnManager`:

```
1. Input del jugador → GameViewModel
2. GameViewModel → GameEngine.processTurn()
3. GameEngine prepara contexto (formato TOON) → Director
4. Director valida la acción y enruta a un agente vía function call
5. El agente ejecuta y devuelve el resultado al Director
6. GameEngine actualiza el estado → Flow → UI
```

## Tests

- **Unitarios** (`app/src/test/`): `DiceEngineTest`, `NpcMergerTest`, `ToonTranslatorTest`, `JsonParserTest`, `CronistaAgentTest`
- **Instrumentados** (`app/src/androidTest/`): `DatabaseTest` (Room in-memory), `KeyStoreManagerTest`

```bash
./gradlew testDebugUnitTest           # Unitarios
./gradlew connectedAndroidTest        # Instrumentados (necesita dispositivo)
```

## Build

```bash
./gradlew assembleDebug          # Debug APK
./gradlew assembleRelease        # Release APK (con R8/ProGuard)
./gradlew testDebugUnitTest      # Solo tests
./gradlew clean                  # Limpiar
```

El APK debug se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Assets de Campaña

Los datos de campaña y catálogos viven en `app/src/main/assets/` y se siembran
en la base de datos Room al primer arranque de la app (`SeedHelper`):

- `assets/campaigns/sunless_citadel/` - locations, npcs, quests, events
- `assets/game_data/` - catálogo (clases, monstruos, armas, armaduras, hechizos, ítems)
- `assets/events_catalog.json` - catálogo de eventos aleatorios

## Estado del Desarrollo

> **Leyenda**: ✅ implementado · ⚠️ implementado pero requiere completar o probar

- [x] ✅ Fase 0: Configuración del proyecto + assets
- [x] ✅ Fase 1: Room DB, entities, DAOs, seed, API client
- [x] ✅ Fase 2: 8 agentes IA, tools, prompts
- [x] ✅ Fase 3: Game Engine + managers
- [x] ✅ Fase 4: UI Core (chat, settings, theme, navigation)
- [x] ✅ Fase 5: Character Creator (wizard 5 pasos)
- [x] ✅ Fase 6: Secondary screens (sheet, inventory, companions, quests)
- [ ] ⚠️ Fase 7: Combat UI (HP bars, action buttons, initiative, dice, selectors) — flujo de hechizos pendiente
- [ ] ⚠️ Fase 8: Dungeon UI (mini-mapa, direction buttons) — loop de salas y combate pendiente
- [ ] ⚠️ Fase 9: Polish (tema refinado, animaciones, SoundManager, ProGuard, tests) — sonidos y fuentes pendientes

## Limitaciones Conocidas / WIP

Estado verificado sobre el código actual:

- **Lanzamiento de hechizos por UI**: al elegir un hechizo se abre el selector de objetivo, pero la acción resuelve siempre como ataque genérico; el hechizo elegido no se aplica.
- **Comercio**: comprar resta oro y vender lo suma, pero el inventario nunca se actualiza.
- **Eventos aleatorios inertes**: `EventManager` carga `events_catalog.json` pero el chequeo de eventos no lo utiliza.
- **Deltas no persistidos**: `DeltaRepository` está inyectado en el motor, pero los cambios incrementales no se guardan en base de datos.
- **Mazmorras**: cada movimiento genera una sala nueva; no hay retorno a salas previas y los estados derrotada/explotada/saqueada nunca se actualizan.
- **Combate en mazmorra desconectado**: ganar un combate dentro de una mazmorra no marca la sala como derrotada.
- **Sonidos**: `SoundManager` es un no-op hasta que existan los archivos MP3 en `res/raw/`.
- **Fuentes Cinzel**: no incluidas; se usa `FontFamily.Serif` como fallback (ver sección Opcional).
- **Nivel máximo 5**: los umbrales de XP solo cubren los niveles 1-5.
- **Campaña única**: solo se incluye `sunless_citadel` y el usuario `"default_player"` está hardcodeado.
- **Pruebas en dispositivo real**: pendientes de validar los flujos completos (combate, diálogo, mazmorras).

## Próximos Pasos

- Completar el lanzamiento de hechizos por la interfaz de combate.
- Conectar el comercio con el inventario (agregar/quitar ítems).
- Activar el catálogo de eventos aleatorios en `EventManager`.
- Persistir los deltas de estado en la base de datos.
- Completar el loop de mazmorras (retorno a salas, estado derrotada/saqueada) e integrar el combate.
- Agregar fuentes Cinzel y efectos de sonido.
- Probar los flujos completos en emulador y dispositivo real.

## Opcional (no incluido por defecto)

Para activar las fuentes Cinzel reales, descarga los .ttf de Google Fonts (SIL OFL)
y colócalos en `app/src/main/res/font/`:
- `cinzel_regular.ttf`
- `cinzel_semibold.ttf`
- `cinzel_bold.ttf`

Después actualiza `Typography.kt` para usar `R.font.cinzel_*` en `CinzelFontFamily`.

Para activar los efectos de sonido, coloca archivos MP3 en `app/src/main/res/raw/`:
- `dice_roll.mp3`, `sword_hit.mp3`, `level_up.mp3`, `button_click.mp3`

Después actualiza `SoundManager.kt` para llamar `soundPool.load(context, R.raw.xxx, 1)`.

## Licencia

MIT License

## Créditos

- API de IA: proveedor de LLM configurable por el usuario
- Iconos: Material Icons Extended
