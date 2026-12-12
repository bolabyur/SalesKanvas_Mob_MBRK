package com.mhyddnn.mubarokappmobile.ui.theme

import androidx.compose.ui.graphics.Color

// --- LIGHT MODE (Stitch) ---
val md_background = Color(0xFFFFFFFF)
val md_onBackground = Color(0xFF0A0A0A)
val md_surface = Color(0xFFFFFFFF)
val md_onSurface = Color(0xFF0A0A0A)
val md_primary = Color(0xFF171717)
val md_onPrimary = Color(0xFFFAFAFA)
val md_surfaceVariant = Color(0xFFF5F5F5)
val md_onSurfaceVariant = Color(0xFF707070)
val md_outline = Color(0xFFE5E5E5)
val md_outlineVariant = Color(0xFFA3A3A3)
val md_error = Color(0xFFE7000B)
val md_onError = Color(0xFFFFFFFF)
val md_errorContainer = Color(0xFFFEF2F2)
val md_onErrorContainer = Color(0xFFE2000B)

// --- DARK MODE (Stitch) ---
val md_background_dark = Color(0xFF0A0A0A)
val md_onBackground_dark = Color(0xFFFAFAFA)
val md_surface_dark = Color(0xFF171717)
val md_onSurface_dark = Color(0xFFFAFAFA)
val md_primary_dark = Color(0xFFE5E5E5)
val md_onPrimary_dark = Color(0xFF171717)
val md_surfaceVariant_dark = Color(0xFF262626)
val md_onSurfaceVariant_dark = Color(0xFFA3A3A3)
val md_outline_dark = Color(0xFF2E2E2E)
val md_outlineVariant_dark = Color(0xFF525252)
val md_error_dark = Color(0xFFFF6467)
val md_onError_dark = Color(0xFF171717)
val md_errorContainer_dark = Color(0xFF2A1215)
val md_onErrorContainer_dark = Color(0xFFFF6467)

// ============================================================================

data class AppColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val scrim: Color,
)

val LightAppColors = AppColors(
    primary = md_primary,
    onPrimary = md_onPrimary,
    primaryContainer = md_surfaceVariant,
    onPrimaryContainer = md_onBackground,
    background = md_background,
    onBackground = md_onBackground,
    surface = md_surface,
    onSurface = md_onSurface,
    onSurfaceVariant = md_onSurfaceVariant,
    outline = md_outline,
    outlineVariant = md_outlineVariant,
    error = md_error,
    onError = md_onError,
    scrim = Color.Black,
)

val DarkAppColors = AppColors(
    primary = md_primary_dark,
    onPrimary = md_onPrimary_dark,
    primaryContainer = md_surfaceVariant_dark,
    onPrimaryContainer = md_onBackground_dark,
    background = md_background_dark,
    onBackground = md_onBackground_dark,
    surface = md_surface_dark,
    onSurface = md_onSurface_dark,
    onSurfaceVariant = md_onSurfaceVariant_dark,
    outline = md_outline_dark,
    outlineVariant = md_outlineVariant_dark,
    error = md_error_dark,
    onError = md_onError_dark,
    scrim = Color.Black,
)

// ============================================================================

data class StatusToneColors(val container: Color, val content: Color)

data class StatusPalette(
    val neutral: StatusToneColors,
    val info: StatusToneColors,
    val success: StatusToneColors,
    val warning: StatusToneColors,
    val danger: StatusToneColors,
)

val LightStatusPalette = StatusPalette(
    neutral = StatusToneColors(Color(0xFFF5F5F5), Color(0xFF707070)),
    info = StatusToneColors(Color(0xFFF5F5F5), Color(0xFF0A0A0A)),
    success = StatusToneColors(Color(0xFF171717), Color(0xFFFAFAFA)), // Black fill
    warning = StatusToneColors(Color(0xFFFEF3C7), Color(0xFF92400E)),
    danger = StatusToneColors(Color(0xFFFEF2F2), Color(0xFFE7000B)),
)

val DarkStatusPalette = StatusPalette(
    neutral = StatusToneColors(Color(0xFF262626), Color(0xFFA3A3A3)),
    info = StatusToneColors(Color(0xFF262626), Color(0xFFFAFAFA)),
    success = StatusToneColors(Color(0xFFE5E5E5), Color(0xFF171717)), // White fill
    warning = StatusToneColors(Color(0xFF78350F), Color(0xFFFDE68A)),
    danger = StatusToneColors(Color(0xFF2A1215), Color(0xFFFF6467)),
)