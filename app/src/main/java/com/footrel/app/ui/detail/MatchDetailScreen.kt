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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.footrel.app.R
import com.footrel.app.data.*
import com.footrel.app.ui.components.*
import com.footrel.app.ui.theme.*
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.ui.home.TeamBadge
import java.time.format.DateTimeFormatter

private enum class DetailTab(@StringRes val label: Int) {
    Summary(R.string.tab_summary),
    Predictions(R.string.tab_predictions),
    Events(R.string.tab_events),
    Mvp(R.string.tab_mvp),
    Lineups(R.string.tab_lineups),
    Stats(R.string.tab_stats),
    Standings(R.string.tab_standings),
    Chat(R.string.tab_chat),
    Info(R.string.tab_info),
}

// Events and stats only exist once the ball rolls; predictions close at kickoff.
private fun tabsFor(detail: MatchDetail): List<DetailTab> {
    val status = detail.match.status
    return DetailTab.entries.filter {
        when (it) {
            DetailTab.Summary -> status is MatchStatus.Finished
            DetailTab.Predictions -> status == MatchStatus.Upcoming
            DetailTab.Events, DetailTab.Mvp, DetailTab.Stats -> status != MatchStatus.Upcoming
            DetailTab.Standings -> detail.standings.isNotEmpty()
            else -> true
        }
    }
}

/** Sends the match through any app on the device, at any stage of the match. */
@Composable
private fun ShareMatchButton(match: Match) {
    val context = LocalContext.current
    val competition = match.league?.displayName ?: stringResource(R.string.info_national)
    val line = when (val status = match.status) {
        MatchStatus.Upcoming -> stringResource(
            R.string.share_upcoming,
            match.home.name,
            match.away.name,
            match.kickoff.format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", appLocale())),
        )
        is MatchStatus.Live -> stringResource(
            R.string.share_live,
            status.minute, match.home.name, status.score.home, status.score.away, match.away.name,
        )
        is MatchStatus.Finished -> stringResource(
            R.string.share_finished,
            match.home.name, status.score.home, status.score.away, match.away.name,
        )
    }
    val text = "$line\n$competition\n" + stringResource(R.string.share_footer)
    ShareButton(stringResource(R.string.action_share_match), { context.shareText(text) })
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
    onTeam: (String) -> Unit,
    onLeague: (League) -> Unit,
    onSignIn: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val chat by viewModel.chat.collectAsStateWithLifecycle()
    val poll by viewModel.poll.collectAsStateWithLifecycle()
    val mvp by viewModel.mvp.collectAsStateWithLifecycle()
    var player by remember { mutableStateOf<PlayerKey?>(null) }
    var message by remember { mutableStateOf<ChatMessage?>(null) }
    var picked by rememberSaveable { mutableStateOf<DetailTab?>(null) }
    val list = rememberLazyListState()

    val detail = (state as? DetailState.Success)?.detail
    val tabs = detail?.let(::tabsFor).orEmpty()
    val tab = picked?.takeIf { it in tabs } ?: tabs.firstOrNull()

    // Follows the conversation when a message arrives, not when the chat is first opened.
    var seen by remember { mutableIntStateOf(0) }
    LaunchedEffect(chat.messages.size) {
        val arrived = seen > 0 && chat.messages.size > seen
        seen = chat.messages.size
        if (arrived && tab == DetailTab.Chat) list.animateScrollToItem(list.layoutInfo.totalItemsCount)
    }

    AutoRefresh(viewModel::refresh)

    if (detail != null) {
        player?.let { PlayerSheet(detail, it, onTeam, onDismiss = { player = null }) }
    }
    message?.let {
        MessageSheet(
            message = it,
            onReport = { reason -> viewModel.report(it.id, reason) },
            onBlock = { viewModel.block(it.author) },
            onDismiss = { message = null },
        )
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
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), onBack)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (detail != null) ShareMatchButton(detail.match)
                            StarButton(starred, onStar)
                        }
                    }
                }
                when (val current = state) {
                    DetailState.Loading -> item { CircularProgressIndicator() }
                    DetailState.Error -> item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(stringResource(R.string.home_error), color = MaterialTheme.colorScheme.error)
                            SecondaryButton(stringResource(R.string.action_retry), viewModel::load)
                        }
                    }
                    is DetailState.Success -> {
                        val detail = current.detail
                        item { Scoreboard(detail, onTeam, onLeague) }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(tabs, key = { it.name }) { option ->
                                    BrandChip(tab == option, stringResource(option.label), { picked = option })
                                }
                            }
                        }
                        if (tab == DetailTab.Chat) {
                            // Separate items so a long conversation stays lazy.
                            items(chat.messages, key = { it.id }) { entry ->
                                val actions = if (entry.author.username == username) Modifier
                                else Modifier.clickable(
                                    onClickLabel = stringResource(R.string.chat_actions),
                                    role = Role.Button,
                                ) { message = entry }
                                ChatRow(entry, actions)
                            }
                        } else {
                            item {
                                AnimatedContent(
                                    targetState = tab,
                                    transitionSpec = {
                                        (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 24 }) togetherWith
                                            fadeOut(tween(90))
                                    },
                                    label = "detailTab",
                                ) { selected ->
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        when (selected) {
                                            DetailTab.Summary -> Summary(detail, mvp) { player = it }
                                            DetailTab.Predictions -> Predictions(
                                                detail, poll, username != null, viewModel::vote, viewModel::loadPoll,
                                                onSignIn,
                                            )
                                            DetailTab.Events -> Events(detail)
                                            DetailTab.Mvp -> MvpTab(
                                                detail = detail,
                                                state = mvp,
                                                signedIn = username != null,
                                                onToggle = viewModel::togglePick,
                                                onSubmit = viewModel::submitBallot,
                                                onRetry = viewModel::loadResults,
                                                onPlayer = { player = it },
                                                onSignIn = onSignIn,
                                            )
                                            DetailTab.Lineups -> Lineups(detail) { player = it }
                                            DetailTab.Stats -> Stats(detail)
                                            DetailTab.Standings -> Standings(detail, onTeam)
                                            DetailTab.Info -> MatchInfo(detail.match)
                                            DetailTab.Chat, null -> Unit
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
                    onSignIn = onSignIn,
                )
            }
        }
    }
}

@Composable
private fun Scoreboard(detail: MatchDetail, onTeam: (String) -> Unit, onLeague: (League) -> Unit) {
    val match = detail.match
    val live = match.status as? MatchStatus.Live
    val score = live?.score ?: (match.status as? MatchStatus.Finished)?.score
    GlassCard(Modifier.fillMaxWidth().appear()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val league = match.league
            if (league != null) {
                TextButton(onClick = { onLeague(league) }) { Text("${league.displayName} ›") }
            } else {
                Text(
                    stringResource(R.string.info_national),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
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
                    Column(
                        Modifier.weight(1f).clip(GlassCardShape)
                            .clickable(onClickLabel = stringResource(R.string.team_open), role = Role.Button) {
                                onTeam(team.code)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        TeamBadge(team, size = 64.dp)
                        Text(team.name, Modifier.padding(top = 8.dp), textAlign = TextAlign.Center)
                    }
                }
            }
            // Scorers sit well below the crests so the score row stays uncluttered.
            Scorers(detail.events)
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
