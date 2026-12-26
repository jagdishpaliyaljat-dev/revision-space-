package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp

/**
 * Alabaster Studio Design Tokens
 * ---------------------------------------------------------------
 * Pure Light-Mode-First Minimal Editorial design system.
 * Single source of truth for the visual language of Revision Space.
 * No dark-mode fallbacks, no heavy shadows, no noisy colors.
 */
object AppPalette {
    // A. Base Neutrals (Paper, Cards & Hairlines)
    val canvas = Color(0xFFFAF9F7)       // Pure Alabaster — main screen & overlay background
    val surface = Color(0xFFFFFFFF)      // Pure White — cards, dock, inputs, active segmented tab
    val canvasAlt = Color(0xFFF1EFEA)    // Soft Linen — secondary buttons, segmented track, icon tiles
    val line = Color(0xFFE8E5DF)         // Architectural Line — 0.75dp card borders, ring track, aura
    val lineSoft = Color(0xFFF0EDE7)     // Line Soft — internal row dividers
    val dockBorder = Color(0xFFE6E3DC)   // Dock Border — 1dp floating bottom pill dock outer border

    // B. Text & Ink Hierarchy
    val ink = Color(0xFF111110)          // Carbon Black — headings, hero numbers, primary CTA, active dock pill
    val inkSoft = Color(0xFF4A4A46)      // Slate Ash — quotes, secondary actions, unselected chips text
    val muted = Color(0xFF7D7C76)        // Stone Gray — subtitles, section eyebrows, inactive dock icons
    val mutedLight = Color(0xFFAAA8A1)   // Pebble Gray — placeholders, disabled text, minor axis labels

    // C. Primary Accent — Botanical Sage-Spruce
    val accent = Color(0xFF0E5A46)       // Sage-Spruce — active toggles, progress ring fill, trend bars
    val accentSoft = Color(0xFFEAF2EF)   // Pale Sage — active status pill bg, highlighted card tint
    val accentDeep = Color(0xFF093E30)   // Deep Spruce — high-contrast dark green text in pills/badges
    val signal = Color(0xFF1F8A68)       // Signal Green — small live status indicator dot

    // D. Semantic Status Colors
    val danger = Color(0xFFB8422B)       // Warm Terracotta
    val dangerSoft = Color(0xFFFCEEEB)   // Soft Terracotta background
    val warning = Color(0xFF9E6312)      // Ochre Gold
    val warningSoft = Color(0xFFFBF2E1)  // Soft Ochre background

    // ---- Compatibility aliases (all mapped strictly to Alabaster Studio light tokens) ----
    val Brand = accent
    val BrandDeep = accentDeep
    val BrandLight = signal
    val BrandSoft = accentSoft
    val BrandSofter = canvasAlt

    val Ink = ink
    val InkSecondary = inkSoft
    val InkMuted = muted
    val Background = canvas
    val Surface = surface
    val SurfaceAlt = canvasAlt
    val Border = line

    val Success = signal
    val SuccessSoft = accentSoft
    val Warning = warning
    val WarningSoft = warningSoft
    val Danger = danger
    val DangerSoft = dangerSoft
    val Info = accent
    val InfoSoft = accentSoft

    // Forced light mode: legacy dark aliases deliberately resolve to Alabaster light tokens.
    val DarkBackground = canvas
    val DarkSurface = surface
    val DarkSurfaceAlt = canvasAlt
    val DarkBorder = line
    val DarkInk = ink
    val DarkInkSecondary = inkSoft

    // Flat editorial fills replacing legacy noisy gradients.
    val BrandGradient: Brush = SolidColor(ink)
    val SunriseGradient: Brush = SolidColor(accent)
    val MintGradient: Brush = SolidColor(accent)
    val WarmGradient: Brush = SolidColor(warning)
}

/** Spacing scale (4dp base grid + editorial screen padding). */
object AppSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val screenHorizontal = 22.dp
    val xxl = 24.dp
    val xxxl = 32.dp
}

/** Border thicknesses for zero-elevation hairline design. */
object AppBorder {
    val hairline = 0.75.dp
    val dock = 1.dp
}

/** Corner radii used across cards, sheets and dialogs. */
object AppRadius {
    val sm = 12.dp
    val button = 14.dp
    val md = 16.dp
    val lg = 20.dp
    val card = 24.dp     // 22.dp – 26.dp Alabaster Studio card radius
    val cardCompact = 22.dp
    val cardLarge = 26.dp
    val xl = 24.dp
    val xxl = 28.dp
    val pill = 999.dp
}
