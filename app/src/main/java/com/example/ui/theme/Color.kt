package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// SaleTAGr brand palette from original tailwind.config.ts & globals.css
val NeonOrange = Color(0xFFFF6A00)
val NeonGreen = Color(0xFF2CFF75)
val NeonYellow = Color(0xFFFFF240)

val CharcoalDark = Color(0xFF0A0A0A)
val CharcoalSurface = Color(0xFF141414)
val CharcoalSurfaceElevated = Color(0xFF1E1E1E)
val CharcoalOutline = Color(0xFF2E2E2E)

val PosterWhite = Color(0xFFFFFFFF)
val PosterSoftGray = Color(0xFFF2F2F2)
val InkBlack = Color(0xFF0A0A0A)
val InkMuted = Color(0xFF525252)
val InkOnDark = Color(0xFFFFFFFF)
val InkOnDarkMuted = Color(0xFFA8A8A8)
val ErrorRed = Color(0xFFDC2626)
val ErrorRedDark = Color(0xFFF87171)

val BrandAccentBrush: Brush = Brush.linearGradient(
    colors = listOf(NeonOrange, NeonGreen, NeonYellow)
)
