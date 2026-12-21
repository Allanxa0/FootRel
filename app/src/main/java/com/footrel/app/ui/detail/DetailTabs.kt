package com.footrel.app.ui.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.EventType
import com.footrel.app.data.MatchDetail
import com.footrel.app.data.MatchEvent
import com.footrel.app.data.MatchStatus
import com.footrel.app.data.Stat
import com.footrel.app.data.StatGroup
import com.footrel.app.data.StatKind
import com.footrel.app.data.StatPair
import com.footrel.app.data.halfTimeScore
import com.footrel.app.ui.components.AuthTextField
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.home.TeamBadge
import com.footrel.app.ui.theme.GlassBorder
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val TimeFormat = DateTimeFormatter.ofPattern("HH:mm")

/** One continuous timeline, newest first: home events on the left, away events on the right. */
@Composable
fun Events(detail: MatchDetail) {
    if (detail.events.isEmpty()) {
        Text(stringResource(R.string.not_started))
        return
    }
    val match = detail.match
    val (second, first) = detail.events.asReversed().partition { it.minute > 45 }
    val pastBreak = match.status !is MatchStatus.Upcoming &&
        ((match.status as? MatchStatus.Live)?.minute ?: 90) > 45
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            second.forEach { EventRow(it) }
            if (pastBreak) {
                val score = detail.halfTimeScore()
                TimelineMarker(stringResource(R.string.events_half_time, score.home, score.away))
            }
            first.forEach { EventRow(it) }
            TimelineMarker(stringResource(R.string.events_kickoff, match.kickoff.format(TimeFormat)))
        }
    }
}

@Composable
private fun EventRow(event: MatchEvent) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = if (event.home) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // A long name shrinks instead of pushing the minute off screen.
        val names = Modifier.weight(1f, fill = false)
        if (event.home) {
            Minute(event.minute)
            EventIcon(event.type, Modifier.padding(horizontal = 12.dp), size = 22.dp)
            EventNames(event, names, Alignment.Start)
        } else {
            EventNames(event, names, Alignment.End)
            EventIcon(event.type, Modifier.padding(horizontal = 12.dp), size = 22.dp)
            Minute(event.minute)
        }
    }
}

@Composable
private fun Minute(minute: Int) {
    Text("$minute'", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun EventNames(event: MatchEvent, modifier: Modifier, align: Alignment.Horizontal) {
    val note = event.detail?.let {
        if (event.type == EventType.Substitution) stringResource(R.string.event_replaces, it)
        else stringResource(R.string.event_assist, it)
    }
    Column(modifier, horizontalAlignment = align) {
        Text(event.player, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        note?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TimelineMarker(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalDivider(Modifier.weight(1f), color = GlassBorder)
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalDivider(Modifier.weight(1f), color = GlassBorder)
    }
}

@get:StringRes
private val StatGroup.title: Int
    get() = when (this) {
        StatGroup.General -> R.string.stat_group_general
        StatGroup.Attack -> R.string.stat_group_attack
        StatGroup.Defense -> R.string.stat_group_defense
        StatGroup.Passing -> R.string.stat_group_passing
        StatGroup.Discipline -> R.string.stat_group_discipline
    }

@get:StringRes
private val Stat.label: Int
    get() = when (this) {
        Stat.Possession -> R.string.stat_possession
        Stat.ExpectedGoals -> R.string.stat_expected_goals
        Stat.DuelsWon -> R.string.stat_duels_won
        Stat.Shots -> R.string.stat_shots
        Stat.ShotsOnTarget -> R.string.stat_shots_on_target
        Stat.ShotsBlocked -> R.string.stat_shots_blocked
        Stat.ShotsInsideBox -> R.string.stat_shots_inside_box
        Stat.Corners -> R.string.stat_corners
        Stat.Offsides -> R.string.stat_offsides
        Stat.Tackles -> R.string.stat_tackles
        Stat.Clearances -> R.string.stat_clearances
        Stat.Interceptions -> R.string.stat_interceptions
        Stat.AerialDuelsWon -> R.string.stat_aerial_duels
        Stat.Passes -> R.string.stat_passes
        Stat.PassAccuracy -> R.string.stat_pass_accuracy
        Stat.Crosses -> R.string.stat_crosses
        Stat.Fouls -> R.string.stat_fouls
        Stat.YellowCards -> R.string.stat_yellow_cards
        Stat.RedCards -> R.string.stat_red_cards
    }

private fun Stat.format(value: Double): String = when (kind) {
    StatKind.Percent -> "${value.roundToInt()}%"
    StatKind.Decimal -> "%.2f".format(value)
    StatKind.Count -> value.roundToInt().toString()
}

/** Stats grouped in cards. The leading side of each row gets a brand pill, so it never relies on color alone. */
@Composable
fun Stats(detail: MatchDetail) {
    if (detail.stats.isEmpty()) {
        Text(stringResource(R.string.not_started))
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), Arrangement.SpaceBetween) {
            TeamBadge(detail.match.home, size = 40.dp)
            TeamBadge(detail.match.away, size = 40.dp)
        }
        StatGroup.entries.forEach { group ->
            val rows = detail.stats.filter { it.stat.group == group }
            if (rows.isEmpty()) return@forEach
            Text(stringResource(group.title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    rows.forEach { StatLine(it) }
                }
            }
        }
    }
}

@Composable
private fun StatLine(pair: StatPair) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        StatValue(pair.stat.format(pair.home), pair.homeLeads == true, Modifier.weight(1f), Alignment.CenterStart)
        Text(
            stringResource(pair.stat.label),
            modifier = Modifier.weight(2f).padding(horizontal = 4.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
        )
        StatValue(pair.stat.format(pair.away), pair.homeLeads == false, Modifier.weight(1f), Alignment.CenterEnd)
    }
}

@Composable
private fun StatValue(text: String, leads: Boolean, modifier: Modifier, align: Alignment) {
    val colors = MaterialTheme.colorScheme
    Box(modifier, contentAlignment = align) {
        Text(
            text,
            fontWeight = FontWeight.Bold,
            color = if (leads) colors.onPrimary else colors.onSurface,
            modifier = Modifier.clip(CircleShape)
                .background(if (leads) colors.primary else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun Comments(comments: List<String>, signedIn: Boolean, onSend: (String) -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }
    if (comments.isEmpty()) Text(stringResource(R.string.no_comments))
    comments.forEach { text ->
        GlassCard(Modifier.fillMaxWidth()) { Text(text, Modifier.padding(16.dp)) }
    }
    if (signedIn) {
        AuthTextField(draft, { draft = it.take(280) }, stringResource(R.string.comment_hint))
        PrimaryButton(stringResource(R.string.comment_send), {
            if (draft.isNotBlank()) {
                onSend(draft)
                draft = ""
            }
        })
    } else {
        Text(stringResource(R.string.comment_guest))
    }
}
