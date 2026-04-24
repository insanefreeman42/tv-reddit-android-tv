package com.tvreddit.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object TvRedditColors {
    val Background = Color(0xFF0B1018)
    val Rail = Color(0xFF111827)
    val Panel = Color(0xFF172033)
    val PanelSoft = Color(0xFF202A3D)
    val Accent = Color(0xFFFF4500)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextMuted = Color(0xFFB6C2D1)
}

@Composable
fun TvRedditTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = TvRedditColors.Accent,
            background = TvRedditColors.Background,
            surface = TvRedditColors.Panel,
            onPrimary = Color.White,
            onBackground = TvRedditColors.TextPrimary,
            onSurface = TvRedditColors.TextPrimary,
        ),
        content = content,
    )
}

