package com.roko.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

val ColorScheme.extended: ExtendedColors
    @ReadOnlyComposable
    @Composable
    get() = LocalExtendedColors.current

data class ExtendedColors(
    // Button states
    val primaryHover: Color,
    val destructiveHover: Color,
    val destructiveSecondaryOutline: Color,
    val disabledOutline: Color,
    val disabledFill: Color,
    val successOutline: Color,
    val success: Color,
    val onSuccess: Color,
    val secondaryFill: Color,

    // Text variants
    val textPrimary: Color,
    val textTertiary: Color,
    val textSecondary: Color,
    val textPlaceholder: Color,
    val textDisabled: Color,

    // Surface variants
    val surfaceLower: Color,
    val surfaceHigher: Color,
    val surfaceOutline: Color,
    val overlay: Color,

    // Accent colors
    val accentBlue: Color,
    val accentPurple: Color,
    val accentViolet: Color,
    val accentPink: Color,
    val accentOrange: Color,
    val accentYellow: Color,
    val accentGreen: Color,
    val accentTeal: Color,
    val accentLightBlue: Color,
    val accentGrey: Color,

    // Cake colors for chat bubbles
    val cakeViolet: Color,
    val cakeGreen: Color,
    val cakeBlue: Color,
    val cakePink: Color,
    val cakeOrange: Color,
    val cakeYellow: Color,
    val cakeTeal: Color,
    val cakePurple: Color,
    val cakeRed: Color,
    val cakeMint: Color,
)

val LightExtendedColors = ExtendedColors(
    primaryHover = CiaoBrand600,
    destructiveHover = CiaoRed600,
    destructiveSecondaryOutline = CiaoRed200,
    disabledOutline = CiaoBase200,
    disabledFill = CiaoBase150,
    successOutline = CiaoBrand100,
    success = CiaoBrand600,
    onSuccess = CiaoBase0,
    secondaryFill = CiaoBase100,

    textPrimary = CiaoBase1000,
    textTertiary = CiaoBase800,
    textSecondary = CiaoBase900,
    textPlaceholder = CiaoBase700,
    textDisabled = CiaoBase400,

    surfaceLower = CiaoBase100,
    surfaceHigher = CiaoBase100,
    surfaceOutline = CiaoBase1000Alpha14,
    overlay = CiaoBase1000Alpha80,

    accentBlue = CiaoBlue,
    accentPurple = CiaoPurple,
    accentViolet = CiaoViolet,
    accentPink = CiaoPink,
    accentOrange = CiaoOrange,
    accentYellow = CiaoYellow,
    accentGreen = CiaoGreen,
    accentTeal = CiaoTeal,
    accentLightBlue = CiaoLightBlue,
    accentGrey = CiaoGrey,

    cakeViolet = CiaoCakeLightViolet,
    cakeGreen = CiaoCakeLightGreen,
    cakeBlue = CiaoCakeLightBlue,
    cakePink = CiaoCakeLightPink,
    cakeOrange = CiaoCakeLightOrange,
    cakeYellow = CiaoCakeLightYellow,
    cakeTeal = CiaoCakeLightTeal,
    cakePurple = CiaoCakeLightPurple,
    cakeRed = CiaoCakeLightRed,
    cakeMint = CiaoCakeLightMint,
)

val DarkExtendedColors = ExtendedColors(
    primaryHover = CiaoBrand600,
    destructiveHover = CiaoRed600,
    destructiveSecondaryOutline = CiaoRed200,
    disabledOutline = CiaoBase900,
    disabledFill = CiaoBase1000,
    successOutline = CiaoBrand500Alpha40,
    success = CiaoBrand500,
    onSuccess = CiaoBase1000,
    secondaryFill = CiaoBase900,

    textPrimary = CiaoBase0,
    textTertiary = CiaoBase200,
    textSecondary = CiaoBase150,
    textPlaceholder = CiaoBase400,
    textDisabled = CiaoBase500,

    surfaceLower = CiaoBase1000,
    surfaceHigher = CiaoBase900,
    surfaceOutline = CiaoBase100Alpha10Alt,
    overlay = CiaoBase1000Alpha80,

    accentBlue = CiaoBlue,
    accentPurple = CiaoPurple,
    accentViolet = CiaoViolet,
    accentPink = CiaoPink,
    accentOrange = CiaoOrange,
    accentYellow = CiaoYellow,
    accentGreen = CiaoGreen,
    accentTeal = CiaoTeal,
    accentLightBlue = CiaoLightBlue,
    accentGrey = CiaoGrey,

    cakeViolet = CiaoCakeDarkViolet,
    cakeGreen = CiaoCakeDarkGreen,
    cakeBlue = CiaoCakeDarkBlue,
    cakePink = CiaoCakeDarkPink,
    cakeOrange = CiaoCakeDarkOrange,
    cakeYellow = CiaoCakeDarkYellow,
    cakeTeal = CiaoCakeDarkTeal,
    cakePurple = CiaoCakeDarkPurple,
    cakeRed = CiaoCakeDarkRed,
    cakeMint = CiaoCakeDarkMint,
)

val LightColorScheme = lightColorScheme(
    primary = CiaoBrand500,
    onPrimary = CiaoBrand1000,
    primaryContainer = CiaoBrand100,
    onPrimaryContainer = CiaoBrand900,

    secondary = CiaoBase700,
    onSecondary = CiaoBase0,
    secondaryContainer = CiaoBase100,
    onSecondaryContainer = CiaoBase900,

    tertiary = CiaoBrand900,
    onTertiary = CiaoBase0,
    tertiaryContainer = CiaoBrand100,
    onTertiaryContainer = CiaoBrand1000,

    error = CiaoRed500,
    onError = CiaoBase0,
    errorContainer = CiaoRed200,
    onErrorContainer = CiaoRed600,

    background = CiaoBrand1000,
    onBackground = CiaoBase0,
    surface = CiaoBase0,
    onSurface = CiaoBase1000,
    surfaceVariant = CiaoBase100,
    onSurfaceVariant = CiaoBase900,

    outline = CiaoBase1000Alpha8,
    outlineVariant = CiaoBase200,
)

val DarkColorScheme = darkColorScheme(
    primary = CiaoBrand500,
    onPrimary = CiaoBrand1000,
    primaryContainer = CiaoBrand900,
    onPrimaryContainer = CiaoBrand500,

    secondary = CiaoBase400,
    onSecondary = CiaoBase1000,
    secondaryContainer = CiaoBase900,
    onSecondaryContainer = CiaoBase150,

    tertiary = CiaoBrand500,
    onTertiary = CiaoBase1000,
    tertiaryContainer = CiaoBrand900,
    onTertiaryContainer = CiaoBrand500,

    error = CiaoRed500,
    onError = CiaoBase0,
    errorContainer = CiaoRed600,
    onErrorContainer = CiaoRed200,

    background = CiaoBase1000,
    onBackground = CiaoBase0,
    surface = CiaoBase950,
    onSurface = CiaoBase0,
    surfaceVariant = CiaoBase900,
    onSurfaceVariant = CiaoBase150,

    outline = CiaoBase100Alpha10,
    outlineVariant = CiaoBase800,
)