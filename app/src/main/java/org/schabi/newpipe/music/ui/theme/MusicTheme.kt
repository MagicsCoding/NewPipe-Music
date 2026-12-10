package org.schabi.newpipe.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.abs

val ObsidianBg = Color(0xFF07070C)
val SurfaceDark = Color(0xFF10111A)
val SurfaceElevated = Color(0xFF181A27)
val SurfaceHighlight = Color(0xFF25283B)

val GlassFill = Color(0x14FFFFFF)
val GlassFillStrong = Color(0x22FFFFFF)
val GlassBorder = Color(0x24FFFFFF)
val GlassBorderSubtle = Color(0x14FFFFFF)
val GlassDockBg = Color(0xCC121420)

val AccentRose = Color(0xFFFF375F)
val AccentViolet = Color(0xFF8B5CF6)
val TextPrimary = Color(0xFFF7F8FC)
val TextSecondary = Color(0xFFA2A6BA)
val TextMuted = Color(0xFF6E738A)
val DividerDark = Color(0x1FFFFFFF)

private val AmbientAccents = listOf(
    Color(0xFFFF375F),
    Color(0xFF8B5CF6),
    Color(0xFF3B82F6),
    Color(0xFF14B8A6),
    Color(0xFFF97316),
    Color(0xFFEC4899),
    Color(0xFF6366F1),
    Color(0xFFE11D48)
)

fun ambientAccentFor(seed: String?): Color {
    if (seed.isNullOrBlank()) return AccentRose
    return AmbientAccents[abs(seed.hashCode()) % AmbientAccents.size]
}

private val MusicTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.8).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp
    )
)

@Composable
fun MusicTheme(
    accentColor: Color = AccentRose,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = Color.White,
        secondary = AccentViolet,
        onSecondary = Color.White,
        background = ObsidianBg,
        onBackground = TextPrimary,
        surface = SurfaceDark,
        onSurface = TextPrimary,
        surfaceVariant = SurfaceElevated,
        onSurfaceVariant = TextSecondary,
        surfaceContainerHigh = SurfaceElevated,
        surfaceContainerHighest = SurfaceHighlight,
        outline = DividerDark
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MusicTypography,
        content = content
    )
}
