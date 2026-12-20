package com.footrel.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.footrel.app.R
import com.footrel.app.ui.components.BrandLogo
import com.footrel.app.ui.components.ScreenBackground
import com.footrel.app.ui.theme.GlassBorder

private const val EnterMillis = 700
private const val HoldMillis = 900L
private val LogoSize = 120.dp

/**
 * Branded loading screen shown right after the system splash.
 * It only plays the entrance animation for now; the session check replaces the hold time later.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val finished by rememberUpdatedState(onFinished)
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(EnterMillis, easing = FastOutSlowInEasing))
        delay(HoldMillis)
        finished()
    }

    ScreenBackground {
        BrandLogo(
            size = LogoSize,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    alpha = progress.value
                    scaleX = 0.85f + 0.15f * progress.value
                    scaleY = 0.85f + 0.15f * progress.value
                },
        )
        Text(
            text = stringResource(R.string.brand_wordmark),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = LogoSize)
                .graphicsLayer { alpha = progress.value },
        )
        LinearProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 56.dp)
                .width(120.dp)
                .clip(CircleShape)
                .graphicsLayer { alpha = progress.value },
            color = MaterialTheme.colorScheme.primary,
            trackColor = GlassBorder,
        )
    }
}
