package com.eegworkbench.mobile.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Color palette
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// EEG Workbench colors
val EEGPrimary = Color(0xFF2196F3)
val EEGPrimaryDark = Color(0xFF1976D2)
val EEGSecondary = Color(0xFF45B7D1)
val EEGSuccess = Color(0xFF4CAF50)
val EEGWarning = Color(0xFFFF9800)
val EEGError = Color(0xFFF44336)

val DarkBackground = Color(0xFF1E1E1E)
val DarkSurface = Color(0xFF2D2D2D)
val DarkSurfaceLight = Color(0xFF3D3D3D)

// Band power colors
val DeltaColor = Color(0xFF9C27B0)
val ThetaColor = Color(0xFF2196F3)
val AlphaColor = Color(0xFF4CAF50)
val BetaColor = Color(0xFFFF9800)
val GammaColor = Color(0xFFF44336)

private val DarkColorScheme = darkColorScheme(
    primary = EEGPrimary,
    secondary = EEGSecondary,
    tertiary = Pink80,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = EEGError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = EEGPrimaryDark,
    secondary = EEGSecondary,
    tertiary = Pink40,
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
)

@Composable
fun EEGWorkbenchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
