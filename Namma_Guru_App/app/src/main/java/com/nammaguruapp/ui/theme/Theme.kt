package com.nammaguruapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Orange40,
    onPrimary = SurfaceLight,
    primaryContainer = OrangeContainer,
    secondary = Teal40,
    onSecondary = SurfaceLight,
    secondaryContainer = TealContainer,
    tertiary = Purple40,
    background = SurfaceLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceLightVariant,
    error = Error
)

private val DarkColorScheme = darkColorScheme(
    primary = Orange80,
    onPrimary = SurfaceDark,
    primaryContainer = Orange40,
    secondary = Teal80,
    onSecondary = SurfaceDark,
    secondaryContainer = Teal40,
    tertiary = Purple80,
    background = SurfaceDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceDarkVariant,
    error = Error
)

@Composable
fun NammaGuruTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
