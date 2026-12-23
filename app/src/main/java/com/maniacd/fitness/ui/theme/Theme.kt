package com.maniacd.fitness.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BrandEmerald = Color(0xFF00B86B)
val BrandEmeraldDark = Color(0xFF008F52)
val BrandObsidian = Color(0xFF101815)
val SurfaceLight = Color(0xFFF5F7F6)
val CardWhite = Color(0xFFFFFFFF)
val AccentAmber = Color(0xFFF59E0B)
val AccentCoral = Color(0xFFEF4444)
val AccentBlue = Color(0xFF2563EB)
val AccentPurple = Color(0xFF7C3AED)
val TextPrimary = Color(0xFF111827)
val TextSecondary = Color(0xFF6B7280)

private val ManiacdColorScheme = lightColorScheme(
    primary = BrandEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = BrandObsidian,
    onSecondary = Color.White,
    background = SurfaceLight,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFEAEFED),
    onSurfaceVariant = TextSecondary,
    error = AccentCoral
)

private val ManiacdTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = TextPrimary),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
)

@Composable
fun ManiacdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ManiacdColorScheme,
        typography = ManiacdTypography,
        content = content
    )
}
