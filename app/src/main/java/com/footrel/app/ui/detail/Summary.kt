package com.footrel.app.ui.detail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.EventType
import com.footrel.app.data.MatchDetail
import com.footrel.app.data.MatchStatus
import com.footrel.app.data.PlayerKey
import com.footrel.app.data.Stat
import com.footrel.app.data.StatKind
import com.footrel.app.data.StatPair
import com.footrel.app.data.halfTimeScore
import com.footrel.app.data.topScorer
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.appear
import com.footrel.app.ui.components.shareText
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.LocalReduceMotion

private val Highlights = listOf(Stat.Possession, Stat.ExpectedGoals, Stat.ShotsOnTarget, Stat.Corners)

/** Wrap-up of a finished match: result, key moments and headline numbers. */
@Composable
fun Summary(detail: MatchDetail, mvp: MvpState, onPlayer: (PlayerKey) -> Unit) {
    val match = detail.match
    val score = (match.status as? MatchStatus.Finished)?.score ?: return
    val context = LocalContext.current
    val headline = when {
        score.home > score.away -> stringResource(R.string.summary_winner, match.home.name)
        score.home < score.away -> stringResource(R.string.summary_winner, match.away.name)
        else -> stringResource(R.string.summary_draw)
    }
    val half = detail.halfTimeScore()
    val halfText = stringResource(R.string.events_half_time, half.home, half.away)
    val shared = stringResource(
        R.string.share_finished,
        match.home.name, score.home, score.away, match.away.name,
    ) + "\n" + headline + " · " + halfText + "\n" + stringResource(R.string.share_footer)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(Modifier.fillMaxWidth().appear()) {
            Column(
                Modifier.fillMaxWidth().padding(18.dp).semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    headline,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Text(halfText, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        mvp.results?.let { Podium(detail, it, onPlayer) }
        detail.topScorer()?.let { top ->
            GlassCard(Modifier.fillMaxWidth().appear(1)) {
                Row(
                    Modifier.padding(16.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    EventIcon(EventType.Goal, size = 32.dp)
                    Column {
                        Text(
                            stringResource(R.string.summary_top_scorer),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(top.player, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(
                                R.string.summary_scorer_detail,
                                (if (top.home) match.home else match.away).name,
                                top.goals,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
        val moments = detail.events.filter { it.type != EventType.Substitution }
        if (moments.isNotEmpty()) {
            SectionTitle(stringResource(R.string.summary_moments))
            GlassCard(Modifier.fillMaxWidth().appear(2)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    moments.forEach { EventRow(it) }
                }
            }
        }
        val stats = detail.stats.filter { it.stat in Highlights }
        if (stats.isNotEmpty()) {
            SectionTitle(stringResource(R.string.summary_stats))
            GlassCard(Modifier.fillMaxWidth().appear(3)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    stats.forEach { Comparison(it) }
                }
            }
        }
        SecondaryButton(stringResource(R.string.summary_share), { context.shareText(shared) })
    }
}

/** Values on both ends and a bar split by each side's share, which grows when it appears. */
@Composable
private fun Comparison(pair: StatPair) {
    val total = pair.home + pair.away
    val share = when {
        total == 0.0 -> 0.5f
        pair.stat.kind == StatKind.Percent -> (pair.home / 100).toFloat()
        else -> (pair.home / total).toFloat()
    }
    val reduce = LocalReduceMotion.current
    val grow = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) { grow.animateTo(1f, tween(600, delayMillis = 150)) }

    Column(Modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(pair.stat.format(pair.home), fontWeight = FontWeight.Bold)
            Text(stringResource(pair.stat.label), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(pair.stat.format(pair.away), fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(GlassBorder)) {
            Box(
                Modifier.fillMaxWidth(share).fillMaxHeight()
                    .graphicsLayer {
                        scaleX = grow.value
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}
