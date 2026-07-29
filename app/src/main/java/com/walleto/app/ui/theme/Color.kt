package com.walleto.app.ui.theme

import androidx.compose.ui.graphics.Color

// Core Walleto Design Tokens (WALLETO_MASTER_BUILD_SPEC.md §1)
val AppBackground = Color(0xFFF3F3F3)      // App background — light neutral off-white/grey (Not cream, not pure white)
val SurfaceCard = Color(0xFFF8F8F8)        // Cards, elevated containers
val SurfaceTintGreen = Color(0xFFDCE9DE)   // Soft mint-green tinted cards (goal list items, category chips)
val HeaderGradientTop = Color(0xFF000D09)   // Near-black-green at top of green gradient cards/headers
val HeaderGradientBottom = Color(0xFF012C1D) // Medium forest green at bottom of green gradient cards/headers

val PrimaryForestGreen = Color(0xFF0F5E3E) // Buttons, active states, links, icons, progress fill, brand
val PrimaryGradientStart = HeaderGradientTop // Top stop (#000D09)
val PrimaryGradientEnd = HeaderGradientBottom // Bottom stop (#012C1D)
val ContrastBlack = Color(0xFF000000)      // Bottom nav pill, progress ring secondary segment, high-contrast text
val TextPrimary = Color(0xFF0A0A0A)        // Headings, primary text
val TextSecondary = Color(0xFF6B7280)      // Subtext, labels, timestamps

// Functional / Semantic Status Colors
val AlertRed = Color(0xFFD32F2F)          // Strictly for budget-exceeded, failed-transaction, destructive actions
val PositiveGreen = Color(0xFF2E7D32)     // Positive income / green status
val WarningAmber = Color(0xFFF59E0B)      // Warnings / alerts
val SurfaceWhite = Color(0xFFFFFFFF)      // Pure white cards / dialog backgrounds

// Green gradient list (Top #000D09 -> Bottom #012C1D)
val BrandGreenGradient = listOf(HeaderGradientTop, HeaderGradientBottom)
