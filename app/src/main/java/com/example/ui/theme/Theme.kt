package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class InkExtendedColors(
    val sealAccent: Color,
    val sealSoft: Color,
    val connected: Color,
    val connectedSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val hairline: Color,
    val hairlineStrong: Color,
    val isDark: Boolean,
)

val LocalInkColors = staticCompositionLocalOf {
    InkExtendedColors(
        sealAccent = SealVermilion,
        sealSoft = SealVermilionSoft,
        connected = PineCeladon,
        connectedSoft = PineCeladonSoft,
        warning = AmberOchre,
        warningSoft = AmberOchreSoft,
        hairline = PaperBorder,
        hairlineStrong = PaperBorderStrong,
        isDark = false,
    )
}

private val LightInkColorScheme = lightColorScheme(
    primary = SumiInk,
    onPrimary = PaperSurface,
    primaryContainer = PaperSurfaceContainer,
    onPrimaryContainer = SumiInk,
    secondary = PineCeladon,
    onSecondary = PaperSurface,
    secondaryContainer = PineCeladonSoft,
    onSecondaryContainer = PineCeladon,
    tertiary = SealVermilion,
    onTertiary = PaperSurface,
    tertiaryContainer = SealVermilionSoft,
    onTertiaryContainer = SealVermilion,
    background = PaperCanvas,
    onBackground = SumiInk,
    surface = PaperSurface,
    onSurface = SumiInk,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = SumiInkSecondary,
    outline = PaperBorder,
    outlineVariant = PaperBorderStrong,
    error = SealVermilion,
    onError = PaperSurface,
)

private val DarkInkColorScheme = darkColorScheme(
    primary = ParchmentInk,
    onPrimary = ObsidianCanvas,
    primaryContainer = ObsidianSurfaceVariant,
    onPrimaryContainer = ParchmentInk,
    secondary = PineCeladonDark,
    onSecondary = ObsidianCanvas,
    secondaryContainer = PineCeladonDarkSoft,
    onSecondaryContainer = PineCeladonDark,
    tertiary = SealVermilionDark,
    onTertiary = ObsidianCanvas,
    tertiaryContainer = SealVermilionDarkSoft,
    onTertiaryContainer = SealVermilionDark,
    background = ObsidianCanvas,
    onBackground = ParchmentInk,
    surface = ObsidianSurface,
    onSurface = ParchmentInk,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ParchmentInkSecondary,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorderStrong,
    error = SealVermilionDark,
    onError = ObsidianCanvas,
)

private val LightExtended = InkExtendedColors(
    sealAccent = SealVermilion,
    sealSoft = SealVermilionSoft,
    connected = PineCeladon,
    connectedSoft = PineCeladonSoft,
    warning = AmberOchre,
    warningSoft = AmberOchreSoft,
    hairline = PaperBorder,
    hairlineStrong = PaperBorderStrong,
    isDark = false,
)

private val DarkExtended = InkExtendedColors(
    sealAccent = SealVermilionDark,
    sealSoft = SealVermilionDarkSoft,
    connected = PineCeladonDark,
    connectedSoft = PineCeladonDarkSoft,
    warning = AmberOchreDark,
    warningSoft = AmberOchreDarkSoft,
    hairline = ObsidianBorder,
    hairlineStrong = ObsidianBorderStrong,
    isDark = true,
)

val InkShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

enum class ThemeMode {
    PAPER_LIGHT,
    INK_NIGHT,
    SYSTEM,
}

@Composable
fun InkTurnTheme(
    themeMode: ThemeMode = ThemeMode.PAPER_LIGHT,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.PAPER_LIGHT -> false
        ThemeMode.INK_NIGHT -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkInkColorScheme else LightInkColorScheme
    val extendedColors = if (useDark) DarkExtended else LightExtended

    CompositionLocalProvider(LocalInkColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = InkShapes,
            content = content,
        )
    }
}
