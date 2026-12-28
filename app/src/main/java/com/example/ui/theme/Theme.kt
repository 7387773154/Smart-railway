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

private val LightColorScheme = lightColorScheme(
    primary = ExpressOrangePrimary,
    onPrimary = OnExpressOrangePrimary,
    primaryContainer = ApricotContainer,
    onPrimaryContainer = OnApricotContainer,
    secondary = RailwaySecondary,
    onSecondary = OnRailwaySecondary,
    secondaryContainer = SecondaryWarmTint,
    onSecondaryContainer = OnSecondaryWarmTint,
    tertiary = RailwayTertiary,
    onTertiary = OnRailwayTertiary,
    tertiaryContainer = TertiaryTint,
    onTertiaryContainer = OnTertiaryTint,
    background = WarmWhiteBackground,
    onBackground = EspressoInk,
    surface = PureWhiteSurface,
    onSurface = EspressoInk,
    surfaceVariant = SurfaceVariantWarm,
    onSurfaceVariant = MutedWarmSlate,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = SandOutline,
    outlineVariant = SandOutlineVariant,
    error = SignalRed,
    onError = PureWhiteSurface,
    errorContainer = SignalRedTint,
    onErrorContainer = SignalRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkOrangePrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = EspressoBackground,
    onBackground = EspressoText,
    surface = EspressoSurface,
    onSurface = EspressoText,
    surfaceVariant = EspressoSurfaceContainer,
    onSurfaceVariant = EspressoMuted,
    surfaceContainerLowest = EspressoBackground,
    surfaceContainerLow = EspressoSurfaceLow,
    surfaceContainer = EspressoSurfaceContainer,
    surfaceContainerHigh = EspressoSurfaceHigh,
    surfaceContainerHighest = EspressoSurfaceHighest,
    outline = EspressoOutline,
    outlineVariant = EspressoOutlineVariant,
    error = SignalRedDark,
    onError = SignalRedDarkTint,
    errorContainer = SignalRedDarkTint,
    onErrorContainer = SignalRedDark,
)

@Immutable
data class RailwaySemanticColors(
    val headerGradientStart: Color,
    val headerGradientEnd: Color,
    val verifiedFg: Color,
    val verifiedBg: Color,
    val tatkalFg: Color,
    val tatkalBg: Color,
    val demoFg: Color,
    val demoBg: Color,
    val accentCyan: Color,
    val isDark: Boolean,
)

private val LightRailwaySemantic = RailwaySemanticColors(
    headerGradientStart = DeepBurntOrange,
    headerGradientEnd = VibrantOrangeMid,
    verifiedFg = VerifiedEmerald,
    verifiedBg = VerifiedEmeraldTint,
    tatkalFg = TatkalIndigo,
    tatkalBg = TatkalIndigoTint,
    demoFg = DemoBadgeAmber,
    demoBg = DemoBadgeAmberTint,
    accentCyan = SoftAmberGlow,
    isDark = false,
)

private val DarkRailwaySemantic = RailwaySemanticColors(
    headerGradientStart = Color(0xFF2E1105),
    headerGradientEnd = Color(0xFF8F3209),
    verifiedFg = VerifiedEmeraldDark,
    verifiedBg = VerifiedEmeraldDarkTint,
    tatkalFg = TatkalIndigoDark,
    tatkalBg = TatkalIndigoDarkTint,
    demoFg = DemoBadgeDark,
    demoBg = DemoBadgeDarkTint,
    accentCyan = SoftAmberGlow,
    isDark = true,
)

val LocalRailwayColors = staticCompositionLocalOf { LightRailwaySemantic }

val SmartRailwayShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SmartRailwayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkRailwaySemantic else LightRailwaySemantic

    CompositionLocalProvider(LocalRailwayColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SmartRailwayTypography,
            shapes = SmartRailwayShapes,
            content = content,
        )
    }
}
