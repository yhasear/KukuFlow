package com.kukuflow.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF0A0B0E)
val ObsidianSurface = Color(0xFF13151B)
val ObsidianCard = Color(0xFF191C24)
val ObsidianBorder = Color(0xFF262A36)

val GoldAccent = Color(0xFFF5B942)
val EmeraldProfit = Color(0xFF22C55E)
val CoralLoss = Color(0xFFEF4444)
val TextPrimary = Color(0xFFF4F6FA)
val TextMuted = Color(0xFF949CAE)

private val KukuDarkScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = Color(0xFF111111),
    secondary = EmeraldProfit,
    onSecondary = Color(0xFF0A0B0E),
    error = CoralLoss,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextMuted,
    outline = ObsidianBorder
)

@Composable
fun KukuFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KukuDarkScheme,
        content = content
    )
}
