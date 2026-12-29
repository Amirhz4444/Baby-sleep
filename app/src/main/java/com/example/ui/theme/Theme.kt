package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AvayeNightColorScheme = darkColorScheme(
    primary = LanternGold,
    onPrimary = NightMidnight,
    primaryContainer = LanternGoldSoft,
    onPrimaryContainer = LanternGoldBright,
    secondary = TranquilTeal,
    onSecondary = NightMidnight,
    secondaryContainer = TranquilTealContainer,
    onSecondaryContainer = WarmCream,
    tertiary = WarmRose,
    onTertiary = NightMidnight,
    tertiaryContainer = WarmRoseContainer,
    onTertiaryContainer = WarmCream,
    background = NightNavy,
    onBackground = WarmCream,
    surface = NightSurface,
    onSurface = WarmCream,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = SoftCream,
    outline = NightSurfaceBorder,
    outlineVariant = NightSurfaceHigh,
    surfaceContainerLowest = NightMidnight,
    surfaceContainerLow = NightNavy,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceBorder,
    error = WarmRose,
    onError = NightMidnight,
)

private val AvayeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AvayeLallayiTheme(
    content: @Composable () -> Unit,
) {
    // Enforce Persian Right-to-Left layout direction across the entire app
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AvayeNightColorScheme,
            typography = AppTypography,
            shapes = AvayeShapes,
            content = content,
        )
    }
}
