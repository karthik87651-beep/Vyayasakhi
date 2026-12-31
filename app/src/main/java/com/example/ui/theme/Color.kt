package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light palette — warm off-white, deep ink, calm deep emerald, soft terracotta
val WarmCanvas = Color(0xFFFAF8F5)
val PureWhite = Color(0xFFFFFFFF)
val SoftStone = Color(0xFFF2EFE9)
val DeepInk = Color(0xFF1F2430)
val MutedSlate = Color(0xFF6B7280)
val HairlineLight = Color(0xFFEAE5DC)
val DeepEmerald = Color(0xFF1F6F5C)
val EmeraldTint = Color(0xFFE4F2EE)
val EmeraldHover = Color(0xFF185A4A)
val IncomeGreen = Color(0xFF1D7A56)
val IncomeBgLight = Color(0xFFE5F4EC)
val Terracotta = Color(0xFFC8553D)
val TerracottaBgLight = Color(0xFFFAEBE7)
val WarmAmber = Color(0xFFC98A2E)
val AmberBgLight = Color(0xFFFDF3E1)

// Dark palette — deep charcoal surfaces with the same calm emerald identity
val CharcoalCanvas = Color(0xFF141619)
val CharcoalCard = Color(0xFF1D2025)
val CharcoalElevated = Color(0xFF262A31)
val WarmIvory = Color(0xFFF3F1ED)
val MutedAsh = Color(0xFF9BA1AD)
val HairlineDark = Color(0xFF2C313A)
val LuminousEmerald = Color(0xFF39A388)
val EmeraldDarkTint = Color(0xFF19352E)
val IncomeGreenDark = Color(0xFF4CC38A)
val IncomeBgDark = Color(0xFF173127)
val TerracottaDark = Color(0xFFE07A62)
val TerracottaBgDark = Color(0xFF36221D)
val WarmAmberDark = Color(0xFFE6B055)
val AmberBgDark = Color(0xFF332917)

@Immutable
data class VyayaColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val cardBorder: Color,
    val subtleSurface: Color,
    val mutedText: Color,
    val accentSoft: Color,
    val accent: Color
)

val LightVyayaColors = VyayaColors(
    income = IncomeGreen,
    incomeContainer = IncomeBgLight,
    expense = Terracotta,
    expenseContainer = TerracottaBgLight,
    warning = WarmAmber,
    warningContainer = AmberBgLight,
    cardBorder = HairlineLight,
    subtleSurface = SoftStone,
    mutedText = MutedSlate,
    accentSoft = EmeraldTint,
    accent = DeepEmerald
)

val DarkVyayaColors = VyayaColors(
    income = IncomeGreenDark,
    incomeContainer = IncomeBgDark,
    expense = TerracottaDark,
    expenseContainer = TerracottaBgDark,
    warning = WarmAmberDark,
    warningContainer = AmberBgDark,
    cardBorder = HairlineDark,
    subtleSurface = CharcoalElevated,
    mutedText = MutedAsh,
    accentSoft = EmeraldDarkTint,
    accent = LuminousEmerald
)

// Curated soft pastel & modern category colors (24 harmonious hex values for light & dark modes)
val CategoryColorPalette = listOf(
    // Warm reds, corals & oranges
    "#D97757", // Terracotta Peach
    "#C8553D", // Deep Terracotta
    "#E06C75", // Soft Coral
    "#D46A84", // Dusty Rose
    "#E08E45", // Apricot
    "#D4A359", // Honey Gold
    // Yellows & earthy greens
    "#C9963B", // Warm Ochre
    "#8FA34D", // Olive Moss
    "#68A36E", // Meadow Green
    "#4EA68B", // Sage Mint
    "#1F6F5C", // Deep Emerald
    "#2F8F83", // Jade Pine
    // Teals & blues
    "#3F9AAE", // Coastal Teal
    "#4FA3C7", // Cerulean Mist
    "#5B8FB9", // Soft Sky
    "#4B73B8", // Denim Blue
    "#6B7FD7", // Periwinkle
    "#7B68BE", // Iris
    // Purples, berries & neutrals
    "#9E75B8", // Soft Plum
    "#B883C4", // Lavender Mist
    "#C46D9E", // Berry Mauve
    "#8D7B68", // Warm Taupe
    "#6E7C85", // Pebble Slate
    "#8492A6"  // Cool Slate
)

fun parseHexColor(hex: String, fallback: Color = DeepEmerald): Color {
    return try {
        val cleaned = hex.removePrefix("#")
        val value = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
