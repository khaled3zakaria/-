package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Brand Palette — Vibrant Scholar Chromatic Studio
val RoyalIndigo = Color(0xFF4338CA)
val ElectricViolet = Color(0xFF7C3AED)
val SkyCyan = Color(0xFF0EA5E9)

val VibrantCoral = Color(0xFFF97316)
val WarmSunset = Color(0xFFFB923C)
val RoseMagenta = Color(0xFFEC4899)
val BerryRose = Color(0xFFE11D48)

val EmeraldTeal = Color(0xFF0D9488)
val BrightMint = Color(0xFF10B981)
val AmberGold = Color(0xFFF59E0B)

// Light Theme Surfaces & Containers
val LightPrimary = Color(0xFF4338CA)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE0E7FF)
val LightOnPrimaryContainer = Color(0xFF1E1B4B)

val LightSecondary = Color(0xFFEA580C)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFFEDD5)
val LightOnSecondaryContainer = Color(0xFF7C2D12)

val LightTertiary = Color(0xFF0D9488)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFCCFBF1)
val LightOnTertiaryContainer = Color(0xFF134E4A)

val LightError = Color(0xFFDC2626)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF7F1D1D)

val LightBackground = Color(0xFFF5F7FF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEEF2FF)
val LightOnBackground = Color(0xFF0F172A)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFF94A3B8)
val LightOutlineVariant = Color(0xFFE2E8F0)

// Dark Theme Surfaces & Containers
val DarkPrimary = Color(0xFFA5B4FC)
val DarkOnPrimary = Color(0xFF1E1B4B)
val DarkPrimaryContainer = Color(0xFF312E81)
val DarkOnPrimaryContainer = Color(0xFFE0E7FF)

val DarkSecondary = Color(0xFFFDBA74)
val DarkOnSecondary = Color(0xFF431407)
val DarkSecondaryContainer = Color(0xFF7C2D12)
val DarkOnSecondaryContainer = Color(0xFFFFEDD5)

val DarkTertiary = Color(0xFF5EEAD4)
val DarkOnTertiary = Color(0xFF042F2E)
val DarkTertiaryContainer = Color(0xFF115E59)
val DarkOnTertiaryContainer = Color(0xFFCCFBF1)

val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF131C31)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkOnBackground = Color(0xFFF8FAFC)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkOnSurfaceVariant = Color(0xFFCBD5E1)
val DarkOutline = Color(0xFF64748B)

/**
 * Curated gradients & jewel accents used across banners, badges, and smart cards.
 */
object AppGradients {
    val HeaderRoyal = Brush.linearGradient(
        colors = listOf(
            Color(0xFF3730A3),
            Color(0xFF6D28D9),
            Color(0xFF0284C7)
        )
    )

    val WizardBanner = Brush.linearGradient(
        colors = listOf(
            Color(0xFF4338CA),
            Color(0xFF7C3AED),
            Color(0xFFDB2777)
        )
    )

    val MorningSunrise = Brush.linearGradient(
        colors = listOf(
            Color(0xFFF59E0B),
            Color(0xFFF97316),
            Color(0xFFEC4899)
        )
    )

    val UpcomingSpotlight = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0F766E),
            Color(0xFF0D9488),
            Color(0xFF06B6D4)
        )
    )

    val TasksBanner = Brush.linearGradient(
        colors = listOf(
            Color(0xFF7C3AED),
            Color(0xFFA855F7),
            Color(0xFFEC4899)
        )
    )

    val SettingsBanner = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1D4ED8),
            Color(0xFF4F46E5),
            Color(0xFF0D9488)
        )
    )

    val EmeraldSuccess = Brush.linearGradient(
        colors = listOf(
            Color(0xFF059669),
            Color(0xFF0D9488)
        )
    )

    val PeriodBadgeColors = listOf(
        Color(0xFF4F46E5),
        Color(0xFF0D9488),
        Color(0xFFEA580C),
        Color(0xFF9333EA),
        Color(0xFFE11D48),
        Color(0xFF0284C7),
        Color(0xFF059669),
        Color(0xFFD97706)
    )
}
