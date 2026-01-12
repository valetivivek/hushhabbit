package com.hushhabbit.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppTheme {
    ZEN,
    SAGE_STONE,
    DUSTY_ROSE,
    OCEAN_MIST,
    TERRACOTTA_DUSK,
    MIDNIGHT_INK
}

data class ThemeColors(
    val background: Color,
    val foreground: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val muted: Color,
    val isDark: Boolean
)

// Zen - Warm minimal (Default)
val ZenColors = ThemeColors(
    background = Color(0xFFF5F0E8),
    foreground = Color(0xFF3D3A35),
    primary = Color(0xFFE67E5A),
    secondary = Color(0xFFEAE4DA),
    accent = Color(0xFFE67E5A),
    muted = Color(0xFFE0D9CF),
    isDark = false
)

// Sage & Stone - Natural green
val SageStoneColors = ThemeColors(
    background = Color(0xFFF4F1EC),
    foreground = Color(0xFF2D3A32),
    primary = Color(0xFF7D9B76),
    secondary = Color(0xFFE8E4DC),
    accent = Color(0xFF7D9B76),
    muted = Color(0xFFDDD8D0),
    isDark = false
)

// Dusty Rose - Soft pink
val DustyRoseColors = ThemeColors(
    background = Color(0xFFFAF5F3),
    foreground = Color(0xFF4A3942),
    primary = Color(0xFFC4908A),
    secondary = Color(0xFFF0E8E5),
    accent = Color(0xFFC4908A),
    muted = Color(0xFFE5DDDA),
    isDark = false
)

// Ocean Mist - Cool blue-green
val OceanMistColors = ThemeColors(
    background = Color(0xFFF5F7F8),
    foreground = Color(0xFF2C3E4A),
    primary = Color(0xFF5B9EA6),
    secondary = Color(0xFFE8ECEF),
    accent = Color(0xFF5B9EA6),
    muted = Color(0xFFDCE2E6),
    isDark = false
)

// Terracotta Dusk - Warm earth
val TerracottaDuskColors = ThemeColors(
    background = Color(0xFFFCF8F3),
    foreground = Color(0xFF3C2F2F),
    primary = Color(0xFFC67B5C),
    secondary = Color(0xFFF2EBE2),
    accent = Color(0xFFC67B5C),
    muted = Color(0xFFE8E0D6),
    isDark = false
)

// Midnight Ink - Dark mode
val MidnightInkColors = ThemeColors(
    background = Color(0xFF1A1D24),
    foreground = Color(0xFFE8E6E3),
    primary = Color(0xFFD4A853),
    secondary = Color(0xFF252932),
    accent = Color(0xFFD4A853),
    muted = Color(0xFF2E333C),
    isDark = true
)

fun getThemeColors(theme: AppTheme): ThemeColors = when (theme) {
    AppTheme.ZEN -> ZenColors
    AppTheme.SAGE_STONE -> SageStoneColors
    AppTheme.DUSTY_ROSE -> DustyRoseColors
    AppTheme.OCEAN_MIST -> OceanMistColors
    AppTheme.TERRACOTTA_DUSK -> TerracottaDuskColors
    AppTheme.MIDNIGHT_INK -> MidnightInkColors
}

fun getThemeDisplayName(theme: AppTheme): String = when (theme) {
    AppTheme.ZEN -> "Zen"
    AppTheme.SAGE_STONE -> "Sage & Stone"
    AppTheme.DUSTY_ROSE -> "Dusty Rose"
    AppTheme.OCEAN_MIST -> "Ocean Mist"
    AppTheme.TERRACOTTA_DUSK -> "Terracotta Dusk"
    AppTheme.MIDNIGHT_INK -> "Midnight Ink"
}

// Status colors
val SuccessColor = Color(0xFF22C55E)
val WarningColor = Color(0xFFF59E0B)
val DangerColor = Color(0xFFEF4444)
val NeutralColor = Color(0xFF6B7280)
