package com.netfa.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.netfa.app.data.NetfaSettings

@Composable
fun NetfaTheme(settings: NetfaSettings, content: @Composable () -> Unit) {
    val accent = Color(settings.accent.argb)
    val scheme = darkColorScheme(
        primary = accent,
        onPrimary = Color.Black,
        secondary = accent,
        background = Color.Black,
        onBackground = Color(0xFFF4F4F7),
        surface = Color(0xFF101014),
        onSurface = Color(0xFFF4F4F7),
        surfaceVariant = Color(0xFF1A1A20),
        onSurfaceVariant = Color(0xFFB9B9C2)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
