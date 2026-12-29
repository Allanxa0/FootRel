package com.footrel.app.ui.league

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.League
import com.footrel.app.ui.components.BrandChip
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.SectionScreen
import com.footrel.app.ui.detail.StandingsTable
import com.footrel.app.ui.home.MatchCard

/** Table and matches of each major league. */
@Composable
fun LeagueScreen(
    viewModel: LeagueViewModel,
    starred: Set<String>,
    onStar: (String) -> Unit,
    onMatch: (String) -> Unit,
    onTeam: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var matches by rememberSaveable { mutableStateOf(false) }

    SectionScreen(state.league.displayName, onBack) {
        Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
            League.entries.forEach { league ->
                BrandChip(state.league == league, league.displayName, { viewModel.onLeague(league) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BrandChip(!matches, stringResource(R.string.tab_standings), { matches = false })
            BrandChip(matches, stringResource(R.string.matches_title), { matches = true })
        }
        when (val content = state.content) {
            LeagueContent.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            LeagueContent.Error -> {
                Text(stringResource(R.string.home_error), color = MaterialTheme.colorScheme.error)
                SecondaryButton(stringResource(R.string.action_retry), viewModel::load)
            }
            is LeagueContent.Success ->
                if (matches) {
                    content.matches.forEach { match ->
                        key(match.id) {
                            MatchCard(match, match.id in starred, { onStar(match.id) }, { onMatch(match.id) })
                        }
                    }
                } else {
                    StandingsTable(content.standings, emptySet(), onTeam)
                }
        }
    }
}
