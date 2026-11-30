package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Core Stitch Design Palette
val Primary = Color(0xFF4F46E5)
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFEEF2FF)
val OnPrimaryContainer = Color(0xFF312E81)

val Secondary = Color(0xFF58579B)
val OnSecondary = Color(0xFFFFFFFF)
val SecondaryContainer = Color(0xFFE2E0F4)
val OnSecondaryContainer = Color(0xFF1E1B4B)

val Background = Color(0xFFF8FAFC)
val OnBackground = Color(0xFF0F172A)
val Surface = Color(0xFFFFFFFF)
val OnSurface = Color(0xFF0F172A)
val SurfaceContainerLow = Color(0xFFF8FAFC)
val SurfaceContainer = Color(0xFFF1F5F9)
val SurfaceContainerHigh = Color(0xFFE2E8F0)
val OnSurfaceVariant = Color(0xFF475569)
val Outline = Color(0xFF94A3B8)
val OutlineVariant = Color(0xFFCBD5E1)

// Semantic Operational Status Colors
val Optimal = Color(0xFF047857)
val OnOptimal = Color(0xFFFFFFFF)
val OptimalAccent = Color(0xFF10B981)
val OnOptimalAccent = Color(0xFF022C22)
val OptimalContainer = Color(0xFFECFDF5)
val OnOptimalContainer = Color(0xFF065F46)

val Warning = Color(0xFFB45309)
val OnWarning = Color(0xFFFFFFFF)
val WarningAccent = Color(0xFFF59E0B)
val OnWarningAccent = Color(0xFF451A03)
val WarningContainer = Color(0xFFFEF3C7)
val OnWarningContainer = Color(0xFF92400E)

val Danger = Color(0xFFDC2626)
val OnDanger = Color(0xFFFFFFFF)
val DangerAccent = Color(0xFFEF4444)
val OnDangerAccent = Color(0xFF1C1C1C)
val DangerContainer = Color(0xFFFEF2F2)
val OnDangerContainer = Color(0xFF991B1B)

// Delivery Channel Colors
val Zomato = Color(0xFFE23744)
val OnZomato = Color(0xFF0D0D0D)
val Swiggy = Color(0xFFFC8019)
val OnSwiggy = Color(0xFF1E293B)

@Immutable
data class KitchenSyncExtendedColors(
  val surfaceContainerLow: Color = SurfaceContainerLow,
  val surfaceContainer: Color = SurfaceContainer,
  val surfaceContainerHigh: Color = SurfaceContainerHigh,
  val optimal: Color = Optimal,
  val onOptimal: Color = OnOptimal,
  val optimalAccent: Color = OptimalAccent,
  val onOptimalAccent: Color = OnOptimalAccent,
  val optimalContainer: Color = OptimalContainer,
  val onOptimalContainer: Color = OnOptimalContainer,
  val warning: Color = Warning,
  val onWarning: Color = OnWarning,
  val warningAccent: Color = WarningAccent,
  val onWarningAccent: Color = OnWarningAccent,
  val warningContainer: Color = WarningContainer,
  val onWarningContainer: Color = OnWarningContainer,
  val danger: Color = Danger,
  val onDanger: Color = OnDanger,
  val dangerAccent: Color = DangerAccent,
  val dangerContainer: Color = DangerContainer,
  val onDangerContainer: Color = OnDangerContainer,
  val zomato: Color = Zomato,
  val onZomato: Color = OnZomato,
  val swiggy: Color = Swiggy,
  val onSwiggy: Color = OnSwiggy,
)
