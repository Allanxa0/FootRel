package com.footrel.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Lime,
    onPrimary = Ink,
    background = Ink,
    onBackground = Snow,
    surface = InkSurface,
    onSurface = Snow,
    surfaceVariant = InkVariant,
    onSurfaceVariant = Color(0xFFBDBDBD),
    outline = InkOutline,
    error = ErrorDark,
    onError = Ink,
)

private val LightColors = lightColorScheme(
    primary = GreenDeep,
    onPrimary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = PaperVariant,
    onSurfaceVariant = Color(0xFF444944),
    outline = PaperOutline,
    error = ErrorLight,
    onError = Color.White,
)

@Composable
fun FootrelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
