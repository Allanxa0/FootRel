package com.footrel.app.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.Lineup
import com.footrel.app.data.MatchDetail
import com.footrel.app.data.Participant
import com.footrel.app.data.PlayerKey
import com.footrel.app.data.participant
import com.footrel.app.ui.components.SecondaryButton

/** The position a starter takes in the formation, or substitute for the bench. */
private fun Lineup.role(number: Int): Int {
    val index = starters.indexOfFirst { it.number == number }
    return when {
        index < 0 -> R.string.role_substitute
        index == 0 -> R.string.role_goalkeeper
        index <= formation.first() -> R.string.role_defender
        index > 10 - formation.last() -> R.string.role_forward
        else -> R.string.role_midfielder
    }
}

/**
 * What one player did in this match.
 * Backend: add photo, nationality, age and season totals with a full player page.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSheet(detail: MatchDetail, key: PlayerKey, onTeam: (String) -> Unit, onDismiss: () -> Unit) {
    val participant = detail.participant(key) ?: return
    val team = if (key.home) detail.match.home else detail.match.away
    val lineup = if (key.home) detail.home else detail.away
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PlayerAvatar(size = 88.dp)
            Text(participant.player.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "${team.name} · ${stringResource(lineup.role(key.number))} · ${key.number}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            detail.ratings[key]?.let {
                RatingPill(it)
                Figures(participant)
            }
            SecondaryButton(stringResource(R.string.player_open_team, team.name), {
                onDismiss()
                onTeam(team.code)
            })
        }
    }
}

@Composable
private fun Figures(participant: Participant) {
    val rows = listOfNotNull(
        stringResource(R.string.player_goals) to "${participant.goals}",
        stringResource(R.string.player_assists) to "${participant.assists}",
        stringResource(R.string.stat_yellow_cards) to "${participant.yellows}",
        stringResource(R.string.stat_red_cards) to "${participant.reds}",
        participant.on?.let { stringResource(R.string.player_on) to "$it'" },
        participant.off?.let { stringResource(R.string.player_off) to "$it'" },
    )
    Column(Modifier.fillMaxWidth()) {
        rows.forEach { (label, value) ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 40.dp).semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, fontWeight = FontWeight.Bold)
            }
        }
    }
}
