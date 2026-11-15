package com.lttbdt.homnayangi.core.theme

import androidx.compose.ui.graphics.Color

val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)
val DarkBorder = Color(0xFF2C2C2C)
val LuxuryGold = Color(0xFFD4AF37)
val LightGold = Color(0xFFF3E5AB)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFA0A0A0)
val VegGreen = Color(0xFF4CAF50)

fun getRarityColor(rarity: String): Color {
    return when (rarity.uppercase()) {
        "THƯỜNG" -> Color(0xFF9E9E9E)
        "HIẾM" -> Color(0xFF26A69A)
        "SỬ THI" -> Color(0xFFAB47BC)
        "HUYỀN THOẠI" -> Color(0xFFEF5350)
        "CỔ VẬT" -> Color(0xFFD4AF37)
        else -> Color(0xFF9E9E9E)
    }
}
