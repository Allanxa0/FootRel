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
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.ui.home.TeamBadge
import java.time.format.DateTimeFormatter

private enum class DetailTab(@StringRes val label: Int) {
    Predictions(R.string.tab_predictions),
    Events(R.string.tab_events),
    Lineups(R.string.tab_lineups),
    Stats(R.string.tab_stats),
    Standings(R.string.tab_standings),
    Chat(R.string.tab_chat),
    Info(R.string.tab_info),
}

/** [username] is null for guests. */
@Composable
fun MatchDetailScreen(
    viewModel: DetailViewModel,
    starred: Boolean,
    username: String?,
    favoriteTeam: Team?,
    onStar: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val chat by viewModel.chat.collectAsStateWithLifecycle()
    val poll by viewModel.poll.collectAsStateWithLifecycle()
    var picked by rememberSaveable { mutableStateOf<DetailTab?>(null) }
    val list = rememberLazyListState()

    // Predictions close at kickoff, so only upcoming matches offer them, and there they come first.
    val upcoming = (state as? DetailState.Success)?.detail?.match?.status == MatchStatus.Upcoming
    val tabs = DetailTab.entries.filter { it != DetailTab.Predictions || upcoming }
    val tab = picked?.takeIf { it in tabs } ?: tabs.first()

    // Follows the conversation when a message arrives, not when the chat is first opened.
    var seen by remember { mutableIntStateOf(0) }
    LaunchedEffect(chat.messages.size) {
        val arrived = seen > 0 && chat.messages.size > seen
        seen = chat.messages.size
        if (arrived && tab == DetailTab.Chat) list.animateScrollToItem(list.layoutInfo.totalItemsCount)
    }

    ScreenBackground {
        Column(Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp).fillMaxSize().safeDrawingPadding()) {
            LazyColumn(
                state = list,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), onBack)
                        StarButton(starred, onStar)
                    }
                }
                when (val current = state) {
                    DetailState.Loading -> item { CircularProgressIndicator() }
                    DetailState.Error -> item {
                        SecondaryButton(stringResource(R.string.action_retry), viewModel::load)
                    }
                    is DetailState.Success -> {
                        val detail = current.detail
                        item { Scoreboard(detail, viewModel::simulateGoal) }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(tabs, key = { it.name }) { option ->
                                    FilterChip(
                                        selected = tab == option,
                                        onClick = { picked = option },
                                        label = { Text(stringResource(option.label), Modifier.padding(vertical = 12.dp)) },
                                        shape = CircleShape,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                    )
                                }
                            }
                        }
                        if (tab == DetailTab.Chat) {
                            // Separate items so a long conversation stays lazy.
                            items(chat.messages, key = { it.id }) { ChatRow(it) }
                        } else {
                            item {
                                Crossfade(tab, label = "detailTab") { selected ->
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        when (selected) {
                                            DetailTab.Predictions -> Predictions(
                                                detail, poll, username != null, viewModel::vote, viewModel::loadPoll,
                                            )
                                            DetailTab.Events -> Events(detail)
                                            DetailTab.Lineups -> Lineups(detail)
                                            DetailTab.Stats -> Stats(detail)
                                            DetailTab.Standings -> Standings(detail)
                                            DetailTab.Chat -> Unit
                                            DetailTab.Info -> MatchInfo(detail.match)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (state is DetailState.Success && tab == DetailTab.Chat) {
                ChatInput(
                    state = chat,
                    username = username,
                    onChange = viewModel::onDraft,
                    onSend = {
                        username?.let { viewModel.send(ChatAuthor(sampleUserId(it), it, favoriteTeam)) }
                    },
                )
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
                match.league?.displayName ?: stringResource(R.string.info_national),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (live != null) LiveDot()
                Text(
                    text = when {
                        live != null -> stringResource(R.string.match_live_minute, live.minute)
                        score != null -> stringResource(R.string.match_final)
                        else -> match.kickoff.format(DateTimeFormatter.ofPattern("HH:mm"))
                    },
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(match.home, match.away).forEachIndexed { i, team ->
                    if (i == 1) {
                        Text(
                            score?.let { "${it.home} - ${it.away}" } ?: "vs",
                            style = MaterialTheme.typography.displaySmall,
                        )
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        TeamBadge(team, size = 64.dp)
                        Text(team.name, Modifier.padding(top = 8.dp), textAlign = TextAlign.Center)
                    }
                }
            }
            // Scorers sit well below the crests so the score row stays uncluttered.
            Scorers(detail.events)
            if (live != null) {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.SpaceBetween) {
                    TextButton(onClick = { onSimulate(true) }) { Text(stringResource(R.string.test_goal)) }
                    TextButton(onClick = { onSimulate(false) }) { Text(stringResource(R.string.test_goal)) }
                }
            }
        }
    }
}

/** Home scorers on the left, away scorers on the right, with a ball between them. */
@Composable
private fun Scorers(events: List<MatchEvent>) {
    val goals = events.filter { it.type == EventType.Goal }
    if (goals.isEmpty()) return
    Row(Modifier.fillMaxWidth().padding(top = 24.dp), Arrangement.spacedBy(12.dp), Alignment.Top) {
        ScorerList(goals.filter { it.home }, Modifier.weight(1f), Alignment.End)
        EventIcon(EventType.Goal, Modifier.padding(top = 1.dp))
        ScorerList(goals.filterNot { it.home }, Modifier.weight(1f), Alignment.Start)
    }
}

@Composable
private fun ScorerList(goals: List<MatchEvent>, modifier: Modifier, align: Alignment.Horizontal) {
    Column(modifier, Arrangement.spacedBy(6.dp), align) {
        // One line per scorer, with every minute they scored in.
        goals.groupBy { it.player }.forEach { (player, scored) ->
            Text("$player ${scored.joinToString(", ") { "${it.minute}'" }}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
