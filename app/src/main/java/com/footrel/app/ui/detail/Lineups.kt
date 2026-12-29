package com.footrel.app.ui.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.Absence
import com.footrel.app.data.AbsenceReason
import com.footrel.app.data.EventType
import com.footrel.app.data.Lineup
import com.footrel.app.data.Match
import com.footrel.app.data.MatchDetail
import com.footrel.app.data.MatchEvent
import com.footrel.app.data.MatchStatus
import com.footrel.app.data.Player
import com.footrel.app.data.PlayerKey
import com.footrel.app.data.Team
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.GlassCardShape
import com.footrel.app.ui.components.GlassStroke
import com.footrel.app.ui.home.TeamBadge
import com.footrel.app.ui.theme.CardRed
import com.footrel.app.ui.theme.Ink
import com.footrel.app.ui.theme.InkVariant

// A deeper turf than before so white names keep their contrast without a backing pill.
private val TurfLight = Color(0xFF1F8A3B)
private val TurfDark = Color(0xFF1B7D35)
private val PlayerRowHeight = 92.dp

/** Both lineups on one pitch, then coaches, bench and unavailable players for each side. */
@Composable
fun Lineups(detail: MatchDetail, onPlayer: (PlayerKey) -> Unit) {
    val match = detail.match
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (match.status == MatchStatus.Upcoming) {
            Text(stringResource(R.string.lineups_probable), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Pitch(detail, onPlayer)
        SectionTitle(R.string.coaches)
        TeamCards(match) { home ->
            val lineup = if (home) detail.home else detail.away
            PlayerTile(lineup.coach, stringResource(R.string.coach_role), Modifier.fillMaxWidth())
        }
        SectionTitle(R.string.bench)
        TeamCards(match) { home ->
            TwoColumns((if (home) detail.home else detail.away).bench) { player, modifier ->
                val open = Modifier.clickable(role = Role.Button) { onPlayer(PlayerKey(home, player.number)) }
                PlayerTile(player.name, "${player.number}", modifier.then(open))
            }
        }
        if (detail.home.unavailable.isNotEmpty() || detail.away.unavailable.isNotEmpty()) {
            SectionTitle(R.string.unavailable)
            TeamCards(match) { home ->
                val absences = if (home) detail.home.unavailable else detail.away.unavailable
                if (absences.isEmpty()) {
                    Text(stringResource(R.string.absence_none), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TwoColumns(absences) { absence, modifier ->
                    PlayerTile(
                        name = absence.player.name,
                        caption = stringResource(absence.reason.label),
                        modifier = modifier,
                        badge = { AbsenceBadge(absence) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(@StringRes title: Int) {
    Text(stringResource(title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
}

private val AbsenceReason.label: Int
    get() = if (this == AbsenceReason.Injured) R.string.absence_injured else R.string.absence_suspended

/** Two side-by-side cards of equal height, one per team, each headed by its crest and name. */
@Composable
private fun TeamCards(match: Match, content: @Composable (home: Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), Arrangement.spacedBy(12.dp)) {
        listOf(true, false).forEach { home ->
            val team = if (home) match.home else match.away
            GlassCard(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TeamBadge(team, size = 24.dp)
                        Text(
                            team.name,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    content(home)
                }
            }
        }
    }
}

@Composable
private fun <T> TwoColumns(items: List<T>, tile: @Composable (T, Modifier) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        items.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth()) {
                pair.forEach { tile(it, Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PlayerTile(
    name: String,
    caption: String,
    modifier: Modifier = Modifier,
    badge: (@Composable () -> Unit)? = null,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            PlayerAvatar(size = 52.dp)
            if (badge != null) Box(Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 2.dp)) { badge() }
        }
        Text(
            name,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            caption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AbsenceBadge(absence: Absence) {
    if (absence.reason == AbsenceReason.Injured) {
        BadgeDisc(Color.Transparent) {
            Icon(painterResource(R.drawable.ic_medical), null, Modifier.size(19.dp), Color.Unspecified)
        }
    } else {
        BadgeDisc(CardRed) {
            Icon(painterResource(R.drawable.ic_card), null, Modifier.size(11.dp), Color.White)
        }
    }
}

/** Small round marker with a dark ring so it separates from the avatar underneath. */
@Composable
private fun BadgeDisc(fill: Color, content: @Composable () -> Unit) {
    Box(
        Modifier.size(22.dp).clip(CircleShape).background(Ink).padding(1.5.dp).clip(CircleShape).background(fill),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Round portrait slot. It shows a neutral silhouette until real player photos exist. */
@Composable
fun PlayerAvatar(modifier: Modifier = Modifier, size: Dp = 52.dp) {
    Box(
        modifier = modifier.size(size).clip(CircleShape).background(Ink).padding(3.dp).clip(CircleShape)
            .background(Brush.verticalGradient(listOf(Color(0xFFF1F4F0), Color(0xFFC6D0C5)))),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Icon(painterResource(R.drawable.ic_person), null, Modifier.size(size * 0.62f), Color(0xFF6B756A))
    }
}

@Composable
private fun Pitch(detail: MatchDetail, onPlayer: (PlayerKey) -> Unit) {
    val match = detail.match
    val homeRows = lines(detail.home)
    // Away lines are reversed so its forwards face the halfway line and its goalkeeper sits at the bottom.
    val awayRows = lines(detail.away).asReversed()
    val homeEvents = detail.events.filter { it.home }
    val awayEvents = detail.events.filterNot { it.home }
    Column(Modifier.fillMaxWidth().clip(GlassCardShape).border(GlassStroke, GlassCardShape)) {
        TeamBar(match.home, detail.home)
        Column(Modifier.fillMaxWidth().drawBehind { drawPitch(homeRows.size, homeRows.size + awayRows.size) }) {
            homeRows.forEach { line -> PitchLine(line, homeEvents) { onPlayer(PlayerKey(true, it)) } }
            awayRows.forEach { line -> PitchLine(line, awayEvents) { onPlayer(PlayerKey(false, it)) } }
        }
        TeamBar(match.away, detail.away)
    }
}

/** Splits the starters into goalkeeper plus one list per formation line. */
private fun lines(lineup: Lineup): List<List<Player>> =
    (listOf(1) + lineup.formation).runningFold(0, Int::plus).zipWithNext()
        .map { (from, to) -> lineup.starters.subList(from, to) }

private fun DrawScope.drawPitch(homeLines: Int, totalLines: Int) {
    val band = size.height / totalLines
    repeat(totalLines) {
        drawRect(if (it % 2 == 0) TurfLight else TurfDark, Offset(0f, band * it), Size(size.width, band))
    }
    val line = Color.White.copy(alpha = 0.35f)
    val stroke = Stroke(1.5.dp.toPx())
    val inset = 10.dp.toPx()
    drawRect(line, Offset(inset, inset), Size(size.width - inset * 2, size.height - inset * 2), style = stroke)
    val middle = band * homeLines
    drawLine(line, Offset(inset, middle), Offset(size.width - inset, middle), stroke.width)
    drawCircle(line, size.width * 0.14f, Offset(size.width / 2, middle), style = stroke)
    val areaWidth = size.width * 0.56f
    val goalWidth = size.width * 0.26f
    drawRect(line, Offset((size.width - areaWidth) / 2, inset), Size(areaWidth, band), style = stroke)
    drawRect(line, Offset((size.width - goalWidth) / 2, inset), Size(goalWidth, band * 0.4f), style = stroke)
    drawRect(line, Offset((size.width - areaWidth) / 2, size.height - inset - band), Size(areaWidth, band), style = stroke)
    drawRect(
        line,
        Offset((size.width - goalWidth) / 2, size.height - inset - band * 0.4f),
        Size(goalWidth, band * 0.4f),
        style = stroke,
    )
}

@Composable
private fun TeamBar(team: Team, lineup: Lineup) {
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TeamBadge(team, size = 28.dp)
        Text(team.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            lineup.formation.joinToString("-"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PitchLine(players: List<Player>, events: List<MatchEvent>, onPlayer: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(PlayerRowHeight).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        players.forEach { player ->
            val open = Modifier.clickable(role = Role.Button) { onPlayer(player.number) }
            PitchPlayer(player, badgesFor(player.name, events), Modifier.weight(1f).then(open))
        }
    }
}

/** Events worth marking on a starter: goals, cards, and being substituted off. */
private fun badgesFor(name: String, events: List<MatchEvent>): List<EventType> =
    events.filter { it.player == name || (it.type == EventType.Substitution && it.detail == name) }
        .map { it.type }.distinct()

@Composable
private fun PitchPlayer(player: Player, badges: List<EventType>, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            PlayerAvatar(size = 50.dp)
            badges.take(2).forEachIndexed { i, type ->
                Box(
                    Modifier.align(if (i == 0) Alignment.TopEnd else Alignment.BottomEnd)
                        .offset(x = 6.dp, y = if (i == 0) (-4).dp else 2.dp),
                ) {
                    BadgeDisc(InkVariant) { EventIcon(type, size = 13.dp, ballTint = Color.White) }
                }
            }
        }
        Text(
            player.name,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text("${player.number}", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
    }
}
