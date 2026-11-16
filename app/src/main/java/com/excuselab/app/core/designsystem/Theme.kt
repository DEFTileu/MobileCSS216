package com.excuselab.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.excuselab.app.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    primaryContainer = CoralSoft,
    onPrimaryContainer = CoralDeep,
    secondary = SunDeep,
    onSecondary = Color.White,
    secondaryContainer = SunSoft,
    onSecondaryContainer = Color(0xFF3D2C00),
    tertiary = Grape,
    onTertiary = Color.White,
    tertiaryContainer = GrapeSoft,
    onTertiaryContainer = Color(0xFF22126B),
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = CreamDim,
    onSurfaceVariant = InkSoft,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCF6EC),
    surfaceContainer = CreamDim,
    surfaceContainerHigh = Color(0xFFF0E8DA),
    surfaceContainerHighest = Color(0xFFEAE1D1),
    outline = Color(0xFF8E8796),
    outlineVariant = Color(0xFFE2D9CB),
    inverseSurface = Ink,
    inverseOnSurface = Cream,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF7A5C),
    onPrimary = Color(0xFF3A0B00),
    primaryContainer = Color(0xFF7A2410),
    onPrimaryContainer = Color(0xFFFFDAD1),
    secondary = Sun,
    onSecondary = Color(0xFF3D2C00),
    secondaryContainer = Color(0xFF5A4200),
    onSecondaryContainer = SunSoft,
    tertiary = Color(0xFFB7A4FF),
    onTertiary = Color(0xFF22126B),
    tertiaryContainer = Color(0xFF3F2BA8),
    onTertiaryContainer = GrapeSoft,
    background = Night,
    onBackground = Mist,
    surface = Night,
    onSurface = Mist,
    surfaceVariant = NightHigh,
    onSurfaceVariant = MistSoft,
    surfaceContainerLowest = Color(0xFF100D15),
    surfaceContainerLow = Color(0xFF1B1722),
    surfaceContainer = NightRaised,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = Color(0xFF393243),
    outline = Color(0xFF8A8294),
    outlineVariant = Color(0xFF3E3747),
    inverseSurface = Mist,
    inverseOnSurface = Night,
)

private val ExcuseLabShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

private val LocalAccents = staticCompositionLocalOf { LightAccents }

/** Design-system extras that Material's color scheme doesn't model. */
object ExcuseLabTheme {
    val accents: List<AccentColors>
        @Composable @ReadOnlyComposable get() = LocalAccents.current

    @Composable
    @ReadOnlyComposable
    fun accent(index: Int): AccentColors = accents[Math.floorMod(index, accents.size)]
}

@Composable
fun ExcuseLabTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(LocalAccents provides if (dark) DarkAccents else LightAccents) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = ExcuseLabTypography,
            shapes = ExcuseLabShapes,
            content = content,
        )
    }
}

/** True when the theme in effect is dark. Useful for system bar styling. */
fun ThemeMode.isDark(systemDark: Boolean): Boolean = when (this) {
    ThemeMode.SYSTEM -> systemDark
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}
