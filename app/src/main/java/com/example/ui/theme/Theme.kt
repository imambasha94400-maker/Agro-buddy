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

private val LightAgriColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = ForestGreen,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantTint,
    onSecondaryContainer = ForestGreen,
    tertiary = WarmAmber,
    onTertiary = OnAmberContainer,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = CanvasSurface,
    onBackground = InkPrimary,
    surface = SoftOffWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceVariantTint,
    onSurfaceVariant = InkSecondary,
    outline = OutlineSubtle,
    error = TerracottaRed,
    onError = Color.White,
    errorContainer = DangerContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkAgriColorScheme = darkColorScheme(
    primary = DarkEmerald,
    onPrimary = Color(0xFF042108),
    primaryContainer = ForestGreen,
    onPrimaryContainer = Color(0xFFD7F0D9),
    secondary = Color(0xFF81C784),
    onSecondary = Color(0xFF06250B),
    secondaryContainer = Color(0xFF213624),
    onSecondaryContainer = DarkOnSurface,
    tertiary = DarkAmber,
    onTertiary = Color(0xFF3E1C00),
    tertiaryContainer = Color(0xFF5C3A06),
    onTertiaryContainer = AmberContainer,
    background = DarkForestSurface,
    onBackground = DarkOnSurface,
    surface = DarkCardSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = Color(0xFF223326),
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = Color(0xFF3B5240),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = DangerContainer
)

val AgriShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KrishiMitraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkAgriColorScheme else LightAgriColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AgriShapes,
        content = content
    )
}
