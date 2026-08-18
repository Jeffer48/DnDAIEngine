# Fase 9: Polish

## Objetivo

Refinar la experiencia de usuario con tema visual medieval, animaciones fluidas, efectos de sonido, testing completo y optimización de APK. Al finalizar esta fase, la app estará lista para producción.

Al finalizar esta fase, la app debe tener:
- Tema visual oscuro medieval refinado
- Animaciones suaves (dados, HP bars, transiciones)
- Efectos de sonido (dados, combate, ambiente)
- Tests unitarios e instrumentados
- APK optimizado (ProGuard/R8)
- Documentación completa

## Archivos a Crear/Modificar

---

## TEMA VISUAL

### 1. Refinar `Theme.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/theme/Theme.kt`

```kotlin
package com.dndaiengine.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MedievalDarkColorScheme = darkColorScheme(
    primary = DnDColors.AccentGold,
    onPrimary = DnDColors.TextOnGold,
    primaryContainer = DnDColors.AccentGoldDark,
    onPrimaryContainer = DnDColors.TextOnGold,
    secondary = DnDColors.AccentBlue,
    onSecondary = DnDColors.TextPrimary,
    secondaryContainer = DnDColors.AccentBlueDark,
    onSecondaryContainer = DnDColors.TextPrimary,
    tertiary = DnDColors.Success,
    onTertiary = DnDColors.TextOnGold,
    background = DnDColors.BackgroundPrimary,
    onBackground = DnDColors.TextPrimary,
    surface = DnDColors.BackgroundSecondary,
    onSurface = DnDColors.TextPrimary,
    surfaceVariant = DnDColors.BackgroundTertiary,
    onSurfaceVariant = DnDColors.TextSecondary,
    error = DnDColors.Error,
    onError = DnDColors.TextPrimary,
    errorContainer = Color(0xFF8B0000),
    onErrorContainer = DnDColors.TextPrimary,
    outline = DnDColors.BorderSubtle,
    outlineVariant = DnDColors.BorderStrong
)

@Composable
fun DnDAIEngineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MedievalDarkColorScheme,
        typography = DnDTypography,
        content = content
    )
}
```

### 2. Actualizar `Typography.kt` con fuentes Cinzel

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/theme/Typography.kt`

Descargar fuentes Cinzel de Google Fonts y colocar en `app/src/main/res/font/`:
- `cinzel_regular.ttf`
- `cinzel_bold.ttf`
- `cinzel_semibold.ttf`

```kotlin
package com.dndaiengine.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dndaiengine.R

val CinzelFontFamily = FontFamily(
    Font(R.font.cinzel_regular, FontWeight.Normal),
    Font(R.font.cinzel_semibold, FontWeight.SemiBold),
    Font(R.font.cinzel_bold, FontWeight.Bold)
)

val DnDTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)
```

---

## ANIMACIONES

### 3. `DiceRollerAnimation.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/DiceRollerAnimation.kt`

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun DiceRollerAnimation(
    result: Int,
    isRolling: Boolean,
    modifier: Modifier = Modifier
) {
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isRolling) {
        if (isRolling) {
            rotation.animateTo(
                targetValue = 720f,
                animationSpec = tween(
                    durationMillis = 1000,
                    easing = LinearEasing
                )
            )
        } else {
            rotation.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .size(80.dp)
            .rotate(rotation.value)
            .background(DnDColors.AccentGold, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isRolling) "?" else "$result",
            style = DnDTypography.displayMedium,
            color = DnDColors.TextOnGold
        )
    }
}
```

### 4. `AnimatedHpBar.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/AnimatedHpBar.kt`

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun AnimatedHpBar(
    currentHp: Int,
    maxHp: Int,
    modifier: Modifier = Modifier
) {
    val hpPercentage = if (maxHp > 0) currentHp.toFloat() / maxHp.toFloat() else 0f
    val animatedPercentage by animateFloatAsState(
        targetValue = hpPercentage,
        animationSpec = tween(durationMillis = 500),
        label = "hp_animation"
    )

    val barColor = when {
        animatedPercentage > 0.5f -> DnDColors.Success
        animatedPercentage > 0.25f -> DnDColors.Warning
        else -> DnDColors.Error
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HP",
                style = DnDTypography.labelMedium,
                color = DnDColors.TextSecondary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$currentHp / $maxHp",
                style = DnDTypography.labelLarge,
                color = DnDColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(DnDColors.BackgroundTertiary)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedPercentage)
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor)
            )
        }
    }
}
```

### 5. `FadeInAnimation.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/FadeInAnimation.kt`

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun FadeInAnimation(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { it / 4 }
    ) {
        content()
    }
}
```

---

## SONIDOS

### 6. `SoundManager.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/domain/util/SoundManager.kt`

```kotlin
package com.dndaiengine.domain.util

import android.content.Context
import android.media.AudioManager
import android.media.SoundPool
import com.dndaiengine.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoundManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var soundPool: SoundPool? = null
    private var diceRollSound: Int = 0
    private var swordHitSound: Int = 0
    private var levelUpSound: Int = 0
    private var buttonClickSound: Int = 0

    init {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxStreams = 5

        soundPool = SoundPool.Builder()
            .setMaxStreams(maxStreams)
            .build()

        // Cargar sonidos (colocar archivos en res/raw/)
        diceRollSound = soundPool?.load(context, R.raw.dice_roll, 1) ?: 0
        swordHitSound = soundPool?.load(context, R.raw.sword_hit, 1) ?: 0
        levelUpSound = soundPool?.load(context, R.raw.level_up, 1) ?: 0
        buttonClickSound = soundPool?.load(context, R.raw.button_click, 1) ?: 0
    }

    fun playDiceRoll() {
        soundPool?.play(diceRollSound, 1f, 1f, 1, 0, 1f)
    }

    fun playSwordHit() {
        soundPool?.play(swordHitSound, 1f, 1f, 1, 0, 1f)
    }

    fun playLevelUp() {
        soundPool?.play(levelUpSound, 1f, 1f, 1, 0, 1f)
    }

    fun playButtonClick() {
        soundPool?.play(buttonClickSound, 0.5f, 0.5f, 1, 0, 1f)
    }

    fun release() {
        soundPool?.release()
        soundPool = null
    }
}
```

### 7. Archivos de sonido

Colocar en `app/src/main/res/raw/`:
- `dice_roll.mp3` - Sonido de dados rodando
- `sword_hit.mp3` - Sonido de espada impactando
- `level_up.mp3` - Fanfarria de subida de nivel
- `button_click.mp3` - Click suave de botón

Recursos gratuitos:
- Freesound.org
- Zapsplat.com
- Mixkit.co

---

## TESTING

### 8. Tests Unitarios

**Ubicación**: `app/src/test/java/com/dndaiengine/`

#### `DiceEngineTest.kt`

```kotlin
package com.dndaiengine.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiceEngineTest {

    @Test
    fun `roll simple dice expression`() {
        val result = DiceEngine.roll("1d20")
        val total = result["total"] as Int
        assertTrue(total in 1..20)
    }

    @Test
    fun `roll dice with modifier`() {
        val result = DiceEngine.roll("1d20+5")
        val total = result["total"] as Int
        assertTrue(total in 6..25)
    }

    @Test
    fun `skill check success`() {
        val result = DiceEngine.skillCheck(
            modifier = 10,
            dc = 10,
            advantage = false,
            disadvantage = false
        )
        val total = result["total"] as Int
        assertTrue(total >= 11)
    }

    @Test
    fun `attack roll hit`() {
        val result = DiceEngine.attackRoll(
            attackerBonus = 5,
            targetAc = 10,
            damageDice = "1d8",
            advantage = false,
            disadvantage = false
        )
        val hit = result["hit"] as Boolean
        if (hit) {
            val damage = result["damage_total"] as Int
            assertTrue(damage in 1..8)
        }
    }
}
```

#### `NpcMergerTest.kt`

```kotlin
package com.dndaiengine.domain.util

import org.junit.Assert.assertEquals
import org.junit.Test

class NpcMergerTest {

    @Test
    fun `apply relationship diff`() {
        val npcData = mapOf(
            "disposition" to mapOf(
                "player" to mapOf("trust" to 50, "fear" to 0)
            )
        )

        val diff = mapOf(
            "relationship" to mapOf(
                "player" to mapOf("trust" to 10, "reason" to "Ayudó en combate")
            )
        )

        val result = NpcMerger.applyNpcDiff(npcData, diff)
        val disposition = result["disposition"] as Map<*, *>
        val playerDisposition = disposition["player"] as Map<*, *>
        assertEquals(60, playerDisposition["trust"])
    }

    @Test
    fun `apply knowledge diff`() {
        val npcData = mapOf(
            "knowledge" to listOf("Secreto 1")
        )

        val diff = mapOf(
            "knowledge" to mapOf(
                "added" to listOf("Secreto 2"),
                "removed" to listOf("Secreto 1")
            )
        )

        val result = NpcMerger.applyNpcDiff(npcData, diff)
        val knowledge = result["knowledge"] as List<*>
        assertEquals(listOf("Secreto 2"), knowledge)
    }
}
```

#### `ToonTranslatorTest.kt`

```kotlin
package com.dndaiengine.domain.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ToonTranslatorTest {

    @Test
    fun `translate simple map`() {
        val data = mapOf(
            "name" to "Goblin",
            "hp" to 7
        )

        val result = ToonTranslator.translateJson(data)
        assertTrue(result.contains("name: Goblin"))
        assertTrue(result.contains("hp: 7"))
    }

    @Test
    fun `translate nested map`() {
        val data = mapOf(
            "character" to mapOf(
                "name" to "Hero",
                "level" to 1
            )
        )

        val result = ToonTranslator.translateJson(data)
        assertTrue(result.contains("character:"))
        assertTrue(result.contains("name: Hero"))
    }

    @Test
    fun `translate list`() {
        val data = listOf("item1", "item2", "item3")
        val result = ToonTranslator.translateJson(data)
        assertTrue(result.contains("item1"))
        assertTrue(result.contains("item2"))
    }
}
```

### 9. Tests Instrumentados

**Ubicación**: `app/src/androidTest/java/com/dndaiengine/`

#### `DatabaseTest.kt`

```kotlin
package com.dndaiengine.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dndaiengine.data.local.daos.GameDao
import com.dndaiengine.data.local.entities.GameEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var gameDao: GameDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        gameDao = db.gameDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndGetGame() = runBlocking {
        val game = GameEntity(
            id = "test_game",
            userId = "test_user",
            campaignId = "sunless_citadel",
            characterId = "char_001",
            name = "Test Game",
            turnCount = 0,
            gameDay = 1
        )

        gameDao.insert(game)
        val loaded = gameDao.getGame("test_game")

        assertEquals(game.id, loaded?.id)
        assertEquals(game.name, loaded?.name)
    }
}
```

---

## OPTIMIZACIÓN

### 10. `proguard-rules.pro`

**Ubicación**: `app/proguard-rules.pro`

```proguard
# Mantener clases de Room
-keep class com.dndaiengine.data.local.entities.** { *; }
-keep class com.dndaiengine.data.local.daos.** { *; }

# Mantener clases de Retrofit
-keep class com.dndaiengine.data.remote.dto.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# Mantener clases de Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Mantener clases de Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Mantener enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Optimización
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-verbose
```

### 11. Actualizar `build.gradle.kts` (app)

```kotlin
android {
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

---

## DOCUMENTACIÓN

### 12. `README.md`

**Ubicación**: `README.md` (raíz del proyecto)

```markdown
# DnD AI Engine - Android

Motor de rol tipo Dungeons & Dragons para Android con 8 agentes de IA que simulan una experiencia de mesa completa.

## Características

- **8 Agentes de IA**: Director, Bard, Actor Conductor, Actor Individual, Referee, Cronista, Sculptor, Dramaturgo
- **Sistema de combate D&D 5e**: Tiradas de dados, iniciativa, HP, AC, spells
- **Mazmorras procedurales**: Generación automática de salas, enemigos y tesoros
- **NPCs con memoria**: Los NPCs recuerdan conversaciones y eventos
- **Sistema de misiones**: Quests con milestones y recompensas
- **Compañeros**: Recluta NPCs para que te acompañen
- **Comercio**: Compra y vende items con mercaderes
- **Subida de nivel**: XP, nuevos spells, mejora de stats

## Stack Técnico

- **Lenguaje**: Kotlin 1.9+
- **UI**: Jetpack Compose + Material 3
- **Arquitectura**: MVVM + Clean Architecture
- **BD Local**: Room 2.6.1
- **API HTTP**: Retrofit 2.9.0 + OkHttp 4.12.0
- **DI**: Hilt 2.50
- **Async**: Kotlin Coroutines + Flow
- **Serialización**: kotlinx.serialization 1.6.2

## Requisitos

- Android Studio Hedgehog o superior
- Android SDK 26+ (Android 8.0+)
- Kotlin 1.9+
- API Key de DeepSeek

## Instalación

1. Clonar el repositorio
2. Abrir en Android Studio
3. Configurar API Key en `local.properties`:
   ```
   DEEPSEEK_API_KEY=tu_api_key_aqui
   ```
4. Sincronizar Gradle
5. Ejecutar en emulador o dispositivo

## Estructura del Proyecto

```
app/src/main/java/com/dndaiengine/
├── data/           # Capa de datos (Room, Retrofit, repositories)
├── domain/         # Lógica de negocio (agents, engine, models, utils)
├── ui/             # Interfaz de usuario (Compose screens, components)
└── di/             # Inyección de dependencias (Hilt modules)
```

## Fases de Desarrollo

- [x] Fase 1: Fundamentos (Room, entities, DAOs, seed, API client)
- [x] Fase 2: Agentes (8 agentes, prompts, tools)
- [x] Fase 3: Game Engine (TurnManager, CombatManager, etc.)
- [x] Fase 4: UI Core (Chat screen, input, navegación)
- [x] Fase 5: Character Creator (Wizard de creación)
- [x] Fase 6: Screens (Inventory, character sheet, companions, quests)
- [x] Fase 7: Combat UI (HP bars, action buttons, dice roller)
- [x] Fase 8: Mazmorras (Mini-mapa, generación procedural)
- [x] Fase 9: Polish (Tema visual, animaciones, sonidos, testing)

## Documentación

- `AGENTS.md` - Guía completa para agentes de IA
- `docs/STYLE_GUIDE.md` - Guía de estilo visual
- `docs/reference/data_schemas.md` - Esquemas de datos JSON
- `docs/PHASE_*.md` - Especificaciones de cada fase

## Licencia

MIT License

## Créditos

- Prototipo Python: `../remake/`
- API de IA: DeepSeek
- Fuentes: Cinzel (Google Fonts)
- Iconos: Material Icons Extended
```

### 13. `CONTRIBUTING.md`

**Ubicación**: `CONTRIBUTING.md`

```markdown
# Guía de Contribución

## Configuración del Entorno

1. Instalar Android Studio Hedgehog o superior
2. Clonar el repositorio
3. Configurar API Key en `local.properties`
4. Sincronizar Gradle

## Estructura de Commits

Usar Conventional Commits:

```
feat: agregar sistema de comercio
fix: corregir cálculo de HP en level up
docs: actualizar AGENTS.md con Fase 9
style: formatear código según ktlint
refactor: extraer lógica de combate a CombatManager
test: agregar tests para DiceEngine
chore: actualizar dependencias
```

## Proceso de Desarrollo

1. Crear rama desde `main`: `git checkout -b feature/nombre`
2. Implementar cambios
3. Ejecutar tests: `./gradlew test`
4. Crear PR con descripción detallada
5. Esperar review y aprobación

## Convenciones de Código

- Seguir Kotlin Coding Conventions
- Usar nombres descriptivos en español para prompts
- Comentar lógica compleja
- Mantener funciones pequeñas y enfocadas

## Testing

- Tests unitarios: `app/src/test/`
- Tests instrumentados: `app/src/androidTest/`
- Coverage mínimo: 70%

## Reportar Bugs

1. Verificar que el bug no esté reportado
2. Crear issue con:
   - Descripción clara
   - Pasos para reproducir
   - Comportamiento esperado vs actual
   - Screenshots si aplica
   - Logs relevantes
```

---

## Criterios de Aceptación

- [ ] Tema visual medieval oscuro aplicado consistentemente
- [ ] Fuentes Cinzel instaladas y aplicadas a títulos
- [ ] Animación de dados funcional (rotación 720°)
- [ ] HP bars animadas con colores dinámicos
- [ ] Efectos de sonido integrados (dados, combate, level up)
- [ ] Tests unitarios para DiceEngine, NpcMerger, ToonTranslator
- [ ] Tests instrumentados para Room database
- [ ] ProGuard configurado para release build
- [ ] APK size optimizado (< 20MB)
- [ ] README.md completo con instrucciones de instalación
- [ ] CONTRIBUTING.md con guía para desarrolladores
- [ ] La app compila sin errores (`./gradlew build`)
- [ ] Todos los tests pasan (`./gradlew test`)

## Notas

1. **Fuentes Cinzel**: Descargar de Google Fonts y colocar en `res/font/`. Licencia SIL Open Font License.

2. **Sonidos**: Usar archivos MP3 de alta calidad pero comprimidos (128kbps). Tamaño total < 5MB.

3. **Animaciones**: Usar `animate*AsState` de Compose para animaciones declarativas. Evitar animaciones manuales con `Animatable` a menos que sea necesario.

4. **Testing**: 
   - Tests unitarios: lógica de negocio sin dependencias de Android
   - Tests instrumentados: Room database, repositories
   - Coverage: usar JaCoCo plugin para reportes

5. **ProGuard**: 
   - Mantener clases de Room, Retrofit, Hilt
   - Mantener enums y serialización
   - Probar release build en dispositivo real

6. **APK Size**:
   - Usar `isShrinkResources = true`
   - Analizar con APK Analyzer de Android Studio
   - Objetivo: < 20MB

7. **Performance**:
   - Lazy loading en listas
   - Imágenes optimizadas
   - Evitar recomposiciones innecesarias

8. **Accesibilidad**:
   - Content descriptions en todos los iconos
   - Soporte para TalkBack
   - Contraste de colores WCAG AA

9. **Localización**: 
   - Por ahora solo español
   - En el futuro: strings en `res/values/strings.xml`

10. **Analytics**: 
    - Opcional: Firebase Analytics para métricas de uso
    - Respetar privacidad del usuario

---

## Checklist Final de Producción

- [ ] App funciona en Android 8.0+ (API 26)
- [ ] App funciona en tablets
- [ ] Orientación portrait y landscape
- [ ] Modo oscuro (único modo)
- [ ] Sin crashes en uso normal
- [ ] API key no hardcodeada en código
- [ ] Logs de debug deshabilitados en release
- [ ] Icono de app personalizado
- [ ] Splash screen (opcional)
- [ ] Política de privacidad (si se publica en Play Store)
- [ ] Términos de servicio (si se publica en Play Store)
