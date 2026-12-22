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

private val UrjavrikshDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = SolarGreenDark,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = AmberGold,
    onSecondary = CharcoalDark,
    secondaryContainer = Color(0xFF452A06),
    onSecondaryContainer = AmberGoldContainer,
    tertiary = Color(0xFF38BDF8),
    onTertiary = CharcoalDark,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1F332A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val UrjavrikshLightColorScheme = lightColorScheme(
    primary = SolarGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = SolarGreenContainer,
    onPrimaryContainer = SolarGreenDark,
    secondary = AmberGold,
    onSecondary = CharcoalDark,
    secondaryContainer = AmberGoldContainer,
    onSecondaryContainer = AmberGoldOnContainer,
    tertiary = CharcoalDark,
    onTertiary = SurfaceWhite,
    background = OffWhiteBg,
    onBackground = CharcoalDark,
    surface = SurfaceWhite,
    onSurface = CharcoalDark,
    surfaceVariant = SurfaceNeutral,
    onSurfaceVariant = SlateMuted,
    outline = BorderMedium,
    outlineVariant = BorderLight,
    error = ErrorRed,
    onError = SurfaceWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

val UrjavrikshShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun UrjavrikshTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Keep brand palette exact (dynamicColor disabled) so Deep Solar Green + Amber Gold stays consistent
    val colorScheme = if (darkTheme) UrjavrikshDarkColorScheme else UrjavrikshLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = UrjavrikshShapes,
        content = content
    )
}
