package com.libra1024.expense_tracker_kt.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldGreen,
    onPrimary = DarkGray,
    primaryContainer = EmeraldGreenDark,
    onPrimaryContainer = PureWhite,
    secondary = EmeraldGreen,
    onSecondary = DarkGray,
    secondaryContainer = EmeraldGreenDark,
    onSecondaryContainer = PureWhite,
    tertiary = EmeraldGreenLight,
    onTertiary = DarkGray,
    tertiaryContainer = EmeraldGreenDark,
    onTertiaryContainer = PureWhite,
    background = PureBlack,
    surface = PureBlack,
    onBackground = PureWhite,
    onSurface = PureWhite,
    surfaceVariant = DarkGray,
    onSurfaceVariant = MidGray,
    outlineVariant = ThinDividerDark
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreen,
    onPrimary = PureWhite,
    primaryContainer = EmeraldGreenLight,
    onPrimaryContainer = DarkGray,
    secondary = EmeraldGreen,
    onSecondary = PureWhite,
    secondaryContainer = EmeraldGreenLight,
    onSecondaryContainer = DarkGray,
    tertiary = EmeraldGreenDark,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldGreenLight,
    onTertiaryContainer = DarkGray,
    background = PureWhite,
    surface = PureWhite,
    onBackground = DarkGray,
    onSurface = DarkGray,
    surfaceVariant = PureWhite,
    onSurfaceVariant = MidGray,
    outlineVariant = ThinDividerLight
)

@Composable
fun AppTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (useDarkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
