package com.example.mylottogenie.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AppPurple,
    secondary = ButtonRed,
    background = Black, // Set the main background to black
    surface = CardBackground,
    onPrimary = White,
    onSecondary = White,
    onBackground = TextColor,
    onSurface = TextColor
)

@Composable
fun MyLottoGenieTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}