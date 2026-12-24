package com.soundify.ultra

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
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

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
    Font(R.font.inter_black, FontWeight.Black)
)

private fun style(size: Int, line: Int, weight: FontWeight, spacing: Double = 0.0) = TextStyle(
    fontFamily = Inter, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = spacing.sp
)

private val appTypography = Typography(
    displayLarge = style(52, 60, FontWeight.Black, -1.2),
    displayMedium = style(44, 52, FontWeight.Black, -1.0),
    displaySmall = style(36, 44, FontWeight.ExtraBold, -0.8),
    headlineLarge = style(33, 40, FontWeight.ExtraBold, -1.0),
    headlineMedium = style(28, 34, FontWeight.ExtraBold, -0.7),
    headlineSmall = style(23, 28, FontWeight.ExtraBold, -0.6),
    titleLarge = style(21, 26, FontWeight.Bold, -0.5),
    titleMedium = style(16, 21, FontWeight.SemiBold, -0.2),
    titleSmall = style(14, 19, FontWeight.SemiBold),
    bodyLarge = style(16, 22, FontWeight.Normal, -0.1),
    bodyMedium = style(15, 21, FontWeight.Normal, -0.1),
    bodySmall = style(13, 17, FontWeight.Normal),
    labelLarge = style(14, 19, FontWeight.SemiBold),
    labelMedium = style(12, 16, FontWeight.Medium),
    labelSmall = style(11, 15, FontWeight.Medium)
)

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
        typography = appTypography,
        content = content
    )
}
