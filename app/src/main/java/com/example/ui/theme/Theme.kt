package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ntvien.liquidglass.GlassLook
import io.github.ntvien.liquidglass.GlassQuality
import io.github.ntvien.liquidglass.LiquidGlassTheme

@Immutable
data class SpacingTokens(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp
)

@Immutable
data class ShapeTokens(
    val card: RoundedCornerShape = RoundedCornerShape(20.dp),
    val cardLarge: RoundedCornerShape = RoundedCornerShape(26.dp),
    val control: RoundedCornerShape = RoundedCornerShape(16.dp),
    val chip: RoundedCornerShape = RoundedCornerShape(14.dp),
    val pill: RoundedCornerShape = RoundedCornerShape(28.dp)
)

@Immutable
data class AppGlassTokens(
    val isDark: Boolean,
    val reduceEffects: Boolean,
    val reducedMotion: Boolean,
    val glassQuality: GlassQuality,
    val backgroundCanvas: Color,
    val primarySurface: Color,
    val secondarySurface: Color,
    val subtleOutline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentTertiary: Color,
    val pillContainer: Color,
    val badgeScrim: Color,
    val badgeText: Color,
    val divider: Color,
    val spacing: SpacingTokens = SpacingTokens(),
    val shapes: ShapeTokens = ShapeTokens()
) {
    val reducedTransparency: Boolean get() = reduceEffects
    val contentSurface: Color get() = primarySurface
    val contentSurfaceElevated: Color get() = secondarySurface
    val contentBorder: Color get() = subtleOutline
}

private val DarkAppTokens = AppGlassTokens(
    isDark = true,
    reduceEffects = false,
    reducedMotion = false,
    glassQuality = GlassQuality.Full,
    backgroundCanvas = DarkBgCanvas,
    primarySurface = DarkPrimarySurface,
    secondarySurface = DarkSecondarySurface,
    subtleOutline = DarkGlassBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextMuted,
    accentPrimary = CyanGlassDark,
    accentSecondary = PurpleGlassDark,
    accentTertiary = NeonMagenta,
    pillContainer = Color(0x28FFFFFF),
    badgeScrim = Color(0xCC101114),
    badgeText = Color.White,
    divider = Color(0x26FFFFFF)
)

private val LightAppTokens = AppGlassTokens(
    isDark = false,
    reduceEffects = false,
    reducedMotion = false,
    glassQuality = GlassQuality.Full,
    backgroundCanvas = LightBgCanvas,
    primarySurface = LightPrimarySurface,
    secondarySurface = LightSecondarySurface,
    subtleOutline = LightSubtleOutline,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextMuted,
    accentPrimary = CyanGlassLight,
    accentSecondary = IndigoGlassLight,
    accentTertiary = MagentaAccentLight,
    pillContainer = Color(0x140F172A),
    badgeScrim = Color(0xD917191D),
    badgeText = Color.White,
    divider = Color(0x1A17191D)
)

val LocalAppGlassTokens = staticCompositionLocalOf { DarkAppTokens }

private val DarkColorScheme = darkColorScheme(
    primary = CyanGlassDark,
    secondary = PurpleGlassDark,
    tertiary = NeonMagenta,
    background = DarkBgCanvas,
    surface = DarkPrimarySurface,
    surfaceVariant = DarkSecondarySurface,
    outline = DarkGlassBorder,
    onPrimary = Color(0xFF06131A),
    onSecondary = Color.White,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary
)

private val LightColorScheme = lightColorScheme(
    primary = CyanGlassLight,
    secondary = IndigoGlassLight,
    tertiary = MagentaAccentLight,
    background = LightBgCanvas,
    surface = LightPrimarySurface,
    surfaceVariant = LightSecondarySurface,
    outline = LightSubtleOutline,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    onSurfaceVariant = LightTextSecondary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    reducedTransparency: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val selectedGlassColors = if (darkTheme) AppDarkGlassColors else AppLightGlassColors

    LiquidGlassTheme(
        colors = selectedGlassColors,
        look = GlassLook.Auto,
        reduceEffects = reducedTransparency
    ) {
        val activeQuality = LiquidGlassTheme.quality
        val baseTokens = if (darkTheme) DarkAppTokens else LightAppTokens
        val tokens = baseTokens.copy(
            reduceEffects = reducedTransparency,
            reducedMotion = reducedMotion || reducedTransparency,
            glassQuality = activeQuality
        )

        CompositionLocalProvider(
            LocalAppGlassTokens provides tokens
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = Typography,
                content = content
            )
        }
    }
}
