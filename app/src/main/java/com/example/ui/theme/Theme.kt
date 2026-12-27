package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldAccent,
    onSecondary = PureWhite,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = EmeraldDark,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = EmeraldContainer,
    onSurfaceVariant = InkMuted,
    outline = CardSandBorder,
    outlineVariant = Color(0xFFF0EAE0)
)

private fun Color(value: Long) = androidx.compose.ui.graphics.Color(value)

val Juz30Shapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Juz30Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Juz30Typography,
        shapes = Juz30Shapes,
        content = content
    )
}
