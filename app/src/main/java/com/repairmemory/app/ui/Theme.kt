package com.repairmemory.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val WorkshopBlue = Color(0xFF176B87)
private val WorkshopBlueLight = Color(0xFFB9E5F3)
private val Ink = Color(0xFF17242B)
private val Canvas = Color(0xFFF4F7F8)
private val DarkCanvas = Color(0xFF10171B)

private val Light = lightColorScheme(
    primary = WorkshopBlue, onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EEF6), onPrimaryContainer = Color(0xFF073747),
    secondary = Color(0xFF526A75), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E9ED), onSecondaryContainer = Color(0xFF1C3039),
    tertiary = Color(0xFF8A5B2A), onTertiary = Color.White,
    background = Canvas, onBackground = Ink,
    surface = Color(0xFFFBFCFD), onSurface = Ink,
    surfaceVariant = Color(0xFFE8EEF1), onSurfaceVariant = Color(0xFF52636B),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF8FAFB),
    surfaceContainer = Color(0xFFEDF2F4), surfaceContainerHigh = Color(0xFFE5ECEF),
    outline = Color(0xFF87979F), outlineVariant = Color(0xFFD5DEE2),
    error = Color(0xFFB3261E), errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF410E0B)
)
private val Dark = darkColorScheme(
    primary = WorkshopBlueLight, onPrimary = Color(0xFF003545),
    primaryContainer = Color(0xFF164D61), onPrimaryContainer = Color(0xFFD5EEF6),
    secondary = Color(0xFFB8CAD2), onSecondary = Color(0xFF24343B),
    secondaryContainer = Color(0xFF344A54), onSecondaryContainer = Color(0xFFDCE8ED),
    tertiary = Color(0xFFE5B987), onTertiary = Color(0xFF482A08),
    background = DarkCanvas, onBackground = Color(0xFFE5EDF0),
    surface = Color(0xFF151E23), onSurface = Color(0xFFE5EDF0),
    surfaceVariant = Color(0xFF28363D), onSurfaceVariant = Color(0xFFB5C4CA),
    surfaceContainerLowest = Color(0xFF0C1317), surfaceContainerLow = Color(0xFF192329),
    surfaceContainer = Color(0xFF202C32), surfaceContainerHigh = Color(0xFF2A383F),
    outline = Color(0xFF82949C), outlineVariant = Color(0xFF3B4A51),
    error = Color(0xFFFFB4AB), errorContainer = Color(0xFF633B36), onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(26.dp)
        ),
        content = content
    )
}
