package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val ColorElevatedHighest = androidx.compose.ui.graphics.Color(0xFF2D2933)

private val HisabatiColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianDeep,
    primaryContainer = GoldContainer,
    onPrimaryContainer = BrightGold,
    secondary = BrightGold,
    onSecondary = ObsidianDeep,
    secondaryContainer = CharcoalElevated,
    onSecondaryContainer = WarmIvory,
    tertiary = EmeraldAccent,
    onTertiary = ObsidianDeep,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldAccent,
    background = ObsidianBlack,
    onBackground = WarmIvory,
    surface = CharcoalSurface,
    onSurface = WarmIvory,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = MutedSand,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = CharcoalElevated,
    surfaceContainerHighest = ColorElevatedHighest,
    outline = GoldOutline,
    outlineVariant = GoldOutlineSubtle,
    error = CrimsonAccent,
    onError = ObsidianDeep,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAccent,
)

val GoldGradientBrush = Brush.linearGradient(
    colors = listOf(BrightGold, ChampagneGold, WarmGoldDark)
)

val GoldHorizontalBrush = Brush.horizontalGradient(
    colors = listOf(WarmGoldDark, ChampagneGold, BrightGold)
)

@Composable
fun HisabatiTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = HisabatiColorScheme,
            typography = HisabatiTypography,
            shapes = HisabatiShapes,
            content = content,
        )
    }
}
