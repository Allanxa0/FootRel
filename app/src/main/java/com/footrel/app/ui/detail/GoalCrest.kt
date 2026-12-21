package com.footrel.app.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.footrel.app.R
import com.footrel.app.data.*
import com.footrel.app.ui.components.*
import com.footrel.app.ui.theme.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.geometry.Offset
import com.footrel.app.ui.home.TeamBadge
import kotlin.math.PI
import kotlin.math.sin

/** Team crest that plays a ball-into-the-net effect when [goals] goes up. Draws only while running. */
@Composable
fun GoalCrest(team: Team, goals: Int) {
    var seen by rememberSaveable { mutableIntStateOf(goals) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(goals) {
        val scored = goals > seen
        seen = goals
        if (scored) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(1400, easing = LinearEasing))
        }
    }
    // Progress is read only in draw and layer blocks, so the animation causes no recomposition.
    Box(contentAlignment = Alignment.Center) {
        TeamBadge(team, Modifier.graphicsLayer {
            val t = progress.value
            val pop = if (t in 0.45f..0.75f) 1f + 0.25f * sin((t - 0.45f) / 0.3f * PI.toFloat()) else 1f
            scaleX = pop
            scaleY = pop
        }, 64.dp)
        Canvas(Modifier.size(88.dp)) {
            val t = progress.value
            if (t >= 1f) return@Canvas
            val fade = ((1f - t) * 4f).coerceAtMost(1f)
            val bulge = if (t > 0.45f) sin((t - 0.45f) * 18f) * (1f - t) * 14.dp.toPx() else 0f
            for (i in 0..6) {
                val p = size.width * i / 6f
                val bend = bulge * sin(i / 6f * PI.toFloat())
                val net = Color.White.copy(alpha = 0.75f * fade)
                drawLine(net, Offset(p, 0f), Offset(p + bend, size.height), 1.dp.toPx())
                drawLine(net, Offset(0f, p), Offset(size.width, p - bend), 1.dp.toPx())
            }
            val flight = (t / 0.45f).coerceAtMost(1f)
            val ball = Offset(center.x * (0.1f + 0.9f * flight), size.height * (1.3f - 0.8f * flight))
            val radius = 12.dp.toPx() * (1.4f - 0.4f * flight)
            drawCircle(Color.White.copy(alpha = fade), radius, ball)
            drawCircle(Color.Black.copy(alpha = fade), radius * 0.4f, ball)
        }
    }
}
