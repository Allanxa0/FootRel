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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = remember { FocusRequester() }
    var focused by rememberSaveable { mutableStateOf(false) }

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
                        FilterChip(
                            selected = state.filter == filter,
                            onClick = { viewModel.onFilter(filter) },
                            label = { Text(stringResource(filter.label), Modifier.padding(vertical = 12.dp)) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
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
