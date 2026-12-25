package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VelvetPinkColorScheme = darkColorScheme(
    primary = SakuraPink,
    onPrimary = Color(0xFF280515),
    primaryContainer = SakuraContainer,
    onPrimaryContainer = OnSakuraContainer,
    secondary = RoseGold,
    onSecondary = Color(0xFF2E1111),
    secondaryContainer = RoseGoldContainer,
    onSecondaryContainer = OnRoseGoldContainer,
    tertiary = SoftLavender,
    onTertiary = Color(0xFF21123B),
    tertiaryContainer = LavenderContainer,
    onTertiaryContainer = Color(0xFFECDCFF),
    background = VelvetBackground,
    onBackground = TextPrimary,
    surface = VelvetSurface,
    onSurface = TextPrimary,
    surfaceVariant = VelvetCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Color(0xFF0A050C),
    surfaceContainerLow = VelvetSurface,
    surfaceContainer = VelvetCard,
    surfaceContainerHigh = VelvetCardHigh,
    surfaceContainerHighest = Color(0xFF35203C),
    outline = VelvetOutline,
    outlineVariant = VelvetOutlineSubtle,
    error = ErrorRose,
    onError = Color(0xFF2F080C),
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFFFFDAD9)
)

val KDramaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KDramaWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VelvetPinkColorScheme,
        typography = KDramaTypography,
        shapes = KDramaShapes,
        content = content
    )
}
