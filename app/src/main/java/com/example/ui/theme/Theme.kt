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
data class CalculatorPalette(
    val isDark: Boolean,
    val canvas: Color,
    val displaySurface: Color,
    val displayBorder: Color,
    val glowTop: Color,
    val glowBottom: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val keyDigit: Color,
    val keyDigitBorder: Color,
    val keyDigitInk: Color,
    val keyFunction: Color,
    val keyFunctionBorder: Color,
    val keyFunctionInk: Color,
    val keyClear: Color,
    val keyClearBorder: Color,
    val keyClearInk: Color,
    val keyOperator: Color,
    val keyOperatorBorder: Color,
    val keyOperatorInk: Color,
    val keyOperatorActive: Color,
    val equalsGradientStart: Color,
    val equalsGradientMid: Color,
    val equalsGradientEnd: Color,
    val errorSurface: Color,
    val errorBorder: Color,
    val errorInk: Color,
    val sheetSurface: Color,
    val historyCard: Color,
    val historyCardBorder: Color,
    val accentPrimary: Color,
    val accentEmerald: Color,
    val accentAmber: Color,
)

private val LightPalette = CalculatorPalette(
    isDark = false,
    canvas = LightCanvas,
    displaySurface = LightDisplaySurface,
    displayBorder = LightDisplayBorder,
    glowTop = LightGlowTop,
    glowBottom = LightGlowBottom,
    inkPrimary = LightInkPrimary,
    inkSecondary = LightInkSecondary,
    keyDigit = LightKeyDigit,
    keyDigitBorder = LightKeyDigitBorder,
    keyDigitInk = LightKeyDigitInk,
    keyFunction = LightKeyFunction,
    keyFunctionBorder = LightKeyFunctionBorder,
    keyFunctionInk = LightKeyFunctionInk,
    keyClear = LightKeyClear,
    keyClearBorder = LightKeyClearBorder,
    keyClearInk = LightKeyClearInk,
    keyOperator = LightKeyOperator,
    keyOperatorBorder = LightKeyOperatorBorder,
    keyOperatorInk = LightKeyOperatorInk,
    keyOperatorActive = LightKeyOperatorActive,
    equalsGradientStart = BrandIndigo,
    equalsGradientMid = BrandSky,
    equalsGradientEnd = BrandEmerald,
    errorSurface = LightErrorSurface,
    errorBorder = LightErrorBorder,
    errorInk = LightErrorInk,
    sheetSurface = LightSheetSurface,
    historyCard = LightHistoryCard,
    historyCardBorder = LightHistoryCardBorder,
    accentPrimary = BrandIndigo,
    accentEmerald = BrandEmerald,
    accentAmber = BrandAmber,
)

private val DarkPalette = CalculatorPalette(
    isDark = true,
    canvas = DarkCanvas,
    displaySurface = DarkDisplaySurface,
    displayBorder = DarkDisplayBorder,
    glowTop = DarkGlowTop,
    glowBottom = DarkGlowBottom,
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary,
    keyDigit = DarkKeyDigit,
    keyDigitBorder = DarkKeyDigitBorder,
    keyDigitInk = DarkKeyDigitInk,
    keyFunction = DarkKeyFunction,
    keyFunctionBorder = DarkKeyFunctionBorder,
    keyFunctionInk = DarkKeyFunctionInk,
    keyClear = DarkKeyClear,
    keyClearBorder = DarkKeyClearBorder,
    keyClearInk = DarkKeyClearInk,
    keyOperator = DarkKeyOperator,
    keyOperatorBorder = DarkKeyOperatorBorder,
    keyOperatorInk = DarkKeyOperatorInk,
    keyOperatorActive = DarkKeyOperatorActive,
    equalsGradientStart = BrandIndigoLight,
    equalsGradientMid = BrandSky,
    equalsGradientEnd = BrandEmeraldBright,
    errorSurface = DarkErrorSurface,
    errorBorder = DarkErrorBorder,
    errorInk = DarkErrorInk,
    sheetSurface = DarkSheetSurface,
    historyCard = DarkHistoryCard,
    historyCardBorder = DarkHistoryCardBorder,
    accentPrimary = BrandIndigoLight,
    accentEmerald = BrandEmeraldBright,
    accentAmber = BrandAmber,
)

val LocalCalculatorPalette = staticCompositionLocalOf { LightPalette }

private val LightColorScheme = lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    secondary = BrandCoral,
    onSecondary = Color.White,
    tertiary = BrandEmerald,
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightInkPrimary,
    surface = LightDisplaySurface,
    onSurface = LightInkPrimary,
    surfaceVariant = LightHistoryCard,
    onSurfaceVariant = LightInkSecondary,
    outline = LightDisplayBorder,
    error = BrandRose,
    onError = Color.White,
    errorContainer = LightErrorSurface,
    onErrorContainer = LightErrorInk,
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandIndigoLight,
    onPrimary = Color.White,
    secondary = BrandCoralBright,
    onSecondary = Color.White,
    tertiary = BrandEmeraldBright,
    onTertiary = Color(0xFF062118),
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkDisplaySurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkHistoryCard,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkDisplayBorder,
    error = BrandRoseBright,
    onError = Color(0xFF3A0918),
    errorContainer = DarkErrorSurface,
    onErrorContainer = DarkErrorInk,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SmartCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalCalculatorPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
