package com.azyzyy.noteme.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = PrimaryDark,
    background = BackgroundColor,
    surface = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = DividerColor,
    error = ErrorColor,
    onError = Color.White,
)

@Composable
fun NoteMeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
