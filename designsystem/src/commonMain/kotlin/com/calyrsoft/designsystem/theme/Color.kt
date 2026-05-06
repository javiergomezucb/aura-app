package com.calyrsoft.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val primary: Color,
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val accent: Color, // Adaptación para el selector de tema
    val isLight: Boolean
)

// Paleta Púrpura (Basada en capturas 1 y 2)
val PurplePalette = AppColors(
    primary = Color(0xFF6C5CE7),
    background = Color(0xFF140D2F),
    surface = Color(0xFF1F1240),
    textPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFFBB86EC),
    isLight = false
)

// Paleta Roja (Basada en captura 3)
val RedPalette = AppColors(
    primary = Color(0xFFB33939),
    background = Color(0xFF2C0B0B),
    surface = Color(0xFF3F1313),
    textPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFFEA8685),
    isLight = false
)

// Paleta Verde (Basada en captura 4)
val GreenPalette = AppColors(
    primary = Color(0xFF16A085),
    background = Color(0xFF0A2B23),
    surface = Color(0xFF104639),
    textPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFF86ECDB),
    isLight = false
)

val DarkPalette = AppColors(
    primary = Color(0xFFBB86EC),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    textPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFF03DAC6),
    isLight = false
)

val HighContrastPalette = AppColors(
    primary = Color(0xFFFFFF00),
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    textPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFFFFFF00),
    isLight = false
)
