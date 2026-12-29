package com.footrel.app.ui.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.FollowSamples
import com.footrel.app.data.Match
import com.footrel.app.data.MatchRepository
import com.footrel.app.data.MatchStatus
import com.footrel.app.data.Team
import com.footrel.app.data.plain
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MatchFilter { All, Live, Upcoming, Finished, Favorites }

sealed interface MatchesContent {
    data object Loading : MatchesContent
    data object Error : MatchesContent
    data object Empty : MatchesContent
    data class Success(val live: List<Match>, val upcoming: List<Match>, val finished: List<Match>) : MatchesContent
}

data class MatchesState(
    val query: String = "",
    val filter: MatchFilter = MatchFilter.All,
    val content: MatchesContent = MatchesContent.Loading,
    val starred: Set<String> = emptySet(),
    /** Null shows every day. */
    val date: LocalDate? = null,
    /** Days that have matches, oldest first. */
    val dates: List<LocalDate> = emptyList(),
    /** Clubs and nations whose name matches the search. */
    val teams: List<Team> = emptyList(),
)

private const val TeamResults = 6

/** Every match, searchable by team or competition. Backend: move the search to the server. */
class MatchesViewModel(
    private val repository: MatchRepository,
    private val starred: StateFlow<Set<String>>,
) : ViewModel() {
    private val _state = MutableStateFlow(MatchesState())
    val state = _state.asStateFlow()

    private var all: List<Match>? = null

    init {
        load()
        viewModelScope.launch {
            starred.collect { ids -> filter { it.copy(starred = ids) } }
        }
    }

    fun load() {
        _state.update { it.copy(content = MatchesContent.Loading) }
        viewModelScope.launch {
            try {
                all = repository.allMatches()
                filter { it }
            } catch (e: IOException) {
                _state.update { it.copy(content = MatchesContent.Error) }
            }
        }
    }

    fun onQuery(query: String) = filter { it.copy(query = query) }

    fun onFilter(filter: MatchFilter) = filter { it.copy(filter = filter) }

    fun onDate(date: LocalDate?) = filter { it.copy(date = date) }

    /** Updates live scores in place. */
    fun refresh() {
        if (all?.any { it.status is MatchStatus.Live } != true) return
        viewModelScope.launch {
            try {
                all = repository.allMatches()
                filter { it }
            } catch (e: IOException) {
                // Keeps the last scores; the next tick tries again.
            }
        }
    }

    private fun filter(change: (MatchesState) -> MatchesState) = _state.update {
        val next = change(it)
        val loaded = all ?: return@update next
        next.copy(
            content = filtered(loaded, next),
            dates = loaded.map { match -> match.kickoff.toLocalDate() }.distinct().sorted(),
            teams = teamsFor(next.query),
        )
    }

    private fun teamsFor(query: String): List<Team> {
        val text = query.trim().plain()
        if (text.length < 2) return emptyList()
        return (FollowSamples.clubs + FollowSamples.nations).filter { text in it.name.plain() }.take(TeamResults)
    }

    private fun filtered(matches: List<Match>, state: MatchesState): MatchesContent {
        val query = state.query.trim().plain()
        val found = matches.filter { match ->
            val inQuery = query.isEmpty() ||
                listOfNotNull(match.home.name, match.away.name, match.league?.displayName)
                    .any { query in it.plain() }
            val inFilter = when (state.filter) {
                MatchFilter.All -> true
                MatchFilter.Live -> match.status is MatchStatus.Live
                MatchFilter.Upcoming -> match.status == MatchStatus.Upcoming
                MatchFilter.Finished -> match.status is MatchStatus.Finished
                MatchFilter.Favorites -> match.id in state.starred
            }
            val inDate = state.date == null || match.kickoff.toLocalDate() == state.date
            inQuery && inFilter && inDate
        }.sortedBy { it.kickoff }
        if (found.isEmpty()) return MatchesContent.Empty
        return MatchesContent.Success(
            live = found.filter { it.status is MatchStatus.Live },
            upcoming = found.filter { it.status == MatchStatus.Upcoming },
            finished = found.filter { it.status is MatchStatus.Finished }.reversed(),
        )
    }
}
