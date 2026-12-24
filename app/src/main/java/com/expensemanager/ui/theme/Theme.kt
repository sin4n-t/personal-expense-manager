package com.expensemanager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class ExtendedColors(
    val bg: Color, val bgSecondary: Color, val surface: Color, val surfaceSecondary: Color,
    val textPrimary: Color, val textSecondary: Color, val textTertiary: Color,
    val border: Color, val divider: Color, val button: Color, val buttonText: Color,
    val danger: Color, val success: Color
)

val LocalExtended = staticCompositionLocalOf<ExtendedColors> { error("No colors") }

@Composable
fun ExpenseManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoled: Boolean = false,
    content: @Composable () -> Unit
) {
    val ext = if (darkTheme) {
        if (amoled) ExtendedColors(
            bg = AmoledBg, bgSecondary = DarkBgSecondary,
            surface = AmoledSurface, surfaceSecondary = DarkSurfaceSecondary,
            textPrimary = DarkTextPrimary, textSecondary = DarkTextSecondary, textTertiary = DarkTextTertiary,
            border = AmoledBorder, divider = DarkDivider, button = DarkButton, buttonText = DarkButtonText,
            danger = Color(0xFFE57373), success = Color(0xFF81C784)
        ) else ExtendedColors(
            bg = DarkBg, bgSecondary = DarkBgSecondary,
            surface = DarkSurface, surfaceSecondary = DarkSurfaceSecondary,
            textPrimary = DarkTextPrimary, textSecondary = DarkTextSecondary, textTertiary = DarkTextTertiary,
            border = DarkBorder, divider = DarkDivider, button = DarkButton, buttonText = DarkButtonText,
            danger = Color(0xFFE57373), success = Color(0xFF81C784)
        )
    } else ExtendedColors(
        bg = LightBg, bgSecondary = LightBgSecondary,
        surface = LightSurface, surfaceSecondary = LightSurfaceSecondary,
        textPrimary = LightTextPrimary, textSecondary = LightTextSecondary, textTertiary = LightTextTertiary,
        border = LightBorder, divider = LightDivider, button = LightButton, buttonText = LightButtonText,
        danger = Color(0xFFB00020), success = Color(0xFF2E7D32)
    )

    val scheme = if (darkTheme) darkColorScheme(
        primary = ext.button, onPrimary = ext.buttonText,
        background = ext.bg, onBackground = ext.textPrimary,
        surface = ext.surface, onSurface = ext.textPrimary,
        surfaceVariant = ext.surfaceSecondary, onSurfaceVariant = ext.textSecondary,
        outline = ext.border, error = ext.danger
    ) else lightColorScheme(
        primary = ext.button, onPrimary = ext.buttonText,
        background = ext.bg, onBackground = ext.textPrimary,
        surface = ext.surface, onSurface = ext.textPrimary,
        surfaceVariant = ext.surfaceSecondary, onSurfaceVariant = ext.textSecondary,
        outline = ext.border, error = ext.danger
    )

    CompositionLocalProvider(LocalExtended provides ext) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
    }
}