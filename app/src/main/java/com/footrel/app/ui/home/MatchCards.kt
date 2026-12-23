package com.footrel.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.footrel.app.R
import com.footrel.app.data.Match
import com.footrel.app.data.MatchStatus
import com.footrel.app.data.Score
import com.footrel.app.data.Team
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.GlassCardShape
import com.footrel.app.ui.components.LiveDot
import com.footrel.app.ui.components.StarButton
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.BrandStart
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.footrel.app.ui.components.appLocale
import com.footrel.app.ui.components.pressScale

private val TimeFormat = DateTimeFormatter.ofPattern("HH:mm")

// Placeholder crests until real team logos exist: a dark tint picked from the team code.
private val BadgePalette = listOf(
    Color(0xFF1E3A8A), Color(0xFFB91C1C), Color(0xFF6D28D9),
    Color(0xFF9A3412), Color(0xFF0F766E), Color(0xFF334155),
)

@Composable
fun TeamBadge(team: Team, modifier: Modifier = Modifier, size: Dp = 52.dp) {
    val tint = BadgePalette[team.code.hashCode().mod(BadgePalette.size)]
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(tint)
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = team.code,
            color = Color.White,
            fontSize = (size.value * 0.27f).sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}

/** Highlighted match on the brand gradient; the status sits in a pill on top. */
@Composable
fun FeaturedMatchCard(
    match: Match,
    starred: Boolean,
    onStar: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = Box(modifier) {
    val ink = MaterialTheme.colorScheme.onPrimary
    val description = matchDescription(match)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GlassCardShape)
            .clickable(onClick = onClick)
            .clip(GlassCardShape)
            .background(Brush.linearGradient(listOf(BrandStart, BrandEnd)))
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StatusPill(match, ink)
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TeamColumn(match.home, ink, Modifier.weight(1f))
            MatchCenter(match, primary = ink, secondary = ink.copy(alpha = 0.7f), scoreSize = 38.sp, showDate = false)
            TeamColumn(match.away, ink, Modifier.weight(1f))
        }
    }
    StarButton(starred, onStar, Modifier.align(Alignment.TopEnd).padding(4.dp))
}

@Composable
fun MatchCard(
    match: Match,
    starred: Boolean,
    onStar: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = Box(modifier) {
    val colors = MaterialTheme.colorScheme
    val description = matchDescription(match)
    val source = remember { MutableInteractionSource() }
    GlassCard(
        modifier = Modifier
            .pressScale(source)
            .fillMaxWidth()
            .clip(GlassCardShape)
            .clickable(source, LocalIndication.current, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 36.dp, bottom = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TeamColumn(match.home, colors.onSurface, Modifier.weight(1f))
            MatchCenter(match, primary = colors.onSurface, secondary = colors.onSurfaceVariant, scoreSize = 28.sp, showDate = true)
            TeamColumn(match.away, colors.onSurface, Modifier.weight(1f))
        }
    }
    StarButton(starred, onStar, Modifier.align(Alignment.TopEnd).padding(4.dp))
}

@Composable
private fun TeamColumn(team: Team, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        TeamBadge(team)
        Spacer(Modifier.height(8.dp))
        Text(
            text = team.name,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MatchCenter(
    match: Match,
    primary: Color,
    secondary: Color,
    scoreSize: TextUnit,
    showDate: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.width(96.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        when (val status = match.status) {
            MatchStatus.Upcoming -> {
                if (showDate) {
                    Text(
                        text = match.kickoff.format(dateFormat()),
                        style = MaterialTheme.typography.bodySmall,
                        color = secondary,
                    )
                }
                Text(
                    text = match.kickoff.format(TimeFormat),
                    color = primary,
                    fontSize = scoreSize,
                    fontWeight = FontWeight.Bold,
                )
            }
            is MatchStatus.Live -> {
                ScoreText(status.score, primary, scoreSize)
                if (showDate) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LiveDot()
                        Text(
                            text = stringResource(R.string.match_live_minute, status.minute),
                            style = MaterialTheme.typography.bodySmall,
                            color = secondary,
                        )
                    }
                }
            }
            is MatchStatus.Finished -> {
                ScoreText(status.score, primary, scoreSize)
                Text(
                    text = stringResource(R.string.match_final),
                    style = MaterialTheme.typography.bodySmall,
                    color = secondary,
                )
            }
        }
    }
}

@Composable
private fun ScoreText(score: Score, color: Color, size: TextUnit) {
    Text(
        text = "${score.home} – ${score.away}",
        color = color,
        fontSize = size,
        fontWeight = FontWeight.Black,
        maxLines = 1,
    )
}

@Composable
private fun StatusPill(match: Match, ink: Color) {
    val label = when (val status = match.status) {
        MatchStatus.Upcoming -> match.kickoff.format(dateFormat())
        is MatchStatus.Live -> stringResource(R.string.match_live_minute, status.minute)
        is MatchStatus.Finished -> stringResource(R.string.match_final)
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.45f))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (match.status is MatchStatus.Live) {
            LiveDot()
        }
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = ink)
    }
}

@Composable
private fun dateFormat(): DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM", appLocale())

@Composable
private fun matchDescription(match: Match): String {
    val time = remember(match.kickoff) { match.kickoff.format(TimeFormat) }
    return when (val status = match.status) {
        MatchStatus.Upcoming ->
            stringResource(R.string.match_desc_upcoming, match.home.name, match.away.name, match.kickoff.format(dateFormat()), time)
        is MatchStatus.Live ->
            stringResource(
                R.string.match_desc_live,
                match.home.name, status.score.home, match.away.name, status.score.away, status.minute,
            )
        is MatchStatus.Finished ->
            stringResource(
                R.string.match_desc_final,
                match.home.name, status.score.home, match.away.name, status.score.away,
            )
    }
}
