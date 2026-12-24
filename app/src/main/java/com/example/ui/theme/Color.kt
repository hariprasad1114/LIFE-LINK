package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Crisp Light Neutral Surface Hierarchy (Stripe / Linear / Airbnb inspired)
val CanvasBg = Color(0xFFF8F9FA)        // Warm off-white app canvas
val SurfaceCard = Color(0xFFFFFFFF)     // Pure white elevated cards & bars
val SurfaceSubtle = Color(0xFFF3F4F6)   // Subtle inset containers & pills
val SurfacePressed = Color(0xFFECEEF2)

// Hairline Borders & Dividers
val BorderHairline = Color(0xFFE5E7EB)  // Primary 1px hairline border
val BorderSubtle = Color(0xFFECEEF2)    // Delicate row dividers
val BorderStrong = Color(0xFFD1D5DB)

// Ink Hierarchy (Rich Charcoal, never pure black)
val InkPrimary = Color(0xFF111827)      // Rich charcoal titles & primary values
val InkSecondary = Color(0xFF374151)    // Readable body copy
val InkMuted = Color(0xFF6B7280)        // Metadata & secondary labels
val InkSubtle = Color(0xFF9CA3AF)       // Placeholders & disabled icons

// Single Restrained Brand Accent — Deep Forest Green
val BrandGreen = Color(0xFF14532D)       // Primary CTAs, active tabs, armed shield
val BrandGreenHover = Color(0xFF166534)
val BrandGreenSoft = Color(0xFFECFDF3)   // Calm subtle green tint for status badges
val BrandGreenBorder = Color(0xFFBBF7D0)
val BrandGreenText = Color(0xFF166534)

// Semantic Critical Alert Accent (strictly reserved for active crash / SOS alerts)
val CriticalRed = Color(0xFFB91C1C)
val CriticalRedSoft = Color(0xFFFEF2F2)
val CriticalRedBorder = Color(0xFFFECACA)
val CriticalRedText = Color(0xFF991B1B)

// Semantic Neutral / Caution Notice (for Demo Mode disclaimer strip)
val NoticeBg = Color(0xFFF3F4F6)
val NoticeText = Color(0xFF4B5563)

// Restrained Telemetry Chart Series (high-contrast editorial inks, no neon)
val ChartAxisX = Color(0xFF111827)      // Charcoal
val ChartAxisY = Color(0xFF14532D)      // Deep Forest Green
val ChartAxisZ = Color(0xFF6B7280)      // Cool Slate
