package com.footrel.app.ui.matches

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.Match
import com.footrel.app.ui.components.AuthTextField
import com.footrel.app.ui.components.AutoRefresh
import com.footrel.app.ui.components.BrandChip
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.TeamRow
import com.footrel.app.ui.components.appLocale
import androidx.compose.foundation.layout.Column
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.footrel.app.ui.components.GlassIconButton
import com.footrel.app.ui.components.ScreenBackground
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.home.MatchCard

private val MatchFilter.label: Int
    @StringRes get() = when (this) {
        MatchFilter.All -> R.string.news_all
        MatchFilter.Live -> R.string.filter_live
        MatchFilter.Upcoming -> R.string.filter_upcoming
        MatchFilter.Finished -> R.string.filter_finished
        MatchFilter.Favorites -> R.string.tab_favorites
    }

/** [search] focuses the search field on the first visit. */
@Composable
fun MatchesScreen(
    viewModel: MatchesViewModel,
    search: Boolean,
    onMatch: (String) -> Unit,
    onStar: (String) -> Unit,
    onBack: () -> Unit,
    onTeam: (String) -> Unit,
    onTables: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = remember { FocusRequester() }
    var focused by rememberSaveable { mutableStateOf(false) }

    AutoRefresh(viewModel::refresh)

    ScreenBackground {
        LazyColumn(
            modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp).fillMaxSize().safeDrawingPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), onBack)
            }
            item {
                Text(stringResource(R.string.matches_title), style = MaterialTheme.typography.headlineMedium)
            }
            item {
                AuthTextField(
                    value = state.query,
                    onValueChange = viewModel::onQuery,
                    label = stringResource(R.string.matches_search),
                    modifier = Modifier.focusRequester(focus),
                    imeAction = ImeAction.Done,
                )
                LaunchedEffect(Unit) {
                    if (search && !focused) focus.requestFocus()
                    focused = true
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MatchFilter.entries, key = { it.name }) { filter ->
                        BrandChip(state.filter == filter, stringResource(filter.label), { viewModel.onFilter(filter) })
                    }
                }
            }
            item {
                DateStrip(state.dates, state.date, viewModel::onDate)
            }
            item {
                SecondaryButton(stringResource(R.string.matches_tables), onTables)
            }
            if (state.teams.isNotEmpty()) {
                item(key = "teams") {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column {
                            state.teams.forEach { team -> TeamRow(team, { onTeam(team.code) }) }
                        }
                    }
                }
            }
            when (val content = state.content) {
                MatchesContent.Loading -> item {
                    Box(Modifier.fillMaxWidth(), Alignment.Center) { CircularProgressIndicator() }
                }
                MatchesContent.Error -> item {
                    Text(stringResource(R.string.home_error), color = MaterialTheme.colorScheme.error)
                    SecondaryButton(stringResource(R.string.action_retry), viewModel::load)
                }
                MatchesContent.Empty -> item {
                    Text(stringResource(R.string.matches_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                is MatchesContent.Success -> {
                    section(R.string.filter_live, content.live, state.starred, onMatch, onStar)
                    section(R.string.filter_upcoming, content.upcoming, state.starred, onMatch, onStar)
                    section(R.string.filter_finished, content.finished, state.starred, onMatch, onStar)
                }
            }
        }
    }
}

private fun LazyListScope.section(
    @StringRes title: Int,
    matches: List<Match>,
    starred: Set<String>,
    onMatch: (String) -> Unit,
    onStar: (String) -> Unit,
) {
    if (matches.isEmpty()) return
    item(key = title) {
        Text(stringResource(title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
    items(matches, key = { it.id }) { match ->
        MatchCard(
            match,
            starred = match.id in starred,
            onStar = { onStar(match.id) },
            onClick = { onMatch(match.id) },
            modifier = Modifier.animateItem(),
        )
    }
}

/** One chip per day with matches, plus all days. */
@Composable
private fun DateStrip(dates: List<LocalDate>, selected: LocalDate?, onSelect: (LocalDate?) -> Unit) {
    val format = DateTimeFormatter.ofPattern("EEE d MMM", appLocale())
    val today = LocalDate.now()
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "all") {
            BrandChip(selected == null, stringResource(R.string.date_all), { onSelect(null) })
        }
        items(dates, key = { it.toEpochDay() }) { date ->
            val label = when (date) {
                today -> stringResource(R.string.date_today)
                today.plusDays(1) -> stringResource(R.string.date_tomorrow)
                today.minusDays(1) -> stringResource(R.string.date_yesterday)
                else -> date.format(format)
            }
            BrandChip(selected == date, label, { onSelect(date) })
        }
    }
}
