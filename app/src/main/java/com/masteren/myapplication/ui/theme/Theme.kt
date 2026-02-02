
package com.masteren.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimary,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = TextColor,
    onSurface = TextColor,
    error = Color.Red,
    outline = BorderColor
)

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    // For this project, we force a dark theme consistent with the tech feel.
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Assuming a Typography.kt file exists
        content = content
    )
}
