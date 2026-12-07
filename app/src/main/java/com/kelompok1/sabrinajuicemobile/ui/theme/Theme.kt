package com.kelompok1.sabrinajuicemobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SabrinaLightColorScheme = lightColorScheme(
    primary = SabrinaColors.ForestGreen,
    onPrimary = SabrinaColors.White,
    secondary = SabrinaColors.LeafGreen,
    onSecondary = SabrinaColors.White,
    tertiary = SabrinaColors.Coral,
    onTertiary = SabrinaColors.ForestGreen,
    background = SabrinaColors.Cream,
    onBackground = SabrinaColors.ForestGreen,
    surface = SabrinaColors.Cream,
    onSurface = SabrinaColors.ForestGreen,
    surfaceVariant = SabrinaColors.PaleMint,
    onSurfaceVariant = SabrinaColors.ForestGreen,
    error = SabrinaColors.Error,
    onError = SabrinaColors.White
)

@Composable
fun SabrinaJuiceMobileTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SabrinaLightColorScheme,
        typography = Typography,
        content = content
    )
}
