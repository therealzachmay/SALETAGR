package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SaleTagrDarkColorScheme = darkColorScheme(
    primary = NeonOrange,
    onPrimary = InkBlack,
    primaryContainer = CharcoalSurfaceElevated,
    onPrimaryContainer = NeonYellow,
    secondary = NeonGreen,
    onSecondary = InkBlack,
    secondaryContainer = CharcoalSurfaceElevated,
    onSecondaryContainer = NeonGreen,
    tertiary = NeonYellow,
    onTertiary = InkBlack,
    background = CharcoalDark,
    onBackground = InkOnDark,
    surface = CharcoalSurface,
    onSurface = InkOnDark,
    surfaceVariant = CharcoalSurfaceElevated,
    onSurfaceVariant = InkOnDarkMuted,
    outline = CharcoalOutline,
    error = ErrorRedDark,
    onError = InkBlack
)

val SaleTagrShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SaleTagrTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SaleTagrDarkColorScheme,
        typography = SaleTagrTypography,
        shapes = SaleTagrShapes,
        content = content
    )
}
