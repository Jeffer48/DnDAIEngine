# Style Guide - DnD AI Engine

## Visión General

Estilo visual inspirado en D&D clásico con una estética oscura medieval/fantasía moderna. El diseño combina:
- **Fondo oscuro** para inmersión en sesiones largas
- **Tipografía decorativa** tipo pergamino/gótica para títulos
- **Acentos dorados** para acciones principales
- **Bordes sutiles azulados** para cards y elementos secundarios
- **Tipografía legible** para texto narrativo y descripciones

## Paleta de Colores

### Colores Base

```kotlin
// Color.kt
object DnDColors {
    // Fondos
    val BackgroundPrimary = Color(0xFF0F0F0F)    // Negro casi puro - fondo principal
    val BackgroundSecondary = Color(0xFF1A1A1A)  // Gris muy oscuro - cards
    val BackgroundTertiary = Color(0xFF252525)   // Gris oscuro - elementos elevados

    // Acentos
    val AccentGold = Color(0xFFE0A341)           // Dorado/ámbar - botones principales
    val AccentGoldDark = Color(0xFFB8862C)       // Dorado oscuro - hover/pressed
    val AccentGoldLight = Color(0xFFF4C674)      // Dorado claro - highlights

    val AccentBlue = Color(0xFF6BA8D9)           // Azul claro - bordes de cards
    val AccentBlueDark = Color(0xFF4A7BA8)       // Azul oscuro - texto secundario
    val AccentBlueLight = Color(0xFFA0CCE8)      // Azul muy claro - texto destacado

    // Texto
    val TextPrimary = Color(0xFFE8E8E8)          // Blanco suave - texto principal
    val TextSecondary = Color(0xFFB0B0B0)        // Gris claro - texto secundario
    val TextTertiary = Color(0xFF808080)         // Gris medio - texto deshabilitado
    val TextOnGold = Color(0xFF1A1A1A)           // Texto oscuro sobre dorado

    // Estados
    val Success = Color(0xFF6BAF6B)              // Verde suave
    val Warning = Color(0xFFE0A341)              // Dorado (mismo que accent)
    val Error = Color(0xFFD97070)                // Rojo suave
    val Info = Color(0xFF6BA8D9)                 // Azul (mismo que accent)

    // Bordes
    val BorderSubtle = Color(0xFF3A3A3A)        // Borde sutil
    val BorderAccent = Color(0xFF6BA8D9)        // Borde azul claro
    val BorderStrong = Color(0xFF505050)        // Borde fuerte
}
```

### Esquema de Color por Contexto

| Elemento | Color de Fondo | Color de Texto | Borde |
|----------|----------------|----------------|-------|
| Pantalla principal | BackgroundPrimary | TextPrimary | - |
| Card de personaje | BackgroundSecondary | TextPrimary | BorderAccent |
| Botón primario | AccentGold | TextOnGold | - |
| Botón secundario | Transparent | TextPrimary | BorderSubtle |
| Input de texto | BackgroundTertiary | TextPrimary | BorderSubtle |
| Header | BackgroundPrimary | TextPrimary | - |

## Tipografía

### Familias de Fuentes

**Tipografía Decorativa** (Títulos, Nombres de personajes, Acciones)
- **Nombre sugerido**: "Cinzel" o "MedievalSharp" o "Uncial Antiqua"
- **Uso**: Títulos de pantalla, nombres de personajes, elementos de UI importantes
- **Estilo**: Serif con remates, evoca pergamino medieval
- **Alternativa web-safe**: "Georgia", "Times New Roman"

**Tipografía de Cuerpo** (Texto narrativo, descripciones, UI general)
- **Nombre sugerido**: Sistema default de Android (Roboto) o "Lora" para algo más estilizado
- **Uso**: Descripciones, texto de chat, labels, contenido
- **Estilo**: Sans-serif moderna para legibilidad

### Escala Tipográfica

```kotlin
// Typography.kt
object DnDTypography {
    // Títulos decorativos (Cinzel/MedievalSharp)
    val DisplayLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.cinzel_regular)),
        fontSize = 48.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp
    )

    val DisplayMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.cinzel_regular)),
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp
    )

    val DisplaySmall = TextStyle(
        fontFamily = FontFamily(Font(R.font.cinzel_regular)),
        fontSize = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp
    )

    // Headers (Cinzel)
    val HeadlineLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.cinzel_regular)),
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp
    )

    val HeadlineMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.cinzel_regular)),
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp
    )

    val HeadlineSmall = TextStyle(
        fontFamily = FontFamily(Font(R.font.cinzel_regular)),
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp
    )

    // Títulos de cards (Cinzel para nombres de personajes)
    val TitleLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.cinzel_regular)),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp
    )

    val TitleMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.cinzel_regular)),
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp
    )

    // Texto de cuerpo (Roboto/Lora)
    val BodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )

    val BodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    )

    val BodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )

    // Labels (Roboto)
    val LabelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp
    )

    val LabelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp
    )

    val LabelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp
    )
}
```

### Uso de Tipografía

| Elemento | Estilo | Ejemplo |
|----------|--------|---------|
| Título de pantalla | DisplayMedium | "Mis Personajes" |
| Título de sección | HeadlineLarge | "MIS PERSONAJES" (mayúsculas) |
| Nombre de personaje | TitleLarge | "HARDY" |
| Raza/Clase | TitleMedium | "Humano ° Pícaro" |
| Background/Tags | LabelLarge | "Criminal" |
| Descripción | BodyMedium | "Conoce las señas de las bandas..." |
| Subtítulo | BodyLarge | "Selecciona a tu héroe" |
| Texto de botón | LabelLarge | "Nuevo Personaje" |
| Texto de input | BodyLarge | Input del jugador |

## Espaciado y Layout

### Sistema de Espaciado

```kotlin
// Spacing.kt
object Spacing {
    val xs = 4.dp      // Espaciado mínimo
    val sm = 8.dp      // Entre elementos pequeños
    val md = 16.dp     // Espaciado estándar
    val lg = 24.dp     // Entre secciones
    val xl = 32.dp     // Entre grupos grandes
    val xxl = 48.dp    // Separación de pantallas
}
```

### Padding y Márgenes

| Elemento | Padding |
|----------|---------|
| Pantalla completa | 16.dp horizontal |
| Cards | 16.dp interno |
| Botones | 16.dp vertical, 24.dp horizontal |
| Headers | 24.dp vertical, 16.dp horizontal |
| Entre cards | 16.dp vertical |
| Entre secciones | 24.dp vertical |

### Bordes Redondeados

```kotlin
// Shapes.kt
object DnDShapes {
    val small = RoundedCornerShape(4.dp)    // Tags, badges
    val medium = RoundedCornerShape(8.dp)   // Inputs, botones secundarios
    val large = RoundedCornerShape(12.dp)   // Cards
    val xl = RoundedCornerShape(16.dp)      // Modales, diálogos
    val pill = RoundedCornerShape(50)       // Botones pill
}
```

| Elemento | Radio |
|----------|-------|
| Botón principal | 12-16.dp (medium) |
| Card de personaje | 12.dp (large) |
| Input de texto | 8.dp (medium) |
| Tags/Badges | 4.dp (small) |
| Modales | 16.dp (xl) |

## Componentes

### Botón Primario (Dorado)

**Uso**: Acciones principales (Nuevo Personaje, Crear, Guardar)

```kotlin
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth(0.6f)
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DnDColors.AccentGold,
            contentColor = DnDColors.TextOnGold
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Text(
            text = text,
            style = DnDTypography.TitleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
```

**Especificaciones**:
- Fondo: AccentGold (#E0A341)
- Texto: TextOnGold (#1A1A1A)
- Altura: 56.dp
- Ancho: 60% del contenedor (centrado)
- Bordes redondeados: 12.dp
- Tipografía: Cinzel SemiBold 18.sp
- Padding: 16.dp vertical, 24.dp horizontal

### Card de Personaje

**Uso**: Mostrar información de personajes en listas

```kotlin
@Composable
fun CharacterCard(
    name: String,
    race: String,
    characterClass: String,
    background: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = DnDColors.AccentBlue,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = DnDColors.BackgroundSecondary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header: Nombre + Raza/Clase
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name.uppercase(),
                    style = DnDTypography.TitleLarge,
                    color = DnDColors.TextPrimary
                )
                Text(
                    text = "$race ° $characterClass",
                    style = DnDTypography.TitleMedium,
                    color = DnDColors.AccentBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Separador sutil
            Divider(
                color = DnDColors.BorderSubtle,
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Background
            Text(
                text = background,
                style = DnDTypography.LabelLarge,
                color = DnDColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Descripción
            Text(
                text = description,
                style = DnDTypography.BodyMedium,
                color = DnDColors.TextSecondary,
                lineHeight = 20.sp
            )
        }
    }
}
```

**Especificaciones**:
- Fondo: BackgroundSecondary (#1A1A1A) semi-transparente
- Borde: 1.dp AccentBlue (#6BA8D9)
- Bordes redondeados: 12.dp
- Padding interno: 20.dp
- Elevación: 2.dp
- Nombre: Cinzel SemiBold 22.sp, mayúsculas
- Raza/Clase: Cinzel Medium 18.sp, azul claro, alineado derecha
- Background: Roboto Medium 14.sp
- Descripción: Roboto Regular 14.sp, gris claro
- Separador: 1.dp BorderSubtle

### Header de Pantalla

**Uso**: Título de pantalla con icono opcional

```kotlin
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
            Spacer(modifier = Modifier.width(32.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            style = DnDTypography.HeadlineLarge,
            color = DnDColors.TextPrimary,
            fontFamily = FontFamily(Font(R.font.cinzel_regular))
        )
    }
}
```

**Especificaciones**:
- Layout: Row centrado
- Icono: 24.dp, a la izquierda del título
- Título: Cinzel Regular 24.sp, color TextPrimary
- Padding: 16.dp vertical y horizontal

### Título de Sección

**Uso**: Títulos de secciones con dropdown (ej: "MIS PERSONAJES")

```kotlin
@Composable
fun SectionTitle(
    title: String,
    hasDropdown: Boolean = false,
    onDropdownClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            style = DnDTypography.DisplaySmall,
            color = DnDColors.TextPrimary,
            fontFamily = FontFamily(Font(R.font.cinzel_regular))
        )

        if (hasDropdown) {
            IconButton(onClick = { onDropdownClick?.invoke() }) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown",
                    tint = DnDColors.TextPrimary
                )
            }
        }
    }
}
```

**Especificaciones**:
- Texto: Cinzel SemiBold 28.sp, mayúsculas
- Dropdown icon: ArrowDropDown a la derecha
- Padding: 16.dp horizontal, 8.dp vertical

### Subtítulo

**Uso**: Texto descriptivo debajo de títulos

```kotlin
@Composable
fun Subtitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = DnDTypography.BodyLarge,
        color = DnDColors.TextSecondary,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}
```

**Especificaciones**:
- Texto: Roboto Regular 16.sp
- Color: TextSecondary (#B0B0B0)
- Padding: 16.dp horizontal, 4.dp vertical

## Iconografía

### Estilo de Iconos

- **Estilo**: Outlined (línea) o Filled (relleno)
- **Tamaño por defecto**: 24.dp
- **Color**: TextPrimary por defecto, AccentBlue para resaltados
- **Peso**: 1.5-2.dp de línea para outlined

### Iconos Comunes

| Acción | Icono | Uso |
|--------|-------|-----|
| Usuario/Perfil | Icons.Default.Person | Header de personajes |
| Dropdown | Icons.Default.ArrowDropDown | Títulos de sección |
| Nuevo | Icons.Default.Add | Botones de creación |
| Inventario | Icons.Default.Inventory | Pantalla de inventario |
| Quest/Misión | Icons.Default.Map | Pantalla de quests |
| Ajustes | Icons.Default.Settings | Configuración |
| HP/Salud | Icons.Default.Favorite | Stats de personaje |
| Dados | Icons.Default.Casino | Tiradas de dados |
| Combate | Icons.Default.Shield | UI de combate |
| Salir | Icons.AutoMirrored.Filled.ExitToApp | Cerrar sesión |

## Fondos y Texturas

### Fondo Principal

```kotlin
// En Theme.kt
@Composable
fun DnDAIEngineTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        background = DnDColors.BackgroundPrimary,
        surface = DnDColors.BackgroundSecondary,
        onBackground = DnDColors.TextPrimary,
        onSurface = DnDColors.TextPrimary,
        primary = DnDColors.AccentGold,
        onPrimary = DnDColors.TextOnGold,
        secondary = DnDColors.AccentBlue,
        onSecondary = DnDColors.TextPrimary
    )

    MaterialTheme(
        colorScheme = colors,
        typography = DnDTypography,
        shapes = DnDShapes,
        content = content
    )
}
```

### Variaciones de Fondo

| Pantalla | Tipo de Fondo |
|----------|---------------|
| Menú principal | BackgroundPrimary (negro) |
| Selección de personaje | BackgroundPrimary (negro) |
| Pantalla de juego | BackgroundPrimary (negro) |
| Diálogos/Modales | BackgroundTertiary con overlay |
| Character sheet | BackgroundSecondary (gris oscuro) |

## Estados de Interacción

### Estados de Botón

```kotlin
// En ButtonDefaults
ButtonDefaults.buttonColors(
    containerColor = DnDColors.AccentGold,
    contentColor = DnDColors.TextOnGold,
    disabledContainerColor = DnDColors.BackgroundTertiary,
    disabledContentColor = DnDColors.TextTertiary
)
```

### Estados de Card

| Estado | Borde | Elevación | Opacidad |
|--------|-------|-----------|----------|
| Normal | BorderAccent (1.dp) | 2.dp | 100% |
| Hover | BorderAccentLight (1.5.dp) | 4.dp | 100% |
| Pressed | BorderAccent (2.dp) | 1.dp | 90% |
| Disabled | BorderSubtle (1.dp) | 0.dp | 60% |

## Animaciones

### Duración de Animaciones

```kotlin
object DnDAnimations {
    val Fast = 150          // Cambios pequeños
    val Medium = 300        // Transiciones estándar
    val Slow = 500          // Cambios importantes
    val DiceRoll = 1500     // Animación de dados
    val CombatAction = 800  // Acciones de combate
}
```

### Transiciones Recomendadas

- **Navegación entre pantallas**: Slide horizontal (300ms)
- **Aparición de cards**: Fade in + scale up (300ms)
- **Hover en botones**: Scale 1.05x (150ms)
- **Tirada de dados**: Rotación 3D + bounce (1500ms)
- **HP bar**: Animación de fill (500ms)
- **Aparición de texto narrativo**: Fade in progresivo (500ms)

## Accesibilidad

### Contraste

- Texto principal sobre fondo: Ratio mínimo 7:1 (WCAG AAA)
- Texto secundario sobre fondo: Ratio mínimo 4.5:1 (WCAG AA)
- Botón dorado con texto oscuro: Ratio 8:1 ✓

### Tamaños Mínimos

- Área táctil mínima: 48.dp x 48.dp
- Texto mínimo legible: 12.sp
- Botones mínimos: 44.dp de altura

## Responsive Design

### Breakpoints

```kotlin
object Breakpoints {
    val Compact = 0.dp      // Teléfonos
    val Medium = 600.dp     // Tablets pequeñas
    val Expanded = 840.dp   // Tablets grandes
}
```

### Adaptaciones

- **Teléfonos**: Layout vertical, cards de ancho completo
- **Tablets**: Layout de 2 columnas para listas de personajes
- **Landscape**: Más espacio vertical, cards más anchas

## Recursos Necesarios

### Fuentes (res/font/)

- `cinzel_regular.ttf` - Títulos decorativos
- `cinzel_semibold.ttf` - Títulos destacados
- `cinzel_medium.ttf` - Subtítulos estilizados
- `roboto_regular.ttf` (opcional, si no se usa la default)
- `roboto_medium.ttf` (opcional)

**Descarga**: Google Fonts (https://fonts.google.com/)

### Iconos

Material Icons Extended (incluido en compose-material-icons-extended)

## Ejemplo Completo: CharacterSelectionScreen

```kotlin
@Composable
fun CharacterSelectionScreen(
    characters: List<Character>,
    onCharacterClick: (Character) -> Unit,
    onNewCharacter: () -> Unit
) {
    DnDAIEngineTheme {
        Scaffold { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DnDColors.BackgroundPrimary)
                    .padding(padding)
            ) {
                // Header
                ScreenHeader(
                    title = "Mis Personajes",
                    icon = Icons.Default.Person
                )

                // Título de sección
                SectionTitle(
                    title = "Mis Personajes",
                    hasDropdown = true
                )

                // Subtítulo
                Subtitle(text = "Selecciona a tu héroe")

                // Lista de personajes
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(characters) { character ->
                        CharacterCard(
                            name = character.name,
                            race = character.race,
                            characterClass = character.className,
                            background = character.background,
                            description = character.description,
                            onClick = { onCharacterClick(character) }
                        )
                    }
                }

                // Botón de nuevo personaje
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PrimaryButton(
                        text = "Nuevo Personaje",
                        onClick = onNewCharacter
                    )
                }
            }
        }
    }
}
```

## Referencias Visuales

- **D&D Beyond**: Paleta oscura con acentos brillantes
- **Baldur's Gate 3 UI**: Tipografía medieval sobre fondos oscuros
- **Critical Role**: Estilo inmersivo y legible
- **Darkest Dungeon**: Contraste fuerte y estética sombría

## Notas de Implementación

1. **Fuentes**: Usar `Font(R.font.cinzel_regular)` requiere descargar el archivo .ttf y colocarlo en `res/font/`

2. **Opacidad**: Los cards de personaje tienen una ligera transparencia para integrarse con el fondo

3. **Consistencia**: Todos los títulos de sección deben usar Cinzel y estar en mayúsculas

4. **Espaciado**: Mantener el sistema de espaciado (xs, sm, md, lg, xl) en toda la app

5. **Modo oscuro**: La app es solo en modo oscuro, no se soporta modo claro

6. **Orientación**: Optimizado para portrait, landscape es opcional
