package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import io.github.ntvien.liquidglass.GlassColors

// ============================================================================
// LIGHT THEME DESIGN SYSTEM (Warm-neutral crisp daylight Liquid Glass)
// ============================================================================
val LightBgCanvas = Color(0xFFF5F6F8)
val LightPrimarySurface = Color(0xFFFFFFFF)
val LightSecondarySurface = Color(0xFFF0F2F5)
val LightGlassTint = Color(0xCCFFFFFF)
val LightGlassTintStrong = Color(0xEAFFFFFF)
val LightGlassBorder = Color(0xFFD7DEE8)
val LightSubtleOutline = Color(0xFFE3E6EB)
val LightChromeFill = Color(0xF0FFFFFF)
val LightTextPrimary = Color(0xFF17191D)
val LightTextSecondary = Color(0xFF686D76)
val LightTextMuted = Color(0xFF9297A1)

val CyanGlassLight = Color(0xFF0891B2)
val IndigoGlassLight = Color(0xFF4F46E5)
val MagentaAccentLight = Color(0xFFE11D74)

// Light ambient backdrop tones
val LightBlobPrimary = Color(0xFFBAE6FD)
val LightBlobSecondary = Color(0xFFDDD6FE)
val LightBlobTertiary = Color(0xFFFBCFE8)

// ============================================================================
// DARK THEME DESIGN SYSTEM (Calibrated obsidian-slate Liquid Glass)
// ============================================================================
val DarkBgCanvas = Color(0xFF101114)
val DarkPrimarySurface = Color(0xFF1B1D22)
val DarkSecondarySurface = Color(0xFF22252B)
val DarkGlassTint = Color(0x9E292D35)
val DarkGlassTintStrong = Color(0xCC292D35)
val DarkGlassBorder = Color(0xFF454A55)
val DarkSubtleOutline = Color(0xFF2E323B)
val DarkChromeFill = Color(0xD91E2128)
val DarkTextPrimary = Color(0xFFF4F5F7)
val DarkTextSecondary = Color(0xFFB4B8C1)
val DarkTextMuted = Color(0xFF858B96)

val CyanGlassDark = Color(0xFF22D3EE)
val PurpleGlassDark = Color(0xFF818CF8)
val NeonMagenta = Color(0xFFEC4899)

// Dark ambient backdrop tones
val DarkBlobPrimary = Color(0xFF0C354D)
val DarkBlobSecondary = Color(0xFF251F4E)
val DarkBlobTertiary = Color(0xFF3A1837)

// ============================================================================
// SEMANTIC ACCENTS
// ============================================================================
val AmberGlass = Color(0xFFF59E0B)
val EmeraldGlass = Color(0xFF10B981)

// ============================================================================
// OFFICIAL ntvien/liquid-glass PALETTE PRESETS
// ============================================================================
val AppLightGlassColors: GlassColors = GlassColors.light().copy(
    content = LightTextPrimary,
    contentMuted = LightTextSecondary,
    accent = CyanGlassLight,
    accentSoft = Color(0x1F0891B2),
    onAccent = Color.White,
    selectedFill = Color(0x1F0891B2),
    selectedContent = Color(0xFF0E7490),
    badge = MagentaAccentLight,
    glassFill = LightGlassTint,
    glassFillStrong = LightGlassTintStrong,
    glassFillOpaque = LightPrimarySurface,
    glassStroke = LightGlassBorder,
    glassHighlight = Color(0xFFFFFFFF),
    glassShadow = Color(0x180F172A),
    raisedFill = LightSecondarySurface,
    chromeFill = LightChromeFill,
    tabSelectedFill = Color(0x220891B2),
    tabSelectedContent = Color(0xFF0E7490)
)

val AppDarkGlassColors: GlassColors = GlassColors.dark().copy(
    content = DarkTextPrimary,
    contentMuted = DarkTextSecondary,
    accent = CyanGlassDark,
    accentSoft = Color(0x2622D3EE),
    onAccent = Color(0xFF06131A),
    selectedFill = Color(0x2E22D3EE),
    selectedContent = DarkTextPrimary,
    badge = NeonMagenta,
    glassFill = DarkGlassTint,
    glassFillStrong = DarkGlassTintStrong,
    glassFillOpaque = DarkPrimarySurface,
    glassStroke = DarkGlassBorder,
    glassHighlight = Color(0x3DFFFFFF),
    glassShadow = Color(0x52000000),
    raisedFill = DarkSecondarySurface,
    chromeFill = DarkChromeFill,
    tabSelectedFill = Color(0x2E22D3EE),
    tabSelectedContent = Color.White
)
