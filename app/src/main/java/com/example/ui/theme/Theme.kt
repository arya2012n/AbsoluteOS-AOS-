package com.example.ui.theme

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

private val AbsoluteDarkColorScheme = darkColorScheme(
    primary = IndustrialOrange,
    onPrimary = Color.White,
    primaryContainer = IndustrialOrangeSoft,
    onPrimaryContainer = IndustrialOrange,
    secondary = DarkTextPrimary,
    onSecondary = DarkCanvas,
    secondaryContainer = DarkSurfaceRaised,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkTextSecondary,
    onTertiary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceRaised,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutlineSubtle,
    error = AlertRed,
    onError = Color.White,
)

private val AbsoluteLightColorScheme = lightColorScheme(
    primary = IndustrialOrange,
    onPrimary = Color.White,
    primaryContainer = IndustrialOrangeSoft,
    onPrimaryContainer = IndustrialOrangePressed,
    secondary = LightTextPrimary,
    onSecondary = LightSurface,
    secondaryContainer = LightSurfaceRaised,
    onSecondaryContainer = LightTextPrimary,
    tertiary = LightTextSecondary,
    onTertiary = LightSurface,
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceRaised,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    error = AlertRed,
    onError = Color.White,
)

@Immutable
data class AbsoluteExtendedColors(
    val isDark: Boolean,
    val cardGlass: Color,
    val cardBorder: Color,
    val darkHeader: Color,
    val darkHeaderText: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentBorder: Color,
    val textTertiary: Color,
    val scrimTop: Color,
    val scrimBottom: Color,
    val dotInactive: Color,
)

val LocalAbsoluteColors = staticCompositionLocalOf {
    AbsoluteExtendedColors(
        isDark = true,
        cardGlass = DarkSurfaceTranslucent,
        cardBorder = DarkOutline,
        darkHeader = DarkHeaderBlock,
        darkHeaderText = DarkTextPrimary,
        accent = IndustrialOrange,
        accentSoft = IndustrialOrangeSoft,
        accentBorder = IndustrialOrangeBorder,
        textTertiary = DarkTextTertiary,
        scrimTop = Color(0x9908080A),
        scrimBottom = Color(0xD908080A),
        dotInactive = SignalMutedDark,
    )
}

val AbsoluteShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AbsoluteOsTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AbsoluteDarkColorScheme else AbsoluteLightColorScheme
    val extendedColors = if (darkTheme) {
        AbsoluteExtendedColors(
            isDark = true,
            cardGlass = DarkSurfaceTranslucent,
            cardBorder = DarkOutline,
            darkHeader = DarkHeaderBlock,
            darkHeaderText = DarkTextPrimary,
            accent = IndustrialOrange,
            accentSoft = IndustrialOrangeSoft,
            accentBorder = IndustrialOrangeBorder,
            textTertiary = DarkTextTertiary,
            scrimTop = Color(0x8808080A),
            scrimBottom = Color(0xCC08080A),
            dotInactive = SignalMutedDark,
        )
    } else {
        AbsoluteExtendedColors(
            isDark = false,
            cardGlass = LightSurfaceTranslucent,
            cardBorder = LightOutline,
            darkHeader = LightHeaderBlock,
            darkHeaderText = DarkTextPrimary,
            accent = IndustrialOrange,
            accentSoft = IndustrialOrangeSoft,
            accentBorder = IndustrialOrangeBorder,
            textTertiary = LightTextTertiary,
            scrimTop = Color(0x70F2F2EF),
            scrimBottom = Color(0xCCF2F2EF),
            dotInactive = SignalMutedLight,
        )
    }

    CompositionLocalProvider(LocalAbsoluteColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AbsoluteTypography,
            shapes = AbsoluteShapes,
            content = content,
        )
    }
}
