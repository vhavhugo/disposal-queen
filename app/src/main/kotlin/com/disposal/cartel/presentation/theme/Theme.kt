package com.disposal.cartel.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private const val COLOR_SURFACE_DARK = 0xFF1E1E1E
private val SURFACE_DARK = Color(COLOR_SURFACE_DARK)

private val DarkColorScheme =
    darkColorScheme(
        primary = SecondaryDQ, // Teal is better for interactive elements in dark mode
        onPrimary = DQBlack,
        secondary = SecondaryDQ,
        tertiary = TertiaryDQ,
        background = LightBackground,
        surface = SURFACE_DARK,
        onBackground = Color.White,
        onSurface = Color.White,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = PrimaryDQ, // Black for primary branding
        onPrimary = Color.White,
        secondary = SecondaryDQ, // Teal for accents
        onSecondary = Color.White,
        tertiary = TertiaryDQ,
        background = LightBackground,
        surface = Color.White,
        onBackground = DQBlack,
        onSurface = DQBlack,
    )

@Composable
fun disposalQueenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> {
                DarkColorScheme
            }

            else -> {
                LightColorScheme
            }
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
        content = content,
    )
}
