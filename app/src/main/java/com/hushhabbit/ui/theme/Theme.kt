package com.hushhabbit.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Global mutable state for immediate theme changes
val currentThemeState = MutableStateFlow(AppTheme.ZEN)

private fun buildColorScheme(colors: ThemeColors): ColorScheme {
    return if (colors.isDark) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.background,
            primaryContainer = colors.muted,
            secondary = colors.secondary,
            onSecondary = colors.foreground,
            secondaryContainer = colors.muted,
            tertiary = colors.accent,
            onTertiary = colors.background,
            background = colors.background,
            onBackground = colors.foreground,
            surface = colors.secondary,
            onSurface = colors.foreground,
            surfaceVariant = colors.muted,
            onSurfaceVariant = colors.accent,
            outline = colors.accent,
            error = DangerColor,
            onError = colors.background
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.background,
            primaryContainer = colors.muted,
            secondary = colors.secondary,
            onSecondary = colors.foreground,
            secondaryContainer = colors.muted,
            tertiary = colors.accent,
            onTertiary = colors.background,
            background = colors.background,
            onBackground = colors.foreground,
            surface = colors.secondary,
            onSurface = colors.foreground,
            surfaceVariant = colors.muted,
            onSurfaceVariant = colors.accent,
            outline = colors.accent,
            error = DangerColor,
            onError = colors.background
        )
    }
}

@Composable
fun HushHabbitTheme(
    themeFlow: Flow<AppTheme> = currentThemeState,
    content: @Composable () -> Unit
) {
    val theme by themeFlow.collectAsState(initial = AppTheme.ZEN)
    val colors = getThemeColors(theme)
    val colorScheme = buildColorScheme(colors)
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !colors.isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
