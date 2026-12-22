package com.footrel.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.footrel.app.ui.theme.LiveRed

/**
 * Fades and slides content in when it first appears; [order] staggers siblings.
 * Values are read only in the draw phase, so it does not cause recompositions.
 */
@Composable
fun Modifier.appear(order: Int = 0): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(durationMillis = 320, delayMillis = order * 60)) }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 16.dp.toPx()
    }
}

/** Pulsing marker for live matches. Decorative: the text beside it says the match is live. */
@Composable
fun LiveDot(modifier: Modifier = Modifier, color: Color = LiveRed) {
    val transition = rememberInfiniteTransition(label = "live")
    val fade by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "liveFade",
    )
    Box(modifier.size(8.dp).graphicsLayer { alpha = fade }.background(color, CircleShape))
}
