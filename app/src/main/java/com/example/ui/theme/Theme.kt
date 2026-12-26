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

private val TaimShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun buildLightColors(palette: String) = when (palette) {
    "emerald" -> lightColorScheme(
        primary = DeepEmerald,
        onPrimary = Color.White,
        primaryContainer = SoftEmeraldTint,
        onPrimaryContainer = DeepNavy,
        secondary = CalmGold,
        onSecondary = DeepNavy,
        secondaryContainer = SoftGoldContainer,
        onSecondaryContainer = DeepNavy,
        tertiary = RoyalBlue,
        background = IvoryWhite,
        onBackground = TextDarkPrimary,
        surface = IvoryWhite,
        onSurface = TextDarkPrimary,
        surfaceVariant = WarmParchment,
        onSurfaceVariant = TextDarkSecondary,
        surfaceContainerLowest = SoftIvoryCard,
        surfaceContainerLow = Color(0xFFF6F2E9),
        surfaceContainer = WarmParchment,
        surfaceContainerHigh = Color(0xFFECE5D6),
        outline = SoftBorderLight,
        error = ErrorCrimson
    )
    "gold" -> lightColorScheme(
        primary = Color(0xFF8C6B20),
        onPrimary = Color.White,
        primaryContainer = SoftGoldContainer,
        onPrimaryContainer = DeepNavy,
        secondary = EmeraldCyan,
        onSecondary = Color.White,
        secondaryContainer = SoftEmeraldTint,
        onSecondaryContainer = DeepNavy,
        tertiary = DeepNavy,
        background = IvoryWhite,
        onBackground = TextDarkPrimary,
        surface = IvoryWhite,
        onSurface = TextDarkPrimary,
        surfaceVariant = WarmParchment,
        onSurfaceVariant = TextDarkSecondary,
        surfaceContainerLowest = SoftIvoryCard,
        surfaceContainerLow = Color(0xFFF6F2E9),
        surfaceContainer = WarmParchment,
        surfaceContainerHigh = Color(0xFFECE5D6),
        outline = SoftBorderLight,
        error = ErrorCrimson
    )
    else -> lightColorScheme(
        primary = DeepNavy,
        onPrimary = IvoryWhite,
        primaryContainer = Color(0xFFDCE7F5),
        onPrimaryContainer = DeepNavy,
        secondary = EmeraldCyan,
        onSecondary = Color.White,
        secondaryContainer = SoftEmeraldTint,
        onSecondaryContainer = DeepNavy,
        tertiary = CalmGold,
        onTertiary = DeepNavy,
        tertiaryContainer = SoftGoldContainer,
        onTertiaryContainer = DeepNavy,
        background = IvoryWhite,
        onBackground = TextDarkPrimary,
        surface = IvoryWhite,
        onSurface = TextDarkPrimary,
        surfaceVariant = WarmParchment,
        onSurfaceVariant = TextDarkSecondary,
        surfaceContainerLowest = SoftIvoryCard,
        surfaceContainerLow = Color(0xFFF7F3EA),
        surfaceContainer = WarmParchment,
        surfaceContainerHigh = Color(0xFFECE5D6),
        outline = SoftBorderLight,
        error = ErrorCrimson
    )
}

private fun buildDarkColors(palette: String) = when (palette) {
    "emerald" -> darkColorScheme(
        primary = BrightEmerald,
        onPrimary = MidnightNavy,
        primaryContainer = Color(0xFF0E4442),
        onPrimaryContainer = Color(0xFFC5F2EC),
        secondary = RadiantGold,
        onSecondary = MidnightNavy,
        secondaryContainer = DarkGoldContainer,
        onSecondaryContainer = SoftGoldContainer,
        tertiary = Color(0xFF6FB1F0),
        background = Color(0xFF05181C),
        onBackground = TextLightPrimary,
        surface = Color(0xFF082226),
        onSurface = TextLightPrimary,
        surfaceVariant = Color(0xFF103036),
        onSurfaceVariant = TextLightSecondary,
        surfaceContainerLowest = Color(0xFF061B1F),
        surfaceContainerLow = Color(0xFF0A272C),
        surfaceContainer = Color(0xFF0F3138),
        surfaceContainerHigh = Color(0xFF153D45),
        outline = Color(0xFF234D54),
        error = Color(0xFFFF8989)
    )
    "gold" -> darkColorScheme(
        primary = RadiantGold,
        onPrimary = MidnightNavy,
        primaryContainer = DarkGoldContainer,
        onPrimaryContainer = SoftGoldContainer,
        secondary = BrightEmerald,
        onSecondary = MidnightNavy,
        secondaryContainer = Color(0xFF0F3D3C),
        onSecondaryContainer = Color(0xFFC5F2EC),
        tertiary = RoyalBlue,
        background = MidnightNavy,
        onBackground = TextLightPrimary,
        surface = NavySurface,
        onSurface = TextLightPrimary,
        surfaceVariant = NavyCard,
        onSurfaceVariant = TextLightSecondary,
        surfaceContainerLowest = MidnightNavy,
        surfaceContainerLow = Color(0xFF0C2645),
        surfaceContainer = NavySurface,
        surfaceContainerHigh = NavyCard,
        outline = Color(0xFF2B476B),
        error = Color(0xFFFF8989)
    )
    else -> darkColorScheme(
        primary = BrightEmerald,
        onPrimary = MidnightNavy,
        primaryContainer = Color(0xFF123F5C),
        onPrimaryContainer = Color(0xFFD5F2EE),
        secondary = RadiantGold,
        onSecondary = MidnightNavy,
        secondaryContainer = DarkGoldContainer,
        onSecondaryContainer = SoftGoldContainer,
        tertiary = Color(0xFF6FB1F0),
        background = MidnightNavy,
        onBackground = TextLightPrimary,
        surface = NavySurface,
        onSurface = TextLightPrimary,
        surfaceVariant = NavyCard,
        onSurfaceVariant = TextLightSecondary,
        surfaceContainerLowest = MidnightNavy,
        surfaceContainerLow = Color(0xFF0C2645),
        surfaceContainer = NavySurface,
        surfaceContainerHigh = NavyCard,
        outline = Color(0xFF224269),
        error = Color(0xFFFF8989)
    )
}

@Composable
fun TaimQuranTheme(
    themeMode: String = "system",
    accentPalette: String = "royal",
    fontScale: Float = 1.0f,
    isArabic: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val colors = if (isDark) buildDarkColors(accentPalette) else buildLightColors(accentPalette)
    val layoutDir = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        MaterialTheme(
            colorScheme = colors,
            typography = buildTaimTypography(fontScale),
            shapes = TaimShapes,
            content = content
        )
    }
}
