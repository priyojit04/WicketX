package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Brand & Tonal Tokens — "WicketX — Floodlit Broadcast"
val DarkNavy = Color(0xFF0B1220)
val PitchBlack = Color(0xFF101827)
val SurfaceContainer = Color(0xFF151B2A)
val SurfaceContainerHigh = Color(0xFF20283A)
val SurfaceContainerHighest = Color(0xFF293041)

val NeonGreen = Color(0xFF22C55E)
val OnNeonGreen = Color(0xFF002109)
val PrimaryContainerGreen = Color(0xFF003915)
val OnPrimaryContainerGreen = Color(0xFF6BFF8F)
val SecondaryGreen = Color(0xFF4AE176)

val OnSurfaceWhite = Color(0xFFFFFFFF)
val SlateGray = Color(0xFF9CA3AF)
val OutlineSlate = Color(0xFF404757)
val OutlineVariantSlate = Color(0xFF2A3040)

val LiveRed = Color(0xFFB91A24)
val LiveDotRed = Color(0xFFFF5451)
val WarningAmber = Color(0xFFEE9800)
val OnWarningDark = Color(0xFF2A1700)
val ErrorRed = Color(0xFFBA1A1A)
val PremiumGold = Color(0xFFF59E0B)
val OnPremiumGold = Color(0xFF291800)

// Team Badge Colors
val TeamIndiaBlue = Color(0xFF1E40AF)
val TeamAustraliaGold = Color(0xFFCA8A04)
val TeamEnglandBlue = Color(0xFF1D4ED8)
val TeamSouthAfricaGreen = Color(0xFF15803D)
val TeamCskYellow = Color(0xFFEAB308)
val TeamMiBlue = Color(0xFF0284C7)
val TeamRcbRed = Color(0xFFDC2626)
val TeamNzBlack = Color(0xFF1F2937)
val TeamPakGreen = Color(0xFF059669)
val TeamSlBlue = Color(0xFF1E3A8A)
val TeamBanGreen = Color(0xFF047857)

@Immutable
data class WicketXExtendedColors(
  val darkNavy: Color = DarkNavy,
  val pitchBlack: Color = PitchBlack,
  val surfaceContainer: Color = SurfaceContainer,
  val surfaceContainerHigh: Color = SurfaceContainerHigh,
  val surfaceContainerHighest: Color = SurfaceContainerHighest,
  val neonGreen: Color = NeonGreen,
  val onNeonGreen: Color = OnNeonGreen,
  val primaryContainer: Color = PrimaryContainerGreen,
  val onPrimaryContainer: Color = OnPrimaryContainerGreen,
  val secondaryGreen: Color = SecondaryGreen,
  val onSurface: Color = OnSurfaceWhite,
  val onSurfaceVariant: Color = SlateGray,
  val outline: Color = OutlineSlate,
  val outlineVariant: Color = OutlineVariantSlate,
  val live: Color = LiveRed,
  val liveDot: Color = LiveDotRed,
  val warning: Color = WarningAmber,
  val onWarning: Color = OnWarningDark,
  val error: Color = ErrorRed,
  val premiumGold: Color = PremiumGold,
  val onPremiumGold: Color = OnPremiumGold,
)

val LocalWicketXColors = staticCompositionLocalOf { WicketXExtendedColors() }

val WicketXDarkColorScheme =
  darkColorScheme(
    primary = NeonGreen,
    onPrimary = OnNeonGreen,
    primaryContainer = PrimaryContainerGreen,
    onPrimaryContainer = OnPrimaryContainerGreen,
    secondary = SecondaryGreen,
    onSecondary = OnNeonGreen,
    secondaryContainer = SurfaceContainerHigh,
    onSecondaryContainer = OnSurfaceWhite,
    tertiary = WarningAmber,
    onTertiary = OnWarningDark,
    background = DarkNavy,
    onBackground = OnSurfaceWhite,
    surface = DarkNavy,
    onSurface = OnSurfaceWhite,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = SlateGray,
    surfaceContainerLowest = PitchBlack,
    surfaceContainerLow = PitchBlack,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = OutlineSlate,
    outlineVariant = OutlineVariantSlate,
    error = ErrorRed,
    onError = OnSurfaceWhite,
  )
