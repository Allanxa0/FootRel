package com.footrel.app.ui.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.SectionScreen
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.CardRed
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.LocalReduceMotion

private val Side.position: Float
    get() = when (this) {
        Side.Left -> 0.2f
        Side.Center -> 0.5f
        Side.Right -> 0.8f
    }

@Composable
fun PenaltyScreen(viewModel: PenaltyViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SectionScreen(stringResource(R.string.game_penalties), onBack) {
        Scoreline(stringResource(R.string.penalty_you), state.mine)
        Scoreline(stringResource(R.string.penalty_rival), state.rival)
        Goal(state.last)
        val kick = state.last
        val message = when {
            kick == null -> stringResource(R.string.penalty_start)
            kick.byPlayer && kick.goal -> stringResource(R.string.penalty_goal)
            kick.byPlayer -> stringResource(R.string.penalty_saved)
            kick.goal -> stringResource(R.string.penalty_conceded)
            else -> stringResource(R.string.penalty_stopped)
        }
        Text(
            message,
            Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        val won = state.won
        if (won != null) {
            val title = stringResource(if (won) R.string.penalty_won else R.string.penalty_lost)
            GameOver(title, state.points, viewModel::restart, onBack)
        } else {
            Text(
                stringResource(if (state.shooting) R.string.penalty_shoot else R.string.penalty_dive),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Side.entries.forEach { side ->
                    val label = when (side) {
                        Side.Left -> R.string.penalty_left
                        Side.Center -> R.string.penalty_center
                        Side.Right -> R.string.penalty_right
                    }
                    SecondaryButton(stringResource(label), { viewModel.pick(side) }, Modifier.weight(1f))
                }
            }
        }
    }
}

/** A dot per kick: filled for a goal, hollow for a miss. */
@Composable
private fun Scoreline(name: String, kicks: List<Boolean>) {
    val description = stringResource(R.string.penalty_score, name, kicks.count { it }, kicks.size)
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        Arrangement.spacedBy(6.dp),
        Alignment.CenterVertically,
    ) {
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        // Sudden death can run long, so only the latest round of five is shown.
        val shown = if (kicks.size <= 5) kicks else kicks.takeLast(5)
        repeat(5) { i ->
            val goal = shown.getOrNull(i)
            val color = when (goal) {
                true -> MaterialTheme.colorScheme.primary
                false -> CardRed
                null -> GlassBorder
            }
            Box(
                Modifier.size(16.dp).background(if (goal == true) color else Color.Transparent, CircleShape)
                    .border(2.dp, color, CircleShape),
            )
        }
        Text("${kicks.count { it }}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
    }
}

/** Goal mouth with the keeper diving and the ball flying to the chosen sides. */
@Composable
private fun Goal(kick: Kick?) {
    val progress = remember { Animatable(1f) }
    val reduce = LocalReduceMotion.current
    LaunchedEffect(kick) {
        if (kick == null || reduce) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }
    val turf = BrandEnd
    GlassCard(Modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(200.dp).padding(16.dp)) {
            val t = progress.value
            val line = 4.dp.toPx()
            val floor = size.height * 0.82f
            val top = size.height * 0.08f
            for (i in 1..9) {
                val x = size.width * i / 10f
                drawLine(Color.White.copy(alpha = 0.10f), Offset(x, top), Offset(x, floor), 1.dp.toPx())
            }
            for (i in 1..4) {
                val y = top + (floor - top) * i / 5f
                drawLine(Color.White.copy(alpha = 0.10f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            }
            drawLine(Color.White, Offset(0f, top), Offset(size.width, top), line)
            drawLine(Color.White, Offset(0f, top), Offset(0f, floor), line)
            drawLine(Color.White, Offset(size.width, top), Offset(size.width, floor), line)
            drawLine(turf, Offset(0f, floor), Offset(size.width, floor), line)

            val keeperAt = if (kick == null) 0.5f else 0.5f + (kick.keeper.position - 0.5f) * t
            val body = Size(30.dp.toPx(), 56.dp.toPx())
            drawRoundRect(
                turf,
                Offset(size.width * keeperAt - body.width / 2, floor - body.height),
                body,
                CornerRadius(14.dp.toPx()),
            )
            drawCircle(turf, 12.dp.toPx(), Offset(size.width * keeperAt, floor - body.height - 12.dp.toPx()))

            val spot = Offset(size.width / 2, size.height)
            val target = if (kick == null) spot else Offset(size.width * kick.shot.position, floor - body.height / 2)
            val ball = Offset(spot.x + (target.x - spot.x) * t, spot.y + (target.y - spot.y) * t)
            drawCircle(Color.White, 11.dp.toPx(), ball)
            drawCircle(Color.Black, 4.dp.toPx(), ball)
        }
    }
}
