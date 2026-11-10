package com.excuselab.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.excuselab.app.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF245EA8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E7FF),
    onPrimaryContainer = Color(0xFF17365F),
    secondary = Color(0xFF426755),
    background = Color(0xFFF8F9FC),
    surface = Color(0xFFF8F9FC),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C8FF),
    onPrimary = Color(0xFF11315D),
    primaryContainer = Color(0xFF284978),
    onPrimaryContainer = Color(0xFFD9E7FF),
    secondary = Color(0xFFACD0BB),
)

object ExcuseLabTheme {
    @Composable
    fun accent(index: Int): AccentColors {
        val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val colors = if (dark) DarkAccents else LightAccents
        return colors[Math.floorMod(index, colors.size)]
    }
}

@Composable
fun ExcuseLabTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (themeMode.isDark(isSystemInDarkTheme())) DarkColors else LightColors,
        typography = ExcuseLabTypography,
        content = content,
    )
}

fun ThemeMode.isDark(systemDark: Boolean): Boolean = when (this) {
    ThemeMode.SYSTEM -> systemDark
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}
