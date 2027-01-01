package com.repairmemory.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xFF8BCDE6))
    else lightColorScheme(primary = Color(0xFF1F5C73))
    MaterialTheme(colorScheme = colors, content = content)
}
