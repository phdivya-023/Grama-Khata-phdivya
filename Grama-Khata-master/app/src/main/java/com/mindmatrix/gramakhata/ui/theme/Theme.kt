package com.mindmatrix.gramakhata.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF244B57),
    onPrimary = Color.White,
    secondary = Color(0xFFD89A24),
    onSecondary = Color(0xFF2A1C00),
    tertiary = Color(0xFF3E7D58),
    background = Color(0xFFF7F4EA),
    surface = Color(0xFFFFFCF4),
    surfaceVariant = Color(0xFFE7EFE6),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF91D2E2),
    secondary = Color(0xFFFFC66E),
    tertiary = Color(0xFF95D7AC),
    background = Color(0xFF111816),
    surface = Color(0xFF18201D),
    surfaceVariant = Color(0xFF26352F)
)

@Composable
fun GramaKhataTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
