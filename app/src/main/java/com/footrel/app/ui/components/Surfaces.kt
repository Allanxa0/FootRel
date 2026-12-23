package com.footrel.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.GlassFill
import com.footrel.app.ui.theme.GreenGlow
import com.footrel.app.ui.theme.GreenTop
import com.footrel.app.ui.theme.LocalPureBlack

val GlassCardShape = RoundedCornerShape(28.dp)
val GlassStroke = BorderStroke(1.dp, GlassBorder)

/** Full-screen brand backdrop: dark green at the top fading into the background, plus a soft glow. */
@Composable
fun ScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val black = LocalPureBlack.current
    val base = if (black) Color.Black else MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(base)
            .drawBehind {
                if (black) return@drawBehind
                drawRect(Brush.verticalGradient(listOf(GreenTop, base), endY = size.height * 0.65f))
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(GreenGlow.copy(alpha = 0.40f), Color.Transparent),
                        center = Offset(size.width * 0.85f, 0f),
                        radius = size.width * 0.9f,
                    ),
                )
            },
        content = content,
    )
}

/** Translucent rounded container with a hairline border, used for grouped content. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(GlassCardShape)
            .background(GlassFill)
            .border(GlassStroke, GlassCardShape),
        content = content,
    )
}
