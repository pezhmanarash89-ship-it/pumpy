package com.example.ui.theme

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

private val IndustrialDarkScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = BrandCardHighlight,
    onPrimaryContainer = ElectricBlueBright,
    secondary = HydroCyan,
    onSecondary = BrandMidnight,
    secondaryContainer = BrandPetroleum,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = IndustrialYellow,
    onTertiary = BrandMidnight,
    tertiaryContainer = SafetyBannerBg,
    onTertiaryContainer = IndustrialYellow,
    background = BrandNavyBg,
    onBackground = DarkTextPrimary,
    surface = BrandCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = BrandPetroleum,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DangerCrimson,
    errorContainer = DangerContainer,
    surfaceContainerLowest = BrandMidnight,
    surfaceContainerLow = BrandNavyBg,
    surfaceContainer = BrandPetroleum,
    surfaceContainerHigh = BrandCardSurface,
)

private val IndustrialLightScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnBg,
    secondary = Color(0xFF087E8B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFF2F6),
    onSecondaryContainer = LightOnBg,
    tertiary = Color(0xFFD99000),
    onTertiary = Color.White,
    tertiaryContainer = SafetyBannerBgLight,
    onTertiaryContainer = SafetyBannerTextLight,
    background = LightMistBg,
    onBackground = LightOnBg,
    surface = LightSurface,
    onSurface = LightOnBg,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = Color(0xFF7B98B6),
    outlineVariant = LightOutlineVariant,
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightMistBg,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceVariant,
)

val PumpShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PumpYarTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) IndustrialDarkScheme else IndustrialLightScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PumpTypography,
            shapes = PumpShapes,
            content = content,
        )
    }
}
