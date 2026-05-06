package com.calyrsoft.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

enum class ThemeMode {
    PURPLE, // Tema por defecto
    RED,
    GREEN,
    DARK,
    HIGH_CONTRAST
}

val LocalColors = staticCompositionLocalOf { PurplePalette } // Púrpura por defecto
internal val LocalTypography = staticCompositionLocalOf { DefaultTypography }

object AppTheme {
    val colors: AppColors @Composable get() = LocalColors.current
    val typography: Typography @Composable get() = LocalTypography.current
}

@Composable
fun DsTheme(
    mode: ThemeMode = if (isSystemInDarkTheme()) ThemeMode.DARK else ThemeMode.PURPLE,
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = when (mode) {
        ThemeMode.PURPLE -> PurplePalette
        ThemeMode.RED -> RedPalette
        ThemeMode.GREEN -> GreenPalette
        ThemeMode.DARK -> DarkPalette
        ThemeMode.HIGH_CONTRAST -> HighContrastPalette
    }

    CompositionLocalProvider(
        LocalColors provides colors,
        LocalTypography provides DefaultTypography
    ) {
        content()
    }
}
