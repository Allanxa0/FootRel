package com.footrel.app.ui.detail

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.footrel.app.R
import com.footrel.app.data.*
import com.footrel.app.ui.components.*
import com.footrel.app.ui.theme.*
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.ui.home.StarButton
import java.time.format.DateTimeFormatter

private val Tabs = listOf(
    R.string.tab_events, R.string.tab_lineups, R.string.tab_stats,
    R.string.tab_comments, R.string.tab_info,
)

internal val EventType.mark: String
    get() = when (this) {
        EventType.Goal -> "⚽"
        EventType.Yellow -> "🟨"
        EventType.Red -> "🟥"
        EventType.Substitution -> "🔁"
    }

@Composable
fun MatchDetailScreen(
    viewModel: DetailViewModel,
    starred: Boolean,
    signedIn: Boolean,
    onStar: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var awayLineup by rememberSaveable { mutableStateOf(false) }

    ScreenBackground {
        LazyColumn(
            modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp).fillMaxSize().safeDrawingPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), onBack)
                    StarButton(starred, onStar, MaterialTheme.colorScheme.primary)
                }
            }
            when (val current = state) {
                DetailState.Loading -> item { CircularProgressIndicator() }
                DetailState.Error -> item {
                    SecondaryButton(stringResource(R.string.action_retry), viewModel::load)
                }
                is DetailState.Success -> {
                    val detail = current.detail
                    val match = detail.match
                    item { Scoreboard(detail, viewModel::simulateGoal) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(Tabs.size) { index ->
                                FilterChip(
                                    selected = tab == index,
                                    onClick = { tab = index },
                                    label = { Text(stringResource(Tabs[index]), Modifier.padding(vertical = 12.dp)) },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                )
                            }
                        }
                    }
                    item {
                        Crossfade(tab, label = "detailTab") { selected ->
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                when (selected) {
                                    0 -> Events(detail.events)
                                    1 -> {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(false to match.home, true to match.away).forEach { (away, team) ->
                                                FilterChip(awayLineup == away, { awayLineup = away }, { Text(team.name) })
                                            }
                                        }
                                        val lineup = if (awayLineup) detail.away else detail.home
                                        Pitch(lineup, detail.events.filter { it.home != awayLineup })
                                        Text(stringResource(R.string.bench), style = MaterialTheme.typography.titleMedium)
                                        lineup.bench.forEach { Text("${it.number}  ${it.name}") }
                                    }
                                    2 -> Stats(detail.stats)
                                    3 -> Comments(current.comments, signedIn, viewModel::comment)
                                    else -> {
                                        match.league?.let { Text(it.displayName) }
                                        Text(match.kickoff.format(DateTimeFormatter.ofPattern("d/M/yyyy · HH:mm")))
                                        Text(stringResource(R.string.info_pending))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Scoreboard(detail: MatchDetail, onSimulate: (Boolean) -> Unit) {
    val match = detail.match
    val live = match.status as? MatchStatus.Live
    val score = live?.score ?: (match.status as? MatchStatus.Finished)?.score
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = when {
                    live != null -> stringResource(R.string.match_live_minute, live.minute)
                    score != null -> stringResource(R.string.match_final)
                    else -> match.kickoff.format(DateTimeFormatter.ofPattern("HH:mm"))
                },
                color = MaterialTheme.colorScheme.primary,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                listOf(match.home to score?.home, match.away to score?.away).forEachIndexed { i, (team, goals) ->
                    if (i == 1) {
                        Text(
                            score?.let { "${it.home} - ${it.away}" } ?: "vs",
                            style = MaterialTheme.typography.displaySmall,
                        )
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        GoalCrest(team, goals ?: 0)
                        Text(team.name, textAlign = TextAlign.Center)
                        detail.events.filter { it.type == EventType.Goal && it.home == (i == 0) }.forEach {
                            Text("${it.player} ${it.minute}'", style = MaterialTheme.typography.bodySmall)
                        }
                        if (live != null) {
                            TextButton(onClick = { onSimulate(i == 0) }) { Text(stringResource(R.string.test_goal)) }
                        }
                    }
                }
            }
        }
    }
}
