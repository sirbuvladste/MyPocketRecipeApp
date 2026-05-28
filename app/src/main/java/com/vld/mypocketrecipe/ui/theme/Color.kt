package com.vld.mypocketrecipe.ui.theme

import androidx.compose.ui.graphics.Color

// ── Brand amber — same in both themes so primary is always #FFC107 ───────────
val Amber           = Color(0xFFFFC107) // the one brand color

// ── Light theme surfaces ──────────────────────────────────────────────────────
val AmberContainerLight    = Color(0xFFFFF8E1) // very light amber for cards / nav pill
val OnAmberLight           = Color(0xFF000000) // black on amber (WCAG AA on #FFC107)
val OnAmberContainerLight  = Color(0xFF3E2000) // dark brown text on light amber surface

val AmberSecLight          = Color(0xFFFFB300) // slightly deeper amber
val AmberSecContainerLight = Color(0xFFFFE082)
val OnAmberSecLight        = Color(0xFF000000)
val OnAmberSecContainerLight = Color(0xFF3E2000)

val BackgroundLight        = Color(0xFFFFFFFF)
val SurfaceLight           = Color(0xFFFFFFFF)
val OnBackgroundLight      = Color(0xFF1C1B1F)
val OnSurfaceLight         = Color(0xFF1C1B1F)
val SurfaceVariantLight    = Color(0xFFF5F0E8)
val OutlineLight           = Color(0xFF79747E)

// ── Dark theme surfaces ───────────────────────────────────────────────────────
// primary stays #FFC107 — amber pops on dark and matches the brand exactly
val AmberContainerDark     = Color(0xFF3D2B00) // very dark amber-brown for containers
val OnAmberDark            = Color(0xFF000000) // black on amber (same — good contrast)
val OnAmberContainerDark   = Color(0xFFFFE082) // warm amber text on dark container

val AmberSecDark           = Color(0xFFFFB300)
val AmberSecContainerDark  = Color(0xFF3A2200)
val OnAmberSecDark         = Color(0xFF000000)
val OnAmberSecContainerDark = Color(0xFFFFDC8C)

val BackgroundDark         = Color(0xFF1C1B1F)
val SurfaceDark            = Color(0xFF1C1B1F)
val OnBackgroundDark       = Color(0xFFE6E1E5)
val OnSurfaceDark          = Color(0xFFE6E1E5)
val SurfaceVariantDark     = Color(0xFF2C2C2E)
val OutlineDark            = Color(0xFF938F99)
