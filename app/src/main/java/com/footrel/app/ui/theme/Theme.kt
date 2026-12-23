package com.footrel.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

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

private val Base = Typography()

private val FootrelTypography = Typography(
    displaySmall = Base.displaySmall.copy(fontWeight = FontWeight.Black, letterSpacing = 4.sp),
    headlineLarge = Base.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Base.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
)

/** True when the user picked the plain black theme. */
val LocalPureBlack = staticCompositionLocalOf { false }

/** True when the user asked for less motion. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** The brand look is dark-first, so dark is the default regardless of the system setting. */
@Composable
fun FootrelTheme(
    darkTheme: Boolean = true,
    pureBlack: Boolean = false,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalPureBlack provides pureBlack, LocalReduceMotion provides reduceMotion) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = FootrelTypography,
            content = content,
        )
    }
}
