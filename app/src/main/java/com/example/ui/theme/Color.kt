package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Material 3 color roles strictly derived from the Alabaster Studio palette.
 * Dark mode is permanently disabled across the app; all legacy dark role names
 * resolve to the light Alabaster Studio tokens to guarantee consistency.
 */

// ----------------------------- LIGHT (ALABASTER STUDIO) -----------------------------
val md_theme_light_primary = AppPalette.accent
val md_theme_light_onPrimary = AppPalette.surface
val md_theme_light_primaryContainer = AppPalette.accentSoft
val md_theme_light_onPrimaryContainer = AppPalette.accentDeep
val md_theme_light_secondary = AppPalette.inkSoft
val md_theme_light_onSecondary = AppPalette.surface
val md_theme_light_secondaryContainer = AppPalette.canvasAlt
val md_theme_light_onSecondaryContainer = AppPalette.ink
val md_theme_light_tertiary = AppPalette.signal
val md_theme_light_onTertiary = AppPalette.surface
val md_theme_light_tertiaryContainer = AppPalette.accentSoft
val md_theme_light_onTertiaryContainer = AppPalette.accentDeep
val md_theme_light_error = AppPalette.danger
val md_theme_light_errorContainer = AppPalette.dangerSoft
val md_theme_light_onError = AppPalette.surface
val md_theme_light_onErrorContainer = AppPalette.danger
val md_theme_light_background = AppPalette.canvas
val md_theme_light_onBackground = AppPalette.ink
val md_theme_light_surface = AppPalette.surface
val md_theme_light_onSurface = AppPalette.ink
val md_theme_light_surfaceVariant = AppPalette.canvasAlt
val md_theme_light_onSurfaceVariant = AppPalette.muted
val md_theme_light_outline = AppPalette.dockBorder
val md_theme_light_outlineVariant = AppPalette.line
val md_theme_light_inverseOnSurface = AppPalette.canvas
val md_theme_light_inverseSurface = AppPalette.ink
val md_theme_light_inversePrimary = AppPalette.accentSoft

// ----------------------------- DARK FALLBACKS DISABLED -----------------------------
// Mapped to Alabaster Studio light palette so no dark theme fallback can ever appear.
val md_theme_dark_primary = md_theme_light_primary
val md_theme_dark_onPrimary = md_theme_light_onPrimary
val md_theme_dark_primaryContainer = md_theme_light_primaryContainer
val md_theme_dark_onPrimaryContainer = md_theme_light_onPrimaryContainer
val md_theme_dark_secondary = md_theme_light_secondary
val md_theme_dark_onSecondary = md_theme_light_onSecondary
val md_theme_dark_secondaryContainer = md_theme_light_secondaryContainer
val md_theme_dark_onSecondaryContainer = md_theme_light_onSecondaryContainer
val md_theme_dark_tertiary = md_theme_light_tertiary
val md_theme_dark_onTertiary = md_theme_light_onTertiary
val md_theme_dark_tertiaryContainer = md_theme_light_tertiaryContainer
val md_theme_dark_onTertiaryContainer = md_theme_light_onTertiaryContainer
val md_theme_dark_error = md_theme_light_error
val md_theme_dark_errorContainer = md_theme_light_errorContainer
val md_theme_dark_onError = md_theme_light_onError
val md_theme_dark_onErrorContainer = md_theme_light_onErrorContainer
val md_theme_dark_background = md_theme_light_background
val md_theme_dark_onBackground = md_theme_light_onBackground
val md_theme_dark_surface = md_theme_light_surface
val md_theme_dark_onSurface = md_theme_light_onSurface
val md_theme_dark_surfaceVariant = md_theme_light_surfaceVariant
val md_theme_dark_onSurfaceVariant = md_theme_light_onSurfaceVariant
val md_theme_dark_outline = md_theme_light_outline
val md_theme_dark_outlineVariant = md_theme_light_outlineVariant
val md_theme_dark_inverseOnSurface = md_theme_light_inverseOnSurface
val md_theme_dark_inverseSurface = md_theme_light_inverseSurface
val md_theme_dark_inversePrimary = md_theme_light_inversePrimary
