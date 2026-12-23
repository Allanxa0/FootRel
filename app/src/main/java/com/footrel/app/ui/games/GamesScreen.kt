package com.footrel.app.ui.games

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.Game
import com.footrel.app.data.GameScores
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.GlassCardShape
import com.footrel.app.ui.components.GlassIconButton
import com.footrel.app.ui.components.ScreenBackground
import com.footrel.app.ui.components.appear
import com.footrel.app.ui.components.pressScale
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.BrandStart
import com.footrel.app.ui.theme.Ink

@get:StringRes
internal val Game.title: Int
    get() = when (this) {
        Game.Penalties -> R.string.game_penalties
        Game.Trivia -> R.string.game_trivia
        Game.Player -> R.string.game_player
    }

@get:StringRes
private val Game.description: Int
    get() = when (this) {
        Game.Penalties -> R.string.game_penalties_about
        Game.Trivia -> R.string.game_trivia_about
        Game.Player -> R.string.game_player_about
    }

@get:DrawableRes
private val Game.icon: Int
    get() = when (this) {
        Game.Penalties -> R.drawable.ic_goal
        Game.Trivia -> R.drawable.ic_ball
        Game.Player -> R.drawable.ic_person
    }

/** Football games hub with the running score and a shortcut to friends. */
@Composable
fun GamesScreen(scores: GameScores, onPlay: (Game) -> Unit, onFriends: () -> Unit, onBack: () -> Unit) {
    ScreenBackground {
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp).fillMaxSize().safeDrawingPadding()
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), onBack)
                GlassIconButton(
                    ImageVector.vectorResource(R.drawable.ic_friends),
                    stringResource(R.string.friends_title),
                    onFriends,
                )
            }
            Text(stringResource(R.string.games_title), style = MaterialTheme.typography.headlineMedium)
            ScoreHero(scores, Modifier.appear())
            Text(
                stringResource(R.string.games_football),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Game.entries.forEachIndexed { i, game ->
                GameCard(game, scores.best[game], Modifier.appear(i + 1)) { onPlay(game) }
            }
        }
    }
}

/** Brand gradient banner with pitch markings drawn behind the totals. */
@Composable
private fun ScoreHero(scores: GameScores, modifier: Modifier) {
    val points by animateIntAsState(scores.points, tween(600), label = "points")
    Column(
        modifier.fillMaxWidth().clip(GlassCardShape)
            .background(Brush.linearGradient(listOf(BrandStart, BrandEnd)))
            .drawBehind {
                val line = Ink.copy(alpha = 0.14f)
                val stroke = Stroke(2.dp.toPx())
                val middle = Offset(size.width * 0.82f, size.height / 2)
                drawCircle(line, size.height * 0.34f, middle, style = stroke)
                drawLine(line, Offset(middle.x, 0f), Offset(middle.x, size.height), stroke.width)
                drawRect(
                    line,
                    Offset(size.width - 34.dp.toPx(), size.height * 0.2f),
                    Size(40.dp.toPx(), size.height * 0.6f),
                    style = stroke,
                )
            }
            .padding(22.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Text(stringResource(R.string.games_your_points), color = Ink)
        Text("$points", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black, color = Ink)
        Text(stringResource(R.string.games_played, scores.played), color = Ink)
    }
}

@Composable
private fun GameCard(game: Game, best: Int?, modifier: Modifier, onPlay: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    GlassCard(
        modifier.pressScale(source).fillMaxWidth().clip(GlassCardShape)
            .clickable(source, LocalIndication.current, role = Role.Button, onClick = onPlay),
    ) {
        Row(
            Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier.size(64.dp).background(Brush.linearGradient(listOf(BrandStart, BrandEnd)), CircleShape),
                Alignment.Center,
            ) {
                Icon(painterResource(game.icon), contentDescription = null, tint = Ink, modifier = Modifier.size(32.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(game.title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(game.description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    if (best == null) stringResource(R.string.games_new) else stringResource(R.string.games_best, best),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.games_play),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
