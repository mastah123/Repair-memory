package com.repairmemory.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF1F5C73), onPrimary = Color.White,
    primaryContainer = Color(0xFFC3E8F7), onPrimaryContainer = Color(0xFF001F29),
    secondaryContainer = Color(0xFFD2E5EE), onSecondaryContainer = Color(0xFF0C1E26),
    background = Color(0xFFF6F9FB), surface = Color(0xFFF6F9FB),
    surfaceContainer = Color(0xFFEAF0F3), surfaceContainerHigh = Color(0xFFE4EBEF),
    surfaceContainerHighest = Color(0xFFDEE5E9)
)
private val Dark = darkColorScheme(
    primary = Color(0xFF8BCDE6), onPrimary = Color(0xFF003545),
    primaryContainer = Color(0xFF004D63), onPrimaryContainer = Color(0xFFC3E8F7),
    secondaryContainer = Color(0xFF354A53), onSecondaryContainer = Color(0xFFD2E5EE),
    background = Color(0xFF0F1417), surface = Color(0xFF0F1417),
    surfaceContainer = Color(0xFF1B2023), surfaceContainerHigh = Color(0xFF252B2E),
    surfaceContainerHighest = Color(0xFF303639)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
