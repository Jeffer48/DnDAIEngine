# Fase 4: UI Core

## Objetivo

Implementar la interfaz de usuario principal del juego: pantalla de chat con narrativa inmersiva, input del jugador, navegación entre pantallas, tema visual D&D y menú principal.

Al finalizar esta fase, la app debe poder:
- Mostrar el menú principal (nueva partida, cargar partida, settings)
- Navegar entre pantallas con Navigation Compose
- Mostrar narrativa del Bard en un chat con scroll
- Recibir input del jugador y enviarlo al GameEngine
- Aplicar el tema visual D&D (colores, tipografía, formas)

## Referencia Python

| Kotlin | Python | Descripción |
|--------|--------|-------------|
| `HomeScreen.kt` | `../remake/main.py:_start_new_game()` | Menú principal |
| `GameScreen.kt` | `../remake/game_loop.py:run()` | Pantalla del juego |
| `GameViewModel.kt` | `../remake/game_loop.py` clase `GameLoop` | Estado del juego |
| `AppNavigation.kt` | N/A (nuevo) | Navegación entre pantallas |
| `Theme.kt` | N/A (nuevo) | Tema Material 3 |

## Archivos a Crear

---

## THEME

### 1. `Color.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/theme/Color.kt`
**Referencia**: `docs/STYLE_GUIDE.md` sección "Paleta de Colores"

```kotlin
package com.dndaiengine.ui.theme

import androidx.compose.ui.graphics.Color

object DnDColors {
    // Fondos
    val BackgroundPrimary = Color(0xFF0F0F0F)
    val BackgroundSecondary = Color(0xFF1A1A1A)
    val BackgroundTertiary = Color(0xFF252525)

    // Acentos
    val AccentGold = Color(0xFFE0A341)
    val AccentGoldDark = Color(0xFFB8862C)
    val AccentGoldLight = Color(0xFFF4C674)

    val AccentBlue = Color(0xFF6BA8D9)
    val AccentBlueDark = Color(0xFF4A7BA8)
    val AccentBlueLight = Color(0xFFA0CCE8)

    // Texto
    val TextPrimary = Color(0xFFE8E8E8)
    val TextSecondary = Color(0xFFB0B0B0)
    val TextTertiary = Color(0xFF808080)
    val TextOnGold = Color(0xFF1A1A1A)

    // Estados
    val Success = Color(0xFF6BAF6B)
    val Warning = Color(0xFFE0A341)
    val Error = Color(0xFFD97070)
    val Info = Color(0xFF6BA8D9)

    // Bordes
    val BorderSubtle = Color(0xFF3A3A3A)
    val BorderAccent = Color(0xFF6BA8D9)
    val BorderStrong = Color(0xFF505050)

    // Chat
    val ChatBubblePlayer = Color(0xFF2A3A4A)
    val ChatBubbleNarrator = Color(0xFF1A1A1A)
    val ChatBubbleNpc = Color(0xFF2A2A1A)
}
```

### 2. `Typography.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/theme/Typography.kt`
**Referencia**: `docs/STYLE_GUIDE.md` sección "Tipografía"

```kotlin
package com.dndaiengine.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.FontFamily
import androidx.compose.ui.text.FontWeight
import androidx.compose.ui.unit.sp

val DnDTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 48.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp
    )
)
```

**Nota**: Cuando descargues las fuentes Cinzel, reemplaza `FontFamily.Default` con `FontFamily(Font(R.font.cinzel_regular))` en los estilos `display*`, `headline*` y `title*`.

### 3. `Theme.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/theme/Theme.kt`

```kotlin
package com.dndaiengine.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DnDColorScheme = darkColorScheme(
    background = DnDColors.BackgroundPrimary,
    surface = DnDColors.BackgroundSecondary,
    surfaceVariant = DnDColors.BackgroundTertiary,
    onBackground = DnDColors.TextPrimary,
    onSurface = DnDColors.TextPrimary,
    onSurfaceVariant = DnDColors.TextSecondary,
    primary = DnDColors.AccentGold,
    onPrimary = DnDColors.TextOnGold,
    primaryContainer = DnDColors.AccentGoldDark,
    onPrimaryContainer = DnDColors.TextOnGold,
    secondary = DnDColors.AccentBlue,
    onSecondary = DnDColors.TextPrimary,
    secondaryContainer = DnDColors.AccentBlueDark,
    onSecondaryContainer = DnDColors.TextPrimary,
    error = DnDColors.Error,
    onError = DnDColors.TextPrimary,
    outline = DnDColors.BorderSubtle,
    outlineVariant = DnDColors.BorderStrong
)

@Composable
fun DnDAIEngineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DnDColorScheme,
        typography = DnDTypography,
        content = content
    )
}
```

---

## NAVEGACIÓN

### 4. `AppNavigation.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/navigation/AppNavigation.kt`

```kotlin
package com.dndaiengine.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dndaiengine.ui.screens.home.HomeScreen
import com.dndaiengine.ui.screens.game.GameScreen
import com.dndaiengine.ui.screens.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val GAME = "game/{gameId}"
    const val SETTINGS = "settings"

    fun game(gameId: String) = "game/$gameId"
}

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNewGame = { /* TODO: Navegar a character creation */ },
                onLoadGame = { gameId ->
                    navController.navigate(Routes.game(gameId))
                },
                onSettings = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
            GameScreen(
                gameId = gameId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
```

### 5. `MainActivity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/MainActivity.kt`

```kotlin
package com.dndaiengine

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.dndaiengine.ui.navigation.AppNavigation
import com.dndaiengine.ui.theme.DnDAIEngineTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DnDAIEngineTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}
```

---

## COMPONENTES

### 6. `PrimaryButton.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/PrimaryButton.kt`
**Referencia**: `docs/STYLE_GUIDE.md` sección "Botón Primario"

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth(0.6f)
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = DnDColors.AccentGold,
            contentColor = DnDColors.TextOnGold,
            disabledContainerColor = DnDColors.BackgroundTertiary,
            disabledContentColor = DnDColors.TextTertiary
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Text(
            text = text,
            style = DnDTypography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
```

### 7. `SecondaryButton.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/SecondaryButton.kt`

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth(0.6f)
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        enabled = enabled,
        border = BorderStroke(1.dp, DnDColors.BorderSubtle),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            contentColor = DnDColors.TextPrimary,
            disabledContentColor = DnDColors.TextTertiary
        )
    ) {
        Text(
            text = text,
            style = DnDTypography.labelLarge
        )
    }
}
```

### 8. `ScreenHeader.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/ScreenHeader.kt`
**Referencia**: `docs/STYLE_GUIDE.md` sección "Header de Pantalla"

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun ScreenHeader(
    title: String,
    icon: ImageVector? = null,
    onIconClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null && onIconClick != null) {
            IconButton(
                onClick = onIconClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DnDColors.TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DnDColors.TextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            style = DnDTypography.headlineLarge,
            color = DnDColors.TextPrimary
        )
    }
}
```

### 9. `ChatBubble.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/ChatBubble.kt`

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

enum class ChatRole {
    PLAYER, NARRATOR, NPC
}

@Composable
fun ChatBubble(
    text: String,
    role: ChatRole,
    speakerName: String? = null,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, alignment, bubbleShape) = when (role) {
        ChatRole.PLAYER -> Triple(
            DnDColors.ChatBubblePlayer,
            Arrangement.End,
            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 4.dp)
        )
        ChatRole.NARRATOR -> Triple(
            DnDColors.ChatBubbleNarrator,
            Arrangement.Start,
            RoundedCornerShape(12.dp)
        )
        ChatRole.NPC -> Triple(
            DnDColors.ChatBubbleNpc,
            Arrangement.Start,
            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 12.dp)
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = alignment
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(backgroundColor, bubbleShape)
                .padding(12.dp)
        ) {
            if (speakerName != null) {
                Text(
                    text = speakerName,
                    style = DnDTypography.labelMedium,
                    color = when (role) {
                        ChatRole.PLAYER -> DnDColors.AccentBlue
                        ChatRole.NARRATOR -> DnDColors.AccentGold
                        ChatRole.NPC -> DnDColors.AccentBlueLight
                    },
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Text(
                text = text,
                style = DnDTypography.bodyMedium,
                color = DnDColors.TextPrimary,
                lineHeight = DnDTypography.bodyMedium.lineHeight
            )
        }
    }
}
```

### 10. `PlayerInput.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/PlayerInput.kt`

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun PlayerInput(
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = "¿Qué haces?"
) {
    var text by remember { mutableStateOf("") }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(DnDColors.BackgroundPrimary)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = {
                Text(
                    text = placeholder,
                    style = DnDTypography.bodyLarge,
                    color = DnDColors.TextTertiary
                )
            },
            textStyle = DnDTypography.bodyLarge.copy(color = DnDColors.TextPrimary),
            shape = RoundedCornerShape(8.dp),
            enabled = enabled,
            singleLine = false,
            maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DnDColors.AccentBlue,
                unfocusedBorderColor = DnDColors.BorderSubtle,
                disabledBorderColor = DnDColors.BorderSubtle,
                cursorColor = DnDColors.AccentGold,
                focusedContainerColor = DnDColors.BackgroundTertiary,
                unfocusedContainerColor = DnDColors.BackgroundTertiary,
                disabledContainerColor = DnDColors.BackgroundTertiary
            )
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = {
                if (text.isNotBlank()) {
                    onSend(text.trim())
                    text = ""
                }
            },
            enabled = enabled && text.isNotBlank(),
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Enviar",
                tint = if (enabled && text.isNotBlank()) DnDColors.AccentGold else DnDColors.TextTertiary
            )
        }
    }
}
```

### 11. `LoadingIndicator.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/components/LoadingIndicator.kt`

```kotlin
package com.dndaiengine.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun LoadingIndicator(
    message: String = "El destino se revela...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = DnDColors.AccentGold,
            strokeWidth = 3.dp
        )

        Text(
            text = message,
            style = DnDTypography.bodySmall,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
```

---

## SCREENS

### 12. `HomeScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/home/HomeScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.ui.components.PrimaryButton
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.components.SecondaryButton
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun HomeScreen(
    onNewGame: () -> Unit,
    onLoadGame: (String) -> Unit,
    onSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ScreenHeader(
                title = "DnD AI Engine",
                icon = Icons.Default.Settings,
                onIconClick = onSettings
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "DnD AI Engine",
                style = DnDTypography.displayMedium,
                color = DnDColors.AccentGold,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp)
            )

            Text(
                text = "Motor de Rol con IA",
                style = DnDTypography.bodyLarge,
                color = DnDColors.TextSecondary,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (uiState.savedGames.isNotEmpty()) {
                Text(
                    text = "PARTIDAS GUARDADAS",
                    style = DnDTypography.headlineSmall,
                    color = DnDColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.savedGames) { game ->
                        SavedGameCard(
                            gameName = game.name,
                            turnCount = game.turnCount,
                            onClick = { onLoadGame(game.id) }
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = "Nueva Partida",
                    onClick = onNewGame
                )

                if (uiState.savedGames.isEmpty()) {
                    SecondaryButton(
                        text = "Configuración",
                        onClick = onSettings
                    )
                }
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DnDColors.BackgroundPrimary.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                com.dndaiengine.ui.components.LoadingIndicator(message = "Cargando partidas...")
            }
        }
    }
}

@Composable
private fun SavedGameCard(
    gameName: String,
    turnCount: Int,
    onClick: () -> Unit
) {
    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = DnDColors.BackgroundSecondary
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, DnDColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = gameName,
                style = DnDTypography.titleMedium,
                color = DnDColors.TextPrimary
            )
            Text(
                text = "Turno $turnCount",
                style = DnDTypography.bodySmall,
                color = DnDColors.TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
```

### 13. `HomeViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/home/HomeViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.data.repository.GameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val savedGames: List<SavedGame> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class SavedGame(
    val id: String,
    val name: String,
    val turnCount: Int
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadSavedGames()
    }

    private fun loadSavedGames() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val games = gameRepository.getGamesByUser("default_player")
                val savedGames = games.map { game ->
                    SavedGame(
                        id = game.id,
                        name = game.name ?: "Sin nombre",
                        turnCount = game.turnCount
                    )
                }
                _uiState.value = HomeUiState(
                    savedGames = savedGames,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
```

### 14. `GameScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/GameScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.ui.components.ChatBubble
import com.dndaiengine.ui.components.ChatRole
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.PlayerInput
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors

@Composable
fun GameScreen(
    gameId: String,
    onBack: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(gameId) {
        viewModel.initGame(gameId)
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = uiState.locationName.ifEmpty { "Partida" },
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onIconClick = onBack
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
            ) {
                items(uiState.messages) { message ->
                    ChatBubble(
                        text = message.content,
                        role = message.role,
                        speakerName = message.speakerName
                    )
                }

                if (uiState.isLoading) {
                    item {
                        LoadingIndicator()
                    }
                }
            }

            PlayerInput(
                onSend = { input -> viewModel.sendPlayerInput(input) },
                enabled = !uiState.isLoading,
                placeholder = when (uiState.gameMode) {
                    GameModeUI.COMBAT -> "¿Qué haces en combate?"
                    GameModeUI.ACTOR -> "Habla con el NPC..."
                    GameModeUI.DUNGEON -> "¿Hacia dónde vas?"
                    else -> "¿Qué haces?"
                }
            )
        }
    }
}
```

### 15. `GameViewModel.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/game/GameViewModel.kt`

```kotlin
package com.dndaiengine.ui.screens.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dndaiengine.domain.engine.GameEngine
import com.dndaiengine.domain.engine.GameMode
import com.dndaiengine.ui.components.ChatRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GameUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val locationName: String = "",
    val gameMode: GameModeUI = GameModeUI.NORMAL,
    val error: String? = null
)

data class ChatMessage(
    val content: String,
    val role: ChatRole,
    val speakerName: String? = null
)

enum class GameModeUI {
    NORMAL, COMBAT, ACTOR, DUNGEON
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameEngine: GameEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun initGame(gameId: String) {
        gameEngine.init(gameId)

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val openingText = gameEngine.renderOpeningScene()
                if (openingText.isNotEmpty()) {
                    addMessage(openingText, ChatRole.NARRATOR, "Narrador")
                }
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun sendPlayerInput(input: String) {
        addMessage(input, ChatRole.PLAYER, "Tú")
        _uiState.value = _uiState.value.copy(isLoading = true)

        viewModelScope.launch {
            try {
                val response = when (gameEngine.gameMode.value) {
                    GameMode.COMBAT -> gameEngine.processCombatTurn(input)
                    GameMode.ACTOR -> gameEngine.processActorTurn(input)
                    else -> gameEngine.processTurn(input)
                }

                if (response.isNotEmpty()) {
                    val role = when (gameEngine.gameMode.value) {
                        GameMode.ACTOR -> ChatRole.NPC
                        else -> ChatRole.NARRATOR
                    }
                    val speaker = when (gameEngine.gameMode.value) {
                        GameMode.ACTOR -> "NPC"
                        else -> "Narrador"
                    }
                    addMessage(response, role, speaker)
                }

                val mode = when (gameEngine.gameMode.value) {
                    GameMode.COMBAT -> GameModeUI.COMBAT
                    GameMode.ACTOR -> GameModeUI.ACTOR
                    GameMode.DUNGEON -> GameModeUI.DUNGEON
                    else -> GameModeUI.NORMAL
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    gameMode = mode
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    private fun addMessage(content: String, role: ChatRole, speakerName: String?) {
        val cleanContent = extractDisplayText(content)
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + ChatMessage(
                content = cleanContent,
                role = role,
                speakerName = speakerName
            )
        )
    }

    private fun extractDisplayText(text: String): String {
        var result = text
        val tags = listOf("[LOC]:", "[TIME]:", "[ENV]:", "[ATM]:", "[NPC_ACT]:",
            "[NPCS]:", "[NPC_GEN]:", "[PLAYER]:", "[OBJ]:", "[QUEST]:",
            "[DUNGEON]:", "[EV]:", "[MOV]:", "[LOGIC]:", "[RELEVO]:")

        tags.forEach { tag ->
            result = result.replace(Regex("${Regex.escape(tag)}.*?\\n"), "")
        }

        return result.trim()
    }
}
```

### 16. `SettingsScreen.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/ui/screens/settings/SettingsScreen.kt`

```kotlin
package com.dndaiengine.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.theme.DnDColors
import com.dndaiengine.ui.theme.DnDTypography

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DnDColors.BackgroundPrimary)
    ) {
        ScreenHeader(
            title = "Configuración",
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            onIconClick = onBack
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "CONFIGURACIÓN",
            style = DnDTypography.headlineSmall,
            color = DnDColors.TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Próximamente: API key, modelo, temperaturas, volumen de sonido.",
            style = DnDTypography.bodyMedium,
            color = DnDColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}
```

---

## Criterios de Aceptación

- [ ] El tema D&D se aplica a toda la app (colores, tipografía)
- [ ] Navigation Compose navega entre Home, Game y Settings
- [ ] HomeScreen muestra partidas guardadas y botón "Nueva Partida"
- [ ] GameScreen muestra narrativa en chat con scroll
- [ ] PlayerInput envía texto al GameEngine
- [ ] Las respuestas del Bard se muestran como burbujas de Narrador
- [ ] El input del jugador se muestra como burbujas de Jugador
- [ ] LoadingIndicator se muestra mientras la API responde
- [ ] Los tags técnicos ([LOC], [TIME], etc.) se filtran del texto mostrado
- [ ] La app compila sin errores (`./gradlew build`)

## Notas

1. **Fuentes Cinzel**: Para usar las fuentes decorativas, descarga Cinzel de Google Fonts, coloca los archivos .ttf en `res/font/`, y actualiza `Typography.kt` para usar `FontFamily(Font(R.font.cinzel_regular))`.

2. **Hilt**: Todos los ViewModels usan `@HiltViewModel` y se inyectan con `hiltViewModel()` en los composables.

3. **Estado reactivo**: Los ViewModels exponen `StateFlow` que la UI observa con `collectAsState()`.

4. **GameEngine**: El ViewModel se comunica con `GameEngine` que fue implementado en la Fase 3.

5. **Tags técnicos**: `extractDisplayText()` filtra las etiquetas que el Director usa internamente y que no deben mostrarse al jugador.

6. **Settings**: La pantalla de Settings es un placeholder. Se completará en la Fase 9.
