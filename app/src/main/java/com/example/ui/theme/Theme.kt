package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AlDalilLightColorScheme = lightColorScheme(
    primary = SovereignNavy,
    onPrimary = Color.White,
    primaryContainer = NavyContainerLight,
    onPrimaryContainer = MidnightNavy,
    secondary = DeepGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = Color(0xFF4F3B12),
    tertiary = SovereignEmeraldLight,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = InkPrimaryLight,
    surface = IvorySurface,
    onSurface = InkPrimaryLight,
    surfaceVariant = IvorySurfaceHigh,
    onSurfaceVariant = InkSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = IvorySurfaceLow,
    surfaceContainer = IvorySurface,
    surfaceContainerHigh = IvorySurfaceHigh,
    surfaceContainerHighest = Color(0xFFE0D9C8),
    outline = IvoryOutline,
    outlineVariant = IvoryOutlineVariant,
    error = DignifiedCrimsonLight,
    onError = Color.White
)

private val AlDalilDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = MidnightNavy,
    primaryContainer = NavyContainerDark,
    onPrimaryContainer = ChampagneGold,
    secondary = RoyalGold,
    onSecondary = MidnightNavy,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = ChampagneGold,
    tertiary = SovereignEmeraldDark,
    onTertiary = MidnightNavy,
    background = ObsidianBackground,
    onBackground = InkPrimaryDark,
    surface = ObsidianSurface,
    onSurface = InkPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = InkSecondaryDark,
    surfaceContainerLowest = MidnightNavy,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = Color(0xFF273B60),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = DignifiedCrimsonDark,
    onError = Color(0xFF3E0A0D)
)

private val AlDalilShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AlDalilTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AlDalilDarkColorScheme else AlDalilLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AlDalilTypography,
            shapes = AlDalilShapes,
            content = content
        )
    }
}
