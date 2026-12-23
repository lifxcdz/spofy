package com.soundify.ultra

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Background = Color(0xFFEFF3FD)
val Label = Color(0xFF0B0B12)
val Soft = Color(0xFF5F6485)
val Blue = Color(0xFF0A37FF)
val Red = Color(0xFFE5383B)
val Glass = Color(0x9EFFFFFF)
val GlassStrong = Color(0xD9FFFFFF)
val Hairline = Color(0x26596199)

private val artColors = listOf(
    Color(0xFF9ED8FF) to Color(0xFF2F7BEA),
    Color(0xFFC3B4FF) to Color(0xFF4F46E5),
    Color(0xFFF7E3B5) to Color(0xFFC08A4E),
    Color(0xFFA7EBD9) to Color(0xFF179C8E),
    Color(0xFFFFC4D6) to Color(0xFFE0527F),
    Color(0xFF9DB8FF) to Color(0xFF1D4ED8)
)

fun artPair(seed: String): Pair<Color, Color> = artColors[Math.floorMod(seed.hashCode(), artColors.size)]

@Composable
fun SpofyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue, onPrimary = Color.White,
            secondary = Blue, onSecondary = Color.White,
            secondaryContainer = Color(0xFFDCE4FF), onSecondaryContainer = Label,
            background = Background, onBackground = Label,
            surface = Background, onSurface = Label,
            surfaceVariant = Color(0xFFE4E9F8), onSurfaceVariant = Soft,
            surfaceContainerLow = Color(0xFFF6F8FE), surfaceContainer = Color(0xFFF6F8FE),
            surfaceContainerHigh = Color(0xFFF6F8FE), surfaceContainerHighest = Color(0xFFE4E9F8),
            outline = Color(0xFFB4BBD6)
        ),
        typography = Typography(
            headlineLarge = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.8).sp),
            headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp),
            titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp),
            titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
            bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
            bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 17.sp)
        ),
        content = content
    )
}
