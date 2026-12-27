package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Academic Brand Palette — Royal Navy & Marigold Gold
val NavyPrimary = Color(0xFF1E3A5F)
val NavyDark = Color(0xFF132640)
val NavyLight = Color(0xFF315687)
val NavyContainer = Color(0xFFDDE7F5)
val OnNavyContainer = Color(0xFF0E223D)

val AmberSecondary = Color(0xFFD97706)
val AmberBright = Color(0xFFF59E0B)
val AmberContainer = Color(0xFFFEF3C7)
val OnAmberContainer = Color(0xFF78350F)

val TealTertiary = Color(0xFF0D9488)
val TealContainer = Color(0xFFCCFBF1)
val OnTealContainer = Color(0xFF115E59)

// Light Surfaces (Warm Ivory Academic Canvas)
val LightBackground = Color(0xFFF7F9FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEEF2F7)
val LightSurfaceContainerLow = Color(0xFFF2F5FA)
val LightSurfaceContainerHigh = Color(0xFFE6ECF4)
val LightOutline = Color(0xFFCBD5E1)
val LightOutlineVariant = Color(0xFFE2E8F0)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

// Dark Surfaces (Slate Night Campus)
val DarkBackground = Color(0xFF0B1220)
val DarkSurface = Color(0xFF131C2E)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkSurfaceContainerLow = Color(0xFF162033)
val DarkSurfaceContainerHigh = Color(0xFF243248)
val DarkOutline = Color(0xFF475569)
val DarkOutlineVariant = Color(0xFF2D3B52)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)

// Dark Theme Brand Variants
val DarkNavyPrimary = Color(0xFF93C5FD)
val DarkOnNavyPrimary = Color(0xFF0F294A)
val DarkNavyContainer = Color(0xFF1E3A5F)
val DarkOnNavyContainer = Color(0xFFDBEAFE)
val DarkAmberSecondary = Color(0xFFFBBF24)
val DarkOnAmberSecondary = Color(0xFF451A03)
val DarkAmberContainer = Color(0xFF78350F)
val DarkOnAmberContainer = Color(0xFFFEF3C7)
val DarkTealTertiary = Color(0xFF5EEAD4)
val DarkOnTealTertiary = Color(0xFF042F2E)
val DarkTealContainer = Color(0xFF115E59)
val DarkOnTealContainer = Color(0xFFCCFBF1)

// Semantic Status Colors
val StatusPresent = Color(0xFF059669)
val StatusPresentBg = Color(0xFFD1FAE5)
val StatusAbsent = Color(0xFFDC2626)
val StatusAbsentBg = Color(0xFFFEE2E2)
val StatusLate = Color(0xFFD97706)
val StatusLateBg = Color(0xFFFEF3C7)
val StatusExcused = Color(0xFF2563EB)
val StatusExcusedBg = Color(0xFFDBEAFE)

// Subject Accent Colors
val SubjectMath = Color(0xFF2563EB)
val SubjectScience = Color(0xFF059669)
val SubjectEnglish = Color(0xFF7C3AED)
val SubjectHindi = Color(0xFFD97706)
val SubjectSocial = Color(0xFF0D9488)
val SubjectComputer = Color(0xFF4F46E5)
val SubjectGeneral = Color(0xFF475569)

fun subjectColor(subject: String): Color {
    val s = subject.lowercase()
    return when {
        s.contains("math") -> SubjectMath
        s.contains("sci") || s.contains("phys") || s.contains("chem") || s.contains("bio") -> SubjectScience
        s.contains("eng") -> SubjectEnglish
        s.contains("hin") || s.contains("sans") -> SubjectHindi
        s.contains("soc") || s.contains("hist") || s.contains("geo") || s.contains("civ") -> SubjectSocial
        s.contains("comp") || s.contains("it") || s.contains("code") -> SubjectComputer
        else -> SubjectGeneral
    }
}
