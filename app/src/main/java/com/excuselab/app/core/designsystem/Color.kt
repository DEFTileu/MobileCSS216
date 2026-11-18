package com.excuselab.app.core.designsystem

import androidx.compose.ui.graphics.Color

/** A pair of colors used to tint a situation card: a soft container and readable content on it. */
data class AccentColors(val container: Color, val content: Color)

internal val LightAccents = listOf(
    AccentColors(Color(0xFFFFDAD1), Color(0xFF7A1E0A)),
    AccentColors(Color(0xFFFFEDB8), Color(0xFF5C4300)),
    AccentColors(Color(0xFFE6DEFF), Color(0xFF2E1A8A)),
    AccentColors(Color(0xFFD3F5E4), Color(0xFF0B5536)),
    AccentColors(Color(0xFFD6EBFF), Color(0xFF0B3E6B)),
    AccentColors(Color(0xFFFFD9EC), Color(0xFF7A1048)),
)

internal val DarkAccents = listOf(
    AccentColors(Color(0xFF5A2316), Color(0xFFFFC2B2)),
    AccentColors(Color(0xFF4D3B07), Color(0xFFFFE08A)),
    AccentColors(Color(0xFF33276B), Color(0xFFD5C9FF)),
    AccentColors(Color(0xFF13432D), Color(0xFFA6EBC6)),
    AccentColors(Color(0xFF15365A), Color(0xFFB4D8FF)),
    AccentColors(Color(0xFF55193A), Color(0xFFFFB6DA)),
)
