package com.swordslayer.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkPalette = darkColorScheme(
    primary = Color(0xFFF59E0B),
    onPrimary = Color(0xFF140D02),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF04141E),
    background = Color(0xFF0B0D12),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131722),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1B2130),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = Color(0xFFEF4444),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun SwordSlayerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkPalette,
        content = content
    )
}
