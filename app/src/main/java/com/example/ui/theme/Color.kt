package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Sri Amman Stores Royal Blue Brand Palette (DMart Role Structure)
val BrandBlue = Color(0xFF1D4ED8)         // Primary brand / selected state
val BrandBlueDark = Color(0xFF1E3A8A)     // Deep navy accent
val BrandBlueTint = Color(0xFFDBEAFE)     // Selected chips, buttons, light surface tint
val BrandBlueSoft = Color(0xFFEFF6FF)     // Subtle search bar & panel tint
val BrandBlueStroke = Color(0xFFBFDBFE)   // Search bar & tinted card stroke

// Neutral Text & Surfaces (Soft Slate-Black, never pure #000)
val SlateInk = Color(0xFF0F172A)          // Primary text
val SlateMuted = Color(0xFF475569)        // Secondary text (high contrast >= 7:1 on white)
val SlateSubtle = Color(0xFF64748B)       // Muted caption text (>= 4.5:1 on white)
val SurfaceWhite = Color(0xFFFFFFFF)      // Card & sheet surface
val PageBackground = Color(0xFFF1F5F9)    // Soft cool canvas so white cards pop cleanly
val DividerBorder = Color(0xFFE2E8F0)     // Hairline borders & dividers
val DisabledSurface = Color(0xFFE8EEF5)   // Out-of-stock / disabled surface

// Semantic Status & Promo Panels (All >= 4.5:1 text contrast)
val SavingsGreen = Color(0xFF15803D)      // YOU SAVED, FREE delivery, In-Radius
val SavingsGreenBg = Color(0xFFDCFCE7)    // Savings badge background

val WarmPromoBg = Color(0xFFFFF1E4)       // Warm promo / highlight panel
val WarmPromoText = Color(0xFF9A3412)     // Warm promo high-contrast text
val WarmPromoAccent = Color(0xFFEA580C)   // Promo icon / accent

val WarningAmberBg = Color(0xFFFEF3C7)    // Price changed / Shop paused / Estimated price
val WarningAmberText = Color(0xFF92400E)  // High-contrast warning text
val WarningAmberStroke = Color(0xFFF59E0B)

val ErrorRedBg = Color(0xFFFEE2E2)        // Out of radius / Unavailable / Error / Blocked
val ErrorRedText = Color(0xFFB91C1C)      // >= 5.5:1 contrast on #FEE2E2
val ErrorRedAccent = Color(0xFFDC2626)
