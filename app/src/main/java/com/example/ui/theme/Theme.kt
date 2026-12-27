package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = SkyContainer,
    onPrimaryContainer = NavyPrimary,
    secondary = BlueAccent,
    onSecondary = PureWhite,
    secondaryContainer = SkyContainerStrong,
    onSecondaryContainer = NavyPrimaryDark,
    tertiary = SkyLight,
    onTertiary = NavyPrimaryDark,
    background = SoftWhiteBg,
    onBackground = SlateText,
    surface = PureWhite,
    onSurface = SlateText,
    surfaceVariant = SkyContainer,
    onSurfaceVariant = SlateMuted,
    outline = CardBorder,
    outlineVariant = Color(0xFFE7EFF7),
    error = StatusAbsent,
    onError = PureWhite,
    errorContainer = StatusAbsentContainer,
    onErrorContainer = StatusAbsent
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyLight,
    onPrimary = NavyPrimaryDark,
    primaryContainer = NavySurfaceVariant,
    onPrimaryContainer = PureWhite,
    secondary = BlueAccent,
    onSecondary = PureWhite,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = SkyContainerStrong,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkCardBorder,
    outlineVariant = Color(0xFF1A3558),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private fun Color(value: Long) = androidx.compose.ui.graphics.Color(value)

val PaiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PaiAttendTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PaiTypography,
        shapes = PaiShapes,
        content = content
    )
}
