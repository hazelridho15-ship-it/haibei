package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HaibeiLightColorScheme = lightColorScheme(
    primary = PrimaryAccent,
    onPrimary = Color.White,
    primaryContainer = PastelIndigo,
    onPrimaryContainer = PrimaryDark,
    secondary = BrandViolet,
    onSecondary = Color.White,
    secondaryContainer = PastelViolet,
    onSecondaryContainer = PastelVioletInk,
    tertiary = BrandSkyBlue,
    onTertiary = Color.White,
    tertiaryContainer = PastelSky,
    onTertiaryContainer = PastelSkyInk,
    background = BackgroundTint,
    onBackground = PrimaryDark,
    surface = CardSurface,
    onSurface = PrimaryDark,
    surfaceVariant = Color(0xFFEEF2FF),
    onSurfaceVariant = SecondaryText,
    outline = SubtleBorder,
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

val HaibeiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun HaibeiMandarinTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HaibeiLightColorScheme,
        typography = HaibeiTypography,
        shapes = HaibeiShapes,
        content = content
    )
}
