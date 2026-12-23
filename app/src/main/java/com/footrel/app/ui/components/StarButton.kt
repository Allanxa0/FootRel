package com.footrel.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.BrandStart
import com.footrel.app.ui.theme.Ink
import com.footrel.app.ui.theme.Lime

/**
 * Favorite match toggle: a rounded star in a brand medallion. Off is an outline on a dark disc and
 * on is a solid star on the brand gradient, so the state never depends on color alone. It reads
 * well on both glass and gradient cards.
 */
@Composable
fun StarButton(starred: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val pop = remember { Animatable(1f) }
    val ring = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(starred) }
    // Animates only on a change made while visible, not when a starred card scrolls into view.
    LaunchedEffect(starred) {
        if (starred == previous) return@LaunchedEffect
        previous = starred
        if (starred) {
            pop.snapTo(0.6f)
            ring.snapTo(0f)
            pop.animateTo(1f, tween(240))
            ring.animateTo(1f, tween(360))
        } else {
            pop.snapTo(1f)
            ring.snapTo(1f)
        }
    }
    val edge by animateColorAsState(if (starred) Ink else Lime.copy(alpha = 0.55f), label = "starEdge")
    val fill = if (starred) {
        Brush.linearGradient(listOf(BrandStart, BrandEnd))
    } else {
        Brush.linearGradient(listOf(Ink.copy(alpha = 0.72f), Ink.copy(alpha = 0.72f)))
    }
    Box(
        modifier = modifier.size(48.dp).clip(CircleShape)
            .toggleable(value = starred, role = Role.Checkbox, onValueChange = { onToggle() }),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(36.dp).graphicsLayer {
                val t = ring.value
                scaleX = 1f + t * 0.35f
                scaleY = 1f + t * 0.35f
                alpha = 1f - t
            }.border(2.dp, Lime, CircleShape),
        )
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(fill).border(1.5.dp, edge, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (starred) R.drawable.ic_star_filled else R.drawable.ic_star_outline),
                contentDescription = stringResource(R.string.action_follow_match),
                tint = if (starred) Ink else Lime,
                modifier = Modifier.size(20.dp).graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                },
            )
        }
    }
}

/** Same medallion as the unselected star, so both header actions read as a pair. */
@Composable
fun ShareButton(contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier.pressScale(source).size(48.dp).clip(CircleShape)
            .clickable(source, LocalIndication.current, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(Ink.copy(alpha = 0.72f))
                .border(1.5.dp, Lime.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Share, contentDescription, tint = Lime, modifier = Modifier.size(18.dp))
        }
    }
}
