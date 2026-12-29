package com.footrel.app.ui.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.MatchDetail
import com.footrel.app.data.StandingRow
import com.footrel.app.data.StandingZone
import com.footrel.app.data.Team
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.home.TeamBadge
import com.footrel.app.ui.theme.CardRed
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.Lime
import com.footrel.app.ui.theme.ZoneEurope

private val CellWidth = 32.dp
private val PointsWidth = 38.dp

private val StandingZone.color: Color
    get() = when (this) {
        StandingZone.Champions -> Lime
        StandingZone.Europa -> ZoneEurope
        StandingZone.Relegation -> CardRed
    }

@get:StringRes
private val StandingZone.label: Int
    get() = when (this) {
        StandingZone.Champions -> R.string.standings_champions
        StandingZone.Europa -> R.string.standings_europa
        StandingZone.Relegation -> R.string.standings_relegation
    }

/** League table of the match's competition; the two teams playing are highlighted. */
@Composable
fun Standings(detail: MatchDetail, onTeam: (String) -> Unit) {
    val rows = detail.standings
    val league = detail.match.league
    if (rows.isEmpty() || league == null) {
        Text(stringResource(R.string.standings_unavailable))
        return
    }
    val playing = setOf(detail.match.home.code, detail.match.away.code)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(league.displayName, style = MaterialTheme.typography.titleLarge)
        StandingsTable(rows, playing, onTeam)
    }
}

/** Table with [highlighted] team codes marked; tapping a row opens that team. */
@Composable
fun StandingsTable(rows: List<StandingRow>, highlighted: Set<String>, onTeam: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(Modifier.fillMaxWidth()) {
            // Won, drawn and lost columns only fit on wider screens.
            BoxWithConstraints {
                val wide = maxWidth >= 420.dp
                Column(Modifier.padding(vertical = 8.dp)) {
                    TableRow(
                        zone = null,
                        position = "#",
                        team = null,
                        name = stringResource(R.string.standings_team),
                        cells = headerCells(wide),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    HorizontalDivider(color = GlassBorder)
                    rows.forEach { row ->
                        TableRow(
                            zone = row.zone,
                            position = "${row.position}",
                            team = row.team,
                            name = row.team.name,
                            cells = cells(row, wide),
                            highlighted = row.team.code in highlighted,
                            onClick = { onTeam(row.team.code) },
                        )
                    }
                }
            }
        }
        Legend(rows.mapNotNull { it.zone }.distinct())
    }
}

@Composable
private fun headerCells(wide: Boolean): List<String> = buildList {
    add(stringResource(R.string.standings_played))
    if (wide) {
        add(stringResource(R.string.standings_won))
        add(stringResource(R.string.standings_drawn))
        add(stringResource(R.string.standings_lost))
    }
    add(stringResource(R.string.standings_goal_diff))
    add(stringResource(R.string.standings_points))
}

private fun cells(row: StandingRow, wide: Boolean): List<String> = buildList {
    add("${row.played}")
    if (wide) {
        add("${row.won}")
        add("${row.drawn}")
        add("${row.lost}")
    }
    add(if (row.goalDifference > 0) "+${row.goalDifference}" else "${row.goalDifference}")
    add("${row.points}")
}

/** The last cell is the points column: it is wider and bold. */
@Composable
private fun TableRow(
    zone: StandingZone?,
    position: String,
    team: Team?,
    name: String,
    cells: List<String>,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    val weight = if (highlighted) FontWeight.Bold else FontWeight.Normal
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .background(if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The zone bar sits beside the position; the legend below names each zone.
        Box(Modifier.size(width = 4.dp, height = 24.dp).clip(RoundedCornerShape(2.dp)).background(zone?.color ?: Color.Transparent))
        Text(position, Modifier.width(30.dp), style = style, color = color, fontWeight = weight, textAlign = TextAlign.Center)
        if (team != null) TeamBadge(team, size = 26.dp) else Spacer(Modifier.size(26.dp))
        Text(
            name,
            Modifier.weight(1f).padding(start = 8.dp),
            style = style,
            color = color,
            fontWeight = weight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        cells.forEachIndexed { i, cell ->
            val points = i == cells.lastIndex
            Text(
                cell,
                Modifier.width(if (points) PointsWidth else CellWidth),
                style = style,
                color = color,
                fontWeight = if (points || highlighted) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Legend(zones: List<StandingZone>) {
    if (zones.isEmpty()) return
    Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        zones.forEach { zone ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(zone.color))
                Text(
                    stringResource(zone.label),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
