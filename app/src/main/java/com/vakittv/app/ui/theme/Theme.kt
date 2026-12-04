package com.vakittv.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF0A0E17)
val MidnightSurface = Color(0xFF131B2E)
val ElevatedCard = Color(0xFF1B253B)
val GoldAccent = Color(0xFFD4AF37)
val EmeraldAccent = Color(0xFF10B981)
val SoftWhite = Color(0xFFF1F5F9)
val MutedSlate = Color(0xFF94A3B8)
val DangerRed = Color(0xFFEF4444)

private val VakitColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = Color.Black,
    secondary = EmeraldAccent,
    onSecondary = Color.Black,
    background = ObsidianBg,
    onBackground = SoftWhite,
    surface = MidnightSurface,
    onSurface = SoftWhite,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = MutedSlate,
    error = DangerRed
)

@Composable
fun VakitTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VakitColorScheme,
        content = content
    )
}
