package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme

@Immutable
data class VitroThemeTokens(
    val isDark: Boolean,
    val reducedTransparency: Boolean,
    val reducedMotion: Boolean,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val contentSurface: Color,
    val contentSurfaceElevated: Color,
    val contentBorder: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentTertiary: Color,
    val pillContainer: Color,
    val badgeScrim: Color,
    val badgeText: Color,
    val divider: Color
)

private val DarkVitroTokens = VitroThemeTokens(
    isDark = true,
    reducedTransparency = false,
    reducedMotion = false,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextTertiary,
    contentSurface = DarkContentSurface,
    contentSurfaceElevated = DarkContentElevated,
    contentBorder = DarkContentBorder,
    accentPrimary = CyanGlassDark,
    accentSecondary = PurpleGlassDark,
    accentTertiary = NeonMagenta,
    pillContainer = Color(0x24FFFFFF),
    badgeScrim = Color(0xCC060B18),
    badgeText = Color.White,
    divider = Color(0x1EFFFFFF)
)

private val LightVitroTokens = VitroThemeTokens(
    isDark = false,
    reducedTransparency = false,
    reducedMotion = false,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    contentSurface = LightContentSurface,
    contentSurfaceElevated = LightContentElevated,
    contentBorder = LightContentBorder,
    accentPrimary = CyanGlassLight,
    accentSecondary = IndigoGlassLight,
    accentTertiary = NeonMagenta,
    pillContainer = Color(0x66FFFFFF),
    badgeScrim = Color(0xCC0F172A),
    badgeText = Color.White,
    divider = Color(0x1A0F172A)
)

val LocalVitroTokens = staticCompositionLocalOf { DarkVitroTokens }
val LocalVitroBackdrop = staticCompositionLocalOf<GlassBackdrop?> { null }
val LocalChromeBackdrop = staticCompositionLocalOf<GlassBackdrop?> { null }

private val DarkColorScheme = darkColorScheme(
    primary = CyanGlassDark,
    secondary = PurpleGlassDark,
    tertiary = NeonMagenta,
    background = GlassDeepBlue,
    surface = Color(0xFF0F172A),
    onPrimary = Color(0xFF03121A),
    onSecondary = Color.White,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = CyanGlassLight,
    secondary = IndigoGlassLight,
    tertiary = Color(0xFFBE185D),
    background = SlateLightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    reducedTransparency: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val baseTokens = if (darkTheme) DarkVitroTokens else LightVitroTokens
    val tokens = baseTokens.copy(
        reducedTransparency = reducedTransparency,
        reducedMotion = reducedMotion,
        contentSurface = if (reducedTransparency) {
            if (darkTheme) Color(0xFF0F172A) else Color.White
        } else {
            baseTokens.contentSurface
        },
        contentSurfaceElevated = if (reducedTransparency) {
            if (darkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC)
        } else {
            baseTokens.contentSurfaceElevated
        }
    )

    CompositionLocalProvider(
        LocalGlassDarkTheme provides darkTheme,
        LocalVitroTokens provides tokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
