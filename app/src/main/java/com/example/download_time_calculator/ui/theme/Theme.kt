package com.example.download_time_calculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class DownCalcExtendedColors(
    val secondaryBackground: Color,
    val cardBackground: Color,
    val cardElevated: Color,
    val subtleBorder: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val primaryText: Color,
    val secondaryText: Color
)

private val DarkExtendedColors = DownCalcExtendedColors(
    secondaryBackground = DarkSecondaryBackground,
    cardBackground = DarkCardBackground,
    cardElevated = DarkCardElevated,
    subtleBorder = DarkBorder,
    primaryAccent = PrimaryAccent,
    secondaryAccent = SecondaryAccent,
    success = SuccessGreen,
    warning = WarningAmber,
    danger = ErrorRed,
    primaryText = PrimaryText,
    secondaryText = SecondaryText
)

private val LightExtendedColors = DownCalcExtendedColors(
    secondaryBackground = LightSecondaryBackground,
    cardBackground = LightCardBackground,
    cardElevated = LightCardElevated,
    subtleBorder = LightBorder,
    primaryAccent = LightPrimaryAccent,
    secondaryAccent = LightSecondaryAccent,
    success = LightSuccessGreen,
    warning = LightWarningAmber,
    danger = LightErrorRed,
    primaryText = LightPrimaryText,
    secondaryText = LightSecondaryText
)

val LocalDownCalcColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryAccent,
    onPrimary = Color(0xFF061626),
    primaryContainer = Color(0xFF153252),
    onPrimaryContainer = PrimaryText,
    secondary = SecondaryAccent,
    onSecondary = Color(0xFF100C26),
    secondaryContainer = Color(0xFF28234D),
    onSecondaryContainer = PrimaryText,
    tertiary = SuccessGreen,
    onTertiary = Color(0xFF042116),
    background = DarkBackground,
    onBackground = PrimaryText,
    surface = DarkSecondaryBackground,
    onSurface = PrimaryText,
    surfaceVariant = DarkCardBackground,
    onSurfaceVariant = SecondaryText,
    surfaceContainerLow = DarkSecondaryBackground,
    surfaceContainer = DarkCardBackground,
    surfaceContainerHigh = DarkCardElevated,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = ErrorRed,
    onError = Color(0xFF2A0808)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E8FC),
    onPrimaryContainer = LightPrimaryText,
    secondary = LightSecondaryAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6E3FC),
    onSecondaryContainer = LightPrimaryText,
    tertiary = LightSuccessGreen,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightPrimaryText,
    surface = LightCardBackground,
    onSurface = LightPrimaryText,
    surfaceVariant = LightSecondaryBackground,
    onSurfaceVariant = LightSecondaryText,
    surfaceContainerLow = LightSecondaryBackground,
    surfaceContainer = LightCardBackground,
    surfaceContainerHigh = LightCardElevated,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = LightErrorRed,
    onError = Color.White
)

object DownCalcTheme {
    val colors: DownCalcExtendedColors
        @Composable
        get() = LocalDownCalcColors.current
}

@Composable
fun DownCalcTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalDownCalcColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DownCalcTypography,
            content = content
        )
    }
}
