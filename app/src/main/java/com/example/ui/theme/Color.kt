package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core architectural palette
val NavyDeep = Color(0xFF0E1B30)
val NavySurface = Color(0xFF15243E)
val NavySurfaceElevated = Color(0xFF1E3254)
val NavyBorder = Color(0xFF2B436B)

val EmeraldCash = Color(0xFF10B981)
val EmeraldCashBright = Color(0xFF34D399)
val EmeraldDark = Color(0xFF065F46)

val GoldAccent = Color(0xFFF59E0B)
val GoldBright = Color(0xFFFBBF24)
val GoldSoft = Color(0xFFFEF3C7)

val CobaltAccent = Color(0xFF3B82F6)
val CobaltBright = Color(0xFF60A5FA)

val GemCyan = Color(0xFF22D3EE)
val GemCyanDark = Color(0xFF0891B2)

val CoralDanger = Color(0xFFF43F5E)
val OffWhite = Color(0xFFF8FAFC)
val SlateMuted = Color(0xFF94A3B8)
val SlateDim = Color(0xFF64748B)

// Rarity colors
val RarityCommon = Color(0xFF94A3B8)
val RarityRare = Color(0xFF38BDF8)
val RarityEpic = Color(0xFFA855F7)
val RarityLegendary = Color(0xFFF59E0B)

// Skyline theme palette holder for live Canvas rendering
data class SkylinePalette(
    val id: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val sunColor: Color,
    val cloudColor: Color,
    val cloudShadow: Color,
    val islandEdgeLight: Color,
    val islandEdgeDark: Color,
    val waterTop: Color,
    val waterSide: Color,
    val roadColor: Color,
    val roadMark: Color,
    val sidewalkColor: Color,
    val windowGlowAlpha: Float,
    val windowLitColor: Color,
    val ambientDarken: Float,
    val treeTopLight: Color,
    val treeTopDark: Color,
    val isNight: Boolean
)

val SunlitDayPalette = SkylinePalette(
    id = "sunlit_day",
    skyTop = Color(0xFF6EC6F0),
    skyMid = Color(0xFFBFE7FA),
    skyBottom = Color(0xFFFAF3E0),
    sunColor = Color(0xFFFFF3C4),
    cloudColor = Color(0xFFFFFFFF),
    cloudShadow = Color(0x220E2340),
    islandEdgeLight = Color(0xFFD2B48C),
    islandEdgeDark = Color(0xFF9C7E59),
    waterTop = Color(0xFF38BDF8),
    waterSide = Color(0xFF0284C7),
    roadColor = Color(0xFF475569),
    roadMark = Color(0xFFF8FAFC),
    sidewalkColor = Color(0xFFCBD5E1),
    windowGlowAlpha = 0.25f,
    windowLitColor = Color(0xFFE0F2FE),
    ambientDarken = 0f,
    treeTopLight = Color(0xFF4ADE80),
    treeTopDark = Color(0xFF16A34A),
    isNight = false
)

val GoldenSunsetPalette = SkylinePalette(
    id = "golden_sunset",
    skyTop = Color(0xFF3B3678),
    skyMid = Color(0xFFC06C84),
    skyBottom = Color(0xFFF8B195),
    sunColor = Color(0xFFFFD166),
    cloudColor = Color(0xFFFFE5D9),
    cloudShadow = Color(0x2C2D1E3E),
    islandEdgeLight = Color(0xFFC99778),
    islandEdgeDark = Color(0xFF8C5E4A),
    waterTop = Color(0xFF5FA8D3),
    waterSide = Color(0xFF2B597C),
    roadColor = Color(0xFF3C3F52),
    roadMark = Color(0xFFFDE68A),
    sidewalkColor = Color(0xFFB8A9A1),
    windowGlowAlpha = 0.85f,
    windowLitColor = Color(0xFFFDE047),
    ambientDarken = 0.14f,
    treeTopLight = Color(0xFF84CC16),
    treeTopDark = Color(0xFF3F6212),
    isNight = false
)

val EmeraldGardenPalette = SkylinePalette(
    id = "emerald_garden",
    skyTop = Color(0xFF2DD4BF),
    skyMid = Color(0xFF99F6E4),
    skyBottom = Color(0xFFECFDF5),
    sunColor = Color(0xFFFEF9C3),
    cloudColor = Color(0xFFF0FDFA),
    cloudShadow = Color(0x1E064E3B),
    islandEdgeLight = Color(0xFFB0C4B1),
    islandEdgeDark = Color(0xFF6B8E78),
    waterTop = Color(0xFF14B8A6),
    waterSide = Color(0xFF0F766E),
    roadColor = Color(0xFF475C5B),
    roadMark = Color(0xFFCCFBF1),
    sidewalkColor = Color(0xFFBCE3D7),
    windowGlowAlpha = 0.35f,
    windowLitColor = Color(0xFFD1FAE5),
    ambientDarken = 0.02f,
    treeTopLight = Color(0xFF34D399),
    treeTopDark = Color(0xFF047857),
    isNight = false
)

val CyberNightPalette = SkylinePalette(
    id = "cyber_night",
    skyTop = Color(0xFF070C1A),
    skyMid = Color(0xFF0F1C3F),
    skyBottom = Color(0xFF1F2A56),
    sunColor = Color(0xFFE0E7FF),
    cloudColor = Color(0xFF243359),
    cloudShadow = Color(0x38000000),
    islandEdgeLight = Color(0xFF334155),
    islandEdgeDark = Color(0xFF1E293B),
    waterTop = Color(0xFF0EA5E9),
    waterSide = Color(0xFF0C4A6E),
    roadColor = Color(0xFF1E293B),
    roadMark = Color(0xFF38BDF8),
    sidewalkColor = Color(0xFF334155),
    windowGlowAlpha = 1.0f,
    windowLitColor = Color(0xFFFDE047),
    ambientDarken = 0.30f,
    treeTopLight = Color(0xFF10B981),
    treeTopDark = Color(0xFF065F46),
    isNight = true
)

val ImperialGoldPalette = SkylinePalette(
    id = "imperial_gold",
    skyTop = Color(0xFF451A03),
    skyMid = Color(0xFF92400E),
    skyBottom = Color(0xFFFDE68A),
    sunColor = Color(0xFFFEF08A),
    cloudColor = Color(0xFFFFFBEB),
    cloudShadow = Color(0x28451A03),
    islandEdgeLight = Color(0xFFD97706),
    islandEdgeDark = Color(0xFF78350F),
    waterTop = Color(0xFFF59E0B),
    waterSide = Color(0xFFB45309),
    roadColor = Color(0xFF44403C),
    roadMark = Color(0xFFFDE047),
    sidewalkColor = Color(0xFFD6D3D1),
    windowGlowAlpha = 0.90f,
    windowLitColor = Color(0xFFFEF08A),
    ambientDarken = 0.08f,
    treeTopLight = Color(0xFFA3E635),
    treeTopDark = Color(0xFF4D7C0F),
    isNight = false
)

fun paletteForTheme(themeId: String): SkylinePalette = when (themeId) {
    "golden_sunset" -> GoldenSunsetPalette
    "emerald_garden" -> EmeraldGardenPalette
    "cyber_night" -> CyberNightPalette
    "imperial_gold" -> ImperialGoldPalette
    else -> SunlitDayPalette
}
