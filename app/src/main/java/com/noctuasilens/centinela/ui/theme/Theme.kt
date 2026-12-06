package com.noctuasilens.centinela.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.noctuasilens.centinela.data.preferences.ThemeMode

@Immutable
data class CentinelaColors(
    val background: Color,
    val surface: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceBorder: Color,
    val accent: Color,
    val accentSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val securityGreen: Color,
    val securityAmber: Color,
    val securityRed: Color,
    val isDark: Boolean
)

private val DarkCentinelaColors = CentinelaColors(
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceCard = SurfaceCardDark,
    surfaceElevated = SurfaceElevatedDark,
    surfaceBorder = SurfaceBorderDark,
    accent = AccentCyanDark,
    accentSurface = AccentCyanSurfaceDark,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark,
    securityGreen = SecurityGreen,
    securityAmber = SecurityAmber,
    securityRed = SecurityRed,
    isDark = true
)

private val LightCentinelaColors = CentinelaColors(
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceCard = SurfaceCardLight,
    surfaceElevated = SurfaceElevatedLight,
    surfaceBorder = SurfaceBorderLight,
    accent = AccentCyanLight,
    accentSurface = AccentCyanSurfaceLight,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    securityGreen = SecurityGreenDarkText,
    securityAmber = SecurityAmberDarkText,
    securityRed = SecurityRedDarkText,
    isDark = false
)

private val AmoledCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF05070A),
    surfaceCard = Color(0xFF0B0F14),
    surfaceElevated = Color(0xFF121821),
    surfaceBorder = Color(0xFF1D2736)
)

private val TerminalCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF070B08),
    surface = Color(0xFF0C120E),
    surfaceCard = Color(0xFF111A14),
    surfaceElevated = Color(0xFF17241B),
    surfaceBorder = Color(0xFF1F3325),
    accent = AccentTerminal,
    accentSurface = AccentTerminalSurface
)

private val NoctuaGoldCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF0B0C10),
    surface = Color(0xFF12141A),
    surfaceCard = Color(0xFF171A21),
    surfaceElevated = Color(0xFF1F232C),
    surfaceBorder = Color(0xFF2B303B),
    accent = AccentNoctuaGold,
    accentSurface = AccentNoctuaGoldSurface
)

private val PlatinumCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF090A0C),
    surface = Color(0xFF111317),
    surfaceCard = Color(0xFF16181D),
    surfaceElevated = Color(0xFF1F2229),
    surfaceBorder = Color(0xFF2D313B),
    accent = AccentPlatinum,
    accentSurface = AccentPlatinumSurface
)

val LocalCentinelaColors = staticCompositionLocalOf { DarkCentinelaColors }

object CentinelaThemeTokens {
    val colors: CentinelaColors
        @Composable
        get() = LocalCentinelaColors.current
}

@Composable
fun CentinelaTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val centinelaColors = when (themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) DarkCentinelaColors else LightCentinelaColors
        ThemeMode.DARK -> DarkCentinelaColors
        ThemeMode.LIGHT -> LightCentinelaColors
        ThemeMode.AMOLED -> AmoledCentinelaColors
        ThemeMode.TERMINAL -> TerminalCentinelaColors
        ThemeMode.NOCTUA_GOLD -> NoctuaGoldCentinelaColors
        ThemeMode.PLATINUM -> PlatinumCentinelaColors
    }

    val materialScheme = if (centinelaColors.isDark) {
        darkColorScheme(
            primary = centinelaColors.accent,
            onPrimary = centinelaColors.background,
            primaryContainer = centinelaColors.accentSurface,
            onPrimaryContainer = centinelaColors.accent,
            secondary = centinelaColors.securityGreen,
            onSecondary = centinelaColors.background,
            background = centinelaColors.background,
            onBackground = centinelaColors.textPrimary,
            surface = centinelaColors.surface,
            onSurface = centinelaColors.textPrimary,
            surfaceVariant = centinelaColors.surfaceCard,
            onSurfaceVariant = centinelaColors.textSecondary,
            outline = centinelaColors.surfaceBorder
        )
    } else {
        lightColorScheme(
            primary = centinelaColors.accent,
            onPrimary = Color.White,
            primaryContainer = centinelaColors.accentSurface,
            onPrimaryContainer = centinelaColors.accent,
            secondary = centinelaColors.securityGreen,
            onSecondary = Color.White,
            background = centinelaColors.background,
            onBackground = centinelaColors.textPrimary,
            surface = centinelaColors.surface,
            onSurface = centinelaColors.textPrimary,
            surfaceVariant = centinelaColors.surfaceCard,
            onSurfaceVariant = centinelaColors.textSecondary,
            outline = centinelaColors.surfaceBorder
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = centinelaColors.background.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = centinelaColors.surface.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !centinelaColors.isDark
                controller.isAppearanceLightNavigationBars = !centinelaColors.isDark
            }
        }
    }

    CompositionLocalProvider(LocalCentinelaColors provides centinelaColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = Typography,
            content = content
        )
    }
}
