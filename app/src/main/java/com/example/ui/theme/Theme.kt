package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MetropolisColorScheme = darkColorScheme(
    primary = EmeraldCash,
    onPrimary = NavyDeep,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldCashBright,
    secondary = GoldAccent,
    onSecondary = NavyDeep,
    secondaryContainer = NavySurfaceElevated,
    onSecondaryContainer = GoldBright,
    tertiary = GemCyan,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = OffWhite,
    surface = NavySurface,
    onSurface = OffWhite,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = SlateMuted,
    outline = NavyBorder,
    error = CoralDanger,
    onError = OffWhite
)

private val MetropolisShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MetropolisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MetropolisColorScheme,
        typography = Typography,
        shapes = MetropolisShapes,
        content = content
    )
}
