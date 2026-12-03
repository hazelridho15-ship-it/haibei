package com.example.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Mandated Haibei Mandarin Corporate AI Palette
val PrimaryDark = Color(0xFF1B0B4E)        // Deep Midnight Indigo (Headings & Primary Text)
val PrimaryAccent = Color(0xFF3B38F5)      // Electric Royal Blue (Primary Actions & Active State)
val BrandSkyBlue = Color(0xFF4DA6FF)       // Sky Blue (Brand Gradient Start)
val BrandViolet = Color(0xFF8B46F7)        // Vibrant Violet (Brand Gradient End)
val BackgroundTint = Color(0xFFF5F7FF)     // Soft Cool Tint (Main Canvas)
val CardSurface = Color(0xFFFFFFFF)        // Crisp Pure White (Cards)
val SubtleBorder = Color(0xFFE2E8F0)       // Soft Slate Border
val SecondaryText = Color(0xFF475569)      // Slate Secondary Copy
val MutedText = Color(0xFF64748B)          // Tertiary Helper Copy

// Soft Pastel Corporate Accents
val PastelSky = Color(0xFFE8F4FF)
val PastelSkyInk = Color(0xFF0369A1)
val PastelIndigo = Color(0xFFECEEFF)
val PastelIndigoInk = Color(0xFF312E81)
val PastelViolet = Color(0xFFF3EBFF)
val PastelVioletInk = Color(0xFF6D28D9)
val PastelMint = Color(0xFFE6FAF3)
val PastelMintInk = Color(0xFF0F766E)
val PastelAmber = Color(0xFFFFF6E5)
val PastelAmberInk = Color(0xFFB45309)
val PastelRose = Color(0xFFFFEFF4)
val PastelRoseInk = Color(0xFFBE185D)

// Brand Gradients
val BrandGradientBrush = Brush.linearGradient(
    colors = listOf(BrandSkyBlue, PrimaryAccent, BrandViolet),
    start = Offset(0f, 0f),
    end = Offset(900f, 900f)
)

val BrandHorizontalGradient = Brush.horizontalGradient(
    colors = listOf(BrandSkyBlue, PrimaryAccent, BrandViolet)
)

val SoftPastelHeaderBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFEAF3FF), Color(0xFFEEECFF), Color(0xFFF5ECFF))
)
