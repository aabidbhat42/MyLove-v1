package com.example.myloveapp.cycle

import androidx.compose.ui.graphics.Color

data class CycleColors(
    val background: Color,
    val card: Color,
    val cardAlt: Color,
    val ink: Color,
    val muted: Color,
    val rose: Color,
    val blush: Color,
    val coral: Color,
    val plum: Color,
    val sage: Color,
    val lavender: Color,
    val ivory: Color,
    val onRose: Color
)

object CyclePalette {
    fun of(dark: Boolean): CycleColors {
        return if (dark) {
            CycleColors(
                background = Color(0xFF241C1F),
                card = Color(0xFF3A2A30),
                cardAlt = Color(0xFF46343A),
                ink = Color(0xFFF8F1EC),
                muted = Color(0xFFD9C7C4),
                rose = Color(0xFFE7B4BC),
                blush = Color(0xFF5A3A42),
                coral = Color(0xFFD98978),
                plum = Color(0xFFF0D5D8),
                sage = Color(0xFFB7CDB8),
                lavender = Color(0xFFD5CEE8),
                ivory = Color(0xFF2E2428),
                onRose = Color(0xFF2A1A1E)
            )
        } else {
            CycleColors(
                background = Color(0xFFFBF6F2),
                card = Color(0xFFFFFCF9),
                cardAlt = Color(0xFFF8E7E4),
                ink = Color(0xFF3E242C),
                muted = Color(0xFF6E5360),
                rose = Color(0xFFA65D6A),
                blush = Color(0xFFF6E4E6),
                coral = Color(0xFFE7A898),
                plum = Color(0xFF5C2E3A),
                sage = Color(0xFF5E7A68),
                lavender = Color(0xFFE4DDF2),
                ivory = Color(0xFFFFF9F4),
                onRose = Color(0xFFFFF8F6)
            )
        }
    }
}
