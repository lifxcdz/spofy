package com.soundify.ultra

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Ink = Color(0xFF0B0B12)
val Panel = Color(0xFF17171F)
val PanelHigh = Color(0xFF22222E)
val Violet = Color(0xFF8B6CFF)
val Pink = Color(0xFFFF6FAE)
val Soft = Color(0xFFA6A7B8)

val AccentBrush = Brush.linearGradient(listOf(Violet, Pink))

private val artColors = listOf(
    Color(0xFF7C5CFF) to Color(0xFF2B1B6B),
    Color(0xFFFF6FAE) to Color(0xFF6B1B4A),
    Color(0xFF2DD4BF) to Color(0xFF0F4C5C),
    Color(0xFFFFA45C) to Color(0xFF7A2E1D),
    Color(0xFF4EA8FF) to Color(0xFF14306B),
    Color(0xFFB7E36B) to Color(0xFF1F5A3A)
)

fun artPair(seed: String): Pair<Color, Color> = artColors[Math.floorMod(seed.hashCode(), artColors.size)]

@Composable
fun SpofyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet, onPrimary = Color.White,
            secondary = Pink, onSecondary = Color.White,
            secondaryContainer = PanelHigh, onSecondaryContainer = Color.White,
            background = Ink, onBackground = Color.White,
            surface = Ink, onSurface = Color.White,
            surfaceVariant = PanelHigh, onSurfaceVariant = Soft,
            surfaceContainerLow = Panel, surfaceContainer = Panel,
            surfaceContainerHigh = PanelHigh, surfaceContainerHighest = PanelHigh,
            outline = Color(0xFF3A3A4A)
        ),
        typography = Typography(
            headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Black),
            headlineSmall = TextStyle(fontSize = 23.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold),
            titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold),
            titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
            bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
            bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp)
        ),
        content = content
    )
}
