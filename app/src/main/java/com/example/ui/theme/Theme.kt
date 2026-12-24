package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltPrimaryLight,
    onPrimaryContainer = CobaltPrimaryDark,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = TealSecondaryLight,
    onSecondaryContainer = TealSecondaryDark,
    tertiary = AmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = AmberTertiaryLight,
    onTertiaryContainer = AmberTertiaryDark,
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonErrorLight,
    onErrorContainer = CrimsonErrorDark,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkSecondary,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltAccent,
    onPrimary = CobaltPrimaryDark,
    primaryContainer = CobaltPrimaryDark,
    onPrimaryContainer = CobaltPrimaryLight,
    secondary = TealGlow,
    onSecondary = TealSecondaryDark,
    secondaryContainer = TealSecondaryDark,
    onSecondaryContainer = TealSecondaryLight,
    tertiary = AmberBright,
    onTertiary = AmberTertiaryDark,
    tertiaryContainer = AmberTertiaryDark,
    onTertiaryContainer = AmberTertiaryLight,
    error = Color(0xFFFCA5A5),
    onError = CrimsonErrorDark,
    errorContainer = CrimsonErrorDark,
    onErrorContainer = CrimsonErrorLight,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutlineSubtle
)

val ResolveDeskShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ResolveDeskTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ResolveDeskShapes,
        content = content
    )
}
