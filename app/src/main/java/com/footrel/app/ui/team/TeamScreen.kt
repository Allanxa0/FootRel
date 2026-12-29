package com.footrel.app.ui.team

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.Match
import com.footrel.app.ui.components.*
import com.footrel.app.ui.detail.FormCard
import com.footrel.app.ui.detail.SectionTitle
import com.footrel.app.ui.detail.StandingsTable
import com.footrel.app.ui.home.MatchCard
import com.footrel.app.ui.home.TeamBadge

/** A team's page: follow it, its form, fixtures, results and place in the table. */
@Composable
fun TeamScreen(
    viewModel: TeamViewModel,
    followed: Set<String>,
    starred: Set<String>,
    onFollow: (String) -> Unit,
    onStar: (String) -> Unit,
    onMatch: (String) -> Unit,
    onTeam: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var table by rememberSaveable { mutableStateOf(false) }
    val title = (state as? TeamState.Success)?.team?.name ?: stringResource(R.string.team_title)

    SectionScreen(title, onBack) {
        when (val current = state) {
            TeamState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            TeamState.Error -> {
                Text(stringResource(R.string.home_error), color = MaterialTheme.colorScheme.error)
                SecondaryButton(stringResource(R.string.action_retry), viewModel::load)
            }
            is TeamState.Success -> {
                val team = current.team
                GlassCard(Modifier.fillMaxWidth().appear()) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TeamBadge(team, size = 88.dp)
                        Text(
                            current.league?.displayName ?: stringResource(R.string.info_national),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (team.code in followed) {
                            SecondaryButton(stringResource(R.string.team_following), { onFollow(team.code) })
                        } else {
                            PrimaryButton(stringResource(R.string.team_follow), { onFollow(team.code) })
                        }
                    }
                }
                FormCard(team, current.form, Modifier.appear(1))
                if (current.standings.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrandChip(!table, stringResource(R.string.matches_title), { table = false })
                        BrandChip(table, stringResource(R.string.tab_standings), { table = true })
                    }
                }
                if (table && current.standings.isNotEmpty()) {
                    StandingsTable(current.standings, setOf(team.code), onTeam)
                } else {
                    Matches(R.string.filter_upcoming, current.fixtures, starred, onMatch, onStar)
                    Matches(R.string.filter_finished, current.results, starred, onMatch, onStar)
                    if (current.fixtures.isEmpty() && current.results.isEmpty()) {
                        Text(
                            stringResource(R.string.team_no_matches),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Matches(
    title: Int,
    matches: List<Match>,
    starred: Set<String>,
    onMatch: (String) -> Unit,
    onStar: (String) -> Unit,
) {
    if (matches.isEmpty()) return
    SectionTitle(stringResource(title))
    matches.forEach { match ->
        key(match.id) {
            MatchCard(match, match.id in starred, { onStar(match.id) }, { onMatch(match.id) })
        }
    }
}
