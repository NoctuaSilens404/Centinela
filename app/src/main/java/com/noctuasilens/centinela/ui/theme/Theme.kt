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

val LocalCentinelaColors = staticCompositionLocalOf { DarkCentinelaColors }

object CentinelaThemeTokens {
    val colors: CentinelaColors
        @Composable
        get() = LocalCentinelaColors.current
}

private val DarkMaterialScheme = darkColorScheme(
    primary = AccentCyanDark,
    onPrimary = BackgroundDark,
    primaryContainer = AccentCyanSurfaceDark,
    onPrimaryContainer = AccentCyanDark,
    secondary = SecurityGreen,
    onSecondary = BackgroundDark,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceCardDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = SurfaceBorderDark
)

private val LightMaterialScheme = lightColorScheme(
    primary = AccentCyanLight,
    onPrimary = Color.White,
    primaryContainer = AccentCyanSurfaceLight,
    onPrimaryContainer = AccentCyanLight,
    secondary = SecurityGreenDarkText,
    onSecondary = Color.White,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceCardLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = SurfaceBorderLight
)

@Composable
fun CentinelaTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val centinelaColors = if (useDarkTheme) DarkCentinelaColors else LightCentinelaColors
    val materialScheme = if (useDarkTheme) DarkMaterialScheme else LightMaterialScheme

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
                controller.isAppearanceLightStatusBars = !useDarkTheme
                controller.isAppearanceLightNavigationBars = !useDarkTheme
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
