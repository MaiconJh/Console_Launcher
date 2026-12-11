package com.consolelauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.consolelauncher.data.LauncherTheme

/**
 * Paleta de acento do console. Somente cores mudam entre temas; nenhum dado é
 * inventado.
 */
data class ConsolePalette(
    val primary: Color,
    val primarySoft: Color,
    val glow: Color,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val onSurface: Color,
    val muted: Color
)

val LocalConsolePalette = staticCompositionLocalOf { paletteFor(LauncherTheme.PS5_BLUE) }

fun paletteFor(theme: LauncherTheme): ConsolePalette = when (theme) {
    LauncherTheme.PS5_BLUE -> ConsolePalette(
        primary = Color(0xFF2E7BF6),
        primarySoft = Color(0xFF7FB2FF),
        glow = Color(0xFF4C9BFF),
        background = Color(0xFF070B14),
        surface = Color(0xFF101827),
        surfaceElevated = Color(0xFF17233A),
        onSurface = Color(0xFFF2F6FF),
        muted = Color(0xFF9AA9C2)
    )

    LauncherTheme.XBOX_GREEN -> ConsolePalette(
        primary = Color(0xFF1EA81E),
        primarySoft = Color(0xFF8BE07A),
        glow = Color(0xFF52C93F),
        background = Color(0xFF050C06),
        surface = Color(0xFF0F1A10),
        surfaceElevated = Color(0xFF17281A),
        onSurface = Color(0xFFF1FAF0),
        muted = Color(0xFF9DB29E)
    )

    LauncherTheme.STEAM_DARK -> ConsolePalette(
        primary = Color(0xFF1A9FFF),
        primarySoft = Color(0xFF9BD8FF),
        glow = Color(0xFF66C0F4),
        background = Color(0xFF0B1219),
        surface = Color(0xFF16202D),
        surfaceElevated = Color(0xFF1D2B3C),
        onSurface = Color(0xFFEAF4FF),
        muted = Color(0xFF93A8BE)
    )

    LauncherTheme.OLED_BLACK -> ConsolePalette(
        primary = Color(0xFFEDEDED),
        primarySoft = Color(0xFFFFFFFF),
        glow = Color(0xFFBFBFBF),
        background = Color(0xFF000000),
        surface = Color(0xFF070707),
        surfaceElevated = Color(0xFF121212),
        onSurface = Color(0xFFFFFFFF),
        muted = Color(0xFF9C9C9C)
    )
}

object ConsoleType {
    val heroTitle: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.8).sp
    )
    val heroSubtitle: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 1.2.sp
    )
    val sectionTitle: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        letterSpacing = 0.2.sp
    )
    val body: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    )
    val button: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        letterSpacing = 0.4.sp
    )
    val micro: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.9.sp
    )

    /** Nome do aplicativo no cabeçalho do menu de opções. */
    val panelHeading: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = (-0.2).sp
    )

    /** Métrica numérica de destaque (percentual de bateria). */
    val metric: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp
    )

    /** Etiqueta de estado curta dentro de card ou seletor (JOGO, ATIVO). */
    val badge: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.sp,
        letterSpacing = 1.2.sp
    )
}

@Composable
fun ConsoleTheme(theme: LauncherTheme, content: @Composable () -> Unit) {
    val palette = paletteFor(theme)
    val scheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = Color.White,
        secondary = palette.primarySoft,
        background = palette.background,
        onBackground = palette.onSurface,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceElevated,
        onSurfaceVariant = palette.muted
    )
    CompositionLocalProvider(LocalConsolePalette provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
