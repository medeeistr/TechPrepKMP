package com.techprep.kmp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

data class PastelPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val editorBackground: Color,
    val gutterBackground: Color,
    val border: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val easyMint: Color,
    val mediumPeach: Color,
    val hardCoral: Color
)

val LightPastelPalette = PastelPalette(
    isDark = false,
    background = Color(0xFFF7F6F2),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEEECE6),
    editorBackground = Color(0xFFFBFAF7),
    gutterBackground = Color(0xFFF1EFE9),
    border = Color(0xFFDFDDD6),
    primary = Color(0xFF161616),
    onPrimary = Color(0xFFF7F6F2),
    secondary = Color(0xFF5F6F65),
    textPrimary = Color(0xFF141414),
    textSecondary = Color(0xFF6E6D68),
    easyMint = Color(0xFF3A7D5C),
    mediumPeach = Color(0xFFB87333),
    hardCoral = Color(0xFFB84A4A)
)

val DarkPastelPalette = PastelPalette(
    isDark = true,
    background = Color(0xFF121212),
    surface = Color(0xFF1A1A1A),
    surfaceElevated = Color(0xFF242320),
    editorBackground = Color(0xFF151515),
    gutterBackground = Color(0xFF1D1D1D),
    border = Color(0xFF2E2D2A),
    primary = Color(0xFFF2F1ED),
    onPrimary = Color(0xFF121212),
    secondary = Color(0xFF8FB3A1),
    textPrimary = Color(0xFFF2F1ED),
    textSecondary = Color(0xFF9A9890),
    easyMint = Color(0xFF74C69D),
    mediumPeach = Color(0xFFE09F5A),
    hardCoral = Color(0xFFE06C75)
)

val LocalPastelPalette = compositionLocalOf { LightPastelPalette }

@Composable
fun TechPrepTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPastelPalette else LightPastelPalette
    val materialScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.primary,
            secondary = palette.secondary,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.surfaceElevated,
            onPrimary = palette.onPrimary,
            onSecondary = Color(0xFF121212),
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            secondary = palette.secondary,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.surfaceElevated,
            onPrimary = palette.onPrimary,
            onSecondary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    }

    CompositionLocalProvider(LocalPastelPalette provides palette) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
