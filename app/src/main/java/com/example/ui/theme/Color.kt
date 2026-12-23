package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val CinemaBlack = Color(0xFF050505)
val CinemaObsidian = Color(0xFF0A0A0D)
val CinemaSurface = Color(0xFF0E0E12)
val CinemaCard = Color(0xFF15151B)
val CinemaElevated = Color(0xFF1D1D25)
val CinemaBorder = Color(0x18FFFFFF)

val NegmRed = Color(0xFFE50914)
val NegmVermilion = Color(0xFFFF3114)
val NegmRedDark = Color(0xFF9D1018)
val NegmGold = Color(0xFFFFC400)
val NegmGoldSoft = Color(0x33FFC400)

val CinemaTextPrimary = Color(0xFFFFFFFF)
val CinemaTextSecondary = Color(0xFFCCCCD6)
val CinemaTextMuted = Color(0xFF8E8E9E)
val SuccessGreen = Color(0xFF22C55E)
val WarningAmber = Color(0xFFF59E0B)

enum class AppThemeAccent(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val primary: Color,
    val vermilion: Color,
    val dark: Color,
    val secondary: Color,
    val secondarySoft: Color,
    val onPrimary: Color = Color.White,
    val onSecondary: Color = CinemaBlack
) {
    RUBY(
        id = "ruby",
        labelAr = "أحمر ياقوتي",
        labelEn = "Ruby Red",
        primary = Color(0xFFE50914),
        vermilion = Color(0xFFFF3114),
        dark = Color(0xFF9D1018),
        secondary = Color(0xFFFFC400),
        secondarySoft = Color(0x33FFC400),
        onPrimary = Color.White,
        onSecondary = CinemaBlack
    ),
    GOLD(
        id = "gold",
        labelAr = "ذهبي منتصف الليل",
        labelEn = "Midnight Gold",
        primary = Color(0xFFF5B700),
        vermilion = Color(0xFFFFD54F),
        dark = Color(0xFF8F6800),
        secondary = Color(0xFFFFE082),
        secondarySoft = Color(0x33FFE082),
        onPrimary = CinemaBlack,
        onSecondary = CinemaBlack
    ),
    EMERALD(
        id = "emerald",
        labelAr = "أخضر زمردي سينمائي",
        labelEn = "Emerald Cinema",
        primary = Color(0xFF00C875),
        vermilion = Color(0xFF2EE59D),
        dark = Color(0xFF006B3E),
        secondary = Color(0xFF69F0AE),
        secondarySoft = Color(0x3369F0AE),
        onPrimary = CinemaBlack,
        onSecondary = CinemaBlack
    );

    companion object {
        fun fromId(id: String?): AppThemeAccent =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: RUBY
    }
}
